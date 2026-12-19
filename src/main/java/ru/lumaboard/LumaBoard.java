package ru.lumaboard;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.lumaboard.command.LBCommand;
import ru.lumaboard.listener.MenuListener;
import ru.lumaboard.listener.PlayerListener;
import ru.lumaboard.listener.StatsListener;
import ru.lumaboard.manager.BoardManager;
import ru.lumaboard.manager.BossBarManager;
import ru.lumaboard.manager.ChatInputManager;
import ru.lumaboard.manager.MenuManager;
import ru.lumaboard.manager.StatsManager;
import ru.lumaboard.manager.TabManager;

public final class LumaBoard extends JavaPlugin {
    private Settings settings;
    private BoardManager boardManager;
    private TabManager tabManager;
    private MenuManager menuManager;
    private ChatInputManager chatInput;
    private BossBarManager bossBarManager;
    private StatsManager statsManager;
    private boolean startupNoticeSent;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        settings = new Settings(this);
        boardManager = new BoardManager(this);
        tabManager = new TabManager(this);
        menuManager = new MenuManager(this);
        chatInput = new ChatInputManager();
        bossBarManager = new BossBarManager(this);
        statsManager = new StatsManager(this);

        getCommand("lb").setExecutor(new LBCommand(this));
        getCommand("links").setExecutor(new LBCommand(this));
        Bukkit.getPluginManager().registerEvents(new MenuListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);
        Bukkit.getPluginManager().registerEvents(new StatsListener(this), this);

        long period = Math.max(1L, settings.getInt("scoreboard.refresh-ticks", 1));
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                boardManager.update(player);
                tabManager.update(player);
                bossBarManager.update(player);
            }
        }, 1L, period);

        for (Player player : Bukkit.getOnlinePlayers()) {
            boardManager.update(player);
            tabManager.update(player);
            bossBarManager.update(player);
            sendStartupNotice(player);
        }
        getLogger().info("LumaBoard v" + getDescription().getVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        if (statsManager != null) statsManager.save();
        if (boardManager != null) boardManager.clearAll();
        if (tabManager != null) tabManager.clearAll();
        if (bossBarManager != null) bossBarManager.clearAll();
    }

    public void sendStartupNotice(Player player) {
        if (startupNoticeSent || !player.hasPermission("lumaboard.admin")) return;
        startupNoticeSent = true;
        player.sendMessage("§8§m--------------------------------");
        player.sendMessage("§b§lLumaBoard §fv" + getDescription().getVersion());
        player.sendMessage("§aПлагин успешно запущен.");
        player.sendMessage("§7Версия LumaBoard 1.0.");
        player.sendMessage("§7Настройки: §f/lb menu §7| Ссылки: §f/links");
        player.sendMessage("§8§m--------------------------------");
    }

    public void reloadPlugin() {
        reloadConfig();
        settings.reload();
        for (Player player : Bukkit.getOnlinePlayers()) {
            boardManager.update(player);
            tabManager.update(player);
            bossBarManager.update(player);
        }
    }

    public Settings getSettings() { return settings; }
    public BoardManager getBoardManager() { return boardManager; }
    public TabManager getTabManager() { return tabManager; }
    public MenuManager getMenuManager() { return menuManager; }
    public ChatInputManager getChatInput() { return chatInput; }
    public BossBarManager getBossBarManager() { return bossBarManager; }
    public StatsManager getStatsManager() { return statsManager; }
}
