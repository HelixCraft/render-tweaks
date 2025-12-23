package dev.redstone.rendertweaks.reach;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Phase 1: Universal distance calculation with predictive component.
 * Provides distance data for all display modes.
 */
public class DynamicDistanceProvider {
    private final MinecraftClient client;
    
    // Cache for performance
    private Entity lastTarget;
    private double lastDistance;
    private Vec3d lastPlayerPos;
    private Vec3d lastTargetPos;
    private long lastUpdateTime;
    
    public DynamicDistanceProvider(MinecraftClient client) {
        this.client = client;
    }
    
    /**
     * Calculate actual distance from player eye position to nearest point on target hitbox.
     */
    public double calculateActualDistance(Entity target) {
        if (client.player == null) return 0.0;
        
        Vec3d eyePos = client.player.getEyePos();
        Box targetBox = target.getBoundingBox();
        
        // Find nearest point on hitbox
        double nearestX = Math.max(targetBox.minX, Math.min(eyePos.x, targetBox.maxX));
        double nearestY = Math.max(targetBox.minY, Math.min(eyePos.y, targetBox.maxY));
        double nearestZ = Math.max(targetBox.minZ, Math.min(eyePos.z, targetBox.maxZ));
        
        Vec3d nearestPoint = new Vec3d(nearestX, nearestY, nearestZ);
        return eyePos.distanceTo(nearestPoint);
    }
    
    /**
     * Calculate predictive distance with reaction time and ping compensation.
     * Formula: DisplayDistance = ActualDistance - (RelativeVelocity * (ReactionTime + Ping))
     */
    public double calculatePredictiveDistance(Entity target, double reactionTimeOffset) {
        if (client.player == null) return 0.0;
        
        double actualDistance = calculateActualDistance(target);
        
        // Calculate relative velocity (closing speed)
        Vec3d playerVelocity = client.player.getVelocity();
        Vec3d targetVelocity = target.getVelocity();
        Vec3d relativeVelocity = playerVelocity.subtract(targetVelocity);
        
        // Direction vector from player to target
        Vec3d direction = target.getPos().subtract(client.player.getPos()).normalize();
        
        // Project relative velocity onto direction (closing speed)
        double closingSpeed = relativeVelocity.dotProduct(direction);
        
        // Get ping in seconds (estimate from server)
        double pingSeconds = getPingSeconds();
        
        // Apply predictive formula
        double timeCompensation = reactionTimeOffset + pingSeconds;
        double predictiveDistance = actualDistance - (closingSpeed * timeCompensation * 20.0); // *20 for ticks to blocks
        
        return predictiveDistance;
    }
    
    /**
     * Get relative velocity between player and target.
     */
    public Vec3d getRelativeVelocity(Entity target) {
        if (client.player == null) return Vec3d.ZERO;
        
        Vec3d playerVelocity = client.player.getVelocity();
        Vec3d targetVelocity = target.getVelocity();
        
        return playerVelocity.subtract(targetVelocity);
    }
    
    /**
     * Get closing speed (positive = approaching, negative = moving apart).
     */
    public double getClosingSpeed(Entity target) {
        if (client.player == null) return 0.0;
        
        Vec3d relativeVelocity = getRelativeVelocity(target);
        Vec3d direction = target.getPos().subtract(client.player.getPos()).normalize();
        
        return relativeVelocity.dotProduct(direction);
    }
    
    /**
     * Estimate server ping in seconds.
     */
    private double getPingSeconds() {
        if (client.player == null || client.getNetworkHandler() == null) {
            return 0.05; // Default 50ms
        }
        
        var playerListEntry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        if (playerListEntry != null) {
            int latency = playerListEntry.getLatency();
            return latency / 1000.0; // Convert ms to seconds
        }
        
        return 0.05; // Default 50ms
    }
    
    /**
     * Check if target is within reach range.
     */
    public boolean isInReach(Entity target, double reachDistance) {
        return calculateActualDistance(target) <= reachDistance;
    }
    
    /**
     * Check if predictive distance is within tolerance of reach.
     */
    public boolean isPredictiveInReach(Entity target, double reachDistance, double tolerance, double reactionOffset) {
        double predictive = calculatePredictiveDistance(target, reactionOffset);
        return Math.abs(predictive - reachDistance) <= tolerance;
    }
}
