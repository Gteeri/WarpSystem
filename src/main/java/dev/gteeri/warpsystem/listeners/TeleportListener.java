package dev.gteeri.warpsystem.listeners;

import dev.gteeri.warpsystem.WarpSystem;
import dev.gteeri.warpsystem.models.Warp;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeleportListener implements Listener {

    private static TeleportListener instance;
    private final WarpSystem plugin;
    private final Map<UUID, BukkitRunnable> pendingTeleports = new HashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public TeleportListener(WarpSystem plugin) {
        this.plugin = plugin;
        instance = this;
    }

    public static TeleportListener getInstance() {
        return instance;
    }

    public void startTeleport(Player player, Warp warp) {
        UUID uuid = player.getUniqueId();
        int cooldown = plugin.getConfig().getInt("cooldown-seconds", 3);

        if (cooldowns.containsKey(uuid)) {
            long remaining = ((cooldowns.get(uuid) + (cooldown * 1000L)) - System.currentTimeMillis()) / 1000;
            if (remaining > 0) {
                player.sendMessage(plugin.getMessages().get("cooldown-active", "seconds", String.valueOf(remaining)));
                return;
            }
        }

        int delay = plugin.getConfig().getInt("teleport-delay", 3);

        if (delay <= 0) {
            teleport(player, warp);
            return;
        }

        player.sendMessage(plugin.getMessages().get("teleporting", "warp", warp.getName(), "seconds", String.valueOf(delay)));

        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                pendingTeleports.remove(uuid);
                teleport(player, warp);
            }
        };

        pendingTeleports.put(uuid, task);
        task.runTaskLater(plugin, delay * 20L);
    }

    private void teleport(Player player, Warp warp) {
        player.teleport(warp.getLocation());
        cooldowns.put(player.getUniqueId(), System.currentTimeMillis());

        if (plugin.getConfig().getBoolean("particles-on-teleport", true)) {
            try {
                Particle particle = Particle.valueOf(plugin.getConfig().getString("particle-type", "PORTAL"));
                player.getWorld().spawnParticle(particle, player.getLocation(), 50, 0.5, 1, 0.5);
            } catch (IllegalArgumentException ignored) {}
        }

        try {
            Sound sound = Sound.valueOf(plugin.getConfig().getString("sound", "ENTITY_ENDERMAN_TELEPORT"));
            player.playSound(player.getLocation(), sound, 1f, 1f);
        } catch (IllegalArgumentException ignored) {}
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("cancel-on-move", true)) return;

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;
        if (from.getBlockX() == to.getBlockX() && from.getBlockY() == to.getBlockY() && from.getBlockZ() == to.getBlockZ()) return;

        UUID uuid = event.getPlayer().getUniqueId();
        BukkitRunnable task = pendingTeleports.remove(uuid);
        if (task != null) {
            task.cancel();
            event.getPlayer().sendMessage(plugin.getMessages().get("teleport-cancelled"));
        }
    }
}
