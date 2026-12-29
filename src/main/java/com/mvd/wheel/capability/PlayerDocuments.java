package com.mvd.wheel.capability;

import net.minecraft.nbt.CompoundTag;

public class PlayerDocuments {
    private CompoundTag passport = new CompoundTag();
    private CompoundTag license = new CompoundTag();

    public CompoundTag getPassport() { return passport; }
    public void setPassport(CompoundTag tag) { this.passport = tag == null ? new CompoundTag() : tag; }

    public CompoundTag getLicense() { return license; }
    public void setLicense(CompoundTag tag) { this.license = tag == null ? new CompoundTag() : tag; }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.put("Passport", passport);
        tag.put("License", license);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        if (tag == null) return;
        passport = tag.getCompound("Passport");
        license = tag.getCompound("License");
    }
}