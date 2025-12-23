package dev.redstone.rendertweaks.util;

import net.minecraft.entity.Entity;

/**
 * Interface for accessing entity reference stored in EntityRenderState
 */
public interface EntityRenderStateAccess {
    void renderTweaks$setEntity(Entity entity);
    Entity renderTweaks$getEntity();
}
