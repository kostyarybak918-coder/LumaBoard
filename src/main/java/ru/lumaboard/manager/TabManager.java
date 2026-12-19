package ru.lumaboard.manager;

import org.bukkit.entity.Player;
import ru.lumaboard.LumaBoard;
import ru.lumaboard.util.TextUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TabManager {
    private final LumaBoard plugin;
    private final Map<UUID, String> lastHeader = new HashMap<>();
    private final Map<UUID, String> lastFooter = new HashMap<>();

    public TabManager(LumaBoard plugin) {
        this.plugin = plugin;
    }

    public void update(Player player) {
        UUID id = player.getUniqueId();
        if (!plugin.getSettings().getBoolean("tab.enabled", true)) {
            if (lastHeader.containsKey(id) || lastFooter.containsKey(id)) {
                player.setPlayerListHeaderFooter("", "");
                lastHeader.remove(id);
                lastFooter.remove(id);
            }
            return;
        }
        String header = format(plugin.getSettings().getStringList("tab.header"), player);
        String footer = format(plugin.getSettings().getStringList("tab.footer"), player);
        if (!header.equals(lastHeader.get(id)) || !footer.equals(lastFooter.get(id))) {
            player.setPlayerListHeaderFooter(header, footer);
            lastHeader.put(id, header);
            lastFooter.put(id, footer);
        }
    }

    private String format(List<String> lines, Player player) {
        StringBuilder builder = new StringBuilder();
        for (String line : lines) {
            if (builder.length() > 0) builder.append('\n');
            builder.append(TextUtil.format(plugin, player, line));
        }
        return builder.toString();
    }

    public void clearAll() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            player.setPlayerListHeaderFooter("", "");
        }
        lastHeader.clear();
        lastFooter.clear();
    }
}
