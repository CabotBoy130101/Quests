package com.CabotBoy13010.quest;

import java.util.LinkedHashMap;
import java.util.Map;

public class QuestManager {

    private final Map<String, Quest> quests = new LinkedHashMap<String, Quest>();

    public void clear() {
        quests.clear();
    }

    public void register(Quest quest) {
        quests.put(quest.id, quest);
    }

    public Quest get(String id) {
        return quests.get(id);
    }

    public Map<String, Quest> getAll() {
        return quests;
    }

    public Quest findByQuery(String query) {
        if (query == null || query.trim().isEmpty()) return null;

        Quest byId = quests.get(query.trim());
        if (byId != null) return byId;

        for (Quest quest : quests.values()) {
            if (quest.matchesName(query)) {
                return quest;
            }
        }
        return null;
    }
}
