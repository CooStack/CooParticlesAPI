package cn.coostack.cooparticlesapi.utils.builder

import net.minecraft.core.Vec3i

/**
 * 整数点集合
 *
 * @constructor Creates a new IPointsBuilder
 */
class IPointsBuilder constructor() {
    private val points = mutableListOf<Vec3i>()

    /**
     * @param radio 倍率，从from来的小数点，会按照对应的倍率翻倍，防止取整后重合太多
     * @param from 来源小数点集
     */
    constructor(from: PointsBuilder, radio: Int = 1) : this() {
        require(radio > 0) {
            "Radio must be positive."
        }
        if (radio == 0) {
            return
        }

        from.createWithoutClone().forEach {
            points += Vec3i((it.x * radio).toInt(), (it.y * radio).toInt(), (it.z * radio).toInt())
        }
    }

    /**
     * 导出按添加顺序排列的整数点列表。
     *
     * @return 独立的列表，保留重复点
     */
    fun create(): List<Vec3i> = points.toList()

}
