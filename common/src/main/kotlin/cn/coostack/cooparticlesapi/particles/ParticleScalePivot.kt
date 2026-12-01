package cn.coostack.cooparticlesapi.particles

/**
 * 粒子几何缩放和旋转共用的锚点。选中的点与粒子的世界坐标重合。
 *
 * [CENTER] 为默认的中心；[TOP]、[BOTTOM]、[LEFT]、[RIGHT] 分别固定四条边的中点；
 * [TOP_LEFT]、[TOP_RIGHT]、[BOTTOM_LEFT]、[BOTTOM_RIGHT] 分别固定贴图的四个角。
 * 方向按贴图本地坐标解释，不随观察者换到背面而重新定义。CPU 立体粒子的深度仍以中心为轴。
 * 示例：`scalePivot = ParticleScalePivot.BOTTOM` 让高度从底边向上增长。
 * 枚举顺序用于网络和 GPU 编码，不应重排。
 *
 * @property x 锚点的本地横坐标，左为 `-1`，中为 `0`，右为 `1`
 * @property y 锚点的本地纵坐标，下为 `-1`，中为 `0`，上为 `1`
 */
enum class ParticleScalePivot(private val x: Int, private val y: Int) {
    CENTER(0, 0),
    TOP_LEFT(-1, 1),
    TOP(0, 1),
    TOP_RIGHT(1, 1),
    LEFT(-1, 0),
    RIGHT(1, 0),
    BOTTOM_LEFT(-1, -1),
    BOTTOM(0, -1),
    BOTTOM_RIGHT(1, -1);

    /** 将本地横坐标换算为相对锚点的坐标，尚未应用宽度。 */
    internal fun localX(corner: Float): Float = corner - x

    /** 将本地纵坐标换算为相对锚点的坐标，尚未应用高度。 */
    internal fun localY(corner: Float): Float = corner - y
}
