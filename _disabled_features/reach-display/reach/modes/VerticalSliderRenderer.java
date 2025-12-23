package dev.redstone.rendertweaks.reach.modes;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.redstone.rendertweaks.config.ModConfig;
import dev.redstone.rendertweaks.reach.DynamicDistanceProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.joml.Matrix4f;

/**
 * Mode 1: Vertical Distance Slider (HUD Overlay)
 * Displays a vertical bar with a marker showing current distance.
 */
public class VerticalSliderRenderer {
    private final MinecraftClient client;
    private final DynamicDistanceProvider distanceProvider;
    
    private static final double MIN_DISTANCE = 2.0;
    private static final double MAX_DISTANCE = 4.0;
    
    public VerticalSliderRenderer(MinecraftClient client, DynamicDistanceProvider distanceProvider) {
        this.client = client;
        this.distanceProvider = distanceProvider;
    }
    
    public void renderHud(MatrixStack matrices, Entity target, float tickDelta) {
        ModConfig config = ModConfig.getInstance();
        
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        
        // Position relative to crosshair
        int barX = screenWidth / 2 + config.sliderOffsetX;
        int barY = screenHeight / 2 + config.sliderOffsetY;
        int barWidth = 4;
        int barHeight = config.sliderHeight;
        
        // Calculate distances
        double actualDistance = distanceProvider.calculateActualDistance(target);
        double predictiveDistance = distanceProvider.calculatePredictiveDistance(target, config.reactionTimeOffset);
        
        // Clamp distances to range
        actualDistance = Math.max(MIN_DISTANCE, Math.min(MAX_DISTANCE, actualDistance));
        predictiveDistance = Math.max(MIN_DISTANCE, Math.min(MAX_DISTANCE, predictiveDistance));
        
        // Convert to percentage (0.0 = bottom, 1.0 = top)
        double actualPercent = (actualDistance - MIN_DISTANCE) / (MAX_DISTANCE - MIN_DISTANCE);
        double predictivePercent = (predictiveDistance - MIN_DISTANCE) / (MAX_DISTANCE - MIN_DISTANCE);
        
        // Invert Y (0 = top in screen coords)
        int actualMarkerY = barY + barHeight - (int)(actualPercent * barHeight);
        int predictiveMarkerY = barY + barHeight - (int)(predictivePercent * barHeight);
        
        // Render bar background
        drawRect(matrices, barX - 1, barY - 1, barWidth + 2, barHeight + 2, 0xFF000000);
        drawRect(matrices, barX, barY, barWidth, barHeight, 0xFF333333);
        
        // Render reach zone (green zone around entity reach)
        double reachPercent = (config.entityReach - MIN_DISTANCE) / (MAX_DISTANCE - MIN_DISTANCE);
        int reachY = barY + barHeight - (int)(reachPercent * barHeight);
        int reachZoneHeight = (int)(0.2 * barHeight); // ±0.1 tolerance zone
        drawRect(matrices, barX, reachY - reachZoneHeight / 2, barWidth, reachZoneHeight, 0x4000FF00);
        
        // Render actual distance marker (white)
        drawRect(matrices, barX - 2, actualMarkerY - 1, barWidth + 4, 3, 0xFFFFFFFF);
        
        // Render predictive marker (yellow/red based on proximity)
        boolean inReachZone = distanceProvider.isPredictiveInReach(target, config.entityReach, 0.1, config.reactionTimeOffset);
        int markerColor = inReachZone ? 0xFFFFFF00 : 0xFFFF8800; // Yellow if in zone, orange otherwise
        
        // Flash effect when in reach zone
        if (inReachZone) {
            long time = System.currentTimeMillis();
            float flash = (float)Math.sin(time / 100.0) * 0.5f + 0.5f;
            markerColor = interpolateColor(0xFFFFFF00, 0xFFFF0000, flash);
        }
        
        drawRect(matrices, barX - 3, predictiveMarkerY - 2, barWidth + 6, 5, markerColor);
        
        // Render distance text
        String distText = String.format("%.2f", actualDistance);
        if (client.textRenderer != null) {
            matrices.push();
            matrices.translate(barX + barWidth + 6, actualMarkerY - 4, 0);
            matrices.scale(0.8f, 0.8f, 1.0f);
            client.textRenderer.draw(distText, 0, 0, 0xFFFFFFFF, true, matrices.peek().getPositionMatrix(), 
                client.getBufferBuilders().getEntityVertexConsumers(), net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL, 0, 15728880);
            matrices.pop();
        }
    }
    
    private void drawRect(MatrixStack matrices, int x, int y, int width, int height, int color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float a = (color >> 24 & 0xFF) / 255.0f;
        float r = (color >> 16 & 0xFF) / 255.0f;
        float g = (color >> 8 & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;
        
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        buffer.vertex(matrix, x, y + height, 0).color(r, g, b, a);
        buffer.vertex(matrix, x + width, y + height, 0).color(r, g, b, a);
        buffer.vertex(matrix, x + width, y, 0).color(r, g, b, a);
        buffer.vertex(matrix, x, y, 0).color(r, g, b, a);
        
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }
    
    private int interpolateColor(int color1, int color2, float t) {
        int a1 = (color1 >> 24) & 0xFF;
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;
        
        int a2 = (color2 >> 24) & 0xFF;
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;
        
        int a = (int)(a1 + (a2 - a1) * t);
        int r = (int)(r1 + (r2 - r1) * t);
        int g = (int)(g1 + (g2 - g1) * t);
        int b = (int)(b1 + (b2 - b1) * t);
        
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
