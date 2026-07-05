package com.CabotBoy13010.quest;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public class PlayerQuestData {

    private final QuestPlugin plugin;
    private final UUID playerId;

    private final Map<String, Integer> progress = new HashMap<String, Integer>();
    private final Set<String> completed = new HashSet<String>();
    private final Set<String> active = new HashSet<String>();

    private PlayerQuestData(QuestPlugin plugin, UUID playerId) {
        this.plugin = plugin;
        this.playerId = playerId;
    }

    private static final Map<UUID, PlayerQuestData> CACHE = new HashMap<UUID, PlayerQuestData>();

    public static PlayerQuestData get(QuestPlugin plugin, Player player) {
        UUID id = player.getUniqueId();
        PlayerQuestData data = CACHE.get(id);
        if (data == null) {
            data = new PlayerQuestData(plugin, id);
            data.load();
            CACHE.put(id, data);
        }
        return data;
    }

    public int getProgress(String questId) {
        Integer v = progress.get(questId);
        return v == null ? 0 : v;
    }

    public void addProgress(String questId, int amount) {
        progress.put(questId, getProgress(questId) + amount);
    }

    public boolean isCompleted(String questId) {
        return completed.contains(questId);
    }

    public void markCompleted(String questId) {
        completed.add(questId);
    }

    public boolean isActive(String questId) {
        return active.contains(questId);
    }

    public void activate(String questId) {
        active.add(questId);
    }

    public void deactivate(String questId) {
        active.remove(questId);
    }

    private File getFile() {
        File dir = new File(plugin.getDataFolder(), "playerdata");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, playerId.toString() + ".yml");
    }

    public void load() {
        File file = getFile();
        if (!file.exists()) return;

        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);

        if (yml.contains("progress")) {
            for (String key : yml.getConfigurationSection("progress").getKeys(false)) {
                progress.put(key, yml.getInt("progress." + key));
            }
        }

        completed.addAll(yml.getStringList("completed"));
        active.addAll(yml.getStringList("active"));
    }

    public void save() {
        YamlConfiguration yml = new YamlConfiguration();
        for (Map.Entry<String, Integer> e : progress.entrySet()) {
            yml.set("progress." + e.getKey(), e.getValue());
        }
        yml.set("completed", new java.util.ArrayList<String>(completed));
        yml.set("active", new java.util.ArrayList<String>(active));

        try {
            yml.save(getFile());
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Could not save quest data for " + playerId, e);
        }
    }
}
