# Reach Display System - Implementation Documentation

## Overview

The Reach Display System is a comprehensive combat assistance module for Minecraft that provides real-time visual feedback about entity reach distances. It features 4 distinct display modes, predictive distance calculation with ping compensation, and full configuration through Cloth Config.

## Architecture

### Phase 1: Data Infrastructure

#### 1. **ReachDisplayMode** (Enum)

- Defines the 4 available display modes
- Each mode has a display name and description
- Used in configuration dropdown

#### 2. **DynamicDistanceProvider**

Universal distance calculation system that provides:

- **Actual Distance**: Precise distance from player eye position to nearest point on target hitbox
- **Predictive Distance**: Compensates for reaction time and server ping
  - Formula: `DisplayDistance = ActualDistance - (ClosingSpeed * (ReactionTime + Ping))`
- **Closing Speed**: Relative velocity between player and target
- **Reach Detection**: Checks if target is within reach range

#### 3. **ReachDisplayManager**

Central controller that:

- Manages all 4 mode renderers
- Routes render calls based on selected mode
- Handles HUD rendering (Modes 1 & 2)
- Handles world rendering (Modes 3 & 4)
- Provides tick updates for time-based effects
- Automatically finds target entity (crosshair target or nearest)

### Phase 2: Display Modes

#### Mode 1: Vertical Distance Slider (HUD Overlay)

**File**: `VerticalSliderRenderer.java`

**Features**:

- Vertical bar showing distance range (2.0 - 4.0 blocks)
- White marker for actual distance
- Yellow/red marker for predictive distance
- Green zone indicating optimal reach range (±0.1 blocks)
- Flash effect when predictive distance enters reach zone
- Distance text display

**Configuration**:

- `sliderOffsetX`: Horizontal offset from screen center (-200 to 200)
- `sliderOffsetY`: Vertical offset from screen center (-200 to 200)
- `sliderHeight`: Height of slider bar (50 to 300 pixels)

#### Mode 2: Predictive Impulse Trigger (Reaction Anchor)

**File**: `ImpulseTriggerRenderer.java`

**Features**:

- Monitors closing speed continuously
- Triggers when time-to-reach matches reaction offset
- Visual flash (50% transparent white, 2 frames)
- Audio feedback (note block hat sound)
- Optional debug overlay showing:
  - Current distance
  - Closing speed
  - Time to reach
  - Trigger window status

**Configuration**:

- `impulseFlashEnabled`: Enable visual flash
- `impulseSoundEnabled`: Enable audio feedback
- `impulseShowDebug`: Show debug information

#### Mode 3: Frontier Distance Lines (3D Ground Projection)

**File**: `FrontierLinesRenderer.java`

**Features**:

- Three orthogonal lines projected on ground
- Line A (Green): Optimal distance (3.0 blocks)
- Line B (Red): Too close (2.5 blocks)
- Line C (Red): Too far (3.5 blocks)
- Lines perpendicular to player-target vector
- Elevated 0.05 blocks above ground to prevent Z-fighting

**Configuration**:

- `frontierLineWidth`: Thickness of lines (0.5 to 10.0)
- `frontierBrightness`: Brightness multiplier (0.1 to 2.0)

#### Mode 4: Horizon Ring (Reach Circle)

**File**: `HorizonRingRenderer.java`

**Features**:

- Circle around player with radius = entity reach
- Highlights 15° arc segment pointing toward target
- Color coding:
  - Bright green: Highlighted segment when in reach
  - Yellow: Highlighted segment when not in reach
  - Dim white: Rest of circle
- Gradient fade toward center to avoid blocking view
- Filled segment when target is in reach

**Configuration**:

- `ringLineWidth`: Thickness of ring line (0.5 to 10.0)
- `ringBrightness`: Brightness multiplier (0.1 to 2.0)

### Phase 3: Configuration Integration

#### Global Settings

- `reachDisplayEnabled`: Master toggle for entire system
- `reachDisplayMode`: Dropdown to select active mode
- `entityReach`: Target reach distance in blocks (1.0 to 6.0, default 3.0)
- `reactionTimeOffset`: Predictive offset in seconds (0.0 to 1.0, default 0.15)

#### Cloth Config Screen

All settings organized in "Reach Display" category with:

- Global enable toggle
- Mode selection dropdown with descriptive names
- Global settings (reach distance, reaction time)
- Mode-specific settings grouped by section headers
- All settings show only in one category (no nested menus needed)

## Integration Points

### Client Initialization (`RenderTweaksClient.java`)

1. Creates `ReachDisplayManager` instance
2. Registers HUD render callback for Modes 1 & 2
3. Registers world render callback for Modes 3 & 4
4. Registers tick callback for time-based effects

### Configuration (`ModConfig.java`)

- All reach display settings stored in main config
- Persisted as JSON
- Loaded on mod initialization

### Rendering Pipeline

- **HUD Rendering**: Uses screen-space coordinates, rendered after world
- **World Rendering**: Uses world-space coordinates, rendered after entities
- **Shader**: Uses `ShaderProgramKeys.POSITION_COLOR` for all rendering
- **Blending**: Proper alpha blending for transparency

## Technical Details

### Distance Calculation

```java
// Actual distance to nearest hitbox point
Vec3d eyePos = player.getEyePos();
Box targetBox = target.getBoundingBox();
Vec3d nearestPoint = findNearestPoint(eyePos, targetBox);
double actualDistance = eyePos.distanceTo(nearestPoint);

// Predictive distance with compensation
Vec3d relativeVelocity = playerVelocity.subtract(targetVelocity);
double closingSpeed = relativeVelocity.dotProduct(direction);
double timeCompensation = reactionTime + pingSeconds;
double predictiveDistance = actualDistance - (closingSpeed * timeCompensation * 20.0);
```

### Render State Management

All modes properly manage OpenGL state:

- Enable/disable blending
- Set appropriate shader
- Manage depth testing
- Restore state after rendering

### Performance Considerations

- Distance calculations cached per frame
- Only active mode is rendered
- Efficient target entity lookup
- Minimal overdraw with proper depth testing

## Usage

1. **Enable the system**: Open config (Press 'R'), go to "Reach Display" category, enable "Enable Reach Display"
2. **Select mode**: Choose from dropdown (Vertical Slider, Impulse Trigger, Frontier Lines, or Horizon Ring)
3. **Configure global settings**: Set entity reach and reaction time offset
4. **Adjust mode-specific settings**: Customize appearance and behavior for selected mode
5. **Test in-game**: Approach entities to see the display in action

## Future Enhancements

Possible additions:

- Per-mode enable/disable (use multiple modes simultaneously)
- Custom color configuration for each mode
- Sound selection for impulse trigger
- Additional distance markers
- Entity type filtering (players only, mobs only, etc.)
- Keybind to toggle system on/off quickly

## Files Created

### Core System

- `src/client/java/dev/redstone/rendertweaks/reach/ReachDisplayMode.java`
- `src/client/java/dev/redstone/rendertweaks/reach/DynamicDistanceProvider.java`
- `src/client/java/dev/redstone/rendertweaks/reach/ReachDisplayManager.java`

### Display Modes

- `src/client/java/dev/redstone/rendertweaks/reach/modes/VerticalSliderRenderer.java`
- `src/client/java/dev/redstone/rendertweaks/reach/modes/ImpulseTriggerRenderer.java`
- `src/client/java/dev/redstone/rendertweaks/reach/modes/FrontierLinesRenderer.java`
- `src/client/java/dev/redstone/rendertweaks/reach/modes/HorizonRingRenderer.java`

### Modified Files

- `src/client/java/dev/redstone/rendertweaks/config/ModConfig.java` (added reach display settings)
- `src/client/java/dev/redstone/rendertweaks/screen/ClothConfigScreen.java` (added UI configuration)
- `src/client/java/dev/redstone/rendertweaks/RenderTweaksClient.java` (integrated system)

## Testing Checklist

- [ ] Mode 1: Slider moves smoothly with distance changes
- [ ] Mode 1: Flash effect triggers in reach zone
- [ ] Mode 2: Flash and sound trigger at correct timing
- [ ] Mode 2: Debug overlay shows correct values
- [ ] Mode 3: Lines project correctly on ground
- [ ] Mode 3: Lines perpendicular to player-target vector
- [ ] Mode 4: Ring follows player position
- [ ] Mode 4: Segment highlights toward target
- [ ] Mode 4: Color changes when in reach
- [ ] All modes: Predictive calculation accounts for movement
- [ ] All modes: Works at various distances
- [ ] Config: All settings save and load correctly
- [ ] Config: Mode dropdown shows descriptive names
- [ ] Performance: No lag with multiple entities nearby
