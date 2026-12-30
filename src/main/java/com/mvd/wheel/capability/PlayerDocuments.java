package com.mvd.wheel.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public class PlayerDocuments {
    private CompoundTag passport = new CompoundTag();
    private CompoundTag license = new CompoundTag();
    private CompoundTag weaponLicense = new CompoundTag();
    private CompoundTag govId = new CompoundTag();
    private String phoneNumber = "";
    private ListTag fines = new ListTag();
    private CompoundTag draftPassport = new CompoundTag();
    private CompoundTag draftLicense = new CompoundTag();
    private CompoundTag draftWeapon = new CompoundTag();
    private CompoundTag draftGovId = new CompoundTag();

    public CompoundTag getPassport() { return passport; }
    public void setPassport(CompoundTag tag) { this.passport = tag == null ? new CompoundTag() : tag; }
    public CompoundTag getLicense() { return license; }
    public void setLicense(CompoundTag tag) { this.license = tag == null ? new CompoundTag() : tag; }
    public CompoundTag getWeaponLicense() { return weaponLicense; }
    public void setWeaponLicense(CompoundTag tag) { this.weaponLicense = tag == null ? new CompoundTag() : tag; }
    public CompoundTag getGovId() { return govId; }
    public String getPhoneNumber() { return phoneNumber == null ? "" : phoneNumber; }
    public void setPhoneNumber(String n) { this.phoneNumber = n == null ? "" : n; }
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

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.put("Passport", passport);
        tag.put("License", license);
        tag.put("WeaponLicense", weaponLicense);
        tag.put("GovId", govId);
        tag.putString("PhoneNumber", getPhoneNumber());
        tag.put("Fines", fines);
        tag.put("DraftPassport", draftPassport);
        tag.put("DraftLicense", draftLicense);
        tag.put("DraftWeapon", draftWeapon);
        tag.put("DraftGovId", draftGovId);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        if (tag == null) return;
        passport = tag.getCompound("Passport");
        license = tag.getCompound("License");
        weaponLicense = tag.getCompound("WeaponLicense");
        govId = tag.getCompound("GovId");
        phoneNumber = tag.getString("PhoneNumber");
        fines = tag.getList("Fines", 10);
        draftPassport = tag.getCompound("DraftPassport");
        draftLicense = tag.getCompound("DraftLicense");
        draftWeapon = tag.getCompound("DraftWeapon");
        draftGovId = tag.getCompound("DraftGovId");
    }
}