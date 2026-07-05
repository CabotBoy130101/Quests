package com.CabotBoy13010.quest;

import org.bukkit.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class QuestListener implements Listener {

    private final QuestPlugin plugin;

    public QuestListener(QuestPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {

        if (event instanceof PlayerDeathEvent) return;

        LivingEntity killedEntity = event.getEntity();
        Player killer = killedEntity.getKiller();
        if (killer == null) return;

        String entityRegistryName = NMSBridge.getEntityRegistryName(killedEntity, plugin);

        if (plugin.isDebugMode()) {
            plugin.getLogger().info("[DEBUG] " + killer.getName() + " killed entity, resolved registry name = "
                    + (entityRegistryName == null ? "NULL (not recognized as a Forge entity)" : entityRegistryName)
                    + " | Bukkit entity type = " + killedEntity.getType());
        }

        if (entityRegistryName == null) return;

        PlayerQuestData data = PlayerQuestData.get(plugin, killer);

        for (Map.Entry<String, Quest> entry : plugin.getQuestManager().getAll().entrySet()) {
            Quest quest = entry.getValue();
            if (quest.type != Quest.Type.KILL_ENTITY) continue;
            if (!quest.targetId.equalsIgnoreCase(entityRegistryName)) continue;

            if (plugin.isDebugMode()) {
                plugin.getLogger().info("[DEBUG] Target ID matches quest '" + quest.displayName + "' (target=" + quest.targetId + ") - "
                        + "completed=" + data.isCompleted(quest.id) + ", active=" + data.isActive(quest.id));
            }

            if (data.isCompleted(quest.id)) continue;
            if (!data.isActive(quest.id)) continue;

            data.addProgress(quest.id, 1);
            checkAndComplete(killer, data, quest);
        }

        data.save();
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;

        PlayerQuestData data = PlayerQuestData.get(plugin, killer);

        for (Map.Entry<String, Quest> entry : plugin.getQuestManager().getAll().entrySet()) {
            Quest quest = entry.getValue();
            if (quest.type != Quest.Type.KILL_PLAYER) continue;
            if (data.isCompleted(quest.id)) continue;
            if (!data.isActive(quest.id)) continue;

            data.addProgress(quest.id, 1);
            checkAndComplete(killer, data, quest);
        }

        data.save();
    }

    @EventHandler
    public void onItemPickup(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();
        ItemStack stack = event.getItem().getItemStack();
        if (stack == null) return;

        String shortId = NMSBridge.getItemRegistryName(stack, plugin);

        if (plugin.isDebugMode()) {
            plugin.getLogger().info("[DEBUG] " + player.getName() + " picked up item, resolved registry name = "
                    + (shortId == null ? "NULL (not recognized as a Forge item)" : shortId)
                    + " | Bukkit material = " + stack.getType() + " x" + stack.getAmount());
        }

        if (shortId == null) return;

        PlayerQuestData data = PlayerQuestData.get(plugin, player);

        for (Map.Entry<String, Quest> entry : plugin.getQuestManager().getAll().entrySet()) {
            Quest quest = entry.getValue();
            if (quest.type != Quest.Type.COLLECT_ITEM) continue;
            if (!quest.targetId.equalsIgnoreCase(shortId)) continue;

            if (plugin.isDebugMode()) {
                plugin.getLogger().info("[DEBUG] Target ID matches quest '" + quest.displayName + "' (target=" + quest.targetId + ") - "
                        + "completed=" + data.isCompleted(quest.id) + ", active=" + data.isActive(quest.id));
            }

            if (data.isCompleted(quest.id)) continue;
            if (!data.isActive(quest.id)) continue;

            data.addProgress(quest.id, stack.getAmount());
            checkAndComplete(player, data, quest);
        }

        data.save();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        PlayerQuestData.get(plugin, event.getPlayer()).save();
    }

    private void checkAndComplete(Player player, PlayerQuestData data, Quest quest) {
        int current = data.getProgress(quest.id);

        if (current < quest.targetAmount) {
            player.sendMessage(ChatColor.GRAY + "[Quest] " + ChatColor.YELLOW + quest.displayName
                    + ChatColor.GRAY + ": " + current + "/" + quest.targetAmount);
            return;
        }

        data.markCompleted(quest.id);
        data.deactivate(quest.id);

        player.sendMessage(ChatColor.GREEN + "[Quest completed] " + ChatColor.GOLD
                + quest.displayName + ChatColor.GREEN + "!");

        if (quest.rewardItem != null && !quest.rewardItem.isEmpty()) {
            ItemStack reward = ItemFactory.createDecimationItem(quest.rewardItem, quest.rewardItemAmount, plugin);
            if (reward != null) {
                Map<Integer, ItemStack> leftover = player.getInventory().addItem(reward);
                for (ItemStack extra : leftover.values()) {
                    player.getWorld().dropItem(player.getLocation(), extra);
                }
            } else {
                plugin.getLogger().warning("Could not create reward item: " + quest.rewardItem);
            }
        }

        if (quest.rewardCaps > 0) {
            boolean credited = CapsBridge.addCaps(player, quest.rewardCaps, plugin);
            if (credited) {
                player.sendMessage(ChatColor.GRAY + "[Quest] " + ChatColor.GOLD
                        + "+" + quest.rewardCaps + " caps");
            }
        }

        for (String rawCommand : quest.rewardCommands) {
            String command = rawCommand.replace("%player%", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        }
    }
}
