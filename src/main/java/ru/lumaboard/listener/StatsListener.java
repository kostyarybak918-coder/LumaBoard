package ru.lumaboard.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import ru.lumaboard.LumaBoard;

public class StatsListener implements Listener {
    private final LumaBoard plugin;

    public StatsListener(LumaBoard plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        plugin.getStatsManager().addDeath(victim);
        Player killer = victim.getKiller();
        if (killer != null && !killer.getUniqueId().equals(victim.getUniqueId())) {
            plugin.getStatsManager().addKill(killer);
        }
    }
}
