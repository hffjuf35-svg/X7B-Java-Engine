package dev.x7b.engine.mixin;

import dev.x7b.engine.Session;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
abstract class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void x7bDrawMetrics(DrawContext draw, float tickDelta, CallbackInfo ci) {
        String status = Session.overlay();
        if (!status.isEmpty()) {
            draw.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, status, 4, 4, 0xFFFFFF);
            draw.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, Session.memoryOverlay(), 4, 15, 0xFFFFFF);
        }
    }
}
