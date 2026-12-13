package cn.coostack.cooparticlesapi.event.events.entity.player

import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu

/** 服务端打开容器菜单时触发。 */
class PlayerContainerOpenEvent(player: Player, val container: AbstractContainerMenu) : PlayerEvent(player)
