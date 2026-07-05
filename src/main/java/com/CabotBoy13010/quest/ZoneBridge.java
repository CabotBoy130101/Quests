package com.CabotBoy13010.quest;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;

public class ZoneBridge {

    private static final String ZONE_TYPE_CLASS = "net.decimation.mod.server.zones.a";
    private static final String ZONE_UTIL_CLASS = "net.decimation.mod.server.zones.b";

    public static boolean isInSafezone(Player bukkitPlayer, Plugin plugin) {
        try {
            Object handle = invokeNoArg(bukkitPlayer, "getHandle");
            if (handle == null) {
                plugin.getLogger().warning("[Quest] ZoneBridge: could not get NMS handle for "
                        + bukkitPlayer.getName());
                return false;
            }

            Class<?> zoneTypeClass = Class.forName(ZONE_TYPE_CLASS);
            Class<?> zoneUtilClass = Class.forName(ZONE_UTIL_CLASS);
            Class<?> entityPlayerClass = Class.forName("net.minecraft.entity.player.EntityPlayer");

            Object safezoneConstant = zoneTypeClass.getField("SAFEZONE").get(null);

            Method isInZone = zoneUtilClass.getMethod("a", entityPlayerClass, zoneTypeClass);
            Object result = isInZone.invoke(null, handle, safezoneConstant);

            boolean inSafezone = (result instanceof Boolean) && (Boolean) result;

            if (plugin instanceof QuestPlugin
                    && ((QuestPlugin) plugin).isDebugMode()) {
                plugin.getLogger().info("[DEBUG] ZoneBridge: " + bukkitPlayer.getName()
                        + " inSafezone=" + inSafezone);
            }

            return inSafezone;
        } catch (Exception e) {
            plugin.getLogger().warning("[Quest] ZoneBridge: failed to check Safezone status for "
                    + bukkitPlayer.getName() + ": " + e);
            return false;
        }
    }

    private static Object invokeNoArg(Object target, String methodName) throws Exception {
        Method m = target.getClass().getMethod(methodName);
        return m.invoke(target);
    }
}
