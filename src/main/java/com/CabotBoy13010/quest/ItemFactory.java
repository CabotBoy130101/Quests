package com.CabotBoy13010.quest;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class ItemFactory {

    private static final String[] KNOWN_MOD_PREFIXES = {"DECI_", "REQUIEM_"};

    public static ItemStack createDecimationItem(String registeredItemName, int amount, Plugin plugin) {

        ItemStack viaMaterial = tryCreateViaMaterial(registeredItemName, amount);
        if (viaMaterial != null) {
            return viaMaterial;
        }

        try {
            Class<?> itemClass = Class.forName("net.minecraft.item.Item");
            Field itemRegistryField = itemClass.getField("itemRegistry");
            Object registry = itemRegistryField.get(null);

            Method getObject = findGetObjectMethod(registry);
            if (getObject == null) {
                plugin.getLogger().warning("[Quest] Could not find getObject() on item registry.");
                return null;
            }

            Object itemInstance = getObject.invoke(registry, registeredItemName);
            if (itemInstance == null) {
                plugin.getLogger().warning("[Quest] Unknown item id (not found in registry, and no matching Material either): " + registeredItemName);
                return null;
            }

            Class<?> nmsItemStackClass = Class.forName("net.minecraft.item.ItemStack");
            Constructor<?> ctor = nmsItemStackClass.getConstructor(itemClass, int.class);
            Object nmsStack = ctor.newInstance(itemInstance, amount);

            String serverPackage = plugin.getServer().getClass().getPackage().getName();
            Class<?> craftItemStackClass = Class.forName(serverPackage + ".inventory.CraftItemStack");
            Method asBukkitCopy = craftItemStackClass.getMethod("asBukkitCopy", nmsItemStackClass);

            return (ItemStack) asBukkitCopy.invoke(null, nmsStack);
        } catch (Exception e) {
            plugin.getLogger().warning("[Quest] Failed to create reward item '" + registeredItemName + "' (both Material lookup and reflection failed): " + e);
            return null;
        }
    }

    private static ItemStack tryCreateViaMaterial(String registeredItemName, int amount) {
        String upperName = registeredItemName.toUpperCase();
        for (String prefix : KNOWN_MOD_PREFIXES) {
            try {
                Material material = Material.valueOf(prefix + upperName);
                return new ItemStack(material, amount);
            } catch (IllegalArgumentException ignored) {

            }
        }
        return null;
    }

    private static Method findGetObjectMethod(Object registry) {
        for (Method m : registry.getClass().getMethods()) {
            if (m.getName().equals("getObject") && m.getParameterTypes().length == 1
                    && m.getParameterTypes()[0] == String.class) {
                return m;
            }
        }
        for (Method m : registry.getClass().getMethods()) {
            if (m.getName().equals("getObject") && m.getParameterTypes().length == 1
                    && m.getParameterTypes()[0] == Object.class) {
                return m;
            }
        }
        return null;
    }
}
