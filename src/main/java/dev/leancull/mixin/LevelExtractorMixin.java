package dev.leancull.mixin;

import dev.leancull.config.ConfigManager;
import dev.leancull.cull.ViewCone;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.3 hook: LevelExtractor#extract(DeltaTracker, Camera, float), once per frame before extraction. */
@Mixin(LevelExtractor.class)
public class LevelExtractorMixin {
    @Inject(method = "extract", at = @At("HEAD"))
    private void leancull$updateCone(DeltaTracker deltaTracker, Camera camera, float partialTick, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        int width = client.getWindow().getWidth();
        int height = Math.max(1, client.getWindow().getHeight());
        // x1.3 covers sprint/speed/flight FOV widening. Too wide is safe; too narrow causes pop-in.
        double fov = client.options.fov().get() * 1.3;
        ViewCone.update(camera.yRot(), camera.xRot(), fov, (double) width / height,
                ConfigManager.get().marginDegrees);
    }
}
