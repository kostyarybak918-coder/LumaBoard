package ru.lumaboard.manager;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.lumaboard.LumaBoard;

import java.util.Arrays;

public class MenuManager {
    private final LumaBoard plugin;
    public static final String MAIN_TITLE = "§8LumaBoard §7• §bУправление";
    public static final String DISPLAY_TITLE = "§8LumaBoard §7• §bИнтерфейс";

    public MenuManager(LumaBoard plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, MAIN_TITLE);
        inv.setItem(10, item(Material.PAINTING, "§b§lИнтерфейс", "§7TAB, Scoreboard и BossBar"));
        inv.setItem(12, item(Material.BOOK, "§e§lТексты", "§7Изменить заголовок и строки"));
        inv.setItem(14, item(Material.COMPASS, "§a§lСсылки сервера", "§7Сайт, донат, VK, Telegram, Discord"));
        inv.setItem(16, item(Material.REDSTONE, "§c§lПерезагрузить", "§7Перечитать конфигурацию"));
        inv.setItem(22, item(Material.BARRIER, "§7Закрыть", "§7Закрыть меню"));
        player.openInventory(inv);
    }

    public void openDisplay(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, DISPLAY_TITLE);
        boolean board = plugin.getSettings().getBoolean("scoreboard.enabled", true);
        boolean tab = plugin.getSettings().getBoolean("tab.enabled", true);
        boolean boss = plugin.getSettings().getBoolean("bossbar.enabled", false);
        inv.setItem(10, item(Material.OAK_SIGN, "§bScoreboard: " + state(board), "§7Нажми, чтобы переключить"));
        inv.setItem(13, item(Material.NAME_TAG, "§bTAB: " + state(tab), "§7Нажми, чтобы переключить"));
        inv.setItem(16, item(Material.BLAZE_POWDER, "§bBossBar: " + state(boss), "§7Нажми, чтобы переключить"));
        inv.setItem(22, item(Material.ARROW, "§7Назад", "§7В главное меню"));
        player.openInventory(inv);
    }

    public void openLinks(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8LumaBoard §7• §bСсылки");
        inv.setItem(10, item(Material.PAPER, "§bСайт", plugin.getSettings().getString("links.website", "")));
        inv.setItem(11, item(Material.EMERALD, "§aДонат", plugin.getSettings().getString("links.donations", "")));
        inv.setItem(12, item(Material.BOOK, "§9VK", plugin.getSettings().getString("links.vk", "")));
        inv.setItem(13, item(Material.MAP, "§bTelegram", plugin.getSettings().getString("links.telegram", "")));
        inv.setItem(14, item(Material.NETHER_STAR, "§5Discord", plugin.getSettings().getString("links.discord", "")));
        inv.setItem(22, item(Material.ARROW, "§7Назад", "§7В главное меню"));
        player.openInventory(inv);
    }

    private String state(boolean enabled) {
        return enabled ? "§aВКЛ" : "§cВЫКЛ";
    }

    private ItemStack item(Material material, String name, String... lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lore));
        stack.setItemMeta(meta);
        return stack;
    }
}
