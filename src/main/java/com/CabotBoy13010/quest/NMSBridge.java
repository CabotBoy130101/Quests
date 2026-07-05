package com.CabotBoy13010.quest;

import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;

public class NMSBridge {

    private static final String[] KNOWN_MOD_PREFIXES = {"DECI_", "REQUIEM_"};

    public static String getEntityRegistryName(Entity bukkitEntity, Plugin logger) {

        try {
            String typeName = bukkitEntity.getType() != null ? bukkitEntity.getType().name() : null;
            String stripped = stripKnownPrefix(typeName);
            if (stripped != null) {
                return stripped;
            }
        } catch (Exception ignored) {

        }

        try {
            Object handle = invokeNoArg(bukkitEntity, "getHandle");
            if (handle == null) return null;

            Class<?> entityListClass = Class.forName("net.minecraft.entity.EntityList");
            Class<?> nmsEntityClass = Class.forName("net.minecraft.entity.Entity");
            Method getEntityString = entityListClass.getMethod("getEntityString", nmsEntityClass);

            Object result = getEntityString.invoke(null, handle);
            return result == null ? null : result.toString();
        } catch (Exception e) {
            logger.getLogger().warning("[Quest] Could not read NMS entity (reflection fallback also failed): " + e);
            return null;
        }
    }

    public static String getItemRegistryName(ItemStack bukkitStack, Plugin logger) {

        try {
            String materialName = bukkitStack.getType() != null ? bukkitStack.getType().name() : null;
            String stripped = stripKnownPrefix(materialName);
            if (stripped != null) {
                return stripped;
            }
        } catch (Exception ignored) {

        }

        try {
            Class<?> craftItemStackClass = findCraftBukkitClass(logger, "inventory.CraftItemStack");
            if (craftItemStackClass == null) return null;

            Method asNMSCopy = craftItemStackClass.getMethod("asNMSCopy", org.bukkit.inventory.ItemStack.class);
            Object nmsStack = asNMSCopy.invoke(null, bukkitStack);
            if (nmsStack == null) return null;

            String unlocalized = tryGetUnlocalizedName(nmsStack);
            if (unlocalized == null) return null;

            if (unlocalized.startsWith("item.")) {
                return unlocalized.substring("item.".length());
            }
            if (unlocalized.startsWith("tile.")) {
                return unlocalized.substring("tile.".length());
            }
            return unlocalized;
        } catch (Exception e) {
            logger.getLogger().warning("[Quest] Could not read NMS item (reflection fallback also failed): " + e);
            return null;
        }
    }

    private static String tryGetUnlocalizedName(Object nmsStack) {

        try {
            Method m = nmsStack.getClass().getMethod("getUnlocalizedName");
            Object result = m.invoke(nmsStack);
            if (result != null) return result.toString();
        } catch (Exception ignored) {

        }

        try {
            Method getItem = nmsStack.getClass().getMethod("getItem");
            Object itemInstance = getItem.invoke(nmsStack);
            if (itemInstance != null) {
                Method m = itemInstance.getClass().getMethod("getUnlocalizedName");
                Object result = m.invoke(itemInstance);
                if (result != null) return result.toString();
            }
        } catch (Exception ignored) {

        }

        try {
            Method m = nmsStack.getClass().getMethod("func_77977_a");
            Object result = m.invoke(nmsStack);
            if (result != null) return result.toString();
        } catch (Exception ignored) {

        }

        return null;
    }

    private static String stripKnownPrefix(String enumName) {
        if (enumName == null) return null;
        for (String prefix : KNOWN_MOD_PREFIXES) {
            if (enumName.startsWith(prefix) && enumName.length() > prefix.length()) {
                return enumName.substring(prefix.length());
            }
        }
        return null;
    }

    private static Object invokeNoArg(Object target, String methodName) throws Exception {
        Method m = target.getClass().getMethod(methodName);
        return m.invoke(target);
    }

    private static Class<?> findCraftBukkitClass(Plugin plugin, String suffix) {
        String serverPackage = plugin.getServer().getClass().getPackage().getName();
        String fullName = serverPackage + "." + suffix;
        try {
            return Class.forName(fullName);
        } catch (ClassNotFoundException e) {
            plugin.getLogger().warning("[Quest] CraftBukkit class not found: " + fullName);
            return null;
        }
    }
}
