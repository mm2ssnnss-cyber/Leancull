package dev.leancull.mixin;

import dev.leancull.config.ConfigManager;
import dev.leancull.config.ModConfig;
import dev.leancull.cull.ViewCone;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3 (Fabric) hook: tryExtractRenderState(BlockEntity, float, CrumblingOverlay, boolean isGloballyRendered).
 * Returning null skips the block entity for this frame only.
 */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @SuppressWarnings("rawtypes")
    @Shadow
    public abstract <E extends BlockEntity> BlockEntityRenderer getRenderer(E blockEntity);

    @Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
    private void leancull$cull(BlockEntity blockEntity, float partialTick,
                               ModelFeatureRenderer.CrumblingOverlay crumbling, boolean isGloballyRendered,
                               CallbackInfoReturnable<BlockEntityRenderState> cir) {
        ModConfig config = ConfigManager.get();
        if (!config.cullBlockEntities || isGloballyRendered || crumbling != null) return;
        var renderer = getRenderer(blockEntity);
        if (renderer == null || renderer.shouldRenderOffScreen()) return; // beacons and the like

        Vec3 camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
        BlockPos pos = blockEntity.getBlockPos();
        if (!ViewCone.isVisible(pos.getX() + 0.5 - camera.x, pos.getY() + 0.5 - camera.y,
                pos.getZ() + 0.5 - camera.z, 3, config.safeDistance)) {
            cir.setReturnValue(null);
        }
    }
}
