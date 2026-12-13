package cn.coostack.cooparticlesapi.event.events.server

import net.minecraft.server.MinecraftServer

/**
 * 世界加载前的服务端启动通知，此时不能假定世界已经存在。
 * @param server 正在启动的服务器
 */
class ServerAboutToStartEvent(server: MinecraftServer) : ServerEvent(server)

/**
 * 世界加载完成、服务器尚未正式运行时派发。
 * @param server 正在启动的服务器
 */
class ServerStartingEvent(server: MinecraftServer) : ServerEvent(server)

/**
 * 服务器已成功启动。
 * @param server 已启动的服务器
 */
class ServerStartedEvent(server: MinecraftServer) : ServerEvent(server)

/**
 * 服务端开始关闭，最终清理仍使用 [ServerStoppedEvent]。
 * @param server 正在关闭的服务器
 */
class ServerStoppingEvent(server: MinecraftServer) : ServerEvent(server)
