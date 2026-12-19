package ru.lumaboard.manager;

import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import ru.lumaboard.LumaBoard;
import ru.lumaboard.util.TextUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BossBarManager {
    private final LumaBoard plugin;
    private final Map<UUID, BossBar> bars = new HashMap<>();

    public BossBarManager(LumaBoard plugin) {
        this.plugin = plugin;
    }

    public void refresh(Player player) {
        remove(player);
        update(player);
    }

    public void update(Player player) {
        if (!plugin.getSettings().getBoolean("bossbar.enabled", false)) {
            remove(player);
            return;
        }
        String text = TextUtil.format(plugin, player,
                plugin.getSettings().getString("bossbar.text", "&bLUMA NETWORK"));
        BossBar bar = bars.get(player.getUniqueId());
        if (bar == null) {
            bar = Bukkit.createBossBar(text, BarColor.BLUE, BarStyle.SOLID);
            bar.addPlayer(player);
            bar.setVisible(true);
            bars.put(player.getUniqueId(), bar);
        } else if (!text.equals(bar.getTitle())) {
            bar.setTitle(text);
        }
    }

    public void remove(Player player) {
        BossBar bar = bars.remove(player.getUniqueId());
        if (bar != null) {
            bar.removeAll();
            bar.setVisible(false);
        }
    }

    public void clearAll() {
        for (BossBar bar : bars.values()) bar.removeAll();
        bars.clear();
    }
}
