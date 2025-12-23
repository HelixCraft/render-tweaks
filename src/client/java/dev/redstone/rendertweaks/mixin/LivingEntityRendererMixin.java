package dev.redstone.rendertweaks.mixin;

import dev.redstone.rendertweaks.config.ModConfig;
import dev.redstone.rendertweaks.features.EntityTintFeature;
import dev.redstone.rendertweaks.features.HitColorFeature;
import dev.redstone.rendertweaks.render.TintedVertexConsumerProvider;
import dev.redstone.rendertweaks.util.EntityRenderStateAccess;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to apply color tints to living entity rendering in MC 1.21.4
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
    
    /**
     * Wrap the VertexConsumerProvider to apply color tinting
     */
    @ModifyVariable(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private VertexConsumerProvider applyColorTint(VertexConsumerProvider original, S state) {
        // Get the entity from the render state
        Entity entity = ((EntityRenderStateAccess) (Object) state).renderTweaks$getEntity();
        if (entity == null) {
            return original;
        }
        
        // Check Hit Color first (higher priority)
        Integer hitColor = HitColorFeature.getHitColor(entity);
        if (hitColor != null) {
            return new TintedVertexConsumerProvider(original, hitColor);
        }
        
        // Check Entity Tint
        Integer tintColor = EntityTintFeature.getTintColor(entity);
        if (tintColor != null) {
            return new TintedVertexConsumerProvider(original, tintColor);
        }
        
        return original;
    }
    
    /**
     * Disable vanilla hurt overlay (red flash) when Hit Color is enabled.
     * This prevents the vanilla red tint from overlapping with our custom hit color.
     * 
     * In MC 1.21.4, getOverlay uses LivingEntityRenderState instead of LivingEntity directly.
     */
    @Inject(
        method = "getOverlay",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void disableVanillaHurtOverlay(LivingEntityRenderState state, float whiteOverlayProgress, CallbackInfoReturnable<Integer> cir) {
        ModConfig config = ModConfig.getInstance();
        
        // Only disable if Hit Color feature is enabled
        if (config.hitColorEnabled) {
            // Get the entity from the render state to check if it's hurt
            Entity entity = ((EntityRenderStateAccess) (Object) state).renderTweaks$getEntity();
            if (entity instanceof LivingEntity livingEntity) {
                // Check if entity is actually hurt (hurtTime > 0) or dying (deathTime > 0)
                // This ensures we only disable the RED hurt flash, not other overlays like creeper white flash
                if (livingEntity.hurtTime > 0 || livingEntity.deathTime > 0) {
                    // Return DEFAULT_UV (no overlay) to disable the vanilla red hurt effect
                    cir.setReturnValue(OverlayTexture.DEFAULT_UV);
                }
            }
        }
    }
}
