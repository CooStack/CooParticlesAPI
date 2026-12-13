package cn.coostack.cooparticlesapi.mixin.events.client;

import cn.coostack.cooparticlesapi.event.CooEventBus;
import cn.coostack.cooparticlesapi.event.events.server.TagsUpdatedEvent;
import net.minecraft.client.multiplayer.TagCollector;
import net.minecraft.core.RegistryAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TagCollector.class)
abstract class ClientTagsMixin {
    @Inject(method = "updateTags", at = @At("RETURN"))
    private void coo$tags(RegistryAccess access, boolean integrated, CallbackInfo info) {
        CooEventBus.call(new TagsUpdatedEvent(access, true, !integrated));
    }
}
