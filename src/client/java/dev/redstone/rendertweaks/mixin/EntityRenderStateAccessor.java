package dev.redstone.rendertweaks.mixin;

import dev.redstone.rendertweaks.util.EntityRenderStateAccess;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.render.entity.state.EntityRenderState;

/**
 * Accessor to store entity reference in EntityRenderState
 */
@Mixin(EntityRenderState.class)
public class EntityRenderStateAccessor implements EntityRenderStateAccess {
    @Unique
    private Entity renderTweaks$entity;
    
    @Override
    public void renderTweaks$setEntity(Entity entity) {
        this.renderTweaks$entity = entity;
    }
    
    @Override
    public Entity renderTweaks$getEntity() {
        return this.renderTweaks$entity;
    }
}
