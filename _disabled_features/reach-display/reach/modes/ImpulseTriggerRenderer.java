package dev.redstone.rendertweaks.reach.modes;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.redstone.rendertweaks.config.ModConfig;
import dev.redstone.rendertweaks.reach.DynamicDistanceProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundEvents;
import org.joml.Matrix4f;

/**
 * Mode 2: Predictive Impulse Trigger (Reaction Anchor)
 * Monitors closing speed and triggers visual/audio feedback when reaching optimal attack window.
 */
public class ImpulseTriggerRenderer {
    private final MinecraftClient client;
    private final DynamicDistanceProvider distanceProvider;
    
    private boolean wasInWindow = false;
    private int flashFrames = 0;
    private static final int FLASH_DURATION = 2; // 2 frames
    
    public ImpulseTriggerRenderer(MinecraftClient client, DynamicDistanceProvider distanceProvider) {
        this.client = client;
        this.distanceProvider = distanceProvider;
    }
    
    public void tick(Entity target) {
        ModConfig config = ModConfig.getInstance();
        
        // Calculate time until reach
        double distance = distanceProvider.calculateActualDistance(target);
        double closingSpeed = distanceProvider.getClosingSpeed(target);
        
        // Only trigger if approaching (positive closing speed)
        if (closingSpeed <= 0) {
            wasInWindow = false;
            return;
        }
        
        // Calculate time until reaching entity reach distance
        double timeUntilReach = (distance - config.entityReach) / (closingSpeed * 20.0); // *20 for blocks/tick to blocks/sec
        
        // Check if we're in the trigger window
        boolean inWindow = Math.abs(timeUntilReach - config.reactionTimeOffset) < 0.05; // 50ms tolerance
        
        // Trigger on entering window (edge detection)
        if (inWindow && !wasInWindow) {
            triggerImpulse();
        }
        
        wasInWindow = inWindow;
    }
    
    private void triggerImpulse() {
        ModConfig config = ModConfig.getInstance();
        
        // Start flash
        flashFrames = FLASH_DURATION;
        
        // Play sound if enabled
        if (config.impulseSoundEnabled && client.player != null) {
            client.getSoundManager().play(
                PositionedSoundInstance.master(SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), 2.0f, 0.5f)
            );
        }
    }
    
    public void renderHud(MatrixStack matrices, Entity target, float tickDelta) {
        ModConfig config = ModConfig.getInstance();
        
        // Render flash overlay if active
        if (flashFrames > 0 && config.impulseFlashEnabled) {
            int screenWidth = client.getWindow().getScaledWidth();
            int screenHeight = client.getWindow().getScaledHeight();
            
            // 50% transparent white flash
            float alpha = (flashFrames / (float)FLASH_DURATION) * 0.5f;
            int color = ((int)(alpha * 255) << 24) | 0xFFFFFF;
            
            drawFullscreenOverlay(matrices, color);
            
            flashFrames--;
        }
        
        // Optional: Render debug info
        if (config.impulseShowDebug) {
            renderDebugInfo(matrices, target);
        }
    }
    
    private void renderDebugInfo(MatrixStack matrices, Entity target) {
        ModConfig config = ModConfig.getInstance();
        
        double distance = distanceProvider.calculateActualDistance(target);
        double closingSpeed = distanceProvider.getClosingSpeed(target);
        double timeUntilReach = closingSpeed > 0 ? (distance - config.entityReach) / (closingSpeed * 20.0) : -1;
        
        int x = 10;
        int y = 10;
        int lineHeight = 10;
        
        if (client.textRenderer != null) {
            String[] lines = {
                String.format("Distance: %.2f", distance),
                String.format("Closing Speed: %.2f", closingSpeed),
                String.format("Time to Reach: %.3fs", timeUntilReach),
                String.format("Trigger Window: %.3fs", config.reactionTimeOffset),
                String.format("In Window: %s", wasInWindow ? "YES" : "NO")
            };
            
            for (int i = 0; i < lines.length; i++) {
                matrices.push();
                matrices.translate(x, y + i * lineHeight, 0);
                client.textRenderer.draw(lines[i], 0, 0, 0xFFFFFFFF, true, matrices.peek().getPositionMatrix(),
                    client.getBufferBuilders().getEntityVertexConsumers(), net.minecraft.client.font.TextRenderer.TextLayerType.NORMAL, 0, 15728880);
                matrices.pop();
            }
        }
    }
    
    private void drawFullscreenOverlay(MatrixStack matrices, int color) {
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float a = (color >> 24 & 0xFF) / 255.0f;
        float r = (color >> 16 & 0xFF) / 255.0f;
        float g = (color >> 8 & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;
        
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        buffer.vertex(matrix, 0, height, 0).color(r, g, b, a);
        buffer.vertex(matrix, width, height, 0).color(r, g, b, a);
        buffer.vertex(matrix, width, 0, 0).color(r, g, b, a);
        buffer.vertex(matrix, 0, 0, 0).color(r, g, b, a);
        
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }
}
