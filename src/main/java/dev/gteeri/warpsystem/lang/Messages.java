package dev.gteeri.warpsystem.lang;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Messages {

    private final Map<String, String> messages = new HashMap<>();

    public void load(File file) {
        messages.clear();
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (String key : config.getKeys(false)) {
            messages.put(key, config.getString(key, ""));
        }
    }

    public String get(String key) {
        return messages.getOrDefault(key, key);
    }

    public String formatted(String key, String... placeholders) {
        String msg = get("prefix") + get(key);
        for (int i = 0; i < placeholders.length - 1; i += 2) {
            msg = msg.replace(placeholders[i], placeholders[i + 1]);
        }
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
