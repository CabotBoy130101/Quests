package com.CabotBoy13010.quest;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class QuestConfigLoader {

    private static final String[] DEFAULT_FILES = {
            "decimation_zombies.yml",
            "decimation_humans.yml",
            "decimation_pvp.yml",
            "decimation_drugs.yml",
            "decimation_resources.yml",
            "requiem_gear.yml"
    };

    public static void loadInto(QuestManager manager, File dataFolder, Logger logger, QuestPlugin plugin) {
        File questsFolder = new File(dataFolder, "quests");
        if (!questsFolder.exists()) {
            questsFolder.mkdirs();
            copyDefaultFiles(questsFolder, logger, plugin);
        }

        manager.clear();
        File[] files = questsFolder.listFiles();
        int totalQuests = 0;

        if (files != null) {
            for (File file : files) {
                if (!file.getName().toLowerCase().endsWith(".yml")) continue;
                totalQuests += loadFile(manager, file, logger);
            }
        }

        logger.info("[Quest] Loaded " + totalQuests + " quests from " + questsFolder.getPath());
    }

    private static int loadFile(QuestManager manager, File file, Logger logger) {
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection questsSection = yml.getConfigurationSection("quests");
        if (questsSection == null) return 0;

        String defaultCategory = file.getName().replace(".yml", "");
        int count = 0;

        for (String questId : questsSection.getKeys(false)) {
            ConfigurationSection q = questsSection.getConfigurationSection(questId);
            if (q == null) continue;

            try {
                String typeStr = q.getString("type", "KILL_ENTITY").toUpperCase();
                Quest.Type type = Quest.Type.valueOf(typeStr);
                String targetId = q.getString("target", "");
                String targetDisplayName = q.getString("target-display-name", targetId);
                int targetAmount = q.getInt("amount", 1);
                String category = q.getString("category", defaultCategory);
                String displayName = q.contains("name")
                        ? q.getString("name")
                        : Quest.buildObjectiveLabel(type, targetAmount, targetDisplayName);
                String description = q.getString("description", "");

                String rewardItem = q.getString("reward-item", null);
                int rewardItemAmount = q.getInt("reward-item-amount", 1);
                List<String> rewardCommands = q.getStringList("reward-commands");
                int rewardCaps = q.getInt("reward-caps", 0);

                if (type != Quest.Type.KILL_PLAYER && (targetId == null || targetId.isEmpty())) {
                    logger.warning("[Quest] Quest '" + questId + "' in " + file.getName() + " has no 'target', skipped.");
                    continue;
                }

                manager.register(new Quest(questId, displayName, description, type,
                        targetId, targetDisplayName, targetAmount, category,
                        rewardItem, rewardItemAmount, rewardCommands, rewardCaps));
                count++;
            } catch (Exception e) {
                logger.log(Level.WARNING, "[Quest] Error loading quest '" + questId + "' in " + file.getName(), e);
            }
        }

        return count;
    }

    private static void copyDefaultFiles(File questsFolder, Logger logger, QuestPlugin plugin) {
        for (String fileName : DEFAULT_FILES) {
            InputStream in = null;
            try {
                in = plugin.getResource("quests/" + fileName);
                if (in == null) {
                    logger.warning("[Quest] Bundled default file not found: quests/" + fileName);
                    continue;
                }
                File target = new File(questsFolder, fileName);
                Files.copy(in, target.toPath());
            } catch (IOException e) {
                logger.log(Level.WARNING, "[Quest] Could not copy default file " + fileName, e);
            } finally {
                if (in != null) {
                    try { in.close(); } catch (IOException ignored) {}
                }
            }
        }
    }
}
