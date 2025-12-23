package dev.redstone.rendertweaks.features;

import dev.redstone.rendertweaks.config.ModConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * Feature 1: Hit Color
 * Applies a temporary color tint to entities when they are hit.
 */
public class HitColorFeature {
    private static final Map<Entity, HitData> hitEntities = new HashMap<>();
    
    private static class HitData {
        final long hitTime;
        final int color;
        
        HitData(long hitTime, int color) {
            this.hitTime = hitTime;
            this.color = color;
        }
    }
    
    /**
     * Called when an entity is hit
     */
    public static void onEntityHit(Entity entity) {
        ModConfig config = ModConfig.getInstance();
        if (!config.hitColorEnabled) return;
        
        // Check target filter
        if (!shouldApplyToEntity(entity, config.hitColorTarget)) return;
        
        // Register hit
        hitEntities.put(entity, new HitData(System.currentTimeMillis(), config.hitColor));
    }
    
    /**
     * Get the current tint color for an entity, or null if no tint should be applied
     */
    public static Integer getHitColor(Entity entity) {
        ModConfig config = ModConfig.getInstance();
        if (!config.hitColorEnabled) return null;
        
        HitData data = hitEntities.get(entity);
        if (data == null) return null;
        
        // Check if hit duration has expired
        long elapsed = System.currentTimeMillis() - data.hitTime;
        if (elapsed > config.hitColorDurationMs) {
            hitEntities.remove(entity);
            return null;
        }
        
        return data.color;
    }
    
    /**
     * Clean up dead/removed entities
     */
    public static void tick() {
        hitEntities.entrySet().removeIf(entry -> 
            entry.getKey().isRemoved() || !entry.getKey().isAlive()
        );
    }
    
    private static boolean shouldApplyToEntity(Entity entity, ModConfig.HitColorTarget target) {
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
