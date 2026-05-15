package dev.gteeri.warpsystem.gui;

import dev.gteeri.warpsystem.WarpSystem;
import dev.gteeri.warpsystem.models.Warp;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class WarpGUI implements Listener {

    private final WarpSystem plugin;

    public WarpGUI(WarpSystem plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void open(Player player) {
        String title = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("gui-title", "&8Warps"));
        int rows = plugin.getConfig().getInt("gui-rows", 6);
        Inventory gui = Bukkit.createInventory(null, rows * 9, title);

        int slot = 0;
        for (Warp warp : plugin.getStorage().getWarps()) {
            if (slot >= rows * 9) break;

            ItemStack item = new ItemStack(warp.getIcon());
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ChatColor.GREEN + warp.getName());
                meta.setLore(List.of(
                        ChatColor.GRAY + "World: " + warp.getWorld(),
                        ChatColor.GRAY + String.format("%.0f, %.0f, %.0f", warp.getX(), warp.getY(), warp.getZ()),
                        "",
                        ChatColor.YELLOW + "Click to teleport"
                ));
                item.setItemMeta(meta);
            }
            gui.setItem(slot++, item);
        }

        player.openInventory(gui);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        String title = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("gui-title", "&8Warps"));
        if (!event.getView().getTitle().equals(title)) return;

        event.setCancelled(true);
        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) return;

        Player player = (Player) event.getWhoClicked();
        String warpName = ChatColor.stripColor(event.getCurrentItem().getItemMeta().getDisplayName());

        Warp warp = plugin.getStorage().getWarp(warpName);
        if (warp != null) {
            player.closeInventory();
            player.teleport(warp.getLocation());
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    plugin.getMessages().get("prefix") + "&aTeleported to &f" + warpName));
        }
    }
}
