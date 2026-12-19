package ru.lumaboard.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.lumaboard.LumaBoard;

public final class TextUtil {
    private TextUtil() {}

    public static String format(LumaBoard plugin, Player player, String input) {
        String text = input == null ? "" : input;
        int ping = 0;
        try {
            ping = player.getPing();
        } catch (Throwable ignored) {}

        String clanPlaceholder = plugin.getSettings().getString("integrations.clan-placeholder", "");
        text = text.replace("%player%", player.getName())
                .replace("%rank%", "%luckperms_prefix%")
                .replace("%clan%", clanPlaceholder.isEmpty() ? "Нет" : clanPlaceholder)
                .replace("%world%", player.getWorld().getName())
                .replace("%x%", String.valueOf(player.getLocation().getBlockX()))
                .replace("%y%", String.valueOf(player.getLocation().getBlockY()))
                .replace("%z%", String.valueOf(player.getLocation().getBlockZ()))
                .replace("%health%", String.valueOf((int) Math.ceil(player.getHealth())))
                .replace("%level%", String.valueOf(player.getLevel()))
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("%max_players%", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("%ping%", String.valueOf(Math.max(0, ping)))
                .replace("%kills%", String.valueOf(plugin.getStatsManager().getKills(player)))
                .replace("%deaths%", String.valueOf(plugin.getStatsManager().getDeaths(player)))
                .replace("%kdr%", plugin.getStatsManager().getKdr(player))
                .replace("%website%", plugin.getSettings().getString("links.website", ""))
                .replace("%donations%", plugin.getSettings().getString("links.donations", ""))
                .replace("%vk%", plugin.getSettings().getString("links.vk", ""))
                .replace("%telegram%", plugin.getSettings().getString("links.telegram", ""))
                .replace("%discord%", plugin.getSettings().getString("links.discord", ""));

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                Class<?> papi = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
                text = (String) papi.getMethod("setPlaceholders", Player.class, String.class)
                        .invoke(null, player, text);
            } catch (Throwable ignored) {}
        }
        return plugin.getSettings().color(text);
    }
}
