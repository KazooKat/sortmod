package com.lumamc.customitemhighlighter.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "custom-item-highlighter")
public class CustomItemHighlighterConfig implements ConfigData {

    public enum OutlineMode {
        RECTANGLE,
        SILHOUETTE
    }

    public enum SharpnessMode {
        SHARP,
        MEDIUM,
        SOFT
    }

    // ── General ──────────────────────────────────────────────────────
    @ConfigEntry.Gui.Tooltip
    public boolean enabled = true;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
    public OutlineMode outlineMode = OutlineMode.RECTANGLE;

    // ── Outline ──────────────────────────────────────────────────────
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 16)
    public int borderThickness = 2;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
    public SharpnessMode outlineSharpness = SharpnessMode.MEDIUM;

    @ConfigEntry.Gui.Tooltip
    public boolean scaleToBlockModel = true;

    @ConfigEntry.Gui.Tooltip
    public boolean clipToSlot = false;

    // ── Color ────────────────────────────────────────────────────────
    @ConfigEntry.Gui.Tooltip
    public int highlightColor = 0x00FFEE00;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
    public int borderAlpha = 38;

    @ConfigEntry.Gui.Tooltip
    public boolean loreColorHighlight = true;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 100, max = 10000)
    public int colorCycleMs = 1000;

    // ── Detection ────────────────────────────────────────────────────
    @ConfigEntry.Gui.Tooltip
    public boolean detectByCustomName = true;

    @ConfigEntry.Gui.Tooltip
    public boolean detectByCustomData = true;
}
