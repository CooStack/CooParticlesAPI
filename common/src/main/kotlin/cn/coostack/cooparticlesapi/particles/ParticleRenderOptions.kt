package cn.coostack.cooparticlesapi.particles

/** 统一模板网络数据与 GPU 外观描述符的渲染选项编码，默认值编码为零。 */
internal object ParticleRenderOptions {
    /** 低四位保存锚点，第五位保存运动朝向开关。 */
    private const val FOLLOW_MOTION_BIT = 1 shl 4

    /** 将锚点和运动朝向开关打包为五位整数。 */
    fun pack(pivot: ParticleScalePivot, followMotion: Boolean): Int =
        pivot.ordinal or (if (followMotion) FOLLOW_MOTION_BIT else 0)

    /** 解码锚点；未分配的值不是有效模板配置。 */
    fun pivot(packed: Int): ParticleScalePivot = ParticleScalePivot.entries[packed and (FOLLOW_MOTION_BIT - 1)]

    /** 解码运动朝向开关。 */
    fun followsMotion(packed: Int): Boolean = packed and FOLLOW_MOTION_BIT != 0
}
