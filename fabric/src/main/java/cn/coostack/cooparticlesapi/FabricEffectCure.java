package cn.coostack.cooparticlesapi;

import java.util.function.BooleanSupplier;

/** 来源仅由紧接的清理方法入口消费，避免监听器嵌套清理继承外层来源。 */
public final class FabricEffectCure {
    private static final ThreadLocal<String> pending = new ThreadLocal<>();

    private FabricEffectCure() {}

    public static boolean withSource(String name, BooleanSupplier remove) {
        String old = pending.get();
        pending.set(name);
        try {
            return remove.getAsBoolean();
        } finally {
            if (old == null) pending.remove();
            else pending.set(old);
        }
    }

    public static String consume() {
        String source = pending.get();
        pending.remove();
        return source;
    }
}
