package ru.lumaboard.manager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import ru.lumaboard.LumaBoard;
import ru.lumaboard.util.TextUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Keeps one scoreboard per player and changes only values that actually changed.
 * Recreating the scoreboard on every refresh causes the visible sidebar flicker.
 */
public class BoardManager {
    private final LumaBoard plugin;
    private final Map<UUID, Scoreboard> boards = new HashMap<>();
    private final Map<UUID, String> titles = new HashMap<>();
    private final Map<UUID, String[]> renderedLines = new HashMap<>();

    public BoardManager(LumaBoard plugin) {
        this.plugin = plugin;
    }

    public void update(Player player) {
        if (!plugin.getSettings().getBoolean("scoreboard.enabled", true)) {
            clear(player);
            return;
        }

        UUID id = player.getUniqueId();
        Scoreboard board = boards.get(id);
        if (board == null) {
            board = Bukkit.getScoreboardManager().getNewScoreboard();
            Objective objective = board.registerNewObjective("lumaboard", "dummy");
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
            boards.put(id, board);
            player.setScoreboard(board);
        }

        Objective objective = board.getObjective("lumaboard");
        if (objective == null) {
            board = Bukkit.getScoreboardManager().getNewScoreboard();
            objective = board.registerNewObjective("lumaboard", "dummy");
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
            boards.put(id, board);
            titles.remove(id);
            renderedLines.remove(id);
            player.setScoreboard(board);
        }

        String title = TextUtil.format(plugin, player,
                plugin.getSettings().getString("scoreboard.title", "&b&lLUMA NETWORK"));
        if (!title.equals(titles.get(id))) {
            objective.setDisplayName(title);
            titles.put(id, title);
        }

        List<String> configured = plugin.getSettings().getStringList("scoreboard.lines");
        String[] old = renderedLines.get(id);
        String[] next = new String[Math.min(15, configured.size())];

        for (int i = 0; i < next.length; i++) {
            String value = TextUtil.format(plugin, player, configured.get(i));
            next[i] = value;

            String entry = ChatColor.values()[i].toString() + ChatColor.RESET;
            String teamName = "lb" + i;
            Team team = board.getTeam(teamName);
            if (team == null) team = board.registerNewTeam(teamName);
            // Keep the score column a consistent neutral color instead of rainbow digits.
            team.setColor(ChatColor.WHITE);
            if (!team.hasEntry(entry)) team.addEntry(entry);

            String prefix = value;
            String suffix = "";
            if (prefix.length() > 64) {
                prefix = prefix.substring(0, 64);
                suffix = value.substring(64, Math.min(value.length(), 128));
            }
            if (!prefix.equals(team.getPrefix())) team.setPrefix(prefix);
            if (!suffix.equals(team.getSuffix())) team.setSuffix(suffix);

            int score = next.length - i;
            if (objective.getScore(entry).getScore() != score) {
                objective.getScore(entry).setScore(score);
            }
        }

        // Hide entries left over after a config edit without replacing the player's board.
        if (old != null && old.length > next.length) {
            for (int i = next.length; i < old.length; i++) {
                String entry = ChatColor.values()[i].toString() + ChatColor.RESET;
                Team team = board.getTeam("lb" + i);
                if (team != null) team.removeEntry(entry);
                if (objective.getScoreboard().getEntries().contains(entry)) {
                    objective.getScoreboard().resetScores(entry);
                }
            }
        }
        renderedLines.put(id, next);
        if (player.getScoreboard() != board) player.setScoreboard(board);
    }

    public void clear(Player player) {
        UUID id = player.getUniqueId();
        boards.remove(id);
        titles.remove(id);
        renderedLines.remove(id);
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    public void clearAll() {
        for (Player player : Bukkit.getOnlinePlayers()) clear(player);
    }
}
