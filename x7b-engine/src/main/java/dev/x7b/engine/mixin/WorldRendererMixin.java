package dev.x7b.engine.mixin;

import dev.x7b.engine.Session;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(WorldRenderer.class)
abstract class WorldRendererMixin {
    @ModifyArg(method = "render", index = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;setRenderDistanceMultiplier(D)V"))
    private double x7bScaleEntityDistance(double vanillaScale) {
        return Session.entityDistanceScale(vanillaScale);
    }
}
