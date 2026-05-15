package dev.gteeri.warpsystem.storage;

import dev.gteeri.warpsystem.WarpSystem;
import dev.gteeri.warpsystem.models.Warp;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class WarpStorage {

    private final WarpSystem plugin;
    private final File file;
    private final Map<String, Warp> warps = new LinkedHashMap<>();

    public WarpStorage(WarpSystem plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "warps.yml");
    }

    public void load() {
        warps.clear();
        if (!file.exists()) return;

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (String name : config.getKeys(false)) {
            String world = config.getString(name + ".world", "world");
            double x = config.getDouble(name + ".x");
            double y = config.getDouble(name + ".y");
            double z = config.getDouble(name + ".z");
            float yaw = (float) config.getDouble(name + ".yaw");
            float pitch = (float) config.getDouble(name + ".pitch");
            Material icon = Material.matchMaterial(config.getString(name + ".icon", "ENDER_PEARL"));
            if (icon == null) icon = Material.ENDER_PEARL;
            UUID creator = UUID.fromString(config.getString(name + ".creator", UUID.randomUUID().toString()));

            warps.put(name.toLowerCase(), new Warp(name, world, x, y, z, yaw, pitch, icon, creator));
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (Warp warp : warps.values()) {
            String path = warp.getName();
            config.set(path + ".world", warp.getWorld());
            config.set(path + ".x", warp.getX());
            config.set(path + ".y", warp.getY());
            config.set(path + ".z", warp.getZ());
            config.set(path + ".yaw", warp.getYaw());
            config.set(path + ".pitch", warp.getPitch());
            config.set(path + ".icon", warp.getIcon().name());
            config.set(path + ".creator", warp.getCreator().toString());
        }
        try { config.save(file); }
        catch (IOException e) { plugin.getLogger().severe("Failed to save warps: " + e.getMessage()); }
    }

    public void addWarp(Warp warp) {
        warps.put(warp.getName().toLowerCase(), warp);
        save();
    }

    public void removeWarp(String name) {
        warps.remove(name.toLowerCase());
        save();
    }

    public Warp getWarp(String name) {
        return warps.get(name.toLowerCase());
    }

    public boolean exists(String name) {
        return warps.containsKey(name.toLowerCase());
    }

    public Collection<Warp> getWarps() {
        return warps.values();
    }

    public Set<String> getWarpNames() {
        return warps.keySet();
    }
}
