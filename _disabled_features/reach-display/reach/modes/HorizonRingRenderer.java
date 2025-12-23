package dev.redstone.rendertweaks.reach.modes;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.redstone.rendertweaks.config.ModConfig;
import dev.redstone.rendertweaks.reach.DynamicDistanceProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Mode 4: Horizon Ring (Reach Circle)
 * Renders a circle around the player with radius = entity reach.
 * Highlights the segment pointing toward the target.
 */
public class HorizonRingRenderer {
    private final MinecraftClient client;
    private final DynamicDistanceProvider distanceProvider;
    
    private static final int CIRCLE_SEGMENTS = 64;
    private static final double HIGHLIGHT_ARC = Math.toRadians(15); // 15 degree arc
    
    public HorizonRingRenderer(MinecraftClient client, DynamicDistanceProvider distanceProvider) {
        this.client = client;
        this.distanceProvider = distanceProvider;
    }
    
    public void renderWorld(MatrixStack matrices, Entity target, float tickDelta) {
        ModConfig config = ModConfig.getInstance();
        
        if (client.player == null) return;
        
        // Get positions
        Vec3d cameraPos = client.gameRenderer.getCamera().getPos();
        Vec3d playerPos = client.player.getLerpedPos(tickDelta);
        Vec3d targetPos = target.getPos();
        
        // Calculate angle to target
        Vec3d toTarget = targetPos.subtract(playerPos);
        double targetYaw = Math.atan2(toTarget.z, toTarget.x);
        
        // Check if target is in reach
        boolean inReach = distanceProvider.isInReach(target, config.entityReach);
        
        matrices.push();
        
        // Translate to player position relative to camera
        matrices.translate(
            playerPos.x - cameraPos.x,
            playerPos.y - cameraPos.y + 0.01, // Slightly above ground
            playerPos.z - cameraPos.z
        );
        
        // Setup rendering
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.lineWidth(config.ringLineWidth);
        
        Tessellator tessellator = Tessellator.getInstance();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        
        // Render circle with gradient
        renderCircle(matrix, tessellator, config.entityReach, targetYaw, inReach, config.ringBrightness);
        
        // Cleanup
        RenderSystem.lineWidth(1.0f);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        
        matrices.pop();
    }
    
    private void renderCircle(Matrix4f matrix, Tessellator tessellator, double radius, 
                             double targetYaw, boolean inReach, float brightness) {
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        
        for (int i = 0; i <= CIRCLE_SEGMENTS; i++) {
            double angle = (i / (double)CIRCLE_SEGMENTS) * Math.PI * 2.0;
            
            // Calculate position on circle
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            
            // Calculate if this segment is in the highlight arc
            double angleDiff = Math.abs(normalizeAngle(angle - targetYaw));
            boolean isHighlighted = angleDiff < HIGHLIGHT_ARC;
            
            // Color and alpha based on highlight and reach status
            float alpha, r, g, b;
            
            if (isHighlighted && inReach) {
                // Bright green when highlighted and in reach
                r = 0.0f;
                g = 1.0f;
                b = 0.0f;
                alpha = 0.9f * brightness;
            } else if (isHighlighted) {
                // Yellow when highlighted but not in reach
                r = 1.0f;
                g = 1.0f;
                b = 0.0f;
                alpha = 0.7f * brightness;
            } else {
                // Dim white for rest of circle
                r = 1.0f;
                g = 1.0f;
                b = 1.0f;
                alpha = 0.2f * brightness;
            }
            
            // Apply gradient: fade toward center
            double distanceFromCenter = Math.sqrt(x * x + z * z);
            float centerFade = (float)(distanceFromCenter / radius);
            alpha *= centerFade;
            
            buffer.vertex(matrix, (float)x, 0, (float)z).color(r, g, b, alpha);
        }
        
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        
        // Render filled segments for highlighted area if in reach
        if (inReach) {
            renderHighlightedSegment(matrix, tessellator, radius, targetYaw, brightness);
        }
    }
    
    private void renderHighlightedSegment(Matrix4f matrix, Tessellator tessellator, 
                                         double radius, double targetYaw, float brightness) {
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        
        // Center point
        buffer.vertex(matrix, 0, 0, 0).color(0.0f, 1.0f, 0.0f, 0.0f);
        
        // Arc points
        int arcSegments = (int)(CIRCLE_SEGMENTS * (HIGHLIGHT_ARC / (Math.PI * 2.0)));
        for (int i = -arcSegments; i <= arcSegments; i++) {
            double angle = targetYaw + (i / (double)arcSegments) * HIGHLIGHT_ARC;
            
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            
            float alpha = 0.3f * brightness;
            buffer.vertex(matrix, (float)x, 0, (float)z).color(0.0f, 1.0f, 0.0f, alpha);
        }
        
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }
    
    /**
     * Normalize angle to [-PI, PI] range.
     */
    private double normalizeAngle(double angle) {
        while (angle > Math.PI) angle -= Math.PI * 2.0;
        while (angle < -Math.PI) angle += Math.PI * 2.0;
        return angle;
    }
}
