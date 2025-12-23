# CRITICAL: Hitbox Rendering Pipeline Completely Broken

## Context

Minecraft 1.21.4 Fabric mod with custom hitbox rendering. The implementation is fundamentally broken - it's not rendering boxes at all, but instead corrupting the entity model rendering.

## Current Broken Implementation

### Injection Point

```java
@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
    @Inject(
        method = "renderEntity",
        at = @At("RETURN")
    )
    private void renderCustomHitbox(Entity entity, double cameraX, double cameraY, double cameraZ,
                                     float tickDelta, MatrixStack matrices,
                                     VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        // ... rendering code
    }
}
```

### Face Rendering (BROKEN)

```java
private void renderHitboxFaces(MatrixStack matrices, Box box, float red, float green, float blue, float alpha) {
    RenderLayer faceLayer = RenderLayer.of(
        "hitbox_faces",
        VertexFormats.POSITION_COLOR,
        VertexFormat.DrawMode.QUADS,
        1536,
        false,
        true,
        RenderLayer.MultiPhaseParameters.builder()
            .program(RenderPhase.POSITION_COLOR_PROGRAM)
            .transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY)
            .depthTest(RenderPhase.ALWAYS_DEPTH_TEST)  // NO DEPTH TEST!
            .cull(RenderPhase.DISABLE_CULLING)
            .writeMaskState(RenderPhase.COLOR_MASK)
            .build(false)
    );

    Tessellator tessellator = Tessellator.getInstance();
    BufferBuilder buffer = tessellator.begin(faceLayer.getDrawMode(), faceLayer.getVertexFormat());
    var matrix = matrices.peek().getPositionMatrix();

    // Draw 6 faces with POSITION_COLOR vertices
    buffer.vertex(matrix, (float)box.minX, (float)box.minY, (float)box.minZ).color(red, green, blue, alpha);
    // ... more vertices ...

    BufferRenderer.drawWithGlobalProgram(buffer.end());
}
```

### Line Rendering (PARTIALLY WORKING)

```java
private void renderHitboxLines(MatrixStack matrices, VertexConsumer consumer, Box box, ...) {
    RenderSystem.lineWidth(config.hitboxLineWidth);  // IGNORED BY OPENGL!

    VertexConsumer lineConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());
    // Draw 12 edges with normal vectors
    consumer.vertex(matrix, x, y, z).color(r, g, b, a).normal(nx, ny, nz);
}
```

---

## CRITICAL PROBLEMS

### Problem 1: Black "Shadow" Overlay on Entity Models

**Symptom**: Entity models (players, mobs) are rendered with a black overlay that follows the entity. This is NOT a hitbox face - it's corrupted entity rendering.

**Root Cause**: The vertex data is being incorrectly mapped to the entity model shader instead of rendering as an independent box in world space. The rendering "sticks" to the player skin.

**Why This Happens**:

- Wrong MatrixStack state (not properly isolated from entity rendering)
- Shader state pollution from entity renderer
- Vertices are being interpreted as model vertices, not world-space positions

**Distance-Limited Bug**: The black overlay only appears when close to entities and disappears at distance. This suggests the rendering is tied to entity LOD or culling systems.

### Problem 2: X-Ray Effect (Rendering Through Walls)

**Symptom**: Blue lines and black faces render through terrain, blocks, and other entities (visible through snow, walls, etc.)

**Root Cause**: Depth testing is disabled or incorrectly configured.

**Current Code Issues**:

- `RenderPhase.ALWAYS_DEPTH_TEST` means "always pass" = no depth testing
- Lines use `RenderLayer.getLines()` which may not have depth test enabled
- Rendering happens in wrong phase (after world rendering, like HUD layer)

### Problem 3: Completely Black Faces (No Color)

**Symptom**: Faces that should be colored/transparent are rendered as solid black

**Root Cause**:

- Lighting calculation is active (trying to shade the hitbox like a world block)
- Texture unit not reset after entity rendering
- Shader expects lighting data but receives none

### Problem 4: Line Width Cannot Be Adjusted

**Symptom**: `RenderSystem.lineWidth()` has no effect, lines always 1 pixel wide

**Root Cause**: Modern OpenGL Core Profile (Minecraft 1.17+) ignores `glLineWidth()` for values > 1.0. This is a hardware/driver limitation, not fixable with current approach.

**Solution Required**: Render lines as thin quads (billboarded rectangles) instead of actual GL_LINES.

---

## WHAT I NEED FROM YOU

### 1. Correct Injection Point

Is `WorldRenderer.renderEntity` the right place? Should I instead:

- Mixin into `EntityRenderDispatcher.renderHitbox` (like vanilla F3+B)?
- Use a world render event (but avoid the "rubberband lag" issue)?
- Inject at a different phase of the rendering pipeline?

### 2. Proper Rendering Approach

**Option A: Use Vanilla's WorldRenderer.drawBox()**

```java
// Does this work? How to call it correctly?
WorldRenderer.drawBox(matrices, vertexConsumer, box, red, green, blue, alpha);
```

**Option B: Custom Rendering with Correct State**
Provide complete, working code for:

- Proper MatrixStack isolation (push/pop, translation)
- Correct shader binding (which shader? how to bind it?)
- Proper depth test configuration (which RenderPhase constants?)
- Correct blending for transparency
- How to prevent shader state pollution from entity rendering

### 3. Fix the Black Overlay Bug

Why is the rendering "sticking" to entity models? How to ensure the box renders as an independent object in world space, not as part of the entity model?

### 4. Fix Distance-Limited Rendering

Why does the black overlay disappear at distance? How to ensure consistent rendering at all distances?

### 5. Thick Lines Solution

Since `glLineWidth()` doesn't work, provide code for rendering lines as thin quads with configurable thickness.

---

## REFERENCE IMPLEMENTATIONS

### HitboxPlus Mod (Working Example)

https://github.com/pingisfun/HitboxPlus

Their approach:

```java
@Mixin(EntityRenderDispatcher.class)
@Inject(method = "renderHitbox", at = @At("HEAD"), cancellable = true)
private static void renderHitbox(MatrixStack matrices, VertexConsumer vertices, Entity entity, float tickDelta, CallbackInfo ci) {
    Box box = entity.getBoundingBox().offset(-entity.getX(), -entity.getY(), -entity.getZ());
    Color hitbox_color = ColorUtil.getEntityColor(entity);

    float red = 256 - hitbox_color.getRed();
    float green = 256 - hitbox_color.getGreen();
    float blue = 256 - hitbox_color.getBlue();
    float alpha = hitbox_color.getAlpha();

    WorldRenderer.drawBox(matrices, vertices, box, red, green, blue, alpha);
    ci.cancel();
}
```

**Key Differences**:

- They inject into `EntityRenderDispatcher.renderHitbox` (vanilla hitbox method)
- They use `WorldRenderer.drawBox()` directly
- They cancel vanilla rendering and replace it completely
- Color values are inverted (256 - component)

### Questions About This Approach:

1. Why do they invert color values (256 - component)?
2. Does `WorldRenderer.drawBox()` handle both lines and faces?
3. Does it have proper depth testing?
4. Can I call this method from my current injection point?
5. How to make this work WITHOUT canceling vanilla F3+B (I want independent rendering)?

---

## DESIRED OUTPUT

### 1. Technical Explanation

- Why is the current code rendering black overlays on entity models instead of boxes?
- What's the correct rendering pipeline flow for custom world-space geometry?
- Why does it disappear at distance?

### 2. Complete Working Code

Provide full, copy-paste ready code for:

**Option 1: Using WorldRenderer.drawBox()**

- Complete mixin class
- Proper method signature and injection point
- How to get the correct VertexConsumer
- How to handle both lines and faces
- How to ensure proper depth testing

**Option 2: Custom Rendering (if drawBox doesn't work)**

- Complete rendering method with all RenderSystem calls
- Proper MatrixStack handling
- Correct shader binding
- Proper RenderLayer configuration
- How to prevent state pollution

**Option 3: Thick Lines Implementation**

- Code for rendering lines as quads
- How to calculate quad vertices from line endpoints
- How to make them face the camera (billboarding)

### 3. Fix for Distance-Limited Bug

- Why does rendering disappear at distance?
- How to ensure consistent rendering at all ranges?

---

## SEARCH SUGGESTIONS

Please search GitHub and web for:

- "minecraft fabric 1.21.4 custom hitbox rendering"
- "minecraft fabric WorldRenderer.drawBox usage"
- "minecraft fabric entity hitbox mixin"
- "minecraft fabric render world space box"
- "minecraft fabric custom geometry rendering depth test"
- "minecraft fabric thick lines rendering quads"
- "minecraft fabric RenderLayer POSITION_COLOR shader"
- "minecraft EntityRenderDispatcher renderHitbox mixin"

---

## MY CURRENT FILES

### WorldRendererMixin.java

- Injects into `renderEntity` at `@At("RETURN")`
- Creates custom RenderLayer for faces
- Uses `RenderLayer.getLines()` for line rendering
- MatrixStack: push, translate by entity position, render, pop

### Key Issue

The rendering is fundamentally broken - it's not drawing boxes, it's corrupting entity model rendering. I need a complete rewrite of the rendering approach.

---

## CRITICAL REQUIREMENTS

1. **Faces must be transparent** and render without depth test (always visible)
2. **Lines must respect depth test** (only visible in front)
3. **Must not corrupt entity model rendering** (no black overlays)
4. **Must work at all distances** (no disappearing)
5. **Line thickness must be adjustable** (0.5-10.0 pixels)
6. **Must be independent of F3+B** (not replace vanilla hitboxes)

---

Thank you! I need working, tested code that actually renders boxes in world space, not corrupted entity overlays.
