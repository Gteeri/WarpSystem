package dev.gteeri.warpsystem.commands;

import dev.gteeri.warpsystem.WarpSystem;
import dev.gteeri.warpsystem.gui.WarpGUI;
import dev.gteeri.warpsystem.lang.Messages;
import dev.gteeri.warpsystem.models.Warp;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class WarpCommand implements CommandExecutor, TabCompleter {

    private final WarpSystem plugin;
    private final WarpGUI gui;

    public WarpCommand(WarpSystem plugin) {
        this.plugin = plugin;
        this.gui = new WarpGUI(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Messages msg = plugin.getMessages();

        switch (command.getName().toLowerCase()) {
            case "warps" -> {
                if (!(sender instanceof Player player)) return true;
                if (plugin.getStorage().getWarps().isEmpty()) {
                    player.sendMessage(msg.formatted("warp-list-empty"));
                    return true;
                }
                gui.open(player);
            }
            case "warp" -> {
                if (!(sender instanceof Player player)) return true;
                if (args.length == 0) {
                    gui.open(player);
                    return true;
                }
                if (args[0].equalsIgnoreCase("reload") && player.hasPermission("warpsystem.admin")) {
                    plugin.reload();
                    player.sendMessage(msg.formatted("reload-success"));
                    return true;
                }
                Warp warp = plugin.getStorage().getWarp(args[0]);
                if (warp == null) {
                    player.sendMessage(msg.formatted("warp-not-found", "{name}", args[0]));
                    return true;
                }
                player.teleport(warp.getLocation());
                player.sendMessage(msg.formatted("prefix") + "&aTeleported to &f" + warp.getName());
            }
            case "setwarp" -> {
                if (!(sender instanceof Player player)) return true;
                if (!player.hasPermission("warpsystem.admin")) {
                    player.sendMessage(msg.formatted("no-permission"));
                    return true;
                }
                if (args.length == 0) {
                    player.sendMessage("§cUsage: /setwarp <name> [icon]");
                    return true;
                }
                if (plugin.getStorage().exists(args[0])) {
                    player.sendMessage(msg.formatted("warp-exists", "{name}", args[0]));
                    return true;
                }
                Material icon = Material.ENDER_PEARL;
                if (args.length > 1) {
                    Material parsed = Material.matchMaterial(args[1].toUpperCase());
                    if (parsed != null) icon = parsed;
                }
                Warp warp = new Warp(args[0], player.getLocation(), icon, player.getUniqueId());
                plugin.getStorage().addWarp(warp);
                player.sendMessage(msg.formatted("warp-set", "{name}", args[0]));
            }
            case "delwarp" -> {
                if (!(sender instanceof Player player)) return true;
                if (!player.hasPermission("warpsystem.admin")) {
                    player.sendMessage(msg.formatted("no-permission"));
                    return true;
                }
                if (args.length == 0) {
                    player.sendMessage("§cUsage: /delwarp <name>");
                    return true;
                }
                if (!plugin.getStorage().exists(args[0])) {
                    player.sendMessage(msg.formatted("warp-not-found", "{name}", args[0]));
                    return true;
                }
                plugin.getStorage().removeWarp(args[0]);
                player.sendMessage(msg.formatted("warp-deleted", "{name}", args[0]));
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (command.getName().equalsIgnoreCase("warp") && args.length == 1) {
            completions.addAll(plugin.getStorage().getWarpNames());
            completions.add("reload");
        } else if (command.getName().equalsIgnoreCase("delwarp") && args.length == 1) {
            completions.addAll(plugin.getStorage().getWarpNames());
        } else if (command.getName().equalsIgnoreCase("setwarp") && args.length == 2) {
            completions.addAll(List.of("ENDER_PEARL", "DIAMOND", "NETHER_STAR", "COMPASS", "BED"));
        }

        String input = args[args.length - 1].toLowerCase();
        return completions.stream().filter(s -> s.toLowerCase().startsWith(input)).toList();
    }
}
