package dev.gteeri.warpsystem;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Messages {

    private final Map<String, String> messages = new HashMap<>();

    public Messages(WarpSystem plugin) {
        String lang = plugin.getConfig().getString("language", "en");
        File langFile = new File(plugin.getDataFolder(), "lang/" + lang + ".yml");

        YamlConfiguration config;
        if (langFile.exists()) {
            config = YamlConfiguration.loadConfiguration(langFile);
        } else {
            InputStream stream = plugin.getResource("lang/" + lang + ".yml");
            if (stream == null) stream = plugin.getResource("lang/en.yml");
            if (stream == null) return;
            config = YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }

        for (String key : config.getKeys(false)) {
            messages.put(key, config.getString(key, ""));
        }
    }

    public String get(String key) {
        String msg = messages.getOrDefault(key, key);
        String prefix = messages.getOrDefault("prefix", "");
        return msg.replace("{prefix}", prefix);
    }

    public String get(String key, String placeholder, String value) {
        return get(key).replace("{" + placeholder + "}", value);
    }
}
