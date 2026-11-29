package com.ayush.blazewarps;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WarpManager {

    private final BlazeWarps plugin;
    private final Map<String, WarpData> warps = new LinkedHashMap<>();

    public WarpManager(BlazeWarps plugin) {
        this.plugin = plugin;
        loadWarps();
    }

    public void loadWarps() {
        warps.clear();
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("warps");
        if (sec == null) return;

        for (String key : sec.getKeys(false)) {
            ConfigurationSection wSec = sec.getConfigurationSection(key);
            if (wSec == null) continue;

            String id = key.toLowerCase(Locale.ROOT);
            String displayName = wSec.getString("display-name", "&e&l" + key.toUpperCase(Locale.ROOT));
            String iconName = wSec.getString("icon", "ENDER_PEARL").toUpperCase(Locale.ROOT);
            Material icon = Material.matchMaterial(iconName);
            if (icon == null || !icon.isItem()) {
                icon = Material.ENDER_PEARL;
            }
            int slot = wSec.getInt("slot", 13);
            List<String> lore = wSec.getStringList("lore");
            boolean locationSet = wSec.getBoolean("location-set", false);

            Location loc = null;
            if (locationSet && wSec.contains("world")) {
                String worldName = wSec.getString("world", "world");
                World world = Bukkit.getWorld(worldName);
                if (world != null) {
                    double x = wSec.getDouble("x");
                    double y = wSec.getDouble("y");
                    double z = wSec.getDouble("z");
                    float yaw = (float) wSec.getDouble("yaw", 0.0);
                    float pitch = (float) wSec.getDouble("pitch", 0.0);
                    loc = new Location(world, x, y, z, yaw, pitch);
                }
            }

            warps.put(id, new WarpData(id, displayName, icon, slot, lore, locationSet && loc != null, loc));
        }
    }

    public Map<String, WarpData> getWarps() {
        return warps;
    }

    public WarpData getWarp(String name) {
        return warps.get(name.toLowerCase(Locale.ROOT));
    }

    public void addWarp(String name, Material icon, int slot, Location loc) {
        String id = name.toLowerCase(Locale.ROOT);
        String path = "warps." + id;

        plugin.getConfig().set(path + ".display-name", "&e&l" + name.toUpperCase(Locale.ROOT));
        plugin.getConfig().set(path + ".icon", icon.name());
        plugin.getConfig().set(path + ".slot", slot);
        List<String> defaultLore = new ArrayList<>();
        defaultLore.add("&7Teleport to &e" + name.toUpperCase(Locale.ROOT) + "&7!");
        defaultLore.add("&eLeft-Click to teleport!");
        plugin.getConfig().set(path + ".lore", defaultLore);

        saveLocationToConfig(id, loc);
        plugin.saveConfig();
        loadWarps();
    }

    public void setWarpLocation(String id, Location loc) {
        saveLocationToConfig(id.toLowerCase(Locale.ROOT), loc);
        plugin.saveConfig();
        loadWarps();
    }

    private void saveLocationToConfig(String id, Location loc) {
        String path = "warps." + id;
        plugin.getConfig().set(path + ".location-set", true);
        plugin.getConfig().set(path + ".world", loc.getWorld().getName());
        plugin.getConfig().set(path + ".x", Math.round(loc.getX() * 100.0) / 100.0);
        plugin.getConfig().set(path + ".y", Math.round(loc.getY() * 100.0) / 100.0);
        plugin.getConfig().set(path + ".z", Math.round(loc.getZ() * 100.0) / 100.0);
        plugin.getConfig().set(path + ".yaw", Math.round(loc.getYaw() * 10.0) / 10.0);
        plugin.getConfig().set(path + ".pitch", Math.round(loc.getPitch() * 10.0) / 10.0);
    }

    public boolean deleteWarp(String name) {
        String id = name.toLowerCase(Locale.ROOT);
        if (!warps.containsKey(id)) {
            return false;
        }
        plugin.getConfig().set("warps." + id, null);
        plugin.saveConfig();
        loadWarps();
        return true;
    }

    public void teleportPlayer(Player player, WarpData warp) {
        if (!warp.locationSet() || warp.location() == null) {
            player.sendMessage(plugin.msg("location-not-set").replace("%warp%", warp.id().toUpperCase(Locale.ROOT)));
            return;
        }
        player.teleport(warp.location());
        player.sendMessage(plugin.msg("teleported").replace("%warp%", warp.id().toUpperCase(Locale.ROOT)));
    }

    public record WarpData(
            String id,
            String displayName,
            Material icon,
            int slot,
            List<String> lore,
            boolean locationSet,
            Location location
    ) {}
              }
                                                       
