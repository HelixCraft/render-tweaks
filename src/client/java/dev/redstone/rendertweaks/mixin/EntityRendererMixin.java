package dev.redstone.rendertweaks.mixin;

import dev.redstone.rendertweaks.features.EntityTintFeature;
import dev.redstone.rendertweaks.features.HitColorFeature;
import dev.redstone.rendertweaks.util.EntityRenderStateAccess;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to store entity reference in EntityRenderState for MC 1.21.4
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
    
    /**
     * Store entity reference in the render state after updateRenderState
     */
    @Inject(
        method = "updateRenderState",
        at = @At("RETURN")
    )
    private void storeEntityInState(T entity, S state, float tickDelta, CallbackInfo ci) {
        ((EntityRenderStateAccess) (Object) state).renderTweaks$setEntity(entity);
    }
}
