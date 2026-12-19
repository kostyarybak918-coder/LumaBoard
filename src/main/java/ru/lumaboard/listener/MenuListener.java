package ru.lumaboard.listener;

import org.bukkit.Material;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import ru.lumaboard.LumaBoard;
import ru.lumaboard.manager.MenuManager;
import ru.lumaboard.util.TextUtil;

public class MenuListener implements Listener {
    private final LumaBoard plugin;

    public MenuListener(LumaBoard plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        if (!title.startsWith("§8LumaBoard")) return;
        event.setCancelled(true);
        if (!player.hasPermission("lumaboard.admin")) {
            player.sendMessage("§cУ тебя нет прав для управления LumaBoard.");
            player.closeInventory();
            return;
        }
        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) return;
        int slot = event.getRawSlot();
        if (slot >= event.getView().getTopInventory().getSize()) return;

        if (title.equals(MenuManager.MAIN_TITLE)) {
            if (slot == 10) plugin.getMenuManager().openDisplay(player);
            else if (slot == 12) {
                player.closeInventory();
                player.sendMessage("§bLumaBoard §7• §fНапиши в чат новый заголовок Scoreboard.");
                player.sendMessage("§7Для отмены напиши §ccancel§7. Цвета: &b, &a, &c и т.д.");
                plugin.getChatInput().request(player, "scoreboard.title");
            } else if (slot == 14) plugin.getMenuManager().openLinks(player);
            else if (slot == 16) {
                plugin.reloadPlugin();
                player.sendMessage("§aLumaBoard: конфигурация перезагружена.");
                player.closeInventory();
            } else if (slot == 22) player.closeInventory();
        } else if (title.equals(MenuManager.DISPLAY_TITLE)) {
            if (slot == 10) toggle(player, "scoreboard.enabled");
            else if (slot == 13) toggle(player, "tab.enabled");
            else if (slot == 16) toggleBossBar(player);
            else if (slot == 22) plugin.getMenuManager().openMain(player);
        } else if (title.equals("§8LumaBoard §7• §bСсылки")) {
            String path = null;
            if (slot == 10) path = "links.website";
            else if (slot == 11) path = "links.donations";
            else if (slot == 12) path = "links.vk";
            else if (slot == 13) path = "links.telegram";
            else if (slot == 14) path = "links.discord";
            if (path != null) {
                player.closeInventory();
                player.sendMessage("§bLumaBoard §7• §fВведи новую ссылку в чат или cancel для отмены.");
                plugin.getChatInput().request(player, path);
            } else if (slot == 22) plugin.getMenuManager().openMain(player);
        }
    }

    private void toggle(Player player, String path) {
        boolean next = !plugin.getSettings().getBoolean(path, true);
        plugin.getSettings().set(path, next);
        plugin.reloadPlugin();
        player.sendMessage("§aНастройка сохранена: " + path + " = " + next);
        plugin.getMenuManager().openDisplay(player);
    }

    private void toggleBossBar(Player player) {
        boolean next = !plugin.getSettings().getBoolean("bossbar.enabled", false);
        plugin.getSettings().set("bossbar.enabled", next);
        plugin.getBossBarManager().refresh(player);
        player.sendMessage("§aBossBar: " + (next ? "включён" : "выключен"));
        plugin.getMenuManager().openDisplay(player);
    }
}
