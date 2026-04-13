package com.lumamc.customitemhighlighter.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "custom-item-highlighter")
public class CustomItemHighlighterConfig implements ConfigData {

    @ConfigEntry.Gui.Tooltip
    public boolean enabled = true;

    @ConfigEntry.Gui.Tooltip
    public int highlightColor = 0x00FFEE00;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
    public int borderAlpha = 38;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 16)
    public int borderThickness = 2;

    @ConfigEntry.Gui.Tooltip
    public boolean detectByCustomName = true;

    @ConfigEntry.Gui.Tooltip
    public boolean detectByCustomData = true;

    @ConfigEntry.Gui.Tooltip
    public boolean loreColorHighlight = false;

    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 100, max = 10000)
    public int colorCycleMs = 1000;
}
