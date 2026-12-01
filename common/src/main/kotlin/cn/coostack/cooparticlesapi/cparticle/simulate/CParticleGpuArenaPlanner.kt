package cn.coostack.cooparticlesapi.cparticle.simulate

/**
 * GPU arena 的一个 system slice 请求。
 *
 * 所有数量和偏移均以 GPU 元素计数表示：粒子按 [particleStride] 个 float，metadata 和
 * command 按 vec4 计。这个纯 CPU 结构不持有 GL 资源，因此可以在真正接入 arena dispatch
 * 之前独立测试布局、溢出和兼容性。
 */
internal data class CParticleGpuArenaSliceRequest(
    val particleCount: Int,
    val metadataVec4Count: Int = 0,
    val commandVec4Count: Int = 0,
    val flags: Int = 0,
)

/** 一个 system 在 arena 中的稳定切片描述。 */
internal data class CParticleGpuArenaSlice(
    val particleBase: Int,
    val particleCount: Int,
    val metadataBase: Int,
    val metadataVec4Count: Int,
    val commandBase: Int,
    val commandVec4Count: Int,
    val workBase: Int,
    val flags: Int,
)

/**
 * 一次 arena 规划结果。
 *
 * [slices] 与输入顺序一一对应；调用方可据此把每个 system 的增量上传写入固定 slice，
 * 而不需要把 system map 的顺序泄露给 shader。当前实现只规划连续 slice，不执行 GL 分配或
 * 改动现有 per-system 路径。
 */
internal data class CParticleGpuArenaPlan(
    val slices: List<CParticleGpuArenaSlice>,
    val totalParticles: Int,
    val totalMetadataVec4: Int,
    val totalCommandVec4: Int,
    val totalWorkItems: Int,
)

/**
 * 构造兼容 system 的 arena prefix layout。
 *
 * Planner 只接受非负、可表示为 OpenGL `uint` 的数量，并在累加时使用 Long；即使调用方
 * 传入异常的大容量，也会抛出清晰的参数错误，不会静默回绕成错误的 GPU offset。空 slice
 * 会保留在结果中，方便调用方按 system 索引写回；它不会增加 dispatch work item。
 */
internal object CParticleGpuArenaPlanner {
    /** 当前 CParticle shader 的实例 stride：36 float = 9 vec4。 */
    const val PARTICLE_STRIDE_FLOATS = 36

    /**
     * Builds bounded arena batches without ever mixing incompatible shader/state flags.
     *
     * The runtime can use this result to submit one dispatch per batch.  A batch boundary
     * is deliberately conservative: flags are part of the shader contract, while the
     * particle limit only bounds temporary upload/descriptor storage.
     */
    fun planBatches(
        requests: List<CParticleGpuArenaSliceRequest>,
        maxParticlesPerBatch: Int,
    ): List<CParticleGpuArenaPlan> {
        require(maxParticlesPerBatch > 0) { "maxParticlesPerBatch must be positive" }
        if (requests.isEmpty()) return emptyList()

        val result = ArrayList<CParticleGpuArenaPlan>()
        var start = 0
        while (start < requests.size) {
            val firstFlags = requests[start].flags
            var end = start
            var particles = 0L
            while (end < requests.size) {
                val request = requests[end]
                if (request.flags != firstFlags && end > start) break
                require(request.particleCount >= 0) {
                    "arena request[$end] particleCount must be non-negative"
                }
                val next = particles + request.particleCount.toLong()
                if (end > start && next > maxParticlesPerBatch.toLong()) break
                // A single large emitter is kept intact; splitting its slots would change
                // firstAliveSlot semantics and make the fallback path observable.
                particles = next
                end++
            }
            result += plan(requests.subList(start, end))
            start = end
        }
        return result
    }

    /** std430 descriptor 使用 uint offset/count，不能超过无符号 32-bit。 */
    private const val MAX_UINT = 0xFFFF_FFFFL

    fun plan(requests: List<CParticleGpuArenaSliceRequest>): CParticleGpuArenaPlan {
        var particleCursor = 0L
        var metadataCursor = 0L
        var commandCursor = 0L
        var workCursor = 0L
        val slices = ArrayList<CParticleGpuArenaSlice>(requests.size)

        requests.forEachIndexed { index, request ->
            require(request.particleCount >= 0) {
                "arena request[$index] particleCount must be non-negative"
            }
            require(request.metadataVec4Count >= 0) {
                "arena request[$index] metadataVec4Count must be non-negative"
            }
            require(request.commandVec4Count >= 0) {
                "arena request[$index] commandVec4Count must be non-negative"
            }

            val particleBase = checkedOffset(particleCursor, "particle", index)
            val metadataBase = checkedOffset(metadataCursor, "metadata", index)
            val commandBase = checkedOffset(commandCursor, "command", index)
            val workBase = checkedOffset(workCursor, "work", index)
            slices += CParticleGpuArenaSlice(
                particleBase = particleBase,
                particleCount = request.particleCount,
                metadataBase = metadataBase,
                metadataVec4Count = request.metadataVec4Count,
                commandBase = commandBase,
                commandVec4Count = request.commandVec4Count,
                workBase = workBase,
                flags = request.flags,
            )

            particleCursor = checkedAdvance(particleCursor, request.particleCount.toLong(), "particle", index)
            metadataCursor = checkedAdvance(metadataCursor, request.metadataVec4Count.toLong(), "metadata", index)
            commandCursor = checkedAdvance(commandCursor, request.commandVec4Count.toLong(), "command", index)
            workCursor = checkedAdvance(workCursor, request.particleCount.toLong(), "work", index)
        }

        return CParticleGpuArenaPlan(
            slices = slices,
            totalParticles = checkedTotal(particleCursor, "particle"),
            totalMetadataVec4 = checkedTotal(metadataCursor, "metadata"),
            totalCommandVec4 = checkedTotal(commandCursor, "command"),
            totalWorkItems = checkedTotal(workCursor, "work"),
        )
    }

    private fun checkedOffset(value: Long, kind: String, index: Int): Int {
        require(value <= MAX_UINT) {
            "arena $kind offset before request[$index] exceeds unsigned 32-bit range: $value"
        }
        return value.toInt()
    }

    private fun checkedAdvance(value: Long, amount: Long, kind: String, index: Int): Long {
        val next = value + amount
        require(next >= value && next <= MAX_UINT) {
            "arena $kind range at request[$index] exceeds unsigned 32-bit range: $next"
        }
        return next
    }

    private fun checkedTotal(value: Long, kind: String): Int {
        require(value <= Int.MAX_VALUE) {
            "arena $kind total cannot be represented by the current Kotlin upload API: $value"
        }
        return value.toInt()
    }
}
