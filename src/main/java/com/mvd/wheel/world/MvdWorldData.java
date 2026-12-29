package com.mvd.wheel.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.UUID;

public class MvdWorldData extends SavedData {
    private UUID owner;
    private String passwordHash;
    private ListTag wanted = new ListTag();

    public static MvdWorldData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                MvdWorldData::load, MvdWorldData::new, "mvd_world_data");
    }

    public static MvdWorldData load(CompoundTag tag) {
        MvdWorldData data = new MvdWorldData();
        if (tag.hasUUID("Owner")) data.owner = tag.getUUID("Owner");
        data.passwordHash = tag.getString("PasswordHash");
        data.wanted = tag.getList("Wanted", 10);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        if (owner != null) tag.putUUID("Owner", owner);
        if (passwordHash != null) tag.putString("PasswordHash", passwordHash);
        tag.put("Wanted", wanted);
        return tag;
    }

    public boolean isRegistered() { return owner != null; }

    public boolean register(UUID player, String password) {
        if (owner != null) return false;
        owner = player;
        passwordHash = sha256(password);
        setDirty();
        return true;
    }

    public boolean checkPassword(UUID player, String password) {
        return owner != null && owner.equals(player) && passwordHash.equals(sha256(password));
    }

    public static String sha256(String input) {
        try {
            var md = java.security.MessageDigest.getInstance("SHA-256");
            return java.util.Base64.getEncoder().encodeToString(
                    md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (Exception e) { return ""; }
    }

    public ListTag getWanted() { return wanted; }

    public String getWantedReason(UUID id) {
        for (int i = 0; i < wanted.size(); i++) {
            CompoundTag t = wanted.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) {
                return t.getString("Reason");
            }
        }
        return null;
    }

    public boolean isWanted(UUID id) { return getWantedReason(id) != null; }

    public void addWanted(UUID id, String name, String reason, String date) {
        removeWantedInternal(id);
        CompoundTag t = new CompoundTag();
        t.putUUID("UUID", id);
        t.putString("Name", name == null ? "" : name);
        t.putString("Reason", reason == null ? "" : reason);
        t.putString("Date", date == null ? "" : date);
        wanted.add(t);
        setDirty();
    }

    public void removeWanted(UUID id) {
        if (removeWantedInternal(id)) setDirty();
    }

    private boolean removeWantedInternal(UUID id) {
        boolean removed = false;
        for (int i = wanted.size() - 1; i >= 0; i--) {
            CompoundTag t = wanted.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) {
                wanted.remove(i);
                removed = true;
            }
        }
        return removed;
    }
}