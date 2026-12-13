package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu

/** 服务端关闭容器菜单时触发。 */
class PlayerContainerCloseEvent(player: Player, val container: AbstractContainerMenu) : PlayerEvent(player)
