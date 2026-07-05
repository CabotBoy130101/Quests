package com.CabotBoy13010.quest;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class CommandQuest implements CommandExecutor, TabCompleter {

    private final QuestPlugin plugin;

    public CommandQuest(QuestPlugin plugin) {
        this.plugin = plugin;
    }

    private boolean isOpSubcommand(String sub) {
        return sub.equals("debug") || sub.equals("reload");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();

        if (sub.equals("reload")) {
            reload(sender);
            return true;
        }
        if (sub.equals("debug")) {
            toggleDebugMode(sender);
            return true;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        Player player = (Player) sender;

        if (!isOpSubcommand(sub) && !ZoneBridge.isInSafezone(player, plugin)) {
            player.sendMessage(ChatColor.RED + "You must be inside a SafeZone to do that.");
            return true;
        }

        if (sub.equals("list")) {
            listQuests(player);
            return true;
        }
        if (sub.equals("active")) {
            listActiveQuests(player);
            return true;
        }
        if (sub.equals("activate") && args.length >= 2) {
            activateQuest(player, joinArgs(args, 1));
            return true;
        }
        if (sub.equals("deactivate") && args.length >= 2) {
            deactivateQuest(player, joinArgs(args, 1));
            return true;
        }
        if (sub.equals("info") && args.length >= 2) {
            showQuestInfo(player, joinArgs(args, 1));
            return true;
        }

        sendHelp(sender);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {

            return filterStartsWith(Arrays.asList("list", "active", "activate", "deactivate", "info", "debug", "reload"), args[0]);
        }

        if (args.length >= 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("activate") || sub.equals("deactivate") || sub.equals("info")) {

                String partialName = joinArgs(args, 1);
                List<String> suggestions = new ArrayList<String>();

                for (Quest quest : plugin.getQuestManager().getAll().values()) {

                    if (sender instanceof Player) {
                        PlayerQuestData data = PlayerQuestData.get(plugin, (Player) sender);
                        if (sub.equals("activate") && (data.isActive(quest.id) || data.isCompleted(quest.id))) continue;
                        if (sub.equals("deactivate") && !data.isActive(quest.id)) continue;
                    }

                    if (quest.displayName.toLowerCase().startsWith(partialName.toLowerCase())) {
                        suggestions.add(quest.displayName);
                    }
                }
                return suggestions;
            }
        }

        return new ArrayList<String>();
    }

    private List<String> filterStartsWith(List<String> options, String prefix) {
        List<String> result = new ArrayList<String>();
        for (String option : options) {
            if (option.toLowerCase().startsWith(prefix.toLowerCase())) {
                result.add(option);
            }
        }
        return result;
    }

    private String joinArgs(String[] args, int startIndex) {
        StringBuilder sb = new StringBuilder();
        for (int i = startIndex; i < args.length; i++) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(args[i]);
        }
        return sb.toString();
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "=== Decimation & Requiem Quests ===");
        sender.sendMessage(ChatColor.YELLOW + "/quest list" + ChatColor.GRAY + " - show every available quest");
        sender.sendMessage(ChatColor.YELLOW + "/quest active" + ChatColor.GRAY + " - show your activated quests and progress");
        sender.sendMessage(ChatColor.YELLOW + "/quest activate <name>" + ChatColor.GRAY + " - start tracking a quest");
        sender.sendMessage(ChatColor.YELLOW + "/quest deactivate <name>" + ChatColor.GRAY + " - stop tracking a quest");
        sender.sendMessage(ChatColor.YELLOW + "/quest info <name>" + ChatColor.GRAY + " - show quest details");
        sender.sendMessage(ChatColor.YELLOW + "/quest debug" + ChatColor.GRAY + " - toggle debug logging to console (OP, for troubleshooting)");
        sender.sendMessage(ChatColor.YELLOW + "/quest reload" + ChatColor.GRAY + " - reload quest files (OP)");
        sender.sendMessage(ChatColor.GRAY + "(list/active/activate/deactivate/info only work while inside a Safezone)");
    }

    private String prettyCategory(String category) {
        String spaced = category.replace("_", " ");
        StringBuilder result = new StringBuilder();
        for (String word : spaced.split(" ")) {
            if (word.isEmpty()) continue;
            if (result.length() > 0) result.append(" ");
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }

    private String capsSuffix(Quest quest) {
        if (quest.rewardCaps <= 0) return "";
        return ChatColor.GRAY + " (" + ChatColor.GOLD + quest.rewardCaps + " caps" + ChatColor.GRAY + ")";
    }

    private void listQuests(Player player) {
        PlayerQuestData data = PlayerQuestData.get(plugin, player);

        if (plugin.getQuestManager().getAll().isEmpty()) {
            player.sendMessage(ChatColor.RED + "No quests configured. Check the quests/ folder.");
            return;
        }

        Map<String, StringBuilder> byCategory = new TreeMap<String, StringBuilder>();

        for (Map.Entry<String, Quest> entry : plugin.getQuestManager().getAll().entrySet()) {
            Quest quest = entry.getValue();
            StringBuilder sb = byCategory.get(quest.category);
            if (sb == null) {
                sb = new StringBuilder();
                byCategory.put(quest.category, sb);
            }

            boolean done = data.isCompleted(quest.id);
            boolean active = data.isActive(quest.id);
            String status = done ? ChatColor.GREEN + "[DONE]"
                    : (active ? ChatColor.AQUA + "[ACTIVE]" : ChatColor.GRAY + "[inactive]");

            sb.append(ChatColor.YELLOW).append(quest.displayName)
                    .append(capsSuffix(quest)).append(" ")
                    .append(status).append("\n");
        }

        player.sendMessage(ChatColor.GOLD + "=== Available Quests ===");
        for (Map.Entry<String, StringBuilder> cat : byCategory.entrySet()) {
            player.sendMessage(ChatColor.GOLD + "-- " + prettyCategory(cat.getKey()) + " --");
            for (String line : cat.getValue().toString().split("\n")) {
                player.sendMessage(line);
            }
        }
        player.sendMessage(ChatColor.GRAY + "Use /quest activate <name> to start tracking one.");
    }

    private void listActiveQuests(Player player) {
        PlayerQuestData data = PlayerQuestData.get(plugin, player);

        player.sendMessage(ChatColor.GOLD + "=== Your Active Quests ===");
        boolean any = false;

        for (Map.Entry<String, Quest> entry : plugin.getQuestManager().getAll().entrySet()) {
            Quest quest = entry.getValue();
            if (!data.isActive(quest.id)) continue;
            any = true;

            int current = data.getProgress(quest.id);
            player.sendMessage(ChatColor.AQUA + quest.displayName + capsSuffix(quest) + ChatColor.GRAY
                    + ": " + current + "/" + quest.targetAmount);
        }

        if (!any) {
            player.sendMessage(ChatColor.GRAY + "You have no active quests. Use /quest list then /quest activate <name>.");
        }
    }

    private void activateQuest(Player player, String query) {
        Quest quest = plugin.getQuestManager().findByQuery(query);
        if (quest == null) {
            player.sendMessage(ChatColor.RED + "No quest found matching \"" + query + "\". Use /quest list to see valid names.");
            return;
        }

        PlayerQuestData data = PlayerQuestData.get(plugin, player);
        if (data.isCompleted(quest.id)) {
            player.sendMessage(ChatColor.YELLOW + "You already completed this quest.");
            return;
        }

        data.activate(quest.id);
        data.save();
        player.sendMessage(ChatColor.GREEN + "Quest activated: " + ChatColor.GOLD + quest.displayName);
    }

    private void deactivateQuest(Player player, String query) {
        Quest quest = plugin.getQuestManager().findByQuery(query);
        if (quest == null) {
            player.sendMessage(ChatColor.RED + "No quest found matching \"" + query + "\".");
            return;
        }

        PlayerQuestData data = PlayerQuestData.get(plugin, player);
        data.deactivate(quest.id);
        data.save();
        player.sendMessage(ChatColor.GRAY + "Quest deactivated: " + quest.displayName);
    }

    private void showQuestInfo(Player player, String query) {
        Quest quest = plugin.getQuestManager().findByQuery(query);
        if (quest == null) {
            player.sendMessage(ChatColor.RED + "No quest found matching \"" + query + "\".");
            return;
        }

        PlayerQuestData data = PlayerQuestData.get(plugin, player);

        player.sendMessage(ChatColor.GOLD + "=== " + quest.displayName + capsSuffix(quest) + ChatColor.GOLD + " ===");
        if (quest.description != null && !quest.description.isEmpty()) {
            player.sendMessage(ChatColor.GRAY + quest.description);
        }
        player.sendMessage(ChatColor.YELLOW + "Objective: " + ChatColor.WHITE + quest.getObjectiveLabel());
        player.sendMessage(ChatColor.YELLOW + "Progress: " + ChatColor.WHITE + data.getProgress(quest.id) + "/" + quest.targetAmount);

        if (quest.rewardItem != null && !quest.rewardItem.isEmpty()) {
            player.sendMessage(ChatColor.YELLOW + "Reward item: " + ChatColor.WHITE + quest.rewardItemAmount + "x " + quest.rewardItem);
        }
        if (!quest.rewardCommands.isEmpty()) {
            player.sendMessage(ChatColor.YELLOW + "Additional reward: " + ChatColor.WHITE + "granted automatically on completion");
        }
        if (quest.rewardCaps > 0) {
            player.sendMessage(ChatColor.YELLOW + "Reward caps: " + ChatColor.WHITE + quest.rewardCaps);
        }

        player.sendMessage(ChatColor.YELLOW + "Status: " + ChatColor.WHITE
                + (data.isCompleted(quest.id) ? "Completed" : (data.isActive(quest.id) ? "Active" : "Inactive")));
    }

    private void toggleDebugMode(CommandSender sender) {
        if (!sender.hasPermission("quest.reload") && !sender.isOp()) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command.");
            return;
        }

        boolean newState = !plugin.isDebugMode();
        plugin.setDebugMode(newState);

        if (newState) {
            sender.sendMessage(ChatColor.AQUA + "Quest debug mode ENABLED. "
                    + ChatColor.GRAY + "Every kill/pickup will print its resolved ID and quest matching info to the server console/log. "
                    + "Use this to find out why a quest isn't completing.");
        } else {
            sender.sendMessage(ChatColor.GRAY + "Quest debug mode disabled.");
        }
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission("quest.reload") && !sender.isOp()) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command.");
            return;
        }

        QuestConfigLoader.loadInto(plugin.getQuestManager(), plugin.getDataFolder(), plugin.getLogger(), plugin);
        sender.sendMessage(ChatColor.GREEN + "Quest files reloaded ("
                + plugin.getQuestManager().getAll().size() + " quests loaded).");
    }
}
