package dev.redstone.rendertweaks.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.redstone.rendertweaks.config.ModConfig;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to customize the vanilla hitbox rendering (F3+B).
 * Replaces the default white lines with custom colored lines.
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    
    /**
     * Intercept the vanilla hitbox rendering and replace it with custom colors.
     * We completely bypass the vanilla VertexConsumer and use our own rendering.
     */
    @Inject(
        method = "renderHitbox",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void renderCustomHitbox(MatrixStack matrices, VertexConsumer vertices, Entity entity, float tickDelta, float red, float green, float blue, CallbackInfo ci) {
        ModConfig config = ModConfig.getInstance();
        
        // Only customize if our custom hitbox feature is enabled
        if (!config.customHitboxEnabled) {
            return; // Let vanilla handle it
        }
        
        // Cancel vanilla rendering - we'll do our own
        ci.cancel();
        
        // Get custom line color from config
        int lineColor = config.hitboxLineColor;
        float lineAlpha = ((lineColor >> 24) & 0xFF) / 255f;
        float lineRed = ((lineColor >> 16) & 0xFF) / 255f;
        float lineGreen = ((lineColor >> 8) & 0xFF) / 255f;
        float lineBlue = (lineColor & 0xFF) / 255f;
        
        // Get entity bounding box relative to entity origin
        Box box = entity.getBoundingBox().offset(-entity.getX(), -entity.getY(), -entity.getZ());
        
        // Setup render state
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.lineWidth(config.hitboxLineWidth);
        
        // FIXED: Use POSITION_COLOR shader for simple colored lines
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        
        // Build our own buffer with simple POSITION_COLOR format
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.LINES, VertexFormats.POSITION_COLOR);
        
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;
        
        // Draw box edges with custom color
        // Bottom face edges
        drawLine(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, lineRed, lineGreen, lineBlue, lineAlpha);
        drawLine(buffer, matrix, maxX, minY, minZ, maxX, minY, maxZ, lineRed, lineGreen, lineBlue, lineAlpha);
        drawLine(buffer, matrix, maxX, minY, maxZ, minX, minY, maxZ, lineRed, lineGreen, lineBlue, lineAlpha);
        drawLine(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, lineRed, lineGreen, lineBlue, lineAlpha);
        
        // Top face edges
        drawLine(buffer, matrix, minX, maxY, minZ, maxX, maxY, minZ, lineRed, lineGreen, lineBlue, lineAlpha);
        drawLine(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, lineRed, lineGreen, lineBlue, lineAlpha);
        drawLine(buffer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, lineRed, lineGreen, lineBlue, lineAlpha);
        drawLine(buffer, matrix, minX, maxY, maxZ, minX, maxY, minZ, lineRed, lineGreen, lineBlue, lineAlpha);
        
        // Vertical edges
        drawLine(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, lineRed, lineGreen, lineBlue, lineAlpha);
        drawLine(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, lineRed, lineGreen, lineBlue, lineAlpha);
        drawLine(buffer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, lineRed, lineGreen, lineBlue, lineAlpha);
        drawLine(buffer, matrix, minX, minY, maxZ, minX, maxY, maxZ, lineRed, lineGreen, lineBlue, lineAlpha);
        
        // Draw
        try {
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        } catch (Exception e) {
            // Handle empty buffer
        }
        
        // Reset line width
        RenderSystem.lineWidth(1.0f);
    }
    
    /**
     * Draw a line with POSITION_COLOR format (no normals needed)
     */
    private static void drawLine(BufferBuilder buffer, Matrix4f matrix,
                                  float x1, float y1, float z1,
                                  float x2, float y2, float z2,
                                  float r, float g, float b, float a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
    }
}
