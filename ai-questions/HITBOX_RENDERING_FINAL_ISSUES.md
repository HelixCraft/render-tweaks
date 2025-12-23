# Hitbox Rendering - Final Issues to Fix

## Context

Minecraft 1.21.4 Fabric mod using `WorldRenderEvents.AFTER_ENTITIES` for custom hitbox rendering. The rendering system works but has two critical issues that need fixing.

## Current Implementation

### File: `HitboxRenderer.java`

Located at: `src/client/java/dev/redstone/rendertweaks/render/HitboxRenderer.java`

### Rendering Approach

- Uses `WorldRenderEvents.AFTER_ENTITIES` event
- Renders in world space with proper MatrixStack isolation
- Interpolated entity positions (no rubberband effect)
- Two separate render methods: `renderFaces()` and `renderLines()`

### Face Rendering (Working but Issue #1)

```java
private static void renderFaces(MatrixStack matrices, Box box, ModConfig config) {
    // Extract ARGB color
    int faceColor = config.hitboxFaceColor;
    float alpha = ((faceColor >> 24) & 0xFF) / 255f;
    float red = ((faceColor >> 16) & 0xFF) / 255f;
    float green = ((faceColor >> 8) & 0xFF) / 255f;
    float blue = (faceColor & 0xFF) / 255f;

    // Current state
    RenderSystem.enableDepthTest();
    RenderSystem.depthMask(false);

    Tessellator tessellator = Tessellator.getInstance();
    BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
    Matrix4f matrix = matrices.peek().getPositionMatrix();

    // Draw 6 faces using addQuad() helper
    addQuad(buffer, matrix, x1, y1, z1, x2, y2, z2, x3, y3, z3, x4, y4, z4, r, g, b, a);
    // ... 5 more faces

    BufferRenderer.drawWithGlobalProgram(buffer.end());

    RenderSystem.enableDepthTest();
    RenderSystem.depthMask(true);
}
```

### Line Rendering (Issue #2)

```java
private static void renderLines(MatrixStack matrices, Box box, ModConfig config) {
    // Extract ARGB color
    int lineColor = config.hitboxLineColor;
    float alpha = ((lineColor >> 24) & 0xFF) / 255f;
    float red = ((lineColor >> 16) & 0xFF) / 255f;
    float green = ((lineColor >> 8) & 0xFF) / 255f;
    float blue = (lineColor & 0xFF) / 255f;

    // Current state
    RenderSystem.enableDepthTest();
    RenderSystem.depthMask(true);
    RenderSystem.lineWidth(config.hitboxLineWidth);

    Tessellator tessellator = Tessellator.getInstance();
    BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.LINES, VertexFormats.POSITION_COLOR);
    Matrix4f matrix = matrices.peek().getPositionMatrix();

    // Draw 12 edges using addLine() helper
    addLine(buffer, matrix, x1, y1, z1, x2, y2, z2, r, g, b, a);
    // ... 11 more lines

    BufferRenderer.drawWithGlobalProgram(buffer.end());

    RenderSystem.lineWidth(1.0f);
}
```

---

## ISSUE #1: Faces Visible Through Walls

### Problem

Hitbox faces are rendered through walls, blocks, and terrain (X-Ray effect). They should only be visible when the hitbox is in front of blocks, not behind them.

### Current Behavior

- Faces render through all solid blocks
- Can see hitboxes through walls, mountains, etc.
- This is NOT the desired behavior

### Desired Behavior

- Faces should respect depth testing
- Only visible when hitbox is in front of blocks
- Should be occluded by terrain/walls like normal geometry

### What I've Tried

1. **`RenderSystem.enableDepthTest()`** - Currently enabled but faces still render through walls
2. **`RenderSystem.depthMask(false)`** - Set to false for transparency, but this might be the issue
3. **`RenderSystem.disableDepthTest()`** - Made it worse (X-Ray on purpose)

### Question

How do I make transparent faces respect depth testing? The issue might be:

- Wrong depth test configuration?
- Need different RenderLayer?
- Need to read depth buffer but not write to it?
- Wrong rendering order?

---

## ISSUE #2: Line Colors Not Rendering Correctly

### Problem

Lines are rendered in white/default color instead of the configured color (e.g., red). The color values are extracted correctly from config but not applied during rendering.

### Current Behavior

- Config: `hitboxLineColor = 0xFFFF0000` (red with full alpha)
- Extracted: `red=1.0f, green=0.0f, blue=0.0f, alpha=1.0f`
- Rendered: White lines (ignoring color values)

### Desired Behavior

- Lines should render in the configured color (red in this case)
- Alpha should work for transparency

### What I've Tried

1. **`DrawMode.LINES`** - Current, colors ignored
2. **`DrawMode.DEBUG_LINES`** - Same issue, colors ignored
3. **Manual vertex addition with `addLine()`** - Colors passed but not rendered
4. **`WorldRenderer.drawBox()`** - Method signature doesn't match in MC 1.21.4

### Code for addLine Helper

```java
private static void addLine(BufferBuilder buffer, Matrix4f matrix,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float r, float g, float b, float a) {
    buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
    buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
}
```

### Question

Why are line colors being ignored? Possible causes:

- `BufferRenderer.drawWithGlobalProgram()` doesn't use POSITION_COLOR shader?
- Need to explicitly set shader before drawing?
- Wrong VertexFormat?
- Need to use VertexConsumer instead of BufferBuilder?

---

## Technical Details

### Minecraft Version

- Minecraft: 1.21.4
- Fabric Loader: 0.17.2
- Fabric API: 0.119.4+1.21.4
- Yarn mappings

### Rendering Context

- Event: `WorldRenderEvents.AFTER_ENTITIES`
- MatrixStack: Properly pushed/popped with translation
- Camera-relative coordinates (no rubberband)
- Interpolated entity positions

### Color Format

- Config stores colors as ARGB int (e.g., `0xFFFF0000`)
- Extracted as normalized floats (0.0-1.0)
- Passed to `buffer.vertex().color(r, g, b, a)`

### What Works

- ✅ Faces render with correct transparency
- ✅ Faces render at correct position (no black overlay on entities)
- ✅ Lines render at correct position
- ✅ Depth testing works for lines (only visible in front)
- ✅ No rubberband/lag effect
- ✅ Works at all distances

### What Doesn't Work

- ❌ Faces render through walls (should be occluded)
- ❌ Line colors are white instead of configured color

---

## Desired Solution

### For Issue #1 (Faces Through Walls)

Provide code that:

1. Renders transparent faces with proper depth testing
2. Faces are occluded by blocks/terrain
3. Maintains transparency (alpha channel works)
4. Doesn't break the current working aspects

### For Issue #2 (Line Colors)

Provide code that:

1. Renders lines with the correct color from config
2. Maintains depth testing (only visible in front)
3. Supports alpha transparency
4. Works with Minecraft 1.21.4's rendering pipeline

---

## Reference: What Worked Before

In a previous implementation using `WorldRendererMixin` (now removed), we had:

- Lines rendered with correct colors using `RenderLayer.getLines()`
- But that approach caused black overlays on entity models (shader pollution)

The current `WorldRenderEvents.AFTER_ENTITIES` approach fixed the black overlay issue but broke line colors.

---

## Questions for AI

1. **Shader Binding**: Do I need to explicitly set a shader before calling `BufferRenderer.drawWithGlobalProgram()`? If so, how in MC 1.21.4?

2. **Depth Testing for Transparent Faces**: What's the correct RenderSystem state for transparent geometry that respects depth testing?

3. **Line Color Issue**: Why does `VertexFormats.POSITION_COLOR` not apply colors to lines? Is there a different approach?

4. **Alternative Approaches**: Should I use:
   - `VertexConsumerProvider` instead of direct BufferBuilder?
   - Custom RenderLayer with specific shader?
   - Different DrawMode?

---

## Code to Modify

The complete file is at: `src/client/java/dev/redstone/rendertweaks/render/HitboxRenderer.java`

Focus on these two methods:

- `renderFaces()` - Fix depth testing for faces
- `renderLines()` - Fix color rendering for lines

Please provide:

1. Explanation of why current approach doesn't work
2. Complete working code for both methods
3. Any necessary RenderSystem state changes
4. Shader binding if needed

---

Thank you!
