package com.CabotBoy13010.quest;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class CapsBridge {

    private static final String PROFILE_CLASS = "deci.Q.b";

    public static boolean addCaps(Player bukkitPlayer, long amount, Plugin plugin) {
        if (amount <= 0) return false;

        try {
            Object handle = invokeNoArg(bukkitPlayer, "getHandle");
            if (handle == null) {
                plugin.getLogger().warning("[Quest] CapsBridge: could not get NMS handle for "
                        + bukkitPlayer.getName());
                return false;
            }

            Class<?> profileClass = Class.forName(PROFILE_CLASS);
            Class<?> entityPlayerClass = Class.forName("net.minecraft.entity.player.EntityPlayer");

            Method resolveProfile = profileClass.getMethod("e", entityPlayerClass);
            Object profile = resolveProfile.invoke(null, handle);
            if (profile == null) {
                plugin.getLogger().warning("[Quest] CapsBridge: no Decimation profile found for "
                        + bukkitPlayer.getName() + " (is Decimation loaded on the server?)");
                return false;
            }

            Method getCaps = profileClass.getMethod("cb");
            long current = (Long) getCaps.invoke(profile);

            long max = readMaxCapsField(profileClass, profile);

            if (max > 0 && current + amount > max) {
                bukkitPlayer.sendMessage(org.bukkit.ChatColor.RED
                        + "[Quest] Reward failed: you're too close to the max caps limit ("
                        + current + "/" + max + ").");
                plugin.getLogger().warning("[Quest] CapsBridge: cap limit reached for "
                        + bukkitPlayer.getName() + " (" + current + " + " + amount + " > " + max + ")");
                return false;
            }

            Method addCapsMethod = profileClass.getMethod("k", long.class);
            addCapsMethod.invoke(profile, amount);

            if (plugin instanceof QuestPlugin
                    && ((QuestPlugin) plugin).isDebugMode()) {
                plugin.getLogger().info("[DEBUG] CapsBridge: credited " + amount + " caps to "
                        + bukkitPlayer.getName() + " (was " + current + ", now " + (current + amount) + ")");
            }

            return true;
        } catch (Exception e) {
            plugin.getLogger().warning("[Quest] CapsBridge: failed to credit " + amount
                    + " caps to " + bukkitPlayer.getName() + ": " + e);
            return false;
        }
    }

    private static long readMaxCapsField(Class<?> profileClass, Object profile) {
        try {
            Field maxField = profileClass.getDeclaredField("Vo");
            maxField.setAccessible(true);
            Object value = maxField.get(profile);
            if (value instanceof Integer) return (Integer) value;
            if (value instanceof Long) return (Long) value;
        } catch (Exception ignored) {

        }
        return 0L;
    }

    private static Object invokeNoArg(Object target, String methodName) throws Exception {
        Method m = target.getClass().getMethod(methodName);
        return m.invoke(target);
    }
}
