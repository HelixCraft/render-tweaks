package dev.redstone.rendertweaks.features;

import dev.redstone.rendertweaks.config.ModConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Feature 2: Entity Tint (Permanent)
 * Applies a permanent color tint to entities every frame.
 */
public class EntityTintFeature {
    
    /**
     * Get the tint color for an entity, or null if no tint should be applied
     */
    public static Integer getTintColor(Entity entity) {
        ModConfig config = ModConfig.getInstance();
        if (!config.entityTintEnabled) return null;
        
        // Check target filter
        if (!shouldApplyToEntity(entity, config.entityTintTarget)) return null;
        
        return config.entityTintColor;
    }
    
    private static boolean shouldApplyToEntity(Entity entity, ModConfig.EntityTintTarget target) {
        switch (target) {
            case PLAYERS_ONLY:
                return entity instanceof PlayerEntity;
            case MOBS_ONLY:
                return entity instanceof MobEntity;
            case BOTH:
                return entity instanceof PlayerEntity || entity instanceof MobEntity;
            default:
                return false;
        }
    }
}
