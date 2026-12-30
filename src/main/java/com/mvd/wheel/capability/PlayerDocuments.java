package com.mvd.wheel.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public class PlayerDocuments {
    private CompoundTag passport = new CompoundTag();
    private CompoundTag license = new CompoundTag();
    private CompoundTag weaponLicense = new CompoundTag();
    private CompoundTag govId = new CompoundTag();
    private ListTag fines = new ListTag();
    private CompoundTag draftPassport = new CompoundTag();
    private CompoundTag draftLicense = new CompoundTag();
    private CompoundTag draftWeapon = new CompoundTag();
    private CompoundTag draftGovId = new CompoundTag();
    private String phoneNumber = "";
    private String cardNumber = "";
    private int cardBalance = 0;
    private ListTag cardHistory = new ListTag();
    private ListTag photos = new ListTag();
    private boolean govCardBound = false;

    public CompoundTag getPassport() { return passport; }
    public void setPassport(CompoundTag tag) { this.passport = tag == null ? new CompoundTag() : tag; }
    public CompoundTag getLicense() { return license; }
    public void setLicense(CompoundTag tag) { this.license = tag == null ? new CompoundTag() : tag; }
    public CompoundTag getWeaponLicense() { return weaponLicense; }
    public void setWeaponLicense(CompoundTag tag) { this.weaponLicense = tag == null ? new CompoundTag() : tag; }
    public CompoundTag getGovId() { return govId; }
    public void setGovId(CompoundTag tag) { this.govId = tag == null ? new CompoundTag() : tag; }
    public ListTag getFines() { return fines; }
    public void setFines(ListTag tag) { this.fines = tag == null ? new ListTag() : tag; }

    public CompoundTag getDraftPassport() { return draftPassport; }
    public void setDraftPassport(CompoundTag tag) { this.draftPassport = tag == null ? new CompoundTag() : tag; }
    public CompoundTag getDraftLicense() { return draftLicense; }
    public void setDraftLicense(CompoundTag tag) { this.draftLicense = tag == null ? new CompoundTag() : tag; }
    public CompoundTag getDraftWeapon() { return draftWeapon; }
    public void setDraftWeapon(CompoundTag tag) { this.draftWeapon = tag == null ? new CompoundTag() : tag; }
    public CompoundTag getDraftGovId() { return draftGovId; }
    public void setDraftGovId(CompoundTag tag) { this.draftGovId = tag == null ? new CompoundTag() : tag; }

    public String getPhoneNumber() { return phoneNumber == null ? "" : phoneNumber; }
    public void setPhoneNumber(String n) { this.phoneNumber = n == null ? "" : n; }

    public String getCardNumber() { return cardNumber == null ? "" : cardNumber; }
    public void setCardNumber(String n) { this.cardNumber = n == null ? "" : n; }
    public int getCardBalance() { return cardBalance; }
    public void setCardBalance(int b) { this.cardBalance = b; }
    public ListTag getCardHistory() { return cardHistory; }
    public void setCardHistory(ListTag l) { this.cardHistory = l == null ? new ListTag() : l; }
    public ListTag getPhotos() { return photos; }
    public void setPhotos(ListTag l) { this.photos = l == null ? new ListTag() : l; }
    public boolean isGovCardBound() { return govCardBound; }
    public void setGovCardBound(boolean b) { this.govCardBound = b; }

    public void addCardHistory(String desc, int amount, boolean incoming) {
        CompoundTag t = new CompoundTag();
        t.putString("Desc", desc == null ? "" : desc);
        t.putInt("Amount", amount);
        t.putBoolean("Incoming", incoming);
        t.putLong("Time", System.currentTimeMillis());
        cardHistory.add(t);
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.put("Passport", passport);
        tag.put("License", license);
        tag.put("WeaponLicense", weaponLicense);
        tag.put("GovId", govId);
        tag.put("Fines", fines);
        tag.put("DraftPassport", draftPassport);
        tag.put("DraftLicense", draftLicense);
        tag.put("DraftWeapon", draftWeapon);
        tag.put("DraftGovId", draftGovId);
        tag.putString("PhoneNumber", getPhoneNumber());
        tag.putString("CardNumber", getCardNumber());
        tag.putInt("CardBalance", cardBalance);
        tag.put("CardHistory", cardHistory);
        tag.put("Photos", photos);
        tag.putBoolean("GovCardBound", govCardBound);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        if (tag == null) return;
        passport = tag.getCompound("Passport");
        license = tag.getCompound("License");
        weaponLicense = tag.getCompound("WeaponLicense");
        govId = tag.getCompound("GovId");
        fines = tag.getList("Fines", 10);
        draftPassport = tag.getCompound("DraftPassport");
        draftLicense = tag.getCompound("DraftLicense");
        draftWeapon = tag.getCompound("DraftWeapon");
        draftGovId = tag.getCompound("DraftGovId");
        phoneNumber = tag.getString("PhoneNumber");
        cardNumber = tag.getString("CardNumber");
        cardBalance = tag.getInt("CardBalance");
        cardHistory = tag.getList("CardHistory", 10);
        photos = tag.getList("Photos", 10);
        govCardBound = tag.getBoolean("GovCardBound");
    }
}