package com.pashalle.tinkport.event;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

/** Namespaced persistent timers for the restored 1.12 player/tool effects. */
public final class LegacyTimedEffects {
    private LegacyTimedEffects() {}

    private static String levelKey(String id) {
        return "tinkport_legacy_" + id + "_level";
    }

    private static String timeKey(String id) {
        return "tinkport_legacy_" + id + "_time";
    }

    public static int getLevel(LivingEntity entity, String id) {
        CompoundTag data = entity.getPersistentData();
        return data.getInt(levelKey(id));
    }

    public static void set(LivingEntity entity, String id, int duration, int level) {
        if (duration <= 0 || level <= 0) {
            clear(entity, id);
            return;
        }
        CompoundTag data = entity.getPersistentData();
        data.putInt(levelKey(id), level);
        data.putInt(timeKey(id), duration);
    }

    public static int increase(LivingEntity entity, String id, int duration, int amount, int maxLevel) {
        int level = Math.min(maxLevel, getLevel(entity, id) + amount);
        set(entity, id, duration, level);
        return level;
    }

    public static boolean isActive(LivingEntity entity, String id) {
        return entity.getPersistentData().getInt(timeKey(id)) > 0
                && entity.getPersistentData().getInt(levelKey(id)) > 0;
    }

    public static boolean tick(LivingEntity entity, String id) {
        CompoundTag data = entity.getPersistentData();
        int time = data.getInt(timeKey(id));
        if (time <= 0) {
            clear(entity, id);
            return false;
        }
        time--;
        if (time <= 0) {
            clear(entity, id);
            return false;
        }
        data.putInt(timeKey(id), time);
        return true;
    }

    public static void clear(LivingEntity entity, String id) {
        CompoundTag data = entity.getPersistentData();
        data.remove(levelKey(id));
        data.remove(timeKey(id));
    }
}
