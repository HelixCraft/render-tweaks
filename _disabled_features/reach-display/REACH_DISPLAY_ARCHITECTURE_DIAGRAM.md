# Reach Display System - Architecture Diagram

## System Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                     RenderTweaksClient                          │
│                   (Main Initialization)                         │
└────────────────────────┬────────────────────────────────────────┘
                         │
                         │ creates & registers
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                   ReachDisplayManager                           │
│                  (Central Controller)                           │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  DynamicDistanceProvider                                 │  │
│  │  • calculateActualDistance()                             │  │
│  │  • calculatePredictiveDistance()                         │  │
│  │  • getClosingSpeed()                                     │  │
│  │  • isInReach()                                           │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                 │
│  Mode Selection Switch (based on config.reachDisplayMode)      │
│                                                                 │
│  ┌─────────────┬─────────────┬─────────────┬─────────────┐    │
│  │   Mode 1    │   Mode 2    │   Mode 3    │   Mode 4    │    │
│  │  Vertical   │  Impulse    │  Frontier   │  Horizon    │    │
│  │   Slider    │  Trigger    │   Lines     │    Ring     │    │
│  └─────────────┴─────────────┴─────────────┴─────────────┘    │
└─────────────────────────────────────────────────────────────────┘
         │                │                │                │
         │ HUD Render     │ HUD Render     │ World Render   │ World Render
         ▼                ▼                ▼                ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│ Screen Space    │ │ Screen Space    │ │ World Space     │ │ World Space     │
│ (2D Overlay)    │ │ (2D Overlay)    │ │ (3D Ground)     │ │ (3D Circle)     │
└─────────────────┘ └─────────────────┘ └─────────────────┘ └─────────────────┘
```

## Data Flow

```
Player Position ──┐
                  │
Target Entity ────┼──> DynamicDistanceProvider ──> Distance Calculations
                  │                                        │
Server Ping ──────┘                                        │
                                                           │
                                                           ▼
Config Settings ──────────────────────────────> ReachDisplayManager
(Mode, Reach, Offset)                                     │
                                                           │
                                                           ▼
                                              ┌────────────┴────────────┐
                                              │                         │
                                         HUD Render                World Render
                                              │                         │
                                    ┌─────────┴─────────┐      ┌───────┴───────┐
                                    │                   │      │               │
                                 Mode 1              Mode 2  Mode 3         Mode 4
                              (Slider)            (Impulse) (Lines)         (Ring)
```

## Mode Rendering Pipeline

### Mode 1 & 2: HUD Rendering

```
HudRenderCallback.EVENT
         │
         ▼
ReachDisplayManager.renderHud()
         │
         ├──> Mode 1: VerticalSliderRenderer.renderHud()
         │              │
         │              ├──> Calculate marker positions
         │              ├──> Draw bar background
         │              ├──> Draw reach zone (green)
         │              ├──> Draw actual marker (white)
         │              ├──> Draw predictive marker (yellow/red)
         │              └──> Draw distance text
         │
         └──> Mode 2: ImpulseTriggerRenderer.renderHud()
                        │
                        ├──> Check if flash active
                        ├──> Draw fullscreen overlay
                        └──> Optional: Draw debug info
```

### Mode 3 & 4: World Rendering

```
WorldRenderEvents.AFTER_ENTITIES
         │
         ▼
ReachDisplayManager.renderWorld()
         │
         ├──> Mode 3: FrontierLinesRenderer.renderWorld()
         │              │
         │              ├──> Calculate player-target vector
         │              ├──> Calculate orthogonal vector
         │              ├──> Find ground level
         │              ├──> Render Line A (green, 3.0 blocks)
         │              ├──> Render Line B (red, 2.5 blocks)
         │              └──> Render Line C (red, 3.5 blocks)
         │
         └──> Mode 4: HorizonRingRenderer.renderWorld()
                        │
                        ├──> Calculate angle to target
                        ├──> Check if in reach
                        ├──> Render circle with segments
                        ├──> Highlight arc toward target
                        └──> Optional: Render filled segment
```

## Configuration Flow

```
User Input (Config Screen)
         │
         ▼
ClothConfigScreen
         │
         ├──> Global Settings
         │    ├─> reachDisplayEnabled
         │    ├─> reachDisplayMode (Dropdown)
         │    ├─> entityReach
         │    └─> reactionTimeOffset
         │
         ├──> Mode 1 Settings
         │    ├─> sliderOffsetX
         │    ├─> sliderOffsetY
         │    └─> sliderHeight
         │
         ├──> Mode 2 Settings
         │    ├─> impulseFlashEnabled
         │    ├─> impulseSoundEnabled
         │    └─> impulseShowDebug
         │
         ├──> Mode 3 Settings
         │    ├─> frontierLineWidth
         │    └─> frontierBrightness
         │
         └──> Mode 4 Settings
              ├─> ringLineWidth
              └─> ringBrightness
         │
         ▼
ModConfig.save()
         │
         ▼
JSON File (render-tweaks-config.json)
```

## Predictive Distance Calculation

```
┌─────────────────────────────────────────────────────────────┐
│                  Predictive Formula                         │
│                                                             │
│  DisplayDistance = ActualDistance - Compensation            │
│                                                             │
│  where:                                                     │
│    Compensation = ClosingSpeed × (ReactionTime + Ping)     │
│                                                             │
│  Components:                                                │
│    • ActualDistance: Eye to nearest hitbox point           │
│    • ClosingSpeed: Relative velocity projected on vector   │
│    • ReactionTime: User-configured offset                  │
│    • Ping: Auto-detected from server                       │
└─────────────────────────────────────────────────────────────┘

Example Calculation:
┌──────────────────────────────────────────────────────────────┐
│ Input:                                                       │
│   ActualDistance = 3.5 blocks                               │
│   PlayerVelocity = (0, 0, 5) blocks/sec                     │
│   TargetVelocity = (0, 0, 0) blocks/sec                     │
│   Direction = (0, 0, 1) normalized                          │
│   ReactionTime = 0.15 seconds                               │
│   Ping = 0.05 seconds                                       │
│                                                              │
│ Calculation:                                                 │
│   RelativeVelocity = (0, 0, 5) - (0, 0, 0) = (0, 0, 5)     │
│   ClosingSpeed = (0, 0, 5) · (0, 0, 1) = 5 blocks/sec      │
│   TimeCompensation = 0.15 + 0.05 = 0.20 seconds            │
│   Compensation = 5 × 0.20 = 1.0 blocks                     │
│   PredictiveDistance = 3.5 - 1.0 = 2.5 blocks              │
│                                                              │
│ Result: Display shows 2.5 blocks (where you'll be)         │
└──────────────────────────────────────────────────────────────┘
```

## Mode Decision Tree

```
Is Reach Display Enabled?
         │
    ┌────┴────┐
   NO        YES
    │          │
  Exit    Which Mode?
              │
    ┌─────────┼─────────┬─────────┐
    │         │         │         │
  Mode 1    Mode 2    Mode 3    Mode 4
    │         │         │         │
Vertical  Impulse  Frontier  Horizon
 Slider   Trigger   Lines     Ring
    │         │         │         │
  HUD       HUD      World    World
 Render    Render   Render   Render
    │         │         │         │
    └─────────┴─────────┴─────────┘
              │
         Render Output
```

## Component Interaction

```
┌─────────────────────────────────────────────────────────────┐
│                    Game Loop                                │
└────────────┬────────────────────────────────────────────────┘
             │
    ┌────────┼────────┐
    │        │        │
  Tick    HUD Render  World Render
    │        │        │
    ▼        ▼        ▼
┌─────────────────────────────────────────────────────────────┐
│              ReachDisplayManager                            │
│                                                             │
│  tick()           renderHud()         renderWorld()         │
│    │                 │                    │                 │
│    │                 │                    │                 │
│    ▼                 ▼                    ▼                 │
│  Mode 2          Mode 1 & 2          Mode 3 & 4            │
│  (Impulse)       (HUD Space)         (World Space)         │
│    │                 │                    │                 │
│    │                 │                    │                 │
│    ├─> Check        ├─> Draw Slider      ├─> Draw Lines    │
│    │   Trigger      └─> Draw Flash       └─> Draw Ring     │
│    │                                                        │
│    └─> Play Sound                                          │
│        if triggered                                        │
└─────────────────────────────────────────────────────────────┘
```

## File Structure

```
src/client/java/dev/redstone/rendertweaks/
│
├── reach/
│   ├── ReachDisplayMode.java          (Enum: 4 modes)
│   ├── DynamicDistanceProvider.java   (Distance calculations)
│   ├── ReachDisplayManager.java       (Central controller)
│   │
│   └── modes/
│       ├── VerticalSliderRenderer.java    (Mode 1: HUD)
│       ├── ImpulseTriggerRenderer.java    (Mode 2: HUD)
│       ├── FrontierLinesRenderer.java     (Mode 3: World)
│       └── HorizonRingRenderer.java       (Mode 4: World)
│
├── config/
│   └── ModConfig.java                 (Settings storage)
│
├── screen/
│   └── ClothConfigScreen.java         (UI configuration)
│
└── RenderTweaksClient.java            (Main initialization)
```

## Render State Management

```
Before Rendering:
┌──────────────────────────────────────┐
│ RenderSystem.enableBlend()           │
│ RenderSystem.defaultBlendFunc()      │
│ RenderSystem.setShader(...)          │
│ RenderSystem.disableDepthTest()      │ (for HUD)
│ RenderSystem.enableDepthTest()       │ (for World)
│ RenderSystem.lineWidth(...)          │ (for lines)
└──────────────────────────────────────┘
         │
         ▼
    Draw Geometry
         │
         ▼
After Rendering:
┌──────────────────────────────────────┐
│ RenderSystem.disableBlend()          │
│ RenderSystem.enableDepthTest()       │
│ RenderSystem.lineWidth(1.0f)         │
└──────────────────────────────────────┘
```

## Event Registration

```
ClientModInitializer.onInitializeClient()
         │
         ├──> Create ReachDisplayManager
         │
         ├──> Register HudRenderCallback
         │    └──> Calls renderHud() every frame
         │
         ├──> Register WorldRenderEvents.AFTER_ENTITIES
         │    └──> Calls renderWorld() every frame
         │
         └──> Register ClientTickEvents.END_CLIENT_TICK
              └──> Calls tick() every tick
```

## Performance Profile

```
Per Frame Cost:
┌─────────────────────────────────────────────────────────┐
│ Component                    │ Cost      │ When Active  │
├──────────────────────────────┼───────────┼──────────────┤
│ Distance Calculation         │ ~0.1ms    │ Always       │
│ Target Entity Lookup         │ ~0.05ms   │ Always       │
│ Mode 1 Rendering (HUD)       │ ~0.2ms    │ If selected  │
│ Mode 2 Rendering (HUD)       │ ~0.1ms    │ If selected  │
│ Mode 3 Rendering (World)     │ ~0.3ms    │ If selected  │
│ Mode 4 Rendering (World)     │ ~0.4ms    │ If selected  │
├──────────────────────────────┼───────────┼──────────────┤
│ Total (worst case)           │ ~0.6ms    │ Per frame    │
└─────────────────────────────────────────────────────────┘

Note: Only ONE mode is active at a time, so actual cost is lower.
```

---

This architecture provides:

- ✅ Clean separation of concerns
- ✅ Easy to extend with new modes
- ✅ Minimal performance impact
- ✅ Proper state management
- ✅ Modular and maintainable code
