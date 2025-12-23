# Reach Display System - Benutzeranleitung

## Übersicht

Das Reach Display System ist ein fortschrittliches Kampfhilfe-Modul, das dir in Echtzeit visuelle Rückmeldung über die Reichweite zu Entities gibt. Es bietet 4 verschiedene Anzeigemodi mit prädiktiver Distanzberechnung und Ping-Kompensation.

## Schnellstart

1. **Öffne das Config-Menü**: Drücke die Taste `R` im Spiel
2. **Navigiere zu "Reach Display"**: Klicke auf die Kategorie in der linken Seitenleiste
3. **Aktiviere das System**: Schalte "Enable Reach Display" ein
4. **Wähle einen Modus**: Wähle aus dem Dropdown-Menü "Display Mode"
5. **Speichern**: Klicke auf "Done" - die Einstellungen werden automatisch gespeichert

## Die 4 Anzeigemodi

### Modus 1: Vertikaler Distanz-Slider

**Beschreibung**: Ein HUD-Overlay mit einem vertikalen Balken, der die aktuelle Distanz anzeigt.

**Wie es funktioniert**:

- Ein vertikaler Balken erscheint neben dem Fadenkreuz
- Ein weißer Strich zeigt die aktuelle Distanz
- Ein gelb/roter Strich zeigt die prädiktive Distanz (mit Reaktionszeit-Kompensation)
- Eine grüne Zone markiert die optimale Angriffsreichweite
- Der Marker blinkt, wenn du im optimalen Bereich bist

**Einstellungen**:

- **Slider X Offset**: Horizontale Position (-200 bis 200)
- **Slider Y Offset**: Vertikale Position (-200 bis 200)
- **Slider Height**: Höhe des Balkens (50 bis 300 Pixel)

**Empfohlen für**: Spieler, die eine konstante visuelle Referenz bevorzugen

---

### Modus 2: Prädiktiver Impulse-Trigger

**Beschreibung**: Ein Reaktions-Anker, der genau im richtigen Moment ein Signal gibt.

**Wie es funktioniert**:

- Das System überwacht permanent die Annäherungsgeschwindigkeit
- Wenn der optimale Angriffszeitpunkt erreicht wird, erfolgt ein Signal:
  - **Visuell**: Ein kurzes weißes Aufblitzen (2 Frames, 50% Transparenz)
  - **Akustisch**: Ein kurzer Ton (Note Block Hat Sound)
- Optional: Debug-Overlay mit detaillierten Informationen

**Einstellungen**:

- **Enable Flash**: Visuelles Aufblitzen aktivieren
- **Enable Sound**: Akustisches Signal aktivieren
- **Show Debug Info**: Debug-Informationen anzeigen

**Empfohlen für**: Spieler mit guter Reaktionszeit, die ein präzises Timing-Signal wollen

---

### Modus 3: Frontier Abstands-Linien

**Beschreibung**: 3D-Linien auf dem Boden, die Distanzzonen projizieren.

**Wie es funktioniert**:

- Drei Linien werden auf den Boden unter dem Gegner projiziert
- Die Linien stehen immer senkrecht zur Verbindungslinie zwischen dir und dem Gegner
- **Grüne Linie**: Optimale Distanz (3.0 Blöcke)
- **Rote Linien**: Zu nah (2.5 Blöcke) und zu weit (3.5 Blöcke)
- Die Linien bewegen sich mit dem Gegner mit

**Einstellungen**:

- **Line Width**: Dicke der Linien (0.5 bis 10.0)
- **Brightness**: Helligkeit der Linien (0.1 bis 2.0)

**Empfohlen für**: Spieler, die räumliche Orientierung im 3D-Raum bevorzugen

---

### Modus 4: Horizon-Ring

**Beschreibung**: Ein Kreis um den Spieler herum mit Radius = Reichweite.

**Wie es funktioniert**:

- Ein Kreis wird um deine Position gezeichnet
- Der Radius entspricht deiner Entity-Reichweite
- Ein Segment des Rings (15°) wird in Richtung des Gegners hervorgehoben:
  - **Hellgrün**: Gegner ist in Reichweite
  - **Gelb**: Gegner ist außerhalb der Reichweite
  - **Weiß (gedimmt)**: Rest des Rings
- Der Ring hat einen Transparenz-Gradienten zur Mitte hin

**Einstellungen**:

- **Ring Line Width**: Dicke der Ringlinie (0.5 bis 10.0)
- **Ring Brightness**: Helligkeit des Rings (0.1 bis 2.0)

**Empfohlen für**: Spieler, die eine 360°-Übersicht bevorzugen

## Globale Einstellungen

### Entity Reach (Blöcke)

- **Standard**: 3.0 Blöcke
- **Bereich**: 1.0 bis 6.0 Blöcke
- **Beschreibung**: Die Reichweite, bei der du Entities angreifen kannst. Dies ist der "Nullpunkt" für alle Anzeigemodi.

### Reaction Time Offset (Sekunden)

- **Standard**: 0.15 Sekunden (150ms)
- **Bereich**: 0.0 bis 1.0 Sekunden
- **Beschreibung**: Deine durchschnittliche Reaktionszeit plus Ping-Kompensation. Das System berechnet voraus, wann du angreifen solltest, basierend auf diesem Wert.

**Tipp**: Wenn du merkst, dass die Signale zu früh oder zu spät kommen, passe diesen Wert an:

- **Zu früh**: Erhöhe den Wert (z.B. auf 0.20)
- **Zu spät**: Verringere den Wert (z.B. auf 0.10)

## Prädiktive Distanzberechnung

Das System verwendet eine fortschrittliche Formel, um die "gefühlte" Distanz zu berechnen:

```
Anzeigedistanz = AktuelleDistanz - (Relativgeschwindigkeit × (Reaktionszeit + Ping))
```

**Was bedeutet das?**

- Das System berücksichtigt, wie schnell du und der Gegner euch aufeinander zu bewegen
- Es kompensiert für deine Reaktionszeit und den Server-Ping
- Du siehst nicht nur die aktuelle Distanz, sondern die Distanz zum Zeitpunkt, wenn du tatsächlich angreifst

**Beispiel**:

- Aktuelle Distanz: 3.5 Blöcke
- Du rennst auf den Gegner zu mit 5 Blöcken/Sekunde
- Reaktionszeit + Ping: 0.15 Sekunden
- Prädiktive Distanz: 3.5 - (5 × 0.15) = 2.75 Blöcke
- → Das System zeigt dir, dass du in 0.15 Sekunden bei 2.75 Blöcken sein wirst

## Tipps & Tricks

### Für PvP-Spieler

- **Modus 2 (Impulse Trigger)** ist ideal für schnelle Kämpfe
- Stelle die Reaktionszeit auf deine durchschnittliche Reaktionszeit + Ping ein
- Deaktiviere den Sound, wenn er dich ablenkt

### Für PvE-Spieler

- **Modus 1 (Vertical Slider)** gibt dir konstante Übersicht
- **Modus 3 (Frontier Lines)** hilft bei der Positionierung gegen Mobs

### Für Training

- Aktiviere **Show Debug Info** in Modus 2, um deine Reaktionszeit zu analysieren
- Experimentiere mit verschiedenen Reaction Time Offset-Werten
- Nutze Modus 4 (Horizon Ring), um ein Gefühl für Reichweiten zu entwickeln

### Performance-Optimierung

- Nur ein Modus ist gleichzeitig aktiv → keine Performance-Einbußen
- Bei niedrigen FPS: Reduziere Brightness-Werte
- Bei vielen Entities: Das System fokussiert automatisch auf das nächste Ziel

## Fehlerbehebung

### "Ich sehe nichts"

1. Prüfe, ob "Enable Reach Display" aktiviert ist
2. Stelle sicher, dass ein Entity in der Nähe ist (max. 6 Blöcke)
3. Prüfe, ob du auf ein Entity schaust oder eines in der Nähe ist

### "Die Anzeige ist zu hell/dunkel"

- Passe die Brightness-Einstellungen an (Modus 3 & 4)
- Bei Modus 1: Die Farben sind fest, aber du kannst die Position anpassen

### "Der Impulse Trigger löst nicht aus"

1. Stelle sicher, dass du dich auf den Gegner zu bewegst (positive Closing Speed)
2. Passe den Reaction Time Offset an
3. Aktiviere "Show Debug Info", um die Werte zu sehen

### "Die Linien flackern" (Modus 3)

- Das ist Z-Fighting. Die Linien sind 0.05 Blöcke über dem Boden, sollte aber normalerweise nicht flackern
- Versuche, die Line Width zu erhöhen

## Technische Details

### Distanzberechnung

- Distanz wird von der Augenposition des Spielers zum nächsten Punkt der Hitbox berechnet
- Nicht zur Mitte des Gegners → präziser!

### Ping-Kompensation

- Das System liest automatisch deinen aktuellen Ping aus
- Wird in die prädiktive Berechnung einbezogen
- Bei Singleplayer: Standard 50ms

### Render-Pipeline

- Modus 1 & 2: HUD-Rendering (Screen-Space)
- Modus 3 & 4: World-Rendering (World-Space)
- Alle Modi nutzen korrektes Alpha-Blending

## Kompatibilität

- **Minecraft Version**: 1.21.4
- **Mod Loader**: Fabric
- **Abhängigkeiten**: Fabric API, Cloth Config
- **Kompatibel mit**: Den meisten anderen Mods
- **Nicht kompatibel mit**: Mods, die das Entity-Rendering stark verändern

## Support & Feedback

Bei Problemen oder Verbesserungsvorschlägen:

1. Prüfe die Fehlerbehebung oben
2. Teste mit verschiedenen Einstellungen
3. Dokumentiere das Problem mit Screenshots/Videos

Viel Erfolg im Kampf! 🎯
