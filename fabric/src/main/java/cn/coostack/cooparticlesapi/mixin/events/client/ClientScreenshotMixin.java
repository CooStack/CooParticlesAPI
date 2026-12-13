package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.client.ClientScreenshotEvent;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.util.function.Consumer;

@Mixin(Screenshot.class)
public class ClientScreenshotMixin {
    @Inject(method = "_grab", at = @At(value = "INVOKE", target = "Lnet/minecraft/Util;ioPool()Ljava/util/concurrent/ExecutorService;"), cancellable = true)
    private static void coo$screenshot(CallbackInfo ci, @Local(index = 3) LocalRef<Consumer<Component>> sink,
                                       @Local(index = 4) NativeImage image, @Local(index = 6) LocalRef<File> target) {
        var event = CooEventBus.call(new ClientScreenshotEvent(image, target.get(), null));
        Consumer<Component> original = sink.get();
        Component message = event.getResultMessage();
        if (event.isCancelled()) {
            image.close();
            original.accept(message == null ? Component.literal("Screenshot canceled") : message);
            ci.cancel();
            return;
        }
        target.set(event.getScreenshotFile());
        if (message != null) {
            sink.set(result -> original.accept(result.getContents() instanceof TranslatableContents text
                    && text.getKey().equals("screenshot.success") ? message : result));
        }
    }
}
