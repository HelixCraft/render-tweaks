package dev.redstone.rendertweaks.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.redstone.rendertweaks.config.ModConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Renders custom hitboxes for entities using Fabric's WorldRenderEvents.
 * This approach avoids shader state pollution and ensures proper world-space rendering.
 */
public class HitboxRenderer {
    
    /**
     * Register this renderer in your ClientModInitializer
     */
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(HitboxRenderer::render);
    }
    
    private static void render(WorldRenderContext context) {
        ModConfig config = ModConfig.getInstance();
        
        // Check if custom hitboxes are enabled
        if (!config.customHitboxEnabled) return;
        
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;
        
        MatrixStack matrices = context.matrixStack();
        Vec3d cameraPos = context.camera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(false);
        
        // Setup global render state
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull(); // Show inside of faces
        
        // Iterate through all entities in the world
        for (Entity entity : client.world.getEntities()) {
            // Skip camera entity in first person
            if (entity == client.player && client.options.getPerspective().isFirstPerson()) {
                continue;
            }
            
            // Check target filter
            if (!shouldRenderHitbox(entity, config.hitboxTarget)) {
                continue;
            }
            
            // Calculate interpolated position to FIX RUBBERBANDING
            // This ensures smooth rendering at all distances
            double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX()) - cameraPos.x;
            double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY()) - cameraPos.y;
            double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ()) - cameraPos.z;
            
            // Get entity bounding box relative to entity origin
            Box box = entity.getBoundingBox().offset(-entity.getX(), -entity.getY(), -entity.getZ());
            
            matrices.push();
            matrices.translate(x, y, z);
            
            // Render faces (X-Ray / Always Visible)
            renderFaces(matrices, box, config);
            
            // Render lines (Depth Tested)
            renderLines(matrices, box, config);
            
            matrices.pop();
        }
        
        // Cleanup render state
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
    
    /**
     * Render transparent faces with depth testing (occluded by walls)
     */
    private static void renderFaces(MatrixStack matrices, Box box, ModConfig config) {
        // 1. Extract Colors
        int color = config.hitboxFaceColor;
        float a = ((color >> 24) & 0xFF) / 255f;
        if (a <= 0) return; // Skip if invisible
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        
        // 2. Setup Render State for Transparent, Depth-Tested Faces
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        // Enable Depth Test so walls hide the faces
        RenderSystem.enableDepthTest();
        
        // FIXED: Use depthMask(true) so faces are properly occluded by walls
        RenderSystem.depthMask(true);
        
        // Disable culling to see the inside of the box
        RenderSystem.disableCull();
        
        // CRITICAL: Bind the shader BEFORE drawing!
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        
        // 3. Build Vertices
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        Matrix4f m = matrices.peek().getPositionMatrix();
        
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;
        
        // Draw 6 Faces
        // Bottom
        addQuad(buffer, m, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        // Top
        addQuad(buffer, m, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, r, g, b, a);
        // North
        addQuad(buffer, m, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, r, g, b, a);
        // South
        addQuad(buffer, m, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        // West
        addQuad(buffer, m, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);
        // East
        addQuad(buffer, m, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, r, g, b, a);
        
        // 4. Draw
        try {
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        } catch (Exception e) {
            // Handle empty buffer edge case
        }
        
        // 5. Cleanup State
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }
    
    /**
     * Render lines with depth testing (only visible in front)
     */
    private static void renderLines(MatrixStack matrices, Box box, ModConfig config) {
        // 1. Extract Colors
        int color = config.hitboxLineColor;
        float a = ((color >> 24) & 0xFF) / 255f;
        if (a <= 0) return;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        
        // 2. Setup State
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        
        RenderSystem.lineWidth(config.hitboxLineWidth);
        
        // CRITICAL: Bind the shader BEFORE drawing!
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        
        // 3. Build Vertices
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.LINES, VertexFormats.POSITION_COLOR);
        Matrix4f m = matrices.peek().getPositionMatrix();
        
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;
        
        // Bottom Rectangle
        addLine(buffer, m, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        addLine(buffer, m, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        addLine(buffer, m, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        addLine(buffer, m, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);
        
        // Top Rectangle
        addLine(buffer, m, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        addLine(buffer, m, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        addLine(buffer, m, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        addLine(buffer, m, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);
        
        // Vertical Connectors
        addLine(buffer, m, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        addLine(buffer, m, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        addLine(buffer, m, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        addLine(buffer, m, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
        
        // 4. Draw
        try {
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        } catch (Exception e) {
        }
        
        RenderSystem.lineWidth(1.0f);
    }
    
    /**
     * Helper method to add a quad (4 vertices) to the buffer
     */
    private static void addQuad(BufferBuilder buffer, Matrix4f matrix,
                                 float x1, float y1, float z1,
                                 float x2, float y2, float z2,
                                 float x3, float y3, float z3,
                                 float x4, float y4, float z4,
                                 float r, float g, float b, float a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
        buffer.vertex(matrix, x3, y3, z3).color(r, g, b, a);
        buffer.vertex(matrix, x4, y4, z4).color(r, g, b, a);
    }
    
    /**
     * Helper method to add a line (2 vertices) to the buffer
     */
    private static void addLine(BufferBuilder buffer, Matrix4f matrix,
                                 float x1, float y1, float z1,
                                 float x2, float y2, float z2,
                                 float r, float g, float b, float a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
    }
    
    /**
     * Check if hitbox should be rendered for this entity based on target filter
     */
    private static boolean shouldRenderHitbox(Entity entity, ModConfig.HitboxTarget target) {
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
