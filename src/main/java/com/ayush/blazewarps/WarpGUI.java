package com.ayush.blazewarps;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WarpGUI implements Listener {

    private final BlazeWarps plugin;
    private final WarpManager warpManager;

    public WarpGUI(BlazeWarps plugin, WarpManager warpManager) {
        this.plugin = plugin;
        this.warpManager = warpManager;
    }

    public void openWarpsMenu(Player player) {
        int rows = Math.max(1, Math.min(6, plugin.getConfig().getInt("gui.rows", 3)));
        int size = rows * 9;
        String title = plugin.color(plugin.getConfig().getString("gui.title", "&8&lBLAZEWARPS &7- &6Server Warps"));

        Inventory inv = Bukkit.createInventory(null, size, title);

        Material fillerMat = Material.matchMaterial(
                plugin.getConfig().getString("gui.filler-material", "BLACK_STAINED_GLASS_PANE").toUpperCase(Locale.ROOT)
        );
        if (fillerMat == null || !fillerMat.isItem()) {
            fillerMat = Material.BLACK_STAINED_GLASS_PANE;
        }

        ItemStack filler = new ItemStack(fillerMat);
        ItemMeta fillerMeta = filler.getItemMeta();
        if (fillerMeta != null) {
            fillerMeta.setDisplayName(" ");
            filler.setItemMeta(fillerMeta);
        }

        for (int i = 0; i < size; i++) {
            inv.setItem(i, filler);
        }

        boolean isAdmin = player.hasPermission("blazewarps.admin") || player.isOp();

        for (WarpManager.WarpData warp : warpManager.getWarps().values()) {
            int slot = warp.slot();
            if (slot < 0 || slot >= size) continue;

            ItemStack item = new ItemStack(warp.icon());
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(plugin.color(warp.displayName()));
                List<String> lore = new ArrayList<>();
                for (String line : warp.lore()) {
                    lore.add(plugin.color(line));
                }
                if (!warp.locationSet()) {
                    lore.add(plugin.color("&c[Location Not Set]"));
                }
                if (isAdmin) {
                    lore.add(plugin.color("&8&m------------------------"));
                    lore.add(plugin.color("&dAdmin: &fRight-Click to set warp at your standing block"));
                }
                meta.setLore(lore);
                item.setItemMeta(meta);
            }
            inv.setItem(slot, item);
        }

        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = plugin.color(plugin.getConfig().getString("gui.title", "&8&lBLAZEWARPS &7- &6Server Warps"));
        if (!event.getView().getTitle().equals(title)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        int clickedSlot = event.getRawSlot();
        if (clickedSlot < 0 || clickedSlot >= event.getInventory().getSize()) return;

        WarpManager.WarpData matchedWarp = null;
        for (WarpManager.WarpData warp : warpManager.getWarps().values()) {
            if (warp.slot() == clickedSlot) {
                matchedWarp = warp;
                break;
            }
        }

        if (matchedWarp == null) return;

        boolean isAdmin = player.hasPermission("blazewarps.admin") || player.isOp();

        if (isAdmin && (event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.SHIFT_RIGHT)) {
            warpManager.setWarpLocation(matchedWarp.id(), player.getLocation());
            player.sendMessage(plugin.msg("location-updated").replace("%warp%", matchedWarp.id().toUpperCase(Locale.ROOT)));
            openWarpsMenu(player);
            return;
        }

        player.closeInventory();
        warpManager.teleportPlayer(player, matchedWarp);
    }
    }
              
