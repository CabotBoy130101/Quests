package com.CabotBoy13010.quest;

import java.util.ArrayList;
import java.util.List;

public class Quest {

    public enum Type {
        KILL_ENTITY,
        COLLECT_ITEM,
        KILL_PLAYER
    }

    public final String id;
    public final String displayName;
    public final String description;
    public final Type type;
    public final String targetId;
    public final String targetDisplayName;
    public final int targetAmount;
    public final String category;

    public final String rewardItem;
    public final int rewardItemAmount;
    public final List<String> rewardCommands;
    public final int rewardCaps;

    public Quest(String id, String displayName, String description, Type type,
                 String targetId, String targetDisplayName, int targetAmount, String category,
                 String rewardItem, int rewardItemAmount, List<String> rewardCommands, int rewardCaps) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.type = type;
        this.targetId = targetId;
        this.targetDisplayName = targetDisplayName;
        this.targetAmount = targetAmount;
        this.category = category;
        this.rewardItem = rewardItem;
        this.rewardItemAmount = rewardItemAmount;
        this.rewardCommands = rewardCommands != null ? rewardCommands : new ArrayList<String>();
        this.rewardCaps = rewardCaps;
    }

    public String getObjectiveLabel() {
        return buildObjectiveLabel(type, targetAmount, targetDisplayName);
    }

    public static String buildObjectiveLabel(Type type, int amount, String targetDisplayName) {
        switch (type) {
            case KILL_ENTITY:
                return "Kill " + amount + " " + targetDisplayName;
            case COLLECT_ITEM:
                return "Collect " + amount + " " + targetDisplayName;
            case KILL_PLAYER:
                return "Kill " + amount + " Players";
            default:
                return targetDisplayName;
        }
    }

    public boolean matchesName(String query) {
        if (query == null) return false;
        String normalizedQuery = query.trim().toLowerCase().replace("_", " ").replace("-", " ");
        String normalizedName = displayName.trim().toLowerCase().replace("_", " ").replace("-", " ");
        return normalizedName.equals(normalizedQuery) || id.equalsIgnoreCase(query.trim());
    }
}
