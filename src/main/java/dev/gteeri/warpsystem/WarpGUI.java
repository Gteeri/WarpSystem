package dev.gteeri.warpsystem;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class WarpGUI implements Listener {

    private final WarpSystem plugin;

    public WarpGUI(WarpSystem plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        var warps = new ArrayList<>(plugin.getWarpStorage().getWarps());
        if (warps.isEmpty()) {
            player.sendMessage(legacy(plugin.getMessages().get("warp-list-empty")));
            return;
        }

        int size = Math.min(54, ((warps.size() - 1) / 9 + 1) * 9);
        Inventory inv = Bukkit.createInventory(null, size, legacy(plugin.getMessages().get("gui-title")));

        for (int i = 0; i < warps.size() && i < 54; i++) {
            Warp warp = warps.get(i);
            ItemStack item = new ItemStack(warp.getIcon());
            ItemMeta meta = item.getItemMeta();
            meta.displayName(legacy("§e" + warp.getName()));
            List<Component> lore = new ArrayList<>();
            lore.add(legacy("§7World: §f" + warp.getWorld()));
            lore.add(legacy("§7X: §f" + (int) warp.getX() + " §7Y: §f" + (int) warp.getY() + " §7Z: §f" + (int) warp.getZ()));
            lore.add(legacy("§7Creator: §f" + warp.getCreator()));
            lore.add(Component.empty());
            lore.add(legacy("§aClick to teleport"));
            meta.lore(lore);
            item.setItemMeta(meta);
            inv.setItem(i, item);
        }

        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Component title = event.getView().title();
        Component guiTitle = legacy(plugin.getMessages().get("gui-title"));
        if (!title.equals(guiTitle)) return;

        event.setCancelled(true);
        ItemStack item = event.getCurrentItem();
        if (item == null || !item.hasItemMeta()) return;

        Component displayName = item.getItemMeta().displayName();
        if (displayName == null) return;

        String name = LegacyComponentSerializer.legacySection().serialize(displayName).replace("§e", "");
        player.closeInventory();
        player.performCommand("warp " + name);
    }

    private Component legacy(String text) {
        return LegacyComponentSerializer.legacySection().deserialize(text);
    }
}
