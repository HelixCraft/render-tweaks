package dev.redstone.rendertweaks.screen;

import dev.redstone.rendertweaks.config.ModConfig;
import dev.redstone.rendertweaks.screen.widget.CustomColorEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClothConfigScreen {
    
    public static Screen create(Screen parent) {
        ModConfig config = ModConfig.getInstance();
        
        ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(Text.literal("Render Tweaks Config"))
            .setSavingRunnable(config::save);
        
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        
        // === GENERAL CATEGORY ===
        ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
        
        // Boolean Checkboxes
        general.addEntry(entryBuilder.startBooleanToggle(
            Text.literal("Example Boolean"),
            config.exampleBoolean
        )
        .setDefaultValue(true)
        .setTooltip(Text.literal("This is an example boolean setting"))
        .setSaveConsumer(value -> config.exampleBoolean = value)
        .build());
        
        general.addEntry(entryBuilder.startBooleanToggle(
            Text.literal("Enable Feature"),
            config.enableFeature
        )
        .setDefaultValue(false)
        .setTooltip(Text.literal("Enable or disable this feature"))
        .setSaveConsumer(value -> config.enableFeature = value)
        .build());
        
        // Integer Slider
        general.addEntry(entryBuilder.startIntSlider(
            Text.literal("Example Integer"),
            config.exampleInt,
            0,
            100
        )
        .setDefaultValue(50)
        .setTooltip(Text.literal("An integer value between 0 and 100"))
        .setSaveConsumer(value -> config.exampleInt = value)
        .build());
        
        // Float Slider
        general.addEntry(entryBuilder.startFloatField(
            Text.literal("Example Float"),
            config.exampleFloat
        )
        .setDefaultValue(0.75f)
        .setMin(0.0f)
        .setMax(1.0f)
        .setTooltip(Text.literal("A float value between 0.0 and 1.0"))
        .setSaveConsumer(value -> config.exampleFloat = value)
        .build());
        
        // String Input
        general.addEntry(entryBuilder.startStrField(
            Text.literal("Example String"),
            config.exampleString
        )
        .setDefaultValue("Hello World")
        .setTooltip(Text.literal("A text input field"))
        .setSaveConsumer(value -> config.exampleString = value)
        .build());
        
        // === COLOR CATEGORY ===
        ConfigCategory colors = builder.getOrCreateCategory(Text.literal("Colors"));
        
        // Primary Color with Custom Color Picker
        colors.addEntry(new CustomColorEntry(
            Text.literal("Primary Color"),
            config.primaryColor,
            () -> 0xFFFF0000,
            value -> config.primaryColor = value
        ));
        
        // Secondary Color with Custom Color Picker
        colors.addEntry(new CustomColorEntry(
            Text.literal("Secondary Color"),
            config.secondaryColor,
            () -> 0x8000FF00,
            value -> config.secondaryColor = value
        ));
        
        // Accent Color with Custom Color Picker
        colors.addEntry(new CustomColorEntry(
            Text.literal("Accent Color"),
            config.accentColor,
            () -> 0xFF0080FF,
            value -> config.accentColor = value
        ));
        
        // === HIT COLOR FEATURE ===
        ConfigCategory hitColor = builder.getOrCreateCategory(Text.literal("Hit Color"));
        
        hitColor.addEntry(entryBuilder.startBooleanToggle(
            Text.literal("Enable Hit Color"),
            config.hitColorEnabled
        )
        .setDefaultValue(false)
        .setTooltip(Text.literal("Tint entities when they are hit"))
        .setSaveConsumer(value -> config.hitColorEnabled = value)
        .build());
        
        hitColor.addEntry(new CustomColorEntry(
            Text.literal("Hit Color"),
            config.hitColor,
            () -> 0xFFFF0000,
            value -> config.hitColor = value
        ));
        
        hitColor.addEntry(entryBuilder.startIntSlider(
            Text.literal("Hit Duration (ms)"),
            config.hitColorDurationMs,
            50,
            2000
        )
        .setDefaultValue(300)
        .setTooltip(Text.literal("How long the hit color lasts"))
        .setSaveConsumer(value -> config.hitColorDurationMs = value)
        .build());
        
        hitColor.addEntry(entryBuilder.startEnumSelector(
            Text.literal("Target"),
            ModConfig.HitColorTarget.class,
            config.hitColorTarget
        )
        .setDefaultValue(ModConfig.HitColorTarget.BOTH)
        .setTooltip(Text.literal("Which entities to apply hit color to"))
        .setSaveConsumer(value -> config.hitColorTarget = value)
        .build());
        
        // === ENTITY TINT FEATURE ===
        ConfigCategory entityTint = builder.getOrCreateCategory(Text.literal("Entity Tint"));
        
        entityTint.addEntry(entryBuilder.startBooleanToggle(
            Text.literal("Enable Entity Tint"),
            config.entityTintEnabled
        )
        .setDefaultValue(false)
        .setTooltip(Text.literal("Apply permanent color tint to entities"))
        .setSaveConsumer(value -> config.entityTintEnabled = value)
        .build());
        
        entityTint.addEntry(new CustomColorEntry(
            Text.literal("Tint Color"),
            config.entityTintColor,
            () -> 0x80FF00FF,
            value -> config.entityTintColor = value
        ));
        
        entityTint.addEntry(entryBuilder.startEnumSelector(
            Text.literal("Target"),
            ModConfig.EntityTintTarget.class,
            config.entityTintTarget
        )
        .setDefaultValue(ModConfig.EntityTintTarget.BOTH)
        .setTooltip(Text.literal("Which entities to apply tint to"))
        .setSaveConsumer(value -> config.entityTintTarget = value)
        .build());
        
        // === CUSTOM HITBOX FEATURE ===
        ConfigCategory hitbox = builder.getOrCreateCategory(Text.literal("Custom Hitboxes"));
        
        hitbox.addEntry(entryBuilder.startBooleanToggle(
            Text.literal("Enable Custom Hitboxes"),
            config.customHitboxEnabled
        )
        .setDefaultValue(false)
        .setTooltip(Text.literal("Render custom colored hitboxes"))
        .setSaveConsumer(value -> config.customHitboxEnabled = value)
        .build());
        
        hitbox.addEntry(new CustomColorEntry(
            Text.literal("Line Color"),
            config.hitboxLineColor,
            () -> 0xFFFFFFFF,
            value -> config.hitboxLineColor = value
        ));
        
        hitbox.addEntry(new CustomColorEntry(
            Text.literal("Face Color"),
            config.hitboxFaceColor,
            () -> 0x40FFFFFF,
            value -> config.hitboxFaceColor = value
        ));
        
        hitbox.addEntry(entryBuilder.startFloatField(
            Text.literal("Line Width"),
            config.hitboxLineWidth
        )
        .setDefaultValue(2.0f)
        .setMin(0.5f)
        .setMax(10.0f)
        .setTooltip(Text.literal("Thickness of hitbox lines in pixels"))
        .setSaveConsumer(value -> config.hitboxLineWidth = value)
        .build());
        
        hitbox.addEntry(entryBuilder.startEnumSelector(
            Text.literal("Target"),
            ModConfig.HitboxTarget.class,
            config.hitboxTarget
        )
        .setDefaultValue(ModConfig.HitboxTarget.BOTH)
        .setTooltip(Text.literal("Which entities to render hitboxes for"))
        .setSaveConsumer(value -> config.hitboxTarget = value)
        .build());
        
        // === REACH DISPLAY SYSTEM ===
        // DISABLED - Feature moved to _disabled_features/reach-display/
        
        return builder.build();
    }
}
