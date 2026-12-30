package dev.leancull.mixin;

import dev.leancull.config.ConfigManager;
import dev.leancull.config.ModConfig;
import dev.leancull.cull.PlayerLimiter;
import dev.leancull.cull.ViewCone;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3 hook: EntityRenderer#shouldRender(Entity, Frustum, double, double, double, float).
 * We only ever turn true into false, after vanilla's own checks.
 * Renderers that override shouldRender without calling super bypass this.
 */
@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "shouldRender", at = @At("RETURN"), cancellable = true)
    private void leancull$cull(Entity entity, Frustum frustum, double camX, double camY, double camZ,
                               float partialTick, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) return;

        if (entity instanceof Player && PlayerLimiter.isHidden(entity.getId())) {
            cir.setReturnValue(false);
            return;
        }

        ModConfig config = ConfigManager.get();
        if (!config.cullEntities) return;
        Entity self = Minecraft.getInstance().player;
        // Special cases that are always left to vanilla
        if (entity == self || entity.isCurrentlyGlowing() || entity instanceof Projectile
                || entity.getBbWidth() > 4 || entity.getBbHeight() > 4
                || (self != null && (entity == self.getVehicle() || entity.getVehicle() == self))) {
            return;
        }
        double radius = Math.max(entity.getBbWidth(), entity.getBbHeight()) + 1; // models exceed hitboxes
        if (!ViewCone.isVisible(entity.getX() - camX, entity.getY() + entity.getBbHeight() / 2 - camY,
                entity.getZ() - camZ, radius, config.safeDistance)) {
            cir.setReturnValue(false);
        }
    }
}
