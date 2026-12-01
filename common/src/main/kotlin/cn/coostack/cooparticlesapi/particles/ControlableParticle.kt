package cn.coostack.cooparticlesapi.particles

import cn.coostack.cooparticlesapi.extend.minus
import cn.coostack.cooparticlesapi.particles.control.ControlParticleManager
import cn.coostack.cooparticlesapi.particles.control.ParticleControler
import cn.coostack.cooparticlesapi.utils.GraphMathHelper
import cn.coostack.cooparticlesapi.utils.Math3DUtil
import cn.coostack.cooparticlesapi.utils.MinecraftRendererUtil
import cn.coostack.cooparticlesapi.utils.PhysicsUtil
import cn.coostack.cooparticlesapi.utils.RelativeLocation
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.LightTexture
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionf
import org.joml.Vector2f
import org.joml.Vector3f
import java.util.*
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt


abstract class ControlableParticle(
    world: ClientLevel,
    pos: Vec3,
    velocity: Vec3,
    val controlUUID: UUID,
    /** 粒子的相机朝向模式 */
    var cameraOption: ParticleCameraOption = ParticleCameraOption.BILLBOARD
) : TextureSheetParticle(world, pos.x, pos.y, pos.z, velocity.x, velocity.y, velocity.z) {
    constructor(
        world: ClientLevel,
        pos: Vec3,
        velocity: Vec3,
        controlUUID: UUID,
        faceToCamera: Boolean
    ) : this(world, pos, velocity, controlUUID, ParticleCameraOption.fromFaceToCamera(faceToCamera))

    companion object {
        @JvmStatic
        val LINEAR_INTERPOLATOR: ParticleLerpInterpolator = ParticleLerpInterpolator { p1, p2, delta ->
            GraphMathHelper.lerp(delta, p1, p2)
        }
    }

    /** 旧布尔 API 的兼容桥接：true = BILLBOARD，false = ROTATION。 */
    var faceToCamera: Boolean
        get() = cameraOption == ParticleCameraOption.BILLBOARD
        set(value) {
            cameraOption = ParticleCameraOption.fromFaceToCamera(value)
        }

    /** 插值修改器 */
    var interpolator: ParticleLerpInterpolator = LINEAR_INTERPOLATOR
        private set
    val controler: ParticleControler = ControlParticleManager.getControl(controlUUID)!!

    /** 穿过液体的标记 用于适配 ParticleOnLiquidEvent */
    internal var crossLiquid = false

    /** 粒子亮度 设置为-1则为环境亮度 */
    var light = 15
        set(value) {
            if (value == -1) {
                field = value
                return
            }
            field = value.coerceIn(0, 15)
        }

    /** 粒子渲染类型 可以使用 */
    var textureSheet: ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_LIT

    private var currentAxis: Vec3 = Vec3(0.0, 1.0, 0.0)
    var previewAxis: Vec3 = currentAxis

    /** AXIS_BILLBOARD 使用的固定轴方向 */
    var axis: Vec3
        get() = currentAxis
        set(value) {
            currentAxis = value
        }

    /** 固定在粒子位置的缩放与旋转锚点，按贴图的本地横纵轴解释。 */
    var scalePivot: ParticleScalePivot = ParticleScalePivot.CENTER

    /** 让贴图顶部沿当前 tick 的实际位移，完整广告牌与显式路径姿态不受影响。 */
    var followMotion: Boolean = false

    /** 是否调用 net.minecraft.client.particle.Particle中的tick方法 */
    var minecraftTick: Boolean = false

    /** @see world */
    val clientWorld: ClientLevel
        get() = level

    /**
     * @see x
     * @see y
     * @see z
     */
    var loc: Vec3
        get() = Vec3(x, y, z)
        set(value) {
            this.x = value.x
            this.y = value.y
            this.z = value.z
        }

    /** @see scale 粒子尺寸 */
    private var currentWeightSize = super.quadSize
    private var currentHeightSize = super.quadSize
    private var currentDepthSize = 0f
    var previewWeightSize = currentWeightSize
    var previewHeightSize = currentHeightSize
    var previewDepthSize = currentDepthSize

    /** 是否保持宽高等比。开启后单独设置宽或高会同步另一边。 */
    var uniformSize: Boolean = true

    var weightSize: Float
        get() = currentWeightSize
        set(value) {
            currentWeightSize = value
            if (uniformSize) {
                currentHeightSize = value
            }
            updateRenderSizeBounds()
        }

    var heightSize: Float
        get() = currentHeightSize
        set(value) {
            currentHeightSize = value
            if (uniformSize) {
                currentWeightSize = value
            }
            updateRenderSizeBounds()
        }

    var depthSize: Float
        get() = currentDepthSize
        set(value) {
            currentDepthSize = value
            updateRenderSizeBounds()
        }

    var size: Float
        get() = (currentWeightSize + currentHeightSize) / 2f
        set(value) {
            currentWeightSize = value
            currentHeightSize = value
            updateRenderSizeBounds()
        }

    private fun updateRenderSizeBounds() {
        val boundSize = maxOf(currentWeightSize, currentHeightSize, currentDepthSize)
        // 对应scale方法
        this.setSize(0.2f * boundSize, 0.2f * boundSize)
    }

    /**
     * @see prevPosX
     * @see prevPosY
     * @see prevPosZ
     */
    var prevPos: Vec3
        get() = Vec3(xo, yo, zo)
        set(value) {
            this.xo = value.x
            this.yo = value.y
            this.zo = value.z
        }

    /**
     * @see velocityX
     * @see velocityY
     * @see velocityZ
     */
    var velocity: Vec3
        get() = Vec3(xd, yd, zd)
        set(value) {
            this.xd = value.x
            this.yd = value.y
            this.zd = value.z
        }

    /** @see boundingBox */
    var bounding: AABB
        get() = boundingBox
        set(value) {
            boundingBox = value
        }

    /** @see onGround */
    var onTheGround: Boolean
        get() = onGround
        set(value) {
            onGround = value
        }

    /** @see hasPhysics fabric ->collidesWithWorld */
    var collidesWithTheWorld: Boolean
        get() = hasPhysics
        set(value) {
            hasPhysics = value
        }

    /** @see dead */
    var death: Boolean
        get() = removed
        set(value) = if (value) {
            remove()
        } else {
            removed = false
        }

    /**
     * byd neoforge什么傻逼mapping
     *
     * @see bbWidth - > fabric spacingXZ
     * @see bbHeight - > Fabric spacingY
     */
    var spacing: Vector2f
        get() = Vector2f(bbWidth, bbHeight)
        set(value) {
            bbWidth = value.x
            bbHeight = value.y
        }

    /** @see random */
    val rand: RandomSource
        get() = random

    /** @see age */
    var currentAge: Int
        get() = age
        set(value) {
            age = value
        }


    /** @see gravityStrength */
    var gravityStrength: Float
        get() = super.gravity
        set(value) {
            super.gravity = value
        }

    var color: Vector3f
        get() = Vector3f(rCol, gCol, bCol)
        set(value) {
            rCol = value.x
            gCol = value.y
            bCol = value.z
        }

    var particleAlpha: Float
        get() = alpha
        set(value) {
            alpha = value.coerceIn(0f, 1f)
        }

    var previewPitch: Float = 0f
    var currentPitch: Float = 0f

    var previewYaw: Float = 0f
    var currentYaw: Float = 0f

    /** @see prevAngle */
    var previewRoll: Float
        get() = oRoll
        set(value) {
            oRoll = value
        }

    /** @see angle */
    var currentRoll: Float
        get() = roll
        set(value) {
            super.roll = value
        }

    /** @see velocityMultiplier */
    var velocityMulti: Float
        get() = friction
        set(value) {
            friction = value
        }


    /** @see speedUpWhenYMotionIsBlocked -> fabric ascending 让粒子乱飘的罪恶源头? */
    var canAscending: Boolean
        get() = speedUpWhenYMotionIsBlocked
        set(value) {
            speedUpWhenYMotionIsBlocked = value
        }


    private var lastPreview = pos
    private var update = false

    /**
     * 本 tick 是否需要在写入新位置后把渲染插值的历史位置一并对齐。
     *
     * 由 [teleportToResettingInterpolation] 置位、[tick] 消费，用于路径约束的循环跳转。
     */
    private var resetInterpolation = false


    fun teleportTo(pos: Vec3) {
        lastPreview = pos
        update = true
    }

    fun teleportTo(x: Double, y: Double, z: Double) {
        lastPreview = Vec3(x, y, z)
        update = true
    }

    /**
     * 传送到目标位置，并同时重置渲染插值的历史位置。
     *
     * 示例：路径位置约束的循环跳转会让粒子从终点瞬间回到起点；此时若保留上一 tick 的历史位置，
     * 插值会画出一条穿过整条路径的虚假轨迹。本方法把 `previous` 一起对齐到目标位置。
     * 禁止：常规的逐帧位移不要使用本方法，否则会丢失正常的插值平滑。
     *
     * 历史位置的对齐必须延迟到本 tick 真正写入 [loc] 之后：本方法由 pre-tick action 调用，
     * 而 [tick] 会在那之后无条件执行 `xo = x`，当场写入的 `xo` 会被旧坐标覆盖，
     * 重置因此失效。这里只登记意图，由 [tick] 在应用位移后统一对齐。
     *
     * @param target 目标世界坐标
     */
    fun teleportToResettingInterpolation(target: Vec3) {
        resetInterpolation = true
        teleportTo(target)
    }

    init {
        controler.loadParticle(this)
        controler.particleInit()
    }

    var lastRotate = Vector3f(previewPitch, previewYaw, previewRoll)
    var updateRotate = false
    /** 前一 tick 是否使用路径姿态，决定下一次请求能否连续插值。 */
    private var interpolatePathRotation = false
    /** 本次路径请求是否要求首帧或回绕时直接对齐姿态。 */
    private var resetPathRotation = false
    /** 当前 tick 是否收到了新的路径姿态请求。 */
    private var pathRotationQueued = false

    /**
     * 排队应用路径姿态，tick 结束时先保留旧姿态，再写入目标姿态。
     *
     * 示例：`particle.setPathRotation(rotation, request.pathWrapped())`。
     * 在粒子 tick action 中调用，tick 尾部应用；渲染阶段只读取前后姿态。
     * @param rotation 目标俯仰、偏航和滚转，单位为弧度
     * @param reset 回绕时直接对齐前后姿态，避免跨路径端点插值
     */
    fun setPathRotation(rotation: Vector3f, reset: Boolean) {
        resetPathRotation = reset || !interpolatePathRotation
        interpolatePathRotation = true
        pathRotationQueued = true
        lastRotate.set(rotation)
        updateRotate = true
    }
    fun rotateParticleTo(target: RelativeLocation) {
        rotateParticleTo(Vector3f(target.x.toFloat(), target.y.toFloat(), target.z.toFloat()))
    }

    fun rotateParticleTo(target: Vec3) {
        rotateParticleTo(target.toVector3f())
    }

    fun rotateParticleTo(target: Vector3f) {
        interpolatePathRotation = false
        pathRotationQueued = false
        resetPathRotation = false
        val (x, y, z) = Math3DUtil.calculateEulerAnglesToPoint(target)
        updateRotate = true
        lastRotate = Vector3f(x, y, z)
    }

    fun setAxisLocation(axis: RelativeLocation) {
        this.axis = Vec3(axis.x, axis.y, axis.z)
    }

    /**
     * 防止频繁调用Math3DUtil (让键盘休息一会) 也不用调用 color =
     * Vector3f(xxx/255f,xxx/255f,xxx/255f)
     */
    fun colorOfRGB(r: Int, g: Int, b: Int) {
        color = Math3DUtil.colorOf(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
    }

    fun colorOfRGBA(rgba: Int) {
        val a = (rgba shr 24) and 0xFF
        val r = (rgba shr 16) and 0xFF
        val g = (rgba shr 8) and 0xFF
        val b = rgba and 0xFF
        colorOfRGBA(r, g, b, a / 255f)
    }

    fun colorOfRGBA(r: Int, g: Int, b: Int, alpha: Float) {
        color = Math3DUtil.colorOf(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
        this.alpha = alpha.coerceIn(0f, 1f)
    }

    /**
     * 将粒子从 loc 移动到 pos 在下一个tick生效
     *
     * @see teleportTo
     */
    fun moveToWithPhysics(pos: Vec3) {
        val rel = pos - loc
        val res = PhysicsUtil.collide(loc, rel, clientWorld)
        val actualPos = if (res.type != HitResult.Type.MISS) {
            PhysicsUtil.fixBeforeCollidePosition(res)
        } else {
            pos
        }
        teleportTo(actualPos)
    }

    /**
     * 将粒子从 loc 移动到 pos 在下一个tick生效
     *
     * @see teleportTo
     */
    fun moveToWithPhysics(pos: Vec3, collideResult: BlockHitResult) {
        val actualPos = if (collideResult.type != HitResult.Type.MISS) {
            PhysicsUtil.fixBeforeCollidePosition(collideResult)
        } else {
            pos
        }
        teleportTo(actualPos)
    }

    /** 将粒子从 loc 移动到 pos 同teleportTo 在下一个tick生效 */
    fun moveToWithPhysics(x: Double, y: Double, z: Double, collideResult: BlockHitResult) {
        moveToWithPhysics(Vec3(x, y, z), collideResult)
    }

    /** 将粒子从 loc 移动到 pos 同teleportTo 在下一个tick生效 */
    fun moveToWithPhysics(x: Double, y: Double, z: Double) {
        moveToWithPhysics(Vec3(x, y, z))
    }

    /**
     * 请使用作为tick方法
     *
     * @see ParticleControler.addPreTickAction
     */
    final override fun tick() {
        if (age > lifetime) {
            age = lifetime
        }

        if (minecraftTick) {
            super.tick()
        }
        previewWeightSize = currentWeightSize
        previewHeightSize = currentHeightSize
        previewDepthSize = currentDepthSize
        previewAxis = currentAxis
        controler.tick()
        xo = x
        yo = y
        zo = z
        controler.tickPostActions()
        if (update) {
            if (!minecraftTick) {
                this.boundingBox = AABB.ofSize(
                    this.loc,
                    this.boundingBox.maxX - this.boundingBox.minX,
                    this.boundingBox.maxY - this.boundingBox.minY,
                    this.boundingBox.maxZ - this.boundingBox.minZ,
                )
            }
            this.loc = lastPreview
            update = false
            if (resetInterpolation) {
                // 路径循环跳转：此时 x/y/z 已是跳转后的位置，把历史位置一并对齐，
                // 否则渲染插值会从前一位置画出一条穿越路径的虚假轨迹。
                xo = x
                yo = y
                zo = z
                resetInterpolation = false
            }
        }
        previewPitch = currentPitch
        previewYaw = currentYaw
        previewRoll = currentRoll
        if (updateRotate) {
            currentPitch = lastRotate.x
            currentYaw = lastRotate.y
            currentRoll = lastRotate.z
            if (resetPathRotation) {
                previewPitch = currentPitch
                previewYaw = currentYaw
                previewRoll = currentRoll
                resetPathRotation = false
            }
            updateRotate = false
        }
        interpolatePathRotation = pathRotationQueued
        pathRotationQueued = false
    }

    fun setInterpolator(newInterpolator: ParticleLerpInterpolator): ControlableParticle {
        this.interpolator = newInterpolator
        return this
    }

    override fun getQuadSize(tickDelta: Float): Float {
        return maxOf(getWeightSize(tickDelta), getHeightSize(tickDelta), getDepthSize(tickDelta))
    }

    private fun getWeightSize(tickDelta: Float): Float {
        return Mth.lerp(tickDelta, previewWeightSize, currentWeightSize)
    }

    private fun getHeightSize(tickDelta: Float): Float {
        return Mth.lerp(tickDelta, previewHeightSize, currentHeightSize)
    }

    private fun getDepthSize(tickDelta: Float): Float {
        return Mth.lerp(tickDelta, previewDepthSize, currentDepthSize)
    }

    /** @see ParticleControler.remove() */
    override fun remove() {
        super.remove()
        // FIXME 原版的驱逐队列满后不会调用 markDead，百分百泄漏，
        //  我们的 ParticleManagerMixin 可以确保没问题，
        //  但是一旦关闭 ParticleManagerMixin 注入，就绝对有问题
        // 粒子的移除方法被原版调用时也要移除 controller 否则会内存泄漏
        // 不能放在 controller.remove() 里，因为 markDead 可能在模组外部调用
        ControlParticleManager.removeControl(controlUUID)
    }

    /** 绘制以 [scalePivot] 为原点的几何；运动朝向只影响本次提交的顶点。 */
    override fun render(vertexConsumer: VertexConsumer, camera: Camera, tickDelta: Float) {
        val q = Quaternionf()
        // 获取摄像机位置
        val cameraPos = camera.position
        val previous = Vec3(xo, yo, zo)
        val current = Vec3(x, y, z)
        val worldPos = interpolator.consume(previous, current, tickDelta)
        val motion = if (followMotion && cameraOption != ParticleCameraOption.BILLBOARD && !interpolatePathRotation) {
            val delta = current - previous
            val lengthSquared = delta.lengthSqr()
            delta.takeIf { lengthSquared.isFinite() && lengthSquared > 1.0E-12 }
        } else {
            null
        }
        // 摄像空间（摄像头位置为原点）
        val lerpPos = (worldPos - cameraPos).toVector3f()
        when (cameraOption) {
            ParticleCameraOption.BILLBOARD -> {
                this.facingCameraMode.setRotation(q, camera, tickDelta)
                if (this.roll != 0f) {
                    q.rotateZ(Mth.lerp(tickDelta, this.oRoll, this.roll))
                }
            }

            ParticleCameraOption.AXIS_BILLBOARD -> {
                val light = this.getLightColor(tickDelta)
                // 已通过位移阈值的短位移也应使用其方向，不触发固定轴的长度回退。
                val axis = motion?.let { it.scale(1.0 / sqrt(it.lengthSqr())) }
                    ?: GraphMathHelper.lerp(tickDelta, previewAxis, currentAxis)
                renderAxisBillboardQuad(vertexConsumer, camera, worldPos, lerpPos, tickDelta, light, axis)
                return
            }

            ParticleCameraOption.ROTATION -> {
                if (interpolatePathRotation) {
                    q.rotationXYZ(previewPitch, previewYaw, previewRoll).slerp(
                        Quaternionf().rotationXYZ(currentPitch, currentYaw, currentRoll),
                        tickDelta.coerceIn(0F, 1F),
                    )
                } else if (motion != null) {
                    applyParticleMotionRotation(q, motion, Mth.lerp(tickDelta, previewRoll, currentRoll))
                } else {
                    q.rotateXYZ(
                        Mth.lerp(tickDelta, this.previewPitch, this.currentPitch),
                        Mth.lerp(tickDelta, this.previewYaw, this.currentYaw),
                        Mth.lerp(tickDelta, this.previewRoll, this.currentRoll)
                    )
                }
            }
        }
        // 构建顶点几何
        if (cameraOption == ParticleCameraOption.BILLBOARD) {
            val light = this.getLightColor(tickDelta)
            setParticleTexture(vertexConsumer, q, lerpPos.x, lerpPos.y, lerpPos.z, tickDelta, light)
            return
        }
        val light = this.getLightColor(tickDelta)
        setParticleTexture(
            vertexConsumer,
            q,
            lerpPos.x,
            lerpPos.y,
            lerpPos.z,
            tickDelta,
            light
        )
    }

    /** 用本次渲染选出的固定轴和插值后的滚转构造广告牌。 */
    private fun renderAxisBillboardQuad(
        vertexConsumer: VertexConsumer,
        camera: Camera,
        worldPos: Vec3,
        lerpPos: Vector3f,
        tickDelta: Float,
        light: Int,
        axis: Vec3,
    ) {
        val basis = MinecraftRendererUtil.axialBillboardBasis(axis, camera, worldPos)
        var right = basis.right
        val roll = Mth.lerp(tickDelta, this.previewRoll, this.currentRoll)
        if (roll != 0f) {
            val rollQ = Quaternionf().rotateAxis(
                roll,
                basis.axis.x.toFloat(),
                basis.axis.y.toFloat(),
                basis.axis.z.toFloat()
            )
            val rolled = Vector3f(right.x.toFloat(), right.y.toFloat(), right.z.toFloat()).rotate(rollQ)
            right = Vec3(rolled.x.toDouble(), rolled.y.toDouble(), rolled.z.toDouble())
        }

        renderSizedQuad(
            vertexConsumer,
            lerpPos,
            right,
            basis.axis,
            basis.face,
            getWeightSize(tickDelta),
            getHeightSize(tickDelta),
            getDepthSize(tickDelta),
            light
        )
    }

    private fun setParticleTexture(
        vertexConsumer: VertexConsumer,
        q: Quaternionf,
        x: Float,
        y: Float,
        z: Float,
        tickDelta: Float,
        light: Int
    ) {
        val right = Vector3f(1f, 0f, 0f).rotate(q)
        val up = Vector3f(0f, 1f, 0f).rotate(q)
        val forward = Vector3f(0f, 0f, 1f).rotate(q)
        renderSizedQuad(
            vertexConsumer,
            Vector3f(x, y, z),
            Vec3(right.x.toDouble(), right.y.toDouble(), right.z.toDouble()),
            Vec3(up.x.toDouble(), up.y.toDouble(), up.z.toDouble()),
            Vec3(forward.x.toDouble(), forward.y.toDouble(), forward.z.toDouble()),
            getWeightSize(tickDelta),
            getHeightSize(tickDelta),
            getDepthSize(tickDelta),
            light
        )
    }

    private fun renderSizedQuad(
        consumer: VertexConsumer,
        center: Vector3f,
        right: Vec3,
        up: Vec3,
        forward: Vec3,
        weightSize: Float,
        heightSize: Float,
        depthSize: Float,
        light: Int
    ) {
        if (depthSize == 0f) {
            addDoubleSidedQuad(
                consumer,
                center,
                right,
                up,
                forward,
                weightSize,
                heightSize,
                depthSize,
                light,
                1f,
                -1f,
                0f,
                1f,
                1f,
                0f,
                -1f,
                1f,
                0f,
                -1f,
                -1f,
                0f
            )
            return
        }

        addBoxFace(
            consumer, center, right, up, forward, weightSize, heightSize, depthSize, light,
            1f, -1f, 1f, 1f, 1f, 1f, -1f, 1f, 1f, -1f, -1f, 1f
        )
        addBoxFace(
            consumer, center, right, up, forward, weightSize, heightSize, depthSize, light,
            -1f, -1f, -1f, -1f, 1f, -1f, 1f, 1f, -1f, 1f, -1f, -1f
        )
        addBoxFace(
            consumer, center, right, up, forward, weightSize, heightSize, depthSize, light,
            1f, -1f, -1f, 1f, 1f, -1f, 1f, 1f, 1f, 1f, -1f, 1f
        )
        addBoxFace(
            consumer, center, right, up, forward, weightSize, heightSize, depthSize, light,
            -1f, -1f, 1f, -1f, 1f, 1f, -1f, 1f, -1f, -1f, -1f, -1f
        )
        addBoxFace(
            consumer, center, right, up, forward, weightSize, heightSize, depthSize, light,
            1f, 1f, 1f, 1f, 1f, -1f, -1f, 1f, -1f, -1f, 1f, 1f
        )
        addBoxFace(
            consumer, center, right, up, forward, weightSize, heightSize, depthSize, light,
            1f, -1f, -1f, 1f, -1f, 1f, -1f, -1f, 1f, -1f, -1f, -1f
        )
    }

    private fun addBoxFace(
        consumer: VertexConsumer,
        center: Vector3f,
        right: Vec3,
        up: Vec3,
        forward: Vec3,
        weightSize: Float,
        heightSize: Float,
        depthSize: Float,
        light: Int,
        x0: Float,
        y0: Float,
        z0: Float,
        x1: Float,
        y1: Float,
        z1: Float,
        x2: Float,
        y2: Float,
        z2: Float,
        x3: Float,
        y3: Float,
        z3: Float
    ) {
        addDoubleSidedQuad(
            consumer,
            center,
            right,
            up,
            forward,
            weightSize,
            heightSize,
            depthSize,
            light,
            x0,
            y0,
            z0,
            x1,
            y1,
            z1,
            x2,
            y2,
            z2,
            x3,
            y3,
            z3
        )
    }

    private fun addDoubleSidedQuad(
        consumer: VertexConsumer,
        center: Vector3f,
        right: Vec3,
        up: Vec3,
        forward: Vec3,
        weightSize: Float,
        heightSize: Float,
        depthSize: Float,
        light: Int,
        x0: Float,
        y0: Float,
        z0: Float,
        x1: Float,
        y1: Float,
        z1: Float,
        x2: Float,
        y2: Float,
        z2: Float,
        x3: Float,
        y3: Float,
        z3: Float
    ) {
        addVertex(consumer, center, right, up, forward, x0, y0, z0, u1, v1, weightSize, heightSize, depthSize, light)
        addVertex(consumer, center, right, up, forward, x1, y1, z1, u1, v0, weightSize, heightSize, depthSize, light)
        addVertex(consumer, center, right, up, forward, x2, y2, z2, u0, v0, weightSize, heightSize, depthSize, light)
        addVertex(consumer, center, right, up, forward, x3, y3, z3, u0, v1, weightSize, heightSize, depthSize, light)

        addVertex(consumer, center, right, up, forward, x3, y3, z3, u0, v1, weightSize, heightSize, depthSize, light)
        addVertex(consumer, center, right, up, forward, x2, y2, z2, u0, v0, weightSize, heightSize, depthSize, light)
        addVertex(consumer, center, right, up, forward, x1, y1, z1, u1, v0, weightSize, heightSize, depthSize, light)
        addVertex(consumer, center, right, up, forward, x0, y0, z0, u1, v1, weightSize, heightSize, depthSize, light)
    }

    /** 以几何锚点为原点，应用尺寸和朝向后提交顶点，保留预先选定的 UV。 */
    private fun addVertex(
        consumer: VertexConsumer,
        center: Vector3f,
        right: Vec3,
        up: Vec3,
        forward: Vec3,
        vx: Float,
        vy: Float,
        vz: Float,
        tu: Float,
        tv: Float,
        weightSize: Float,
        heightSize: Float,
        depthSize: Float,
        light: Int
    ) {
        // 在应用尺寸和旋转基向量前减去锚点，所选贴图位置始终留在粒子坐标。
        val localX = scalePivot.localX(vx)
        val localY = scalePivot.localY(vy)
        val pos = Vector3f(
            center.x + (right.x * localX * weightSize + up.x * localY * heightSize + forward.x * vz * depthSize).toFloat(),
            center.y + (right.y * localX * weightSize + up.y * localY * heightSize + forward.y * vz * depthSize).toFloat(),
            center.z + (right.z * localX * weightSize + up.z * localY * heightSize + forward.z * vz * depthSize).toFloat()
        )
        consumer
            .addVertex(pos.x, pos.y, pos.z)
            .setUv(tu, tv)
            .setColor(rCol, gCol, bCol, alpha)
            .setLight(light)
    }


    override fun getRenderType(): ParticleRenderType {
        return textureSheet
    }

    /** 在黑夜里粒子也会很亮 */
    override fun getLightColor(partialTick: Float): Int {
        return if (light == -1) {
            LevelRenderer.getLightColor(level, BlockPos(loc.x.toInt(), loc.y.toInt(), loc.z.toInt()))
        } else {
            LightTexture.pack(light, light)
        }
    }

}

/**
 * 将贴图本地 `+Y` 对齐到非零有限位移，并绕这根轴保留滚转。
 *
 * @param rotation 接收姿态的四元数
 * @param motion 非零的世界空间位移
 * @param roll 围绕运动轴的角度，单位为弧度
 */
internal fun applyParticleMotionRotation(rotation: Quaternionf, motion: Vec3, roll: Float) {
    // 用 Y-X 次序把本地 Y 轴对准位移；竖直运动没有确定的偏航，使用零偏航。
    val horizontal = hypot(motion.x, motion.z)
    val yaw = if (horizontal > 0.0) atan2(motion.x, motion.z) else 0.0
    val inclination = atan2(horizontal, motion.y)
    rotation.rotationY(yaw.toFloat()).rotateX(inclination.toFloat()).rotateY(roll)
}
