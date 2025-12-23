# Cloth Config Integration

## Übersicht

Die Mod nutzt jetzt **Cloth Config API** für den Haupt-Config-Screen mit Integration des benutzerdefinierten Color Pickers.

## Features

### Cloth Config Screen
- **Kategorien**: General & Colors
- **Widget-Typen**:
  - Boolean Toggles (Checkboxen)
  - Integer Slider (0-100)
  - Float Input (0.0-1.0)
  - String Input
  - **Custom Color Picker** (mit ColorEditorScreen)

### Mod Menu Integration
- Config-Button im Mod Menu verfügbar
- Öffnet automatisch den Cloth Config Screen

### Custom Color Picker
- Cloth Config's ColorEntry wird erweitert
- Klick auf die Color-Box öffnet den `ColorEditorScreen`
- Hex-Input bleibt von Cloth Config
- Volle HSV/RGB/Alpha-Kontrolle im ColorEditorScreen

## Zugriff

1. **Keybinding**: Drücke `R` im Spiel
2. **Mod Menu**: Klicke auf "Render Tweaks" → Config-Button

## Technische Details

### Dependencies
```gradle
modImplementation "me.shedaniel.cloth:cloth-config-fabric:15.0.140"
modImplementation "com.terraformersmc:modmenu:11.0.3"
```

### Dateien
- `ClothConfigScreen.java` - Haupt-Config mit Cloth Config
- `ColorEditorScreen.java` - Custom Color Picker (bleibt unverändert)
- `ModMenuIntegration.java` - Mod Menu Entrypoint
- `ModConfig.java` - Config-Speicherung (JSON)

### Wie es funktioniert

Die `CustomColorEntry` Klasse erweitert Cloth Config's `ColorEntry`:
- Überschreibt `mouseClicked()` Methode
- Prüft ob auf die Color-Box geklickt wurde (rechte Seite)
- Öffnet `ColorEditorScreen` statt des Standard-Dialogs
- Hex-Input und andere Funktionen bleiben von Cloth Config

## Vorteile

✅ Professionelles UI mit Cloth Config
✅ Kategorien, Tooltips, Search automatisch
✅ Mod Menu Integration out-of-the-box
✅ Benutzerdefinierter Color Picker bleibt erhalten
✅ Weniger Code zu maintainen
