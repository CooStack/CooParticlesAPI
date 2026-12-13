package cn.coostack.cooparticlesapi.event.events.client

import cn.coostack.cooparticlesapi.event.api.CooEvent
import net.minecraft.world.item.crafting.RecipeManager

/** 服务端同步的新配方已安装到客户端，配方书与搜索索引均已更新。 */
class ClientRecipesUpdatedEvent(val recipeManager: RecipeManager) : CooEvent()
