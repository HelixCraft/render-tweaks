# Reach Display System - Quick Reference Card

## 🎮 Schnellzugriff

| Aktion            | Taste/Methode                                     |
| ----------------- | ------------------------------------------------- |
| Config öffnen     | `R`                                               |
| System aktivieren | Config → "Reach Display" → "Enable Reach Display" |
| Modus wechseln    | Config → "Display Mode" Dropdown                  |

## 📊 Die 4 Modi im Überblick

| Modus                  | Typ | Wo sichtbar        | Beste für              |
| ---------------------- | --- | ------------------ | ---------------------- |
| **1. Vertical Slider** | HUD | Neben Fadenkreuz   | Konstante Übersicht    |
| **2. Impulse Trigger** | HUD | Vollbild-Flash     | Präzises Timing        |
| **3. Frontier Lines**  | 3D  | Boden unter Gegner | Räumliche Orientierung |
| **4. Horizon Ring**    | 3D  | Um Spieler herum   | 360°-Awareness         |

## ⚙️ Wichtigste Einstellungen

### Global (für alle Modi)

```
Entity Reach: 3.0 Blöcke (1.0 - 6.0)
  → Deine Angriffsreichweite

Reaction Time Offset: 0.15 Sekunden (0.0 - 1.0)
  → Reaktionszeit + Ping-Kompensation
  → Zu früh? Erhöhen (z.B. 0.20)
  → Zu spät? Verringern (z.B. 0.10)
```

### Modus 1: Vertical Slider

```
Slider X Offset: 50 (-200 bis 200)
Slider Y Offset: -100 (-200 bis 200)
Slider Height: 150 (50 bis 300)
```

### Modus 2: Impulse Trigger

```
Enable Flash: ✓ (Visuelles Signal)
Enable Sound: ✓ (Akustisches Signal)
Show Debug Info: ✗ (Nur für Analyse)
```

### Modus 3: Frontier Lines

```
Line Width: 2.0 (0.5 bis 10.0)
Brightness: 1.0 (0.1 bis 2.0)
```

### Modus 4: Horizon Ring

```
Ring Line Width: 2.0 (0.5 bis 10.0)
Ring Brightness: 0.8 (0.1 bis 2.0)
```

## 🎯 Farb-Codes

### Modus 1 (Slider)

- **Weiß**: Aktuelle Distanz
- **Gelb/Rot**: Prädiktive Distanz
- **Grün (Zone)**: Optimale Reichweite (±0.1 Blöcke)
- **Blinken**: Du bist im optimalen Bereich!

### Modus 2 (Impulse)

- **Weißer Flash**: Jetzt angreifen!

### Modus 3 (Lines)

- **Grüne Linie**: Optimal (3.0 Blöcke)
- **Rote Linien**: Zu nah (2.5) / Zu weit (3.5)

### Modus 4 (Ring)

- **Hellgrün**: Segment zeigt auf Gegner + In Reichweite
- **Gelb**: Segment zeigt auf Gegner + Außerhalb Reichweite
- **Weiß (gedimmt)**: Rest des Rings

## 🔧 Fehlerbehebung Express

| Problem                | Lösung                                                        |
| ---------------------- | ------------------------------------------------------------- |
| Nichts sichtbar        | 1. System aktiviert? 2. Entity in Nähe?                       |
| Zu hell/dunkel         | Brightness anpassen (Modi 3 & 4)                              |
| Trigger löst nicht aus | 1. Bewegst du dich auf Gegner zu? 2. Reaction Offset anpassen |
| Linien flackern        | Line Width erhöhen                                            |

## 📐 Prädiktive Formel

```
Anzeigedistanz = AktuelleDistanz - (ClosingSpeed × (ReactionTime + Ping))
```

**Beispiel**:

- Aktuelle Distanz: 3.5 Blöcke
- Closing Speed: 5 Blöcke/Sekunde
- Reaction + Ping: 0.15 Sekunden
- **Prädiktive Distanz: 2.75 Blöcke**

## 🎓 Empfehlungen nach Spielstil

### PvP (Schnell & Aggressiv)

```
Modus: 2 (Impulse Trigger)
Reaction Offset: 0.10 - 0.15
Flash: ✓
Sound: ✗ (kann ablenken)
```

### PvP (Taktisch & Präzise)

```
Modus: 1 (Vertical Slider)
Slider Position: Nah am Fadenkreuz
Entity Reach: 3.0
```

### PvE (Mob-Farming)

```
Modus: 3 (Frontier Lines)
Line Width: 3.0 (gut sichtbar)
Brightness: 1.5
```

### Training & Analyse

```
Modus: 2 (Impulse Trigger)
Show Debug Info: ✓
Reaction Offset: Experimentieren!
```

### Exploration & Awareness

```
Modus: 4 (Horizon Ring)
Ring Brightness: 0.6 (nicht zu aufdringlich)
Entity Reach: 4.0 (größerer Radius)
```

## 🚀 Performance-Tipps

- Nur 1 Modus aktiv → Keine FPS-Einbußen
- Bei niedrigen FPS: Brightness reduzieren
- Bei vielen Entities: System fokussiert automatisch nächstes Ziel

## 📱 Tastatur-Shortcuts

| Aktion                  | Shortcut                   |
| ----------------------- | -------------------------- |
| Config öffnen           | `R`                        |
| Config schließen        | `ESC` oder "Done"          |
| Einstellungen speichern | Automatisch beim Schließen |

## 🎨 Anpassungs-Tipps

### Für bessere Sichtbarkeit

1. Erhöhe Brightness (Modi 3 & 4)
2. Erhöhe Line Width (alle Modi)
3. Passe Slider Position an (Modus 1)

### Für weniger Ablenkung

1. Reduziere Brightness auf 0.5-0.6
2. Deaktiviere Sound (Modus 2)
3. Nutze Modus 4 mit niedrigem Brightness

### Für maximale Präzision

1. Aktiviere Debug Info (Modus 2)
2. Feintuning des Reaction Offset
3. Nutze Modus 1 mit großem Slider

## 📊 Technische Specs

- **Minecraft**: 1.21.4
- **Mod Loader**: Fabric
- **Dependencies**: Fabric API, Cloth Config
- **Render**: OpenGL mit korrektem Alpha-Blending
- **Performance**: < 1ms pro Frame

## 🔗 Weitere Ressourcen

- **Vollständige Anleitung**: `REACH_DISPLAY_ANLEITUNG.md`
- **Technische Doku**: `REACH_DISPLAY_SYSTEM.md`
- **Implementation**: `REACH_DISPLAY_IMPLEMENTATION_SUMMARY.md`

---

**Tipp**: Starte mit Modus 1 (Vertical Slider) zum Kennenlernen, dann experimentiere mit den anderen Modi!
