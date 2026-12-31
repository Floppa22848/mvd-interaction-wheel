package com.mvd.wheel.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class MvdWorldData extends SavedData {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private UUID owner;
    private String passwordHash;
    private ListTag wanted = new ListTag();
    private ListTag basicUsers = new ListTag();
    private ListTag phoneRegistry = new ListTag();
    private ListTag messages = new ListTag();
    private ListTag knownPlayers = new ListTag();
    private CompoundTag allDocs = new CompoundTag();
    private ListTag history = new ListTag();

    public static MvdWorldData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                MvdWorldData::load, MvdWorldData::new, "mvd_world_data");
    }

    public static MvdWorldData load(CompoundTag tag) {
        MvdWorldData data = new MvdWorldData();
        if (tag.hasUUID("Owner")) data.owner = tag.getUUID("Owner");
        data.passwordHash = tag.getString("PasswordHash");
        data.wanted = tag.getList("Wanted", 10);
        data.basicUsers = tag.getList("BasicUsers", 10);
        data.phoneRegistry = tag.getList("PhoneRegistry", 10);
        data.messages = tag.getList("Messages", 10);
        data.knownPlayers = tag.getList("KnownPlayers", 10);
        data.allDocs = tag.getCompound("AllDocs");
        data.history = tag.getList("History", 10);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        if (owner != null) tag.putUUID("Owner", owner);
        if (passwordHash != null) tag.putString("PasswordHash", passwordHash);
        tag.put("Wanted", wanted);
        tag.put("BasicUsers", basicUsers);
        tag.put("PhoneRegistry", phoneRegistry);
        tag.put("Messages", messages);
        tag.put("KnownPlayers", knownPlayers);
        tag.put("AllDocs", allDocs);
        tag.put("History", history);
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
    public ListTag getBasicUsers() { return basicUsers; }
    public boolean isPhoneTaken(String num, UUID exceptPlayer) {
        for (int i = 0; i < phoneRegistry.size(); i++) {
            CompoundTag t = phoneRegistry.getCompound(i);
            if (t.getString("Number").equals(num)) {
                if (exceptPlayer != null && t.hasUUID("UUID") && t.getUUID("UUID").equals(exceptPlayer)) return false;
                return true;
            }
        }
        return false;
    }

    public void registerPhone(UUID id, String num) {
        for (int i = phoneRegistry.size() - 1; i >= 0; i--) {
            CompoundTag t = phoneRegistry.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) phoneRegistry.remove(i);
        }
        CompoundTag t = new CompoundTag();
        t.putUUID("UUID", id);
        t.putString("Number", num);
        phoneRegistry.add(t);
        setDirty();
    }

    public String getPhoneByUuid(UUID id) {
        for (int i = 0; i < phoneRegistry.size(); i++) {
            CompoundTag t = phoneRegistry.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) return t.getString("Number");
        }
        return "";
    }


    public boolean hasBasicAccess(UUID id) {
        for (int i = 0; i < basicUsers.size(); i++) {
            CompoundTag t = basicUsers.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) return t.getBoolean("Granted");
        }
        return false;
    }

    public void setBasicAccess(UUID id, String name, String password) {
        removeBasicInternal(id);
        CompoundTag t = new CompoundTag();
        t.putUUID("UUID", id);
        t.putString("Name", name == null ? "" : name);
        t.putString("PasswordHash", sha256(password == null ? "" : password));
        t.putBoolean("Granted", true);
        basicUsers.add(t);
        setDirty();
    }

    public void removeBasicAccess(UUID id) {
        if (removeBasicInternal(id)) setDirty();
    }

    private boolean removeBasicInternal(UUID id) {
        boolean removed = false;
        for (int i = basicUsers.size() - 1; i >= 0; i--) {
            CompoundTag t = basicUsers.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) { basicUsers.remove(i); removed = true; }
        }
        return removed;
    }

    public boolean checkBasicPassword(UUID id, String password) {
        for (int i = 0; i < basicUsers.size(); i++) {
            CompoundTag t = basicUsers.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) {
                return t.getBoolean("Granted") && t.getString("PasswordHash").equals(sha256(password == null ? "" : password));
            }
        }
        return false;
    }


    public String getWantedReason(UUID id) {
        for (int i = 0; i < wanted.size(); i++) {
            CompoundTag t = wanted.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) return t.getString("Reason");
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
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) { wanted.remove(i); removed = true; }
        }
        return removed;
    }

    public ListTag getKnownPlayers() { return knownPlayers; }

    public void addKnownPlayer(UUID id, String name) {
        if (id == null || name == null || name.isEmpty()) return;
        for (int i = 0; i < knownPlayers.size(); i++) {
            CompoundTag t = knownPlayers.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) {
                if (!name.equals(t.getString("Name"))) { t.putString("Name", name); knownPlayers.set(i, t); setDirty(); }
                return;
            }
        }
        CompoundTag t = new CompoundTag();
        t.putUUID("UUID", id); t.putString("Name", name);
        knownPlayers.add(t); setDirty();
    }

    public String getKnownName(UUID id) {
        for (int i = 0; i < knownPlayers.size(); i++) {
            CompoundTag t = knownPlayers.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) return t.getString("Name");
        }
        return null;
    }

    public CompoundTag getDocs(UUID id) {
        return allDocs.getCompound(id.toString()).copy();
    }

    public void setDocs(UUID id, CompoundTag docs) {
        allDocs.put(id.toString(), docs == null ? new CompoundTag() : docs.copy());
        setDirty();
    }

    public ListTag getHistory() { return history; }

    public void addHistory(String actorName, UUID actorUuid, String targetName, UUID targetUuid, String action, String details) {
        CompoundTag t = new CompoundTag();
        t.putLong("Time", System.currentTimeMillis());
        t.putString("Date", LocalDateTime.now().format(FMT));
        t.putString("ActorName", actorName == null ? "" : actorName);
        if (actorUuid != null) t.putUUID("ActorUUID", actorUuid);
        t.putString("TargetName", targetName == null ? "" : targetName);
        if (targetUuid != null) t.putUUID("TargetUUID", targetUuid);
        t.putString("Action", action == null ? "" : action);
        t.putString("Details", details == null ? "" : details);
        history.add(t);
        setDirty();
    }

    public ListTag getMessages() { return messages; }

    public void addMessage(String fromNum, String fromName, String toNum, String text) {
        CompoundTag t = new CompoundTag();
        t.putString("From", fromNum == null ? "" : fromNum);
        t.putString("FromName", fromName == null ? "" : fromName);
        t.putString("To", toNum == null ? "" : toNum);
        t.putString("Text", text == null ? "" : text);
        t.putLong("Time", System.currentTimeMillis());
        messages.add(t);
        setDirty();
    }

    public ListTag getMessagesFor(String num) {
        ListTag res = new ListTag();
        if (num == null) return res;
        for (int i = 0; i < messages.size(); i++) {
            CompoundTag t = messages.getCompound(i);
            if (num.equals(t.getString("From")) || num.equals(t.getString("To"))) {
                res.add(t.copy());
            }
        }
        return res;
    }

    public UUID findUuidByPhone(String num) {
        if (num == null) return null;
        for (int i = 0; i < phoneRegistry.size(); i++) {
            CompoundTag t = phoneRegistry.getCompound(i);
            if (num.equals(t.getString("Number")) && t.hasUUID("UUID")) return t.getUUID("UUID");
        }
        return null;
    }

    public void removePhone(UUID id) {
        if (id == null) return;
        for (int i = phoneRegistry.size() - 1; i >= 0; i--) {
            CompoundTag t = phoneRegistry.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(id)) {
                phoneRegistry.remove(i);
            }
        }
        setDirty();
    }
}