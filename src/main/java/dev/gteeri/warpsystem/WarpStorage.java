package dev.gteeri.warpsystem;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class WarpStorage {

    private final File file;
    private final Map<String, Warp> warps = new HashMap<>();

    public WarpStorage(File dataFolder) {
        this.file = new File(dataFolder, "warps.yml");
        load();
    }

    public void load() {
        warps.clear();
        if (!file.exists()) return;

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = config.getConfigurationSection("warps");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            ConfigurationSection ws = section.getConfigurationSection(key);
            if (ws == null) continue;

            Material icon = Material.ENDER_PEARL;
            try {
                icon = Material.valueOf(ws.getString("icon", "ENDER_PEARL"));
            } catch (IllegalArgumentException ignored) {}

            Warp warp = new Warp(
                    key,
                    ws.getString("world", "world"),
                    ws.getDouble("x"),
                    ws.getDouble("y"),
                    ws.getDouble("z"),
                    (float) ws.getDouble("yaw"),
                    (float) ws.getDouble("pitch"),
                    icon,
                    ws.getString("creator", "Unknown")
            );
            warps.put(key.toLowerCase(), warp);
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (Warp warp : warps.values()) {
            String path = "warps." + warp.getName();
            config.set(path + ".world", warp.getWorld());
            config.set(path + ".x", warp.getX());
            config.set(path + ".y", warp.getY());
            config.set(path + ".z", warp.getZ());
            config.set(path + ".yaw", warp.getYaw());
            config.set(path + ".pitch", warp.getPitch());
            config.set(path + ".icon", warp.getIcon().name());
            config.set(path + ".creator", warp.getCreator());
        }
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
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

    public Collection<Warp> getWarps() {
        return warps.values();
    }

    public boolean exists(String name) {
        return warps.containsKey(name.toLowerCase());
    }
}
