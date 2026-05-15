package dev.gteeri.warpsystem;

import dev.gteeri.warpsystem.commands.WarpCommand;
import dev.gteeri.warpsystem.lang.Messages;
import dev.gteeri.warpsystem.storage.WarpStorage;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class WarpSystem extends JavaPlugin {

    private static WarpSystem instance;
    private WarpStorage storage;
    private Messages messages;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        saveResource("lang/en.yml", false);
        saveResource("lang/ru.yml", false);

        messages = new Messages();
        loadMessages();

        storage = new WarpStorage(this);
        storage.load();

        WarpCommand cmd = new WarpCommand(this);
        getCommand("warp").setExecutor(cmd);
        getCommand("warp").setTabCompleter(cmd);
        getCommand("warps").setExecutor(cmd);
        getCommand("setwarp").setExecutor(cmd);
        getCommand("setwarp").setTabCompleter(cmd);
        getCommand("delwarp").setExecutor(cmd);
        getCommand("delwarp").setTabCompleter(cmd);

        getLogger().info("WarpSystem enabled. Loaded " + storage.getWarps().size() + " warps.");
    }

    @Override
    public void onDisable() {
        if (storage != null) storage.save();
    }

    public void reload() {
        reloadConfig();
        loadMessages();
        storage.load();
    }

    private void loadMessages() {
        String lang = getConfig().getString("language", "en");
        File langFile = new File(getDataFolder(), "lang/" + lang + ".yml");
        if (!langFile.exists()) langFile = new File(getDataFolder(), "lang/en.yml");
        messages.load(langFile);
    }

    public static WarpSystem getInstance() { return instance; }
    public WarpStorage getStorage() { return storage; }
    public Messages getMessages() { return messages; }
}
