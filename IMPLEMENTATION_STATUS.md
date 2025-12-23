# Render Tweaks - Implementation Status

## ✅ Completed Features

### 1. Config System & UI

- ✅ Cloth Config integration with custom color widgets
- ✅ Custom ColorEditorScreen with full HSV/RGB/Alpha controls
- ✅ Keybinding (R key) to open config
- ✅ Persistent JSON config storage

### 2. Feature 1: Hit Color

- ✅ Tracks entities when hit by player
- ✅ Applies temporary color tint (configurable duration)
- ✅ Target filter (Players Only / Mobs Only / Both)
- ✅ RGBA color picker integration
- ✅ Automatic cleanup of expired hits
- ✅ **FIXED**: Vanilla hurt overlay properly disabled via `LivingEntityRenderer.getOverlay` mixin
- ⚠️ **Note**: Uses attack button detection (not perfect but functional)

### 3. Feature 2: Entity Tint (Permanent)

- ✅ Applies permanent color tint to entities
- ✅ Target filter (Players Only / Mobs Only / Both)
- ✅ RGBA color picker integration
- ✅ Works independently from Hit Color
- ✅ Mixin-based rendering using VertexConsumerProvider wrapper

### 4. Feature 3: Custom Hitbox Colors

- ✅ Custom hitbox rendering independent of F3+B
- ✅ Separate line and face colors with alpha support
- ✅ **FIXED**: Complete rewrite using WorldRenderEvents.AFTER_ENTITIES
- ✅ **FIXED**: Proper world-space rendering (no more black entity overlays)
- ✅ **FIXED**: Interpolated entity positions (no rubberband/lag effect)
- ✅ **FIXED**: Works at all distances (no disappearing)
- ✅ **FIXED**: Faces render correctly with transparency
- ✅ **FIXED**: Lines render with proper depth testing
- ✅ Configurable line width (0.5-10.0 pixels)
- ✅ Target filter (Players Only / Mobs Only / Both)
- ⚠️ **Line Width**: May be hardware-limited to 1.0 on some systems (OpenGL Core Profile limitation)

## 🔧 Technical Implementation

### Mixins (MC 1.21.4 Compatible)

1. **LivingEntityRendererMixin**:
   - Intercepts entity rendering to apply color tints via `TintedVertexConsumerProvider`
   - Disables vanilla hurt overlay via `getOverlay` injection when Hit Color is active
2. **EntityRendererMixin**: Intercepts entity rendering to apply color tints
3. **EntityRenderStateAccessor**: Stores entity reference in render state
4. **ClientPlayerInteractionManagerMixin**: Detects entity attacks for Hit Color
5. **WorldRendererMixin**: Renders custom hitboxes with lines and faces using custom RenderLayer

### Feature Classes

- `HitColorFeature.java` - Tracks hit entities with timestamps
- `EntityTintFeature.java` - Provides permanent tint colors
- `HitboxColorFeature.java` - Custom hitbox rendering

### Rendering

- Entity tints use VertexConsumer color multiplication
- Hitboxes use direct rendering with LINES and QUADS
- Proper alpha blending and depth handling

## ⚙️ Configuration

All features accessible via R key:

### Hit Color Settings

- Toggle: Enable/Disable
- Color: RGBA picker
- Duration: Milliseconds (default 300ms)
- Target: Players Only / Mobs Only / Both

### Entity Tint Settings

- Toggle: Enable/Disable
- Color: RGBA picker
- Target: Players Only / Mobs Only / Both

### Custom Hitbox Settings

- Toggle: Enable/Disable
- Line Color: RGBA picker
- Face Color: RGBA picker (with transparency)
- Line Width: 0.5-10.0 pixels (default 2.0)
- Target: Players Only / Mobs Only / Both

## 🐛 Known Limitations

1. **Hit Color Detection**: Uses attack button + crosshair targeting instead of actual damage events. This means:

   - Works when you click on entities
   - May not trigger for all attack types
   - Simple but functional approach

2. **Line Width Hardware Limitation**: Modern OpenGL Core Profile (used by Minecraft 1.17+) often ignores `glLineWidth()` for values > 1.0. This is a GPU driver limitation, not a code bug:
   - Works on some systems (Intel integrated graphics often support it)
   - May be locked to 1.0 pixel on NVIDIA/AMD/MacOS
   - Alternative would be rendering lines as thin quads (significantly more complex)

## 🚀 Testing

To test the features:

1. Run `./gradlew runClient`
2. Press R to open config
3. Enable desired features and configure colors
4. Test in-game:
   - Hit Color: Attack entities to see temporary tint
   - Entity Tint: Enable to see permanent tint on all matching entities
   - Custom Hitboxes: Enable to see colored hitboxes

## 📝 Future Improvements

- Better hit detection using proper damage event mixins
- Thick line rendering using quad-based approach (to bypass OpenGL limitation)
- Per-entity color customization
- Animation effects (fade in/out)
- More target filter options (specific entity types)
