package com.mohgworks.seamlessloading;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

/** A config screen built only from vanilla option widgets. */
public class ConfigScreen extends OptionsSubScreen {
    private static final String P = "seamless_loading_screen.config.";

    public ConfigScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.translatable(P + "title"));
    }

    private static <T> OptionInstance.TooltipSupplier<T> tip(String key) {
        return OptionInstance.cachedConstantTooltip(Component.translatable(P + key + ".description"));
    }

    @Override
    protected void addOptions() {
        Config c = Config.get();
        OptionInstance<Boolean> enabled = OptionInstance.createBoolean(P + "enabled", tip("enabled"), c.enabled, v -> c.enabled = v);
        OptionInstance<Boolean> servers = OptionInstance.createBoolean(P + "servers", tip("servers"), c.servers, v -> c.servers = v);
        OptionInstance<Integer> hold = new OptionInstance<>(P + "time", tip("time"),
                (caption, v) -> Options.genericValueLabel(caption, Component.translatable(P + "seconds", String.format("%.2f", v / 20F))),
                new OptionInstance.IntRange(0, 200, false), c.holdTicks, v -> c.holdTicks = v);
        OptionInstance<Integer> fade = new OptionInstance<>(P + "fade", tip("fade"),
                (caption, v) -> Options.genericValueLabel(caption, Component.translatable(P + "seconds", String.format("%.2f", v / 20F))),
                new OptionInstance.IntRange(1, 100, false), c.fadeTicks, v -> c.fadeTicks = v);
        OptionInstance<Integer> tint = new OptionInstance<>(P + "tintStrength", tip("tintStrength"),
                (caption, v) -> Options.genericValueLabel(caption, Component.literal(v + "%")),
                new OptionInstance.IntRange(0, 100, false), c.tintPercent, v -> c.tintPercent = v);
        OptionInstance<Boolean> archive = OptionInstance.createBoolean(P + "archiveScreenshots", tip("archiveScreenshots"), c.archiveScreenshots, v -> c.archiveScreenshots = v);
        OptionInstance<Boolean> icon = OptionInstance.createBoolean(P + "updateWorldIcon", tip("updateWorldIcon"), c.updateWorldIcon, v -> c.updateWorldIcon = v);
        this.list.addSmall(enabled, servers, hold, fade, tint, archive, icon);
    }

    @Override
    public void removed() {
        Config.save();
    }
}
