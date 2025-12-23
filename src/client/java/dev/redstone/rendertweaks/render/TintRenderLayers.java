package dev.redstone.rendertweaks.render;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

/**
 * Provides RenderLayer variants that use a white 1x1 texture.
 * This allows vertex colors to fully control the final color without texture interference.
 * 
 * When the shader computes: FinalColor = Texture × VertexColor
 * With a white texture: FinalColor = White × VertexColor = VertexColor
 */
public final class TintRenderLayers {
    private static final Identifier WHITE_TEXTURE = Identifier.of("rendertweaks", "textures/misc/white.png");
    
    // Cached white render layers for common entity rendering
    public static final RenderLayer ENTITY_SOLID_WHITE = RenderLayer.getEntitySolid(WHITE_TEXTURE);
    public static final RenderLayer ENTITY_CUTOUT_WHITE = RenderLayer.getEntityCutout(WHITE_TEXTURE);
    public static final RenderLayer ENTITY_CUTOUT_NO_CULL_WHITE = RenderLayer.getEntityCutoutNoCull(WHITE_TEXTURE);
    public static final RenderLayer ENTITY_TRANSLUCENT_WHITE = RenderLayer.getEntityTranslucent(WHITE_TEXTURE);
    
    private TintRenderLayers() {
        // Utility class
    }
    
    /**
     * Maps a vanilla entity RenderLayer to its white texture equivalent.
     * Returns null if the layer is not recognized or should not be remapped.
     */
    public static RenderLayer mapToWhiteLayer(RenderLayer layer) {
        if (layer == null) {
            return null;
        }
        
        // Use toString() to identify layer type (pragmatic approach)
        String layerString = layer.toString();
        
        // Match common entity render layers
        if (layerString.contains("entity_cutout_no_cull")) {
            return ENTITY_CUTOUT_NO_CULL_WHITE;
        }
        if (layerString.contains("entity_cutout")) {
            return ENTITY_CUTOUT_WHITE;
        }
        if (layerString.contains("entity_translucent")) {
            return ENTITY_TRANSLUCENT_WHITE;
        }
        if (layerString.contains("entity_solid")) {
            return ENTITY_SOLID_WHITE;
        }
        
        // Don't remap unknown layers
        return null;
    }
}
