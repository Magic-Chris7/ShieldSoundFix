package com.example.shieldsound;

import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

public final class ShieldSoundPlugin extends JavaPlugin {

    /** bStats 插件编号 */
    private static final int BSTATS_PLUGIN_ID = 36071;

    @Override
    public void onEnable() {
        new Metrics(this, BSTATS_PLUGIN_ID);
        getServer().getPluginManager().registerEvents(new ShieldSoundListener(), this);
        getLogger().info("ShieldSoundFix 已启用 - 仅在盾牌真正格挡时播放音效");
    }
}
