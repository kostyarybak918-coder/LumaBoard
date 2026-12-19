package ru.lumaboard.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.lumaboard.LumaBoard;

public class PlayerListener implements Listener {
    private final LumaBoard plugin;

    public PlayerListener(LumaBoard plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            plugin.getBoardManager().update(event.getPlayer());
            plugin.getTabManager().update(event.getPlayer());
            plugin.getBossBarManager().refresh(event.getPlayer());
            plugin.sendStartupNotice(event.getPlayer());
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getBossBarManager().remove(event.getPlayer());
        plugin.getChatInput().remove(event.getPlayer());
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        String path = plugin.getChatInput().getPath(event.getPlayer());
        if (path == null) return;
        event.setCancelled(true);
        String message = event.getMessage();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            Player player = event.getPlayer();
            plugin.getChatInput().remove(player);
            if (message.equalsIgnoreCase("cancel")) {
                player.sendMessage("§cИзменение отменено.");
                plugin.getMenuManager().openMain(player);
                return;
            }
            if (message.length() > 160) {
                player.sendMessage("§cСлишком длинный текст. Максимум 160 символов.");
                return;
            }
            plugin.getSettings().set(path, message);
            plugin.reloadPlugin();
            player.sendMessage("§aСохранено: §f" + path);
            if (path.startsWith("links.")) plugin.getMenuManager().openLinks(player);
        });
    }
}
