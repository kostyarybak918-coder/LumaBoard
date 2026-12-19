package ru.lumaboard.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.lumaboard.LumaBoard;

public class LBCommand implements CommandExecutor {
    private final LumaBoard plugin;

    public LBCommand(LumaBoard plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("links")) {
            sender.sendMessage("§b§lСсылки сервера");
            sendLink(sender, "Сайт", "links.website");
            sendLink(sender, "Донат", "links.donations");
            sendLink(sender, "VK", "links.vk");
            sendLink(sender, "Telegram", "links.telegram");
            sendLink(sender, "Discord", "links.discord");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("menu")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("Используй команды из консоли: /lb reload или /lb version.");
                return true;
            }
            if (!sender.hasPermission("lumaboard.admin")) {
                sender.sendMessage("§cНедостаточно прав.");
                return true;
            }
            plugin.getMenuManager().openMain((Player) sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("version")) {
            sender.sendMessage("§bLumaBoard §fv" + plugin.getDescription().getVersion());
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("lumaboard.admin")) {
                sender.sendMessage("§cНедостаточно прав.");
                return true;
            }
            plugin.reloadPlugin();
            sender.sendMessage("§aLumaBoard: конфигурация перезагружена.");
            return true;
        }
        if (args[0].equalsIgnoreCase("toggle")) {
            if (!(sender instanceof Player)) return true;
            Player player = (Player) sender;
            if (!player.hasPermission("lumaboard.admin")) return true;
            String type = args.length > 1 ? args[1].toLowerCase() : "";
            String path = type.equals("tab") ? "tab.enabled" : type.equals("scoreboard") ? "scoreboard.enabled" : null;
            if (path == null) {
                player.sendMessage("§eИспользование: /lb toggle <tab|scoreboard>");
                return true;
            }
            plugin.getSettings().set(path, !plugin.getSettings().getBoolean(path, true));
            plugin.reloadPlugin();
            player.sendMessage("§aНастройка переключена.");
            return true;
        }
        sender.sendMessage("§bLumaBoard §7v" + plugin.getDescription().getVersion());
        sender.sendMessage("§f/lb menu §7— открыть меню");
        sender.sendMessage("§f/lb reload §7— перезагрузить настройки");
        sender.sendMessage("§f/lb version §7— версия плагина");
        sender.sendMessage("§f/lb toggle <tab|scoreboard> §7— включить/выключить");
        sender.sendMessage("§f/links §7— ссылки сервера");
        return true;
    }

    private void sendLink(CommandSender sender, String label, String path) {
        String value = plugin.getSettings().getString(path, "");
        if (value != null && !value.trim().isEmpty()) sender.sendMessage("§b" + label + ": §f" + value);
    }
}
