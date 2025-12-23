package dev.redstone.rendertweaks.reach;

/**
 * Phase 1: Enum for the 4 display modes.
 */
public enum ReachDisplayMode {
    VERTICAL_SLIDER("Vertikaler Distanz-Slider", "HUD-Overlay mit vertikalem Balken"),
    IMPULSE_TRIGGER("Prädiktiver Impulse-Trigger", "Reaktions-Anker mit Flash/Sound"),
    FRONTIER_LINES("Frontier Abstands-Linien", "3D-Bodenprojektion mit Linien"),
    HORIZON_RING("Horizon-Ring", "Reach-Zirkel um Spieler");
    
    private final String displayName;
    private final String description;
    
    ReachDisplayMode(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
}
