package dev.redstone.rendertweaks.reach;

import dev.redstone.rendertweaks.config.ModConfig;
import dev.redstone.rendertweaks.reach.modes.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;

/**
 * Phase 1: Mode Manager - Central controller for all reach display modes.
 * Activates only the selected mode based on configuration.
 */
public class ReachDisplayManager {
    private final MinecraftClient client;
    private final DynamicDistanceProvider distanceProvider;
    
    // Mode renderers
    private final VerticalSliderRenderer verticalSlider;
    private final ImpulseTriggerRenderer impulseTrigger;
    private final FrontierLinesRenderer frontierLines;
    private final HorizonRingRenderer horizonRing;
    
    public ReachDisplayManager(MinecraftClient client) {
        this.client = client;
        this.distanceProvider = new DynamicDistanceProvider(client);
        
        // Initialize all mode renderers
        this.verticalSlider = new VerticalSliderRenderer(client, distanceProvider);
        this.impulseTrigger = new ImpulseTriggerRenderer(client, distanceProvider);
        this.frontierLines = new FrontierLinesRenderer(client, distanceProvider);
        this.horizonRing = new HorizonRingRenderer(client, distanceProvider);
    }
    
    /**
     * Render the active mode (called from HUD render event).
     */
    public void renderHud(MatrixStack matrices, float tickDelta) {
        ModConfig config = ModConfig.getInstance();
        
        if (!config.reachDisplayEnabled) return;
        
        Entity target = getTargetEntity();
        if (target == null) return;
        
        // Switch based on selected mode
        switch (config.reachDisplayMode) {
            case VERTICAL_SLIDER:
                verticalSlider.renderHud(matrices, target, tickDelta);
                break;
            case IMPULSE_TRIGGER:
                impulseTrigger.renderHud(matrices, target, tickDelta);
                break;
            // Modes 3 and 4 render in world space, not HUD
        }
    }
    
    /**
     * Render the active mode in world space (called from world render event).
     */
    public void renderWorld(MatrixStack matrices, float tickDelta) {
        ModConfig config = ModConfig.getInstance();
        
        if (!config.reachDisplayEnabled) return;
        
        Entity target = getTargetEntity();
        if (target == null) return;
        
        // Switch based on selected mode
        switch (config.reachDisplayMode) {
            case FRONTIER_LINES:
                frontierLines.renderWorld(matrices, target, tickDelta);
                break;
            case HORIZON_RING:
                horizonRing.renderWorld(matrices, target, tickDelta);
                break;
            // Modes 1 and 2 render in HUD space, not world
        }
    }
    
    /**
     * Tick update for time-based effects (called every client tick).
     */
    public void tick() {
        ModConfig config = ModConfig.getInstance();
        
        if (!config.reachDisplayEnabled) return;
        
        Entity target = getTargetEntity();
        if (target == null) return;
        
        // Update impulse trigger (needs tick for timing)
        if (config.reachDisplayMode == ReachDisplayMode.IMPULSE_TRIGGER) {
            impulseTrigger.tick(target);
        }
    }
    
    /**
     * Get the current target entity (crosshair target or nearest entity).
     */
    private Entity getTargetEntity() {
        if (client.targetedEntity != null) {
            return client.targetedEntity;
        }
        
        // Fallback: find nearest entity within reasonable range
        if (client.player != null && client.world != null) {
            return client.world.getOtherEntities(client.player, 
                client.player.getBoundingBox().expand(6.0))
                .stream()
                .filter(e -> e.isAlive() && !e.isSpectator())
                .min((e1, e2) -> Double.compare(
                    client.player.squaredDistanceTo(e1),
                    client.player.squaredDistanceTo(e2)
                ))
                .orElse(null);
        }
        
        return null;
    }
    
    public DynamicDistanceProvider getDistanceProvider() {
        return distanceProvider;
    }
}
