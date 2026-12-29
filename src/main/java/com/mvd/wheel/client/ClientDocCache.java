package com.mvd.wheel.client;

import net.minecraft.nbt.CompoundTag;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClientDocCache {
    private static final Map<UUID, CompoundTag> CACHE = new HashMap<>();
    public static void set(UUID uuid, CompoundTag data) { if (data != null) CACHE.put(uuid, data); }
    public static CompoundTag get(UUID uuid) { return CACHE.get(uuid); }
    public static void clear(UUID uuid) { CACHE.remove(uuid); }
}