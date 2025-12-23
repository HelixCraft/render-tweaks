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
 * Mode 3: Frontier Distance Lines (3D Ground Projection)
 * Projects three orthogonal lines on the ground showing distance zones.
 */
public class FrontierLinesRenderer {
    private final MinecraftClient client;
    private final DynamicDistanceProvider distanceProvider;
    
    private static final double LINE_A_DISTANCE = 3.0; // Green line (optimal)
    private static final double LINE_B_DISTANCE = 2.5; // Red line (too close)
    private static final double LINE_C_DISTANCE = 3.5; // Red line (too far)
    private static final double LINE_WIDTH = 2.0;
    private static final double LINE_LENGTH = 1.5; // Half-width of line
    private static final double GROUND_OFFSET = 0.05; // Prevent Z-fighting
    
    public FrontierLinesRenderer(MinecraftClient client, DynamicDistanceProvider distanceProvider) {
        this.client = client;
        this.distanceProvider = distanceProvider;
    }
    
    public void renderWorld(MatrixStack matrices, Entity target, float tickDelta) {
        ModConfig config = ModConfig.getInstance();
        
        if (client.player == null) return;
        
        // Get camera position for rendering offset
        Vec3d cameraPos = client.gameRenderer.getCamera().getPos();
        
        // Calculate vector from player to target
        Vec3d playerPos = client.player.getPos();
        Vec3d targetPos = target.getPos();
        Vec3d direction = targetPos.subtract(playerPos).normalize();
        
        // Calculate orthogonal vector (perpendicular on XZ plane)
        Vec3d orthogonal = new Vec3d(-direction.z, 0, direction.x).normalize();
        
        // Find ground level at target position
        double groundY = Math.floor(targetPos.y);
        
        matrices.push();
        
        // Translate to world origin relative to camera
        matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        
        // Setup rendering
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        
        Tessellator tessellator = Tessellator.getInstance();
        
        // Render Line A (Green - Optimal distance)
        Vec3d lineAPos = targetPos.subtract(direction.multiply(LINE_A_DISTANCE));
        renderLine(matrices, tessellator, lineAPos, orthogonal, groundY, 0xFF00FF00, config.frontierLineWidth);
        
        // Render Line B (Red - Too close)
        Vec3d lineBPos = targetPos.subtract(direction.multiply(LINE_B_DISTANCE));
        renderLine(matrices, tessellator, lineBPos, orthogonal, groundY, 0xFFFF0000, config.frontierLineWidth);
        
        // Render Line C (Red - Too far)
        Vec3d lineCPos = targetPos.subtract(direction.multiply(LINE_C_DISTANCE));
        renderLine(matrices, tessellator, lineCPos, orthogonal, groundY, 0xFFFF0000, config.frontierLineWidth);
        
        // Cleanup
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        
        matrices.pop();
    }
    
    private void renderLine(MatrixStack matrices, Tessellator tessellator, Vec3d center, 
                           Vec3d orthogonal, double groundY, int color, float width) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        
        float a = (color >> 24 & 0xFF) / 255.0f;
        float r = (color >> 16 & 0xFF) / 255.0f;
        float g = (color >> 8 & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;
        
        // Calculate line endpoints
        Vec3d start = center.add(orthogonal.multiply(LINE_LENGTH));
        Vec3d end = center.subtract(orthogonal.multiply(LINE_LENGTH));
        
        // Adjust Y to ground level with offset
        double y = groundY + GROUND_OFFSET;
        
        // Render as thick line (quad)
        Vec3d widthVec = new Vec3d(0, width * 0.01, 0); // Width in blocks
        
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        
        // Bottom face of line
        buffer.vertex(matrix, (float)start.x, (float)y, (float)start.z).color(r, g, b, a);
        buffer.vertex(matrix, (float)end.x, (float)y, (float)end.z).color(r, g, b, a);
        buffer.vertex(matrix, (float)end.x, (float)(y + widthVec.y), (float)end.z).color(r, g, b, a);
        buffer.vertex(matrix, (float)start.x, (float)(y + widthVec.y), (float)start.z).color(r, g, b, a);
        
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }
}
