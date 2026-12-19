package ru.lumaboard.manager;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChatInputManager {
    private final Map<UUID, String> waiting = new HashMap<>();

    public void request(Player player, String path) {
        waiting.put(player.getUniqueId(), path);
    }

    public String getPath(Player player) {
        return waiting.get(player.getUniqueId());
    }

    public void remove(Player player) {
        waiting.remove(player.getUniqueId());
    }
}
