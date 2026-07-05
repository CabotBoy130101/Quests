package com.CabotBoy13010.quest;

import org.bukkit.plugin.java.JavaPlugin;

public class QuestPlugin extends JavaPlugin {

    private QuestManager questManager;
    private boolean debugMode = false;

    @Override
    public void onEnable() {
        getDataFolder().mkdirs();

        questManager = new QuestManager();
        QuestConfigLoader.loadInto(questManager, getDataFolder(), getLogger(), this);

        getServer().getPluginManager().registerEvents(new QuestListener(this), this);
        CommandQuest commandQuest = new CommandQuest(this);
        getCommand("quest").setExecutor(commandQuest);
        getCommand("quest").setTabCompleter(commandQuest);

        getLogger().info("Quest enabled with " + questManager.getAll().size() + " quests loaded.");
    }

    @Override
    public void onDisable() {
        getLogger().info("Quest disabled.");
    }

    public QuestManager getQuestManager() {
        return questManager;
    }

    public boolean isDebugMode() {
        return debugMode;
    }

    public void setDebugMode(boolean enabled) {
        this.debugMode = enabled;
    }
}
