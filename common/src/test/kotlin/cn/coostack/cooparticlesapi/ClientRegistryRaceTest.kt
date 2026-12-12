package cn.coostack.cooparticlesapi

import cn.coostack.cooparticlesapi.key.CooKeyBindingManager
import cn.coostack.cooparticlesapi.renderer.effects.RenderEffectRegistry
import cn.coostack.cooparticlesapi.renderer.pipeline.CooShaderEffects
import cn.coostack.cooparticlesapi.renderer.post.PostEffectRuntimeRegistry
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.KeyMapping
import net.minecraft.resources.ResourceLocation
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.ExecutorCompletionService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** 通过真实注册入口模拟并行加载，不创建游戏窗口。 */
class ClientRegistryRaceTest {
    private val workers = System.getenv("COO_TEST_WORKERS")?.toInt() ?: 8
    private val rounds = System.getenv("COO_TEST_ROUNDS")?.toInt() ?: 40

    private fun id(path: String) = ResourceLocation.fromNamespaceAndPath("registry_test", path)

    private fun race(action: (Int) -> Unit) {
        val gate = CyclicBarrier(workers)
        val pool = Executors.newFixedThreadPool(workers)
        try {
            val results = ExecutorCompletionService<Unit>(pool)
            repeat(workers) { worker ->
                results.submit {
                    repeat(rounds) { round ->
                        gate.await(10, TimeUnit.SECONDS)
                        action(round * workers + worker)
                    }
                }
            }
            repeat(workers) { checkNotNull(results.poll(90, TimeUnit.SECONDS)).get() }
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun registerKeysDuringReplay() {
        val keys = CooKeyBindingManager
        fun bind(name: String) = keys.register(id(name), InputConstants.Type.KEYSYM, -1, "key.categories.misc")
        val first = bind("first")
        val second = bind("second")
        val seen = ConcurrentHashMap.newKeySet<KeyMapping>()
        keys.setRegistrar { mapping ->
            assertTrue(seen.add(mapping))
            if (mapping === first) bind("nested")
        }
        assertTrue(second in seen)
        assertEquals(3, seen.size)
        assertFailsWith<IllegalArgumentException> { bind("first") }
        // 调用 tick 的快照入口，不访问需要真实窗口的 GLFW。
        val snapshot = keys.javaClass.getDeclaredMethod("snapshotStates").apply { isAccessible = true }
        fun poll() = snapshot.invoke(keys) as List<*>
        val initial = poll()
        val batch = 25
        race { n ->
            repeat(batch) { offset ->
                val name = "key_${n * batch + offset}"
                val mapping = bind(name)
                assertSame(mapping, keys.getMapping(id(name)))
            }
            if (n % workers == 0) {
                keys.setRegistrar { assertTrue(seen.add(it)) }
                val states = poll()
                assertTrue(null !in states)
                assertEquals(initial, states.take(initial.size))
            }
        }
        val count = workers * rounds * batch
        assertEquals(3 + count, seen.size)
        assertEquals(seen.size, poll().size)
        repeat(count) { assertTrue(assertNotNull(keys.getMapping(id("key_$it"))) in seen) }
        println("workers=$workers rounds=$rounds keys=${seen.size}")
    }

    @Test
    fun registerEffectsDuringClientInit() {
        val shader = id("post/test.fsh")
        race { n ->
            val key = id("effect_$n")
            val effect = CooShaderEffects.register(key) {
                fragment(shader)
                outputToScreen()
            }
            PostEffectRuntimeRegistry.initOnClient()
            assertSame(effect, CooShaderEffects.get(key))
            assertSame(effect.postType, PostEffectRuntimeRegistry.getType(key))
            assertNotNull(RenderEffectRegistry.get(key))
            assertTrue(effect in CooShaderEffects.all())
        }
        assertEquals(workers * rounds, CooShaderEffects.all().count { it.id.namespace == "registry_test" })
        assertFailsWith<IllegalArgumentException> {
            CooShaderEffects.register(id("effect_0")) { error("重复注册不应再次执行构建逻辑") }
        }
        println("workers=$workers rounds=$rounds effects=${workers * rounds}")
    }
}
