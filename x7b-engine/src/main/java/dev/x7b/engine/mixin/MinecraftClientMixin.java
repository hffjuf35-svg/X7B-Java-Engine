package dev.x7b.engine.mixin;

import dev.x7b.engine.Session;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
abstract class MinecraftClientMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void x7bRecordFrame(boolean tick, CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        Session.frame(client.world != null, client.isPaused());
    }

    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
    private void x7bLimitFrames(CallbackInfoReturnable<Integer> result) {
        int original = result.getReturnValueI();
        int limit = Session.cap(original);
        if (limit != original) result.setReturnValue(limit);
    }
}
