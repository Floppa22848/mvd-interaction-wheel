package com.mvd.wheel.capability;

import com.mvd.wheel.MvdWheelMod;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = MvdWheelMod.MODID)
public class CapabilityEvents {

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(ModCapabilities.ID, new Provider());
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(oldDocs ->
                event.getEntity().getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(newDocs ->
                        newDocs.deserializeNBT(oldDocs.serializeNBT())
                )
        );
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            MvdWorldData wd = MvdWorldData.get(sp.server);
            wd.addKnownPlayer(sp.getUUID(), sp.getName().getString());
            CompoundTag stored = wd.getDocs(sp.getUUID());
            if (!stored.isEmpty()) {
                sp.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> d.deserializeNBT(stored));
            } else {
                sp.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> wd.setDocs(sp.getUUID(), d.serializeNBT()));
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            MvdWorldData wd = MvdWorldData.get(sp.server);
            wd.addKnownPlayer(sp.getUUID(), sp.getName().getString());
            sp.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> wd.setDocs(sp.getUUID(), d.serializeNBT()));
        }
    }

    private static class Provider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
        private final PlayerDocuments docs = new PlayerDocuments();
        private final LazyOptional<PlayerDocuments> opt = LazyOptional.of(() -> docs);

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return ModCapabilities.PLAYER_DOCS.orEmpty(cap, opt);
        }

        @Override
        public CompoundTag serializeNBT() { return docs.serializeNBT(); }

        @Override
        public void deserializeNBT(CompoundTag nbt) { docs.deserializeNBT(nbt); }
    }
}