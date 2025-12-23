package dev.redstone.rendertweaks.render;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;

/**
 * Wraps a VertexConsumerProvider to apply color tinting to all vertices.
 * 
 * At 100% alpha (full tint), this provider swaps entity render layers to use
 * a white 1x1 texture, allowing vertex colors to fully control the final color.
 * This achieves a solid color silhouette effect.
 * 
 * At partial alpha, vertex colors are blended normally with the original texture.
 */
public class TintedVertexConsumerProvider implements VertexConsumerProvider {
    private final VertexConsumerProvider delegate;
    private final int tintColor;
    private final float tintAlpha;
    
    public TintedVertexConsumerProvider(VertexConsumerProvider delegate, int tintColor) {
        this.delegate = delegate;
        this.tintColor = tintColor;
        this.tintAlpha = ((tintColor >> 24) & 0xFF) / 255.0f;
    }
    
    @Override
    public VertexConsumer getBuffer(RenderLayer layer) {
        // At 100% alpha, swap to white texture render layer for solid color effect
        if (tintAlpha >= 0.99f) {
            RenderLayer whiteLayer = TintRenderLayers.mapToWhiteLayer(layer);
            if (whiteLayer != null) {
                // Use white texture layer - vertex color will be the final color
                VertexConsumer buffer = delegate.getBuffer(whiteLayer);
                return new TintedVertexConsumer(buffer, tintColor, true);
            }
        }
        
        // Partial alpha or unmapped layer - use normal blending
        VertexConsumer original = delegate.getBuffer(layer);
        return new TintedVertexConsumer(original, tintColor, false);
    }
    
    /**
     * Wraps a VertexConsumer to apply color tinting.
     * 
     * When useSolidTint is true (100% alpha with white texture):
     *   - Vertex color is set to pure tint color
     *   - Shader computes: White Texture × Tint Color = Tint Color (solid silhouette)
     * 
     * When useSolidTint is false (partial alpha):
     *   - Vertex color is blended between original and tint
     *   - Shader computes: Original Texture × Blended Color (textured tint)
     */
    private static class TintedVertexConsumer implements VertexConsumer {
        private final VertexConsumer delegate;
        private final float tintRed;
        private final float tintGreen;
        private final float tintBlue;
        private final float tintAlpha;
        private final boolean useSolidTint;
        
        public TintedVertexConsumer(VertexConsumer delegate, int tintColor, boolean useSolidTint) {
            this.delegate = delegate;
            this.tintAlpha = ((tintColor >> 24) & 0xFF) / 255.0f;
            this.tintRed = ((tintColor >> 16) & 0xFF) / 255.0f;
            this.tintGreen = ((tintColor >> 8) & 0xFF) / 255.0f;
            this.tintBlue = (tintColor & 0xFF) / 255.0f;
            this.useSolidTint = useSolidTint;
        }
        
        @Override
        public VertexConsumer vertex(float x, float y, float z) {
            delegate.vertex(x, y, z);
            return this;
        }
        
        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            float inputRed = red / 255.0f;
            float inputGreen = green / 255.0f;
            float inputBlue = blue / 255.0f;
            float inputAlpha = alpha / 255.0f;
            
            float outRed, outGreen, outBlue, outAlpha;
            
            if (useSolidTint) {
                // Solid tint mode (100% alpha with white texture)
                // Set vertex color to pure tint - shader will compute: White × Tint = Tint
                outRed = tintRed;
                outGreen = tintGreen;
                outBlue = tintBlue;
                // Preserve input alpha for transparency layers (player outer skin)
                outAlpha = inputAlpha;
            } else {
                // Partial tint mode - blend vertex color
                outRed = (inputRed * (1.0f - tintAlpha)) + (tintRed * tintAlpha);
                outGreen = (inputGreen * (1.0f - tintAlpha)) + (tintGreen * tintAlpha);
                outBlue = (inputBlue * (1.0f - tintAlpha)) + (tintBlue * tintAlpha);
                outAlpha = inputAlpha;
            }
            
            // Convert back to 0-255 range
            int finalRed = (int) (Math.min(outRed, 1.0f) * 255.0f);
            int finalGreen = (int) (Math.min(outGreen, 1.0f) * 255.0f);
            int finalBlue = (int) (Math.min(outBlue, 1.0f) * 255.0f);
            int finalAlpha = (int) (Math.min(outAlpha, 1.0f) * 255.0f);
            
            delegate.color(finalRed, finalGreen, finalBlue, finalAlpha);
            return this;
        }
        
        @Override
        public VertexConsumer texture(float u, float v) {
            delegate.texture(u, v);
            return this;
        }
        
        @Override
        public VertexConsumer overlay(int u, int v) {
            delegate.overlay(u, v);
            return this;
        }
        
        @Override
        public VertexConsumer light(int uv) {
            delegate.light(uv);
            return this;
        }
        
        @Override
        public VertexConsumer light(int u, int v) {
            delegate.light(u, v);
            return this;
        }
        
        @Override
        public VertexConsumer normal(float x, float y, float z) {
            delegate.normal(x, y, z);
            return this;
        }
    }
}

