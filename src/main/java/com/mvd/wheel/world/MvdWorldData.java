package com.mvd.wheel.world;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.UUID;
public class MvdWorldData extends SavedData {
    private UUID owner;
    private String passwordHash;
    public static MvdWorldData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(MvdWorldData::load, MvdWorldData::new, "mvd_world_data");
    }
    public static MvdWorldData load(CompoundTag tag) {
        MvdWorldData data = new MvdWorldData();
        if (tag.hasUUID("Owner")) data.owner = tag.getUUID("Owner");
        data.passwordHash = tag.getString("PasswordHash");
        return data;
    }
    @Override
    public CompoundTag save(CompoundTag tag) {
        if (owner != null) tag.putUUID("Owner", owner);
        if (passwordHash != null) tag.putString("PasswordHash", passwordHash);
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
            return java.util.Base64.getEncoder().encodeToString(md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (Exception e) { return ""; }
    }
}