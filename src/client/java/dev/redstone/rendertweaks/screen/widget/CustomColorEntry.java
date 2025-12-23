package dev.redstone.rendertweaks.screen.widget;

import dev.redstone.rendertweaks.screen.ColorEditorScreen;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Custom Cloth Config Entry: Hex-Input + Color-Box that opens ColorEditorScreen
 */
public class CustomColorEntry extends AbstractConfigListEntry<Integer> {
    private final TextFieldWidget hexField;
    private final Consumer<Integer> saveConsumer;
    private final Supplier<Integer> defaultValue;
    private int color;
    
    private static final int BOX_SIZE = 20;
    private static final int SPACING = 5;
    private static final int HEX_FIELD_WIDTH = 100;
    
    public CustomColorEntry(
        Text fieldName,
        int initialColor,
        Supplier<Integer> defaultValue,
        Consumer<Integer> saveConsumer
    ) {
        super(fieldName, false);
        this.color = initialColor;
        this.defaultValue = defaultValue;
        this.saveConsumer = saveConsumer;
        
        MinecraftClient client = MinecraftClient.getInstance();
        this.hexField = new TextFieldWidget(
            client.textRenderer,
            0, 0,
            HEX_FIELD_WIDTH, 18,
            Text.literal("Hex Color")
        );
        this.hexField.setMaxLength(9); // #AARRGGBB
        this.hexField.setText(String.format("#%08X", color));
        this.hexField.setChangedListener(this::onHexChanged);
    }
    
    private void onHexChanged(String hex) {
        try {
            if (hex.startsWith("#")) {
                hex = hex.substring(1);
            }
            if (hex.length() == 6) {
                hex = "FF" + hex; // Add alpha
            }
            if (hex.length() == 8) {
                int newColor = (int)Long.parseLong(hex, 16);
                this.color = newColor;
                if (saveConsumer != null) {
                    saveConsumer.accept(newColor);
                }
            }
        } catch (NumberFormatException e) {
            // Ignore invalid input
        }
    }
    
    @Override
    public Integer getValue() {
        return color;
    }
    
    @Override
    public Optional<Integer> getDefaultValue() {
        return Optional.ofNullable(defaultValue.get());
    }
    
    @Override
    public void save() {
        if (saveConsumer != null) {
            saveConsumer.accept(color);
        }
    }
    
    public void setColor(int color) {
        this.color = color;
        this.hexField.setText(String.format("#%08X", color));
        if (saveConsumer != null) {
            saveConsumer.accept(color);
        }
    }
    
    private int lastX = 0;
    private int lastY = 0;
    private int lastEntryWidth = 0;
    
    @Override
    public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean isHovered, float delta) {
        super.render(context, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
        
        // Store positions for click detection
        this.lastX = x;
        this.lastY = y;
        this.lastEntryWidth = entryWidth;
        
        // Draw field name (left side)
        context.drawText(
            MinecraftClient.getInstance().textRenderer,
            getFieldName(),
            x,
            y + 6,
            0xFFFFFF,
            false
        );
        
        // Position hex field and color box on the right side
        int rightX = x + entryWidth - HEX_FIELD_WIDTH - BOX_SIZE - SPACING;
        
        // Update hex field position
        hexField.setX(rightX);
        hexField.setY(y + 2);
        
        // Render hex field
        hexField.render(context, mouseX, mouseY, delta);
        
        // Render color box (right of hex field)
        int boxX = rightX + HEX_FIELD_WIDTH + SPACING;
        int boxY = y + 2;
        
        // Checkerboard background for transparency
        for (int i = 0; i < BOX_SIZE; i += 4) {
            for (int j = 0; j < BOX_SIZE; j += 4) {
                int bgColor = ((i / 4 + j / 4) % 2 == 0) ? 0xFFCCCCCC : 0xFFFFFFFF;
                context.fill(boxX + i, boxY + j, boxX + i + 4, boxY + j + 4, bgColor);
            }
        }
        
        // Color
        context.fill(boxX, boxY, boxX + BOX_SIZE, boxY + BOX_SIZE, color);
        
        // Border
        context.drawBorder(boxX, boxY, BOX_SIZE, BOX_SIZE, 0xFF000000);
        
        // Hover effect on color box
        if (isMouseOverBox(mouseX, mouseY, boxX, boxY)) {
            context.drawBorder(boxX - 1, boxY - 1, BOX_SIZE + 2, BOX_SIZE + 2, 0xFFFFFFFF);
        }
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            // Calculate positions
            int rightX = lastX + lastEntryWidth - HEX_FIELD_WIDTH - BOX_SIZE - SPACING;
            int boxX = rightX + HEX_FIELD_WIDTH + SPACING;
            int boxY = lastY + 2;
            
            // Check if color box was clicked
            if (isMouseOverBox(mouseX, mouseY, boxX, boxY)) {
                openColorEditor();
                return true;
            }
            
            // Check if hex field was clicked
            if (hexField.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean isMouseOverBox(double mouseX, double mouseY, int boxX, int boxY) {
        return mouseX >= boxX && mouseX < boxX + BOX_SIZE && 
               mouseY >= boxY && mouseY < boxY + BOX_SIZE;
    }
    
    private void openColorEditor() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.currentScreen != null) {
            client.setScreen(new ColorEditorScreen(
                client.currentScreen,
                this.color,
                this::setColor
            ));
        }
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return hexField.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean charTyped(char chr, int modifiers) {
        return hexField.charTyped(chr, modifiers);
    }
    
    @Override
    public List<? extends net.minecraft.client.gui.Element> children() {
        return Collections.singletonList(hexField);
    }
    
    @Override
    public List narratables() {
        return Collections.emptyList();
    }
}
