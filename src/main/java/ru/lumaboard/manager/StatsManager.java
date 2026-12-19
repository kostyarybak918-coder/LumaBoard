package ru.lumaboard.manager;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import ru.lumaboard.LumaBoard;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class StatsManager {
    private final LumaBoard plugin;
    private final File file;
    private final YamlConfiguration data;

    public StatsManager(LumaBoard plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "stats.yml");
        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException exception) {
                plugin.getLogger().severe("Не удалось создать stats.yml: " + exception.getMessage());
            }
        }
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public void addKill(Player player) {
        add(player.getUniqueId(), "kills");
    }

    public void addDeath(Player player) {
        add(player.getUniqueId(), "deaths");
    }

    private void add(UUID id, String key) {
        String path = id.toString() + "." + key;
        data.set(path, data.getInt(path, 0) + 1);
        save();
    }

    public int getKills(Player player) {
        return data.getInt(player.getUniqueId() + ".kills", 0);
    }

    public int getDeaths(Player player) {
        return data.getInt(player.getUniqueId() + ".deaths", 0);
    }

    public String getKdr(Player player) {
        int deaths = getDeaths(player);
        if (deaths == 0) return String.format(java.util.Locale.US, "%.2f", (double) getKills(player));
        return String.format(java.util.Locale.US, "%.2f", (double) getKills(player) / deaths);
    }

    public void save() {
        try {
            data.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Не удалось сохранить статистику: " + exception.getMessage());
        }
    }
}
