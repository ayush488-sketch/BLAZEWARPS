package com.ayush.blazewarps;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class WarpCommands implements CommandExecutor, TabCompleter {

    private final BlazeWarps plugin;
    private final WarpManager warpManager;
    private final WarpGUI warpGUI;

    public WarpCommands(BlazeWarps plugin, WarpManager warpManager, WarpGUI warpGUI) {
        this.plugin = plugin;
        this.warpManager = warpManager;
        this.warpGUI = warpGUI;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmd = command.getName().toLowerCase(Locale.ROOT);

        if (cmd.equals("warps")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(plugin.color("&cOnly players can use /warps."));
                return true;
            }
            if (args.length == 0) {
                warpGUI.openWarpsMenu(player);
                return true;
            }
            WarpManager.WarpData warp = warpManager.getWarp(args[0]);
            if (warp == null) {
                player.sendMessage(plugin.msg("warp-not-found").replace("%warp%", args[0]));
                return true;
            }
            warpManager.teleportPlayer(player, warp);
            return true;
        }

        if (cmd.equals("blazewarps")) {
            if (!sender.hasPermission("blazewarps.admin") && !sender.isOp()) {
                sender.sendMessage(plugin.msg("no-permission"));
                return true;
            }

            if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
                sender.sendMessage(plugin.color("&6&l=== BLAZEWARPS ADMIN HELP ==="));
                sender.sendMessage(plugin.color("&e/warps &7- Open the 2D warps menu"));
                sender.sendMessage(plugin.color("&e/warps <name> &7- Teleport directly to a warp"));
                sender.sendMessage(plugin.color("&e/blazewarps addwarp <name> icon:<MATERIAL> <slot> &7- Add warp at your feet"));
                sender.sendMessage(plugin.color("&e/blazewarps deletewarp <name> &7- Delete a warp"));
                sender.sendMessage(plugin.color("&e/blazewarps reload &7- Reload config.yml"));
                sender.sendMessage(plugin.color("&dTip: &7Right-Click any warp inside &e/warps &7GUI to set its standing block location!"));
                return true;
            }

            if (args[0].equalsIgnoreCase("reload")) {
                plugin.reloadConfig();
                warpManager.loadWarps();
                sender.sendMessage(plugin.msg("reloaded"));
                return true;
            }

            if (args[0].equalsIgnoreCase("addwarp")) {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(plugin.color("&cOnly players can add warps at their standing block."));
                    return true;
                }
                if (args.length < 4) {
                    player.sendMessage(plugin.color("&cUsage: /blazewarps addwarp <warpname> icon:<MATERIAL> <slot>"));
                    return true;
                }
                String warpName = args[1];
                String iconArg = args[2];
                if (iconArg.toLowerCase(Locale.ROOT).startsWith("icon:")) {
                    iconArg = iconArg.substring(5);
                }
                Material icon = Material.matchMaterial(iconArg.toUpperCase(Locale.ROOT));
                if (icon == null || !icon.isItem()) {
                    player.sendMessage(plugin.color("&cInvalid material: &e" + iconArg));
                    return true;
                }

                int slot;
                try {
                    slot = Integer.parseInt(args[3]);
                } catch (NumberFormatException e) {
                    player.sendMessage(plugin.color("&cSlot must be a valid number (0-26)."));
                    return true;
                }

                warpManager.addWarp(warpName, icon, slot, player.getLocation());
                player.sendMessage(plugin.msg("warp-added")
                        .replace("%warp%", warpName.toUpperCase(Locale.ROOT))
                        .replace("%slot%", String.valueOf(slot))
                        .replace("%icon%", icon.name()));
                return true;
            }

            if (args[0].equalsIgnoreCase("deletewarp")) {
                if (args.length < 2) {
                    sender.sendMessage(plugin.color("&cUsage: /blazewarps deletewarp <warpname>"));
                    return true;
                }
                if (warpManager.deleteWarp(args[1])) {
                    sender.sendMessage(plugin.msg("warp-deleted").replace("%warp%", args[1].toUpperCase(Locale.ROOT)));
                } else {
                    sender.sendMessage(plugin.msg("warp-not-found").replace("%warp%", args[1]));
                }
                return true;
            }
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        String cmd = command.getName().toLowerCase(Locale.ROOT);

        if (cmd.equals("warps") && args.length == 1) {
            for (String key : warpManager.getWarps().keySet()) {
                if (key.startsWith(args[0].toLowerCase(Locale.ROOT))) {
                    completions.add(key);
                }
            }
        } else if (cmd.equals("blazewarps")) {
            if (!sender.hasPermission("blazewarps.admin") && !sender.isOp()) {
                return completions;
            }
            if (args.length == 1) {
                for (String sub : Arrays.asList("help", "reload", "addwarp", "deletewarp")) {
                    if (sub.startsWith(args[0].toLowerCase(Locale.ROOT))) {
                        completions.add(sub);
                    }
                }
            } else if (args.length == 2 && args[0].equalsIgnoreCase("deletewarp")) {
                for (String key : warpManager.getWarps().keySet()) {
                    if (key.startsWith(args[1].toLowerCase(Locale.ROOT))) {
                        completions.add(key);
                    }
                }
            } else if (args.length == 3 && args[0].equalsIgnoreCase("addwarp")) {
                completions.add("icon:RED_SHULKER_BOX");
            }
        }

        return completions;
    }
                  }
                  
