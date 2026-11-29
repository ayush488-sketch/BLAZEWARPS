package com.ayush.blazewarps;

import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

public class BlazeWarps extends JavaPlugin {

    private WarpManager warpManager;
    private WarpGUI warpGUI;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.warpManager = new WarpManager(this);
        this.warpGUI = new WarpGUI(this, warpManager);

        WarpCommands commands = new WarpCommands(this, warpManager, warpGUI);

        if (getCommand("blazewarps") != null) {
            getCommand("blazewarps").setExecutor(commands);
            getCommand("blazewarps").setTabCompleter(commands);
        }
        if (getCommand("warps") != null) {
            getCommand("warps").setExecutor(commands);
            getCommand("warps").setTabCompleter(commands);
        }

        getServer().getPluginManager().registerEvents(warpGUI, this);
        getLogger().info("BLAZEWARPS enabled successfully!");
    }

    @Override
    public void onDisable() {
        getLogger().info("BLAZEWARPS disabled.");
    }

    public String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    public String msg(String key) {
        String prefix = getConfig().getString("messages.prefix", "&6&l[BLAZEWARPS] &r");
        String body = getConfig().getString("messages." + key, "");
        return color(prefix + body);
    }
  }
