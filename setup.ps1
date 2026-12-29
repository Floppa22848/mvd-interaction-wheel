$ErrorActionPreference = "Stop"
$utf8 = New-Object System.Text.UTF8Encoding($false)

function Write-File {
    param([string]$Path, [string]$Content)
    $full = Join-Path $PSScriptRoot $Path
    $dir  = Split-Path $full -Parent
    if ($dir -and -not (Test-Path $dir)) {
        New-Item -ItemType Directory -Path $dir -Force | Out-Null
    }
    $Content = $Content -replace "`r`n", "`n"
    [System.IO.File]::WriteAllText($full, $Content, $utf8)
    Write-Host "  created $Path"
}

Write-Host "Scaffolding MVD Interaction Wheel..."

# ---------------- Root ----------------
Write-File "gradle.properties" @'
org.gradle.jvmargs=-Xmx3G
org.gradle.daemon=false
'@

Write-File "settings.gradle" @'
pluginManagement {
    repositories {
        gradlePluginPortal()
        maven { url = 'https://maven.minecraftforge.net/' }
    }
}
rootProject.name = 'mvd-interaction-wheel'
'@

Write-File "build.gradle" @'
plugins {
    id 'eclipse'
    id 'idea'
    id 'net.minecraftforge.gradle' version '[6.0,6.2)'
}

version = '1.0.0'
group = 'com.mvd.wheel'

base { archivesName = 'mvdwheel' }

java.toolchain.languageVersion = JavaLanguageVersion.of(17)

minecraft {
    mappings channel: 'official', version: '1.20.1'
    copyIdeResources = true
    runs {
        client { workingDirectory project.file('run') }
        server { workingDirectory project.file('run') }
    }
}

repositories { mavenCentral() }

dependencies {
    minecraft "net.minecraftforge:forge:1.20.1-47.2.0"
}

tasks.withType(JavaCompile).configureEach {
    options.encoding = 'UTF-8'
}

tasks.named('processResources', ProcessResources).configure {
    filteringCharset = 'UTF-8'
}

tasks.named('jar', Jar).configure {
    manifest {
        attributes([
            'Specification-Title': 'mvdwheel',
            'Specification-Vendor': 'Floppa22848',
            'Specification-Version': '1',
            'Implementation-Title': 'mvd-interaction-wheel',
            'Implementation-Version': project.jar.archiveVersion,
            'Implementation-Vendor': 'Floppa22848',
        ])
    }
}
'@

Write-File ".gitignore" @'
run/
build/
.gradle/
.idea/
*.iml
out/
*.log
'@

# ---------------- GitHub Actions ----------------
Write-File ".github/workflows/build.yml" @'
name: Build Mod

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Setup Gradle
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: 8.1.1

      - name: Build with Gradle
        run: gradle build --no-daemon

      - name: Upload mod jar
        uses: actions/upload-artifact@v4
        with:
          name: mod-jar
          path: build/libs/*.jar
'@

# ---------------- Resources ----------------
Write-File "src/main/resources/META-INF/mods.toml" @'
modLoader="javafml"
loaderVersion="[47,)"
license="MIT"

[[mods]]
modId="mvdwheel"
version="1.0.0"
displayName="MVD Interaction Wheel"
authors="Floppa22848"
description='''Колесо взаимодействий с документами (паспорт, права) и КПК МВД.'''

[[dependencies.mvdwheel]]
    modId="forge"
    mandatory=true
    versionRange="[47,)"
    ordering="NONE"
    side="BOTH"

[[dependencies.mvdwheel]]
    modId="minecraft"
    mandatory=true
    versionRange="[1.20.1,1.21)"
    ordering="NONE"
    side="BOTH"
'@

Write-File "src/main/resources/pack.mcmeta" @'
{
  "pack": {
    "description": "MVD Interaction Wheel resources",
    "pack_format": 15
  }
}
'@

Write-File "src/main/resources/assets/mvdwheel/lang/ru_ru.json" @'
{
  "key.mvdwheel.wheel": "Колесо взаимодействий",
  "category.mvdwheel": "MVD",
  "item.mvdwheel.mvd_tablet": "КПК МВД",
  "mvdwheel.wheel.title": "Документы игрока",
  "mvdwheel.doc.passport": "Паспорт",
  "mvdwheel.doc.license": "Водительское удостоверение",
  "mvdwheel.doc.none": "Нет данных",
  "mvdwheel.passport.series": "Серия",
  "mvdwheel.passport.surname": "Фамилия",
  "mvdwheel.passport.name": "Имя",
  "mvdwheel.passport.patronymic": "Отчество",
  "mvdwheel.passport.gender": "Пол",
  "mvdwheel.passport.birthdate": "Дата рождения",
  "mvdwheel.passport.birthplace": "Место рождения",
  "mvdwheel.passport.issuedby": "Кем выдан",
  "mvdwheel.passport.issuedate": "Дата выдачи",
  "mvdwheel.license.series": "Серия/номер",
  "mvdwheel.license.categories": "Категории",
  "mvdwheel.tablet.register": "Регистрация КПК",
  "mvdwheel.tablet.password": "Пароль",
  "mvdwheel.tablet.enter": "Войти / Зарегистрировать",
  "mvdwheel.tablet.players": "Игроки",
  "mvdwheel.tablet.save": "Сохранить",
  "mvdwheel.tablet.overwrite": "Перезаписать?",
  "mvdwheel.tablet.accessdenied": "Доступ запрещён"
}
'@

Write-File "src/main/resources/assets/mvdwheel/models/item/mvd_tablet.json" @'
{
  "parent": "minecraft:item/generated",
  "textures": {
    "layer0": "mvdwheel:item/mvd_tablet"
  }
}
'@

# ---------------- Java: Main ----------------
Write-File "src/main/java/com/mvd/wheel/MvdWheelMod.java" @'
package com.mvd.wheel;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.registry.ModItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MvdWheelMod.MODID)
public class MvdWheelMod {
    public static final String MODID = "mvdwheel";

    public MvdWheelMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modBus);
        ModCapabilities.register();
        ModNetwork.register();
        MinecraftForge.EVENT_BUS.register(this);
    }
}
'@

# ---------------- Capability ----------------
Write-File "src/main/java/com/mvd/wheel/capability/PlayerDocuments.java" @'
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
'@

Write-File "src/main/java/com/mvd/wheel/capability/ModCapabilities.java" @'
package com.mvd.wheel.capability;

import com.mvd.wheel.MvdWheelMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MvdWheelMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModCapabilities {
    public static final Capability<PlayerDocuments> PLAYER_DOCS =
            CapabilityManager.get(new CapabilityToken<>() {});

    public static final ResourceLocation ID =
            new ResourceLocation(MvdWheelMod.MODID, "player_docs");

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.register(PlayerDocuments.class);
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/capability/CapabilityEvents.java" @'
package com.mvd.wheel.capability;

import com.mvd.wheel.MvdWheelMod;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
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
'@

# ---------------- World Data ----------------
Write-File "src/main/java/com/mvd/wheel/world/MvdWorldData.java" @'
package com.mvd.wheel.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.UUID;

public class MvdWorldData extends SavedData {
    private UUID owner;
    private String passwordHash;

    public static MvdWorldData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                MvdWorldData::load, MvdWorldData::new, "mvd_world_data");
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
'@

# ---------------- Network ----------------
Write-File "src/main/java/com/mvd/wheel/network/ModNetwork.java" @'
package com.mvd.wheel.network;

import com.mvd.wheel.MvdWheelMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    public static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MvdWheelMod.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals
    );

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, RequestWheelDataPacket.class,
                RequestWheelDataPacket::encode, RequestWheelDataPacket::decode,
                RequestWheelDataPacket::handle);
        CHANNEL.registerMessage(id++, WheelDataPacket.class,
                WheelDataPacket::encode, WheelDataPacket::decode,
                WheelDataPacket::handle);
        CHANNEL.registerMessage(id++, SaveDocumentPacket.class,
                SaveDocumentPacket::encode, SaveDocumentPacket::decode,
                SaveDocumentPacket::handle);
        CHANNEL.registerMessage(id++, TabletAuthPacket.class,
                TabletAuthPacket::encode, TabletAuthPacket::decode,
                TabletAuthPacket::handle);
        CHANNEL.registerMessage(id++, TabletAuthResultPacket.class,
                TabletAuthResultPacket::encode, TabletAuthResultPacket::decode,
                TabletAuthResultPacket::handle);
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/network/RequestWheelDataPacket.java" @'
package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class RequestWheelDataPacket {
    private final UUID target;

    public RequestWheelDataPacket(UUID target) { this.target = target; }

    public static void encode(RequestWheelDataPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target);
    }

    public static RequestWheelDataPacket decode(FriendlyByteBuf buf) {
        return new RequestWheelDataPacket(buf.readUUID());
    }

    public static void handle(RequestWheelDataPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            ServerPlayer target = sender.server.getPlayerList().getPlayer(p.target);
            if (target == null) return;
            target.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs ->
                    ModNetwork.CHANNEL.sendTo(new WheelDataPacket(p.target, docs.serializeNBT()), sender)
            );
        });
        ctx.get().setPacketHandled(true);
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/network/WheelDataPacket.java" @'
package com.mvd.wheel.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class WheelDataPacket {
    private final UUID target;
    private final CompoundTag data;

    public WheelDataPacket(UUID target, CompoundTag data) {
        this.target = target;
        this.data = data;
    }

    public static void encode(WheelDataPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target);
        buf.writeNbt(p.data);
    }

    public static WheelDataPacket decode(FriendlyByteBuf buf) {
        return new WheelDataPacket(buf.readUUID(), buf.readNbt());
    }

    public static void handle(WheelDataPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleWheelData(p.target, p.data)
            )
        );
        ctx.get().setPacketHandled(true);
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/network/SaveDocumentPacket.java" @'
package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.utils.DocValidator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class SaveDocumentPacket {
    private final UUID target;
    private final boolean passport;
    private final CompoundTag data;

    public SaveDocumentPacket(UUID target, boolean passport, CompoundTag data) {
        this.target = target;
        this.passport = passport;
        this.data = data;
    }

    public static void encode(SaveDocumentPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target);
        buf.writeBoolean(p.passport);
        buf.writeNbt(p.data);
    }

    public static SaveDocumentPacket decode(FriendlyByteBuf buf) {
        return new SaveDocumentPacket(buf.readUUID(), buf.readBoolean(), buf.readNbt());
    }

    public static void handle(SaveDocumentPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            ServerPlayer target = sender.server.getPlayerList().getPlayer(p.target);
            if (target == null) return;

            String error = p.passport
                    ? DocValidator.validatePassport(p.data)
                    : DocValidator.validateLicense(p.data);
            if (error != null) {
                sender.sendSystemMessage(Component.literal("§cОшибка: " + error));
                return;
            }

            target.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                if (p.passport) docs.setPassport(p.data);
                else docs.setLicense(p.data);
                sender.sendSystemMessage(Component.literal("§aДокумент сохранён для " + target.getName().getString()));
                ModNetwork.CHANNEL.sendTo(new WheelDataPacket(p.target, docs.serializeNBT()), sender);
            });
        });
        ctx.get().setPacketHandled(true);
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/network/TabletAuthPacket.java" @'
package com.mvd.wheel.network;

import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class TabletAuthPacket {
    private final String password;

    public TabletAuthPacket(String password) { this.password = password; }

    public static void encode(TabletAuthPacket p, FriendlyByteBuf buf) {
        buf.writeUtf(p.password, 64);
    }

    public static TabletAuthPacket decode(FriendlyByteBuf buf) {
        return new TabletAuthPacket(buf.readUtf(64));
    }

    public static void handle(TabletAuthPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            if (p.password.length() < 4) {
                ModNetwork.CHANNEL.sendTo(new TabletAuthResultPacket(false, "Пароль минимум 4 символа", new ArrayList<>(), new ArrayList<>()), sender);
                return;
            }
            MvdWorldData data = MvdWorldData.get(sender.server);
            if (!data.isRegistered()) {
                data.register(sender.getUUID(), p.password);
            } else if (!data.checkPassword(sender.getUUID(), p.password)) {
                ModNetwork.CHANNEL.sendTo(new TabletAuthResultPacket(false, "Доступ запрещён", new ArrayList<>(), new ArrayList<>()), sender);
                return;
            }

            List<UUID> uuids = new ArrayList<>();
            List<String> names = new ArrayList<>();
            for (ServerPlayer sp : sender.server.getPlayerList().getPlayers()) {
                uuids.add(sp.getUUID());
                names.add(sp.getName().getString());
            }
            ModNetwork.CHANNEL.sendTo(new TabletAuthResultPacket(true, "OK", uuids, names), sender);
        });
        ctx.get().setPacketHandled(true);
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/network/TabletAuthResultPacket.java" @'
package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class TabletAuthResultPacket {
    private final boolean success;
    private final String message;
    private final List<UUID> uuids;
    private final List<String> names;

    public TabletAuthResultPacket(boolean success, String message, List<UUID> uuids, List<String> names) {
        this.success = success;
        this.message = message;
        this.uuids = uuids;
        this.names = names;
    }

    public static void encode(TabletAuthResultPacket p, FriendlyByteBuf buf) {
        buf.writeBoolean(p.success);
        buf.writeUtf(p.message, 128);
        buf.writeInt(p.uuids.size());
        for (int i = 0; i < p.uuids.size(); i++) {
            buf.writeUUID(p.uuids.get(i));
            buf.writeUtf(p.names.get(i), 64);
        }
    }

    public static TabletAuthResultPacket decode(FriendlyByteBuf buf) {
        boolean ok = buf.readBoolean();
        String msg = buf.readUtf(128);
        int size = buf.readInt();
        List<UUID> uuids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            uuids.add(buf.readUUID());
            names.add(buf.readUtf(64));
        }
        return new TabletAuthResultPacket(ok, msg, uuids, names);
    }

    public static void handle(TabletAuthResultPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleTabletAuth(p.success, p.message, p.uuids, p.names)
            )
        );
        ctx.get().setPacketHandled(true);
    }
}
'@

# ---------------- Utils ----------------
Write-File "src/main/java/com/mvd/wheel/utils/DocValidator.java" @'
package com.mvd.wheel.utils;

import net.minecraft.nbt.CompoundTag;

public class DocValidator {
    public static String validatePassport(CompoundTag t) {
        String series = t.getString("Series").trim();
        if (!series.matches("\\d{6}")) return "Серия должна быть 6 цифр";
        if (t.getString("Surname").trim().isEmpty()) return "Укажите фамилию";
        if (t.getString("Name").trim().isEmpty()) return "Укажите имя";
        if (!isValidDate(t.getString("BirthDate"))) return "Дата рождения: ДД.ММ.ГГГГ";
        if (t.getString("BirthPlace").trim().isEmpty()) return "Укажите место рождения";
        if (t.getString("IssuedBy").trim().isEmpty()) return "Укажите кем выдан";
        if (!isValidDate(t.getString("IssueDate"))) return "Дата выдачи: ДД.ММ.ГГГГ";
        return null;
    }

    public static String validateLicense(CompoundTag t) {
        if (t.getString("Series").trim().isEmpty()) return "Укажите серию/номер";
        if (t.getString("FullName").trim().isEmpty()) return "Укажите ФИО";
        if (!isValidDate(t.getString("BirthDate"))) return "Дата рождения: ДД.ММ.ГГГГ";
        if (t.getString("Categories").trim().isEmpty()) return "Укажите категории";
        if (!isValidDate(t.getString("IssueDate"))) return "Дата выдачи: ДД.ММ.ГГГГ";
        if (!isValidDate(t.getString("ExpiryDate"))) return "Дата окончания: ДД.ММ.ГГГГ";
        if (t.getString("IssuedBy").trim().isEmpty()) return "Укажите кем выдано";
        return null;
    }

    public static boolean isValidDate(String s) {
        return s != null && s.matches("\\d{2}\\.\\d{2}\\.\\d{4}");
    }
}
'@

# ---------------- Registry + Item ----------------
Write-File "src/main/java/com/mvd/wheel/registry/ModItems.java" @'
package com.mvd.wheel.registry;

import com.mvd.wheel.MvdWheelMod;
import com.mvd.wheel.item.MvdTabletItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = MvdWheelMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MvdWheelMod.MODID);

    public static final RegistryObject<Item> MVD_TABLET = ITEMS.register("mvd_tablet",
            () -> new MvdTabletItem(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    @SubscribeEvent
    public static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(MVD_TABLET);
        }
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/item/MvdTabletItem.java" @'
package com.mvd.wheel.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.util.List;

public class MvdTabletItem extends Item {
    public MvdTabletItem(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    com.mvd.wheel.client.ClientHooks.openTabletLogin());
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7КПК сотрудника МВД РФ"));
    }
}
'@

# ---------------- Client ----------------
Write-File "src/main/java/com/mvd/wheel/client/KeyBindings.java" @'
package com.mvd.wheel.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static final KeyMapping WHEEL = new KeyMapping(
            "key.mvdwheel.wheel",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Y,
            "category.mvdwheel"
    );
}
'@

Write-File "src/main/java/com/mvd/wheel/client/ClientSetup.java" @'
package com.mvd.wheel.client;

import com.mvd.wheel.MvdWheelMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MvdWheelMod.MODID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup {
    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(KeyBindings.WHEEL);
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/client/ClientDocCache.java" @'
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
'@

Write-File "src/main/java/com/mvd/wheel/client/ClientHooks.java" @'
package com.mvd.wheel.client;

import com.mvd.wheel.client.gui.TabletLoginScreen;
import net.minecraft.client.Minecraft;

public class ClientHooks {
    public static void openTabletLogin() {
        if (Minecraft.getInstance().player != null) {
            ClientSoundHelper.playTabletBeep();
            Minecraft.getInstance().setScreen(new TabletLoginScreen());
        }
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/client/ClientSoundHelper.java" @'
package com.mvd.wheel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class ClientSoundHelper {
    private static void play(String id, float volume, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        SoundEvent ev = BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("minecraft", id));
        if (ev != null) mc.player.playSound(ev, volume, pitch);
    }

    public static void playWheelSelect() {
        play("ui.button.click", 0.7f, 1.5f);
        play("block.note_block.hat", 0.5f, 1.8f);
    }

    public static void playPageTurn() {
        play("item.book.page_turn", 0.8f, 1.0f);
    }

    public static void playTabletBeep() {
        play("note_block.pling", 0.7f, 2.0f);
    }

    public static void playError() {
        play("note_block.bass", 0.7f, 0.5f);
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/client/ClientPacketHandler.java" @'
package com.mvd.wheel.client;

import com.mvd.wheel.client.gui.TabletLoginScreen;
import com.mvd.wheel.client.gui.TabletMainScreen;
import com.mvd.wheel.client.gui.WheelScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

import java.util.List;
import java.util.UUID;

public class ClientPacketHandler {
    public static void handleWheelData(UUID target, CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            ClientDocCache.set(target, data);
            if (mc.screen instanceof WheelScreen ws && ws.target.getUUID().equals(target)) {
                ws.onDataReceived();
            } else if (mc.screen instanceof TabletMainScreen ts) {
                ts.onPlayerDataReceived(target, data);
            }
        });
    }

    public static void handleTabletAuth(boolean success, String message, List<UUID> uuids, List<String> names) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (success) {
                ClientSoundHelper.playTabletBeep();
                mc.setScreen(new TabletMainScreen(uuids, names));
            } else {
                ClientSoundHelper.playError();
                if (mc.screen instanceof TabletLoginScreen ls) {
                    ls.setError(message);
                }
            }
        });
    }
}
'@

Write-File "src/main/java/com/mvd/wheel/client/ClientEvents.java" @'
package com.mvd.wheel.client;

import com.mvd.wheel.MvdWheelMod;
import com.mvd.wheel.client.gui.WheelScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MvdWheelMod.MODID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        while (KeyBindings.WHEEL.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) return;
            if (mc.hitResult instanceof EntityHitResult hit
                    && hit.getEntity() instanceof Player target
                    && target != mc.player) {
                ClientSoundHelper.playWheelSelect();
                mc.setScreen(new WheelScreen(target));
            }
        }
    }
}
'@

# ---------------- GUI: Wheel ----------------
Write-File "src/main/java/com/mvd/wheel/client/gui/WheelScreen.java" @'
package com.mvd.wheel.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;

public class WheelScreen extends Screen {
    public final Player target;
    private int hoveredSector = -1;

    private static final double[][] SECTORS = {
            {-135, -45}, // 0 Паспорт
            {-45, 45},   // 1 Права
            {45, 135},   // 2 Закрыть
            {135, 225}   // 3 Пусто
    };
    private static final String[] LABELS = {"Паспорт", "Права", "Закрыть", ""};
    private static final int[] COLORS = {0xCC3333, 0x2E7D32, 0x555555, 0x333333};

    public WheelScreen(Player target) {
        super(Component.literal("Колесо взаимодействий"));
        this.target = target;
    }

    @Override
    protected void init() {
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(target.getUUID()));
    }

    public void onDataReceived() {}

    private int getSector(double mouseX, double mouseY) {
        int cx = width / 2, cy = height / 2;
        double dx = mouseX - cx, dy = mouseY - cy;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 32 || dist > 105) return -1;
        double ang = Math.toDegrees(Math.atan2(dy, dx));
        if (ang < -135) ang += 360;
        for (int i = 0; i < SECTORS.length; i++) {
            if (ang >= SECTORS[i][0] && ang < SECTORS[i][1]) return i;
        }
        return -1;
    }

    private void drawSector(GuiGraphics g, double a0, double a1, int rIn, int rOut, int color) {
        int cx = width / 2, cy = height / 2;
        float r = ((color >> 16) & 0xFF) / 255f;
        float gr = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        float al = ((color >> 24) & 0xFF) / 255f;
        Matrix4f m = g.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder buf = Tesselator.getInstance().getBuilder();
        buf.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        int steps = 24;
        for (int i = 0; i <= steps; i++) {
            double ang = Math.toRadians(a0 + (a1 - a0) * i / steps);
            float cos = (float) Math.cos(ang), sin = (float) Math.sin(ang);
            buf.vertex(m, cx + cos * rOut, cy + sin * rOut, 0).color(r, gr, b, al).endVertex();
            buf.vertex(m, cx + cos * rIn, cy + sin * rIn, 0).color(r, gr, b, al).endVertex();
        }
        Tesselator.getInstance().end();
        RenderSystem.disableBlend();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int cx = width / 2, cy = height / 2;
        int sec = getSector(mouseX, mouseY);
        if (sec != hoveredSector) {
            if (sec != -1) ClientSoundHelper.playWheelSelect();
            hoveredSector = sec;
        }

        drawSector(g, 0, 360, 0, 30, 0xCC101820);
        for (int i = 0; i < SECTORS.length; i++) {
            int col = COLORS[i];
            if (i == hoveredSector) col = (col & 0xFFFFFF) | 0xFF000000;
            else col = (col & 0xFFFFFF) | 0xAA000000;
            drawSector(g, SECTORS[i][0], SECTORS[i][1], 34, 100, col);
        }

        g.drawCenteredString(font, target.getName(), cx, cy - 4, 0xFFFFFF);

        for (int i = 0; i < 3; i++) {
            double mid = Math.toRadians((SECTORS[i][0] + SECTORS[i][1]) / 2.0);
            int lx = (int) (cx + Math.cos(mid) * 68);
            int ly = (int) (cy + Math.sin(mid) * 68);
            g.drawCenteredString(font, LABELS[i], lx, ly - 4, 0xFFFFFF);
        }
        g.drawCenteredString(font, "Цель: " + target.getName().getString(), cx, 10, 0xAAAAAA);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int sec = getSector(mouseX, mouseY);
            if (sec == 0) {
                CompoundTag all = ClientDocCache.get(target.getUUID());
                if (all != null && !all.getCompound("Passport").isEmpty()) {
                    ClientSoundHelper.playPageTurn();
                    minecraft.setScreen(new DocumentScreen(target, true));
                } else ClientSoundHelper.playError();
                return true;
            } else if (sec == 1) {
                CompoundTag all = ClientDocCache.get(target.getUUID());
                if (all != null && !all.getCompound("License").isEmpty()) {
                    ClientSoundHelper.playPageTurn();
                    minecraft.setScreen(new DocumentScreen(target, false));
                } else ClientSoundHelper.playError();
                return true;
            } else if (sec == 2) {
                onClose();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
'@

# ---------------- GUI: Document ----------------
Write-File "src/main/java/com/mvd/wheel/client/gui/DocumentScreen.java" @'
package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public class DocumentScreen extends Screen {
    private final Player target;
    private final boolean passport;
    private CompoundTag data;

    public DocumentScreen(Player target, boolean passport) {
        super(Component.literal(passport ? "Паспорт РФ" : "Водительское удостоверение"));
        this.target = target;
        this.passport = passport;
    }

    @Override
    protected void init() {
        CompoundTag all = ClientDocCache.get(target.getUUID());
        if (all != null) {
            data = passport ? all.getCompound("Passport") : all.getCompound("License");
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = width / 2 - 170, y = height / 2 - 115;
        int w = 340, h = 230;

        if (passport) {
            g.fill(x, y, x + w, y + h, 0xFF7A1212);
            g.fill(x + 8, y + 8, x + w - 8, y + h - 8, 0xFF9E1B1B);
            g.drawCenteredString(font, "РОССИЙСКАЯ ФЕДЕРАЦИЯ", width / 2, y + 14, 0xFFD4AF37);
            g.drawCenteredString(font, "ПАСПОРТ ГРАЖДАНИНА РФ", width / 2, y + 28, 0xFFFFFF);
        } else {
            g.fill(x, y, x + w, y + h, 0xFF2B6CB0);
            g.fill(x + 8, y + 8, x + w - 8, y + h - 8, 0xFFF0F4F8);
            g.drawCenteredString(font, "РОССИЙСКАЯ ФЕДЕРАЦИЯ", width / 2, y + 12, 0xFF1A365D);
            g.drawCenteredString(font, "ВОДИТЕЛЬСКОЕ УДОСТОВЕРЕНИЕ", width / 2, y + 24, 0xFF1A365D);
        }

        if (data == null || data.isEmpty()) {
            g.drawCenteredString(font, "Нет данных", width / 2, height / 2, passport ? 0xFFFFFF : 0xFF000000);
            return;
        }

        int textCol = passport ? 0xFFFFFF : 0xFF111111;
        int line = y + 46;
        if (passport) {
            draw(g, x + 18, line, "Серия: " + data.getString("Series"), textCol); line += 18;
            draw(g, x + 18, line, "Фамилия: " + data.getString("Surname"), textCol); line += 18;
            draw(g, x + 18, line, "Имя: " + data.getString("Name"), textCol); line += 18;
            draw(g, x + 18, line, "Отчество: " + data.getString("Patronymic"), textCol); line += 18;
            draw(g, x + 18, line, "Пол: " + data.getString("Gender"), textCol); line += 18;
            draw(g, x + 18, line, "Дата рождения: " + data.getString("BirthDate"), textCol); line += 18;
            draw(g, x + 18, line, "Место рождения: " + data.getString("BirthPlace"), textCol); line += 18;
            draw(g, x + 18, line, "Кем выдан: " + data.getString("IssuedBy"), textCol); line += 18;
            draw(g, x + 18, line, "Дата выдачи: " + data.getString("IssueDate"), textCol); line += 18;
            draw(g, x + 18, line, "Срок действия: бессрочно", textCol);
        } else {
            draw(g, x + 18, line, "Серия/номер: " + data.getString("Series"), textCol); line += 18;
            draw(g, x + 18, line, "ФИО: " + data.getString("FullName"), textCol); line += 18;
            draw(g, x + 18, line, "Дата рождения: " + data.getString("BirthDate"), textCol); line += 18;
            draw(g, x + 18, line, "Категории: " + data.getString("Categories"), textCol); line += 18;
            draw(g, x + 18, line, "Дата выдачи: " + data.getString("IssueDate"), textCol); line += 18;
            draw(g, x + 18, line, "Действительно до: " + data.getString("ExpiryDate"), textCol); line += 18;
            draw(g, x + 18, line, "Кем выдано: " + data.getString("IssuedBy"), textCol);
        }

        g.drawCenteredString(font, "Владелец: " + target.getName().getString(), width / 2, y + h - 18, textCol);
    }

    private void draw(GuiGraphics g, int x, int y, String text, int color) {
        g.drawString(font, text, x, y, color);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
'@

# ---------------- GUI: Tablet Login ----------------
Write-File "src/main/java/com/mvd/wheel/client/gui/TabletLoginScreen.java" @'
package com.mvd.wheel.client.gui;

import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.TabletAuthPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TabletLoginScreen extends Screen {
    private EditBox passwordField;
    private String error = "";

    public TabletLoginScreen() {
        super(Component.literal("КПК МВД — Вход"));
    }

    public void setError(String msg) { this.error = msg; }

    @Override
    protected void init() {
        int cx = width / 2, cy = height / 2;
        passwordField = new EditBox(font, cx - 90, cy - 20, 180, 20, Component.literal("Пароль"));
        passwordField.setFormatter((text, pos) -> Component.literal("*".repeat(text.length())));
        addRenderableWidget(passwordField);

        addRenderableWidget(new Button.Builder(Component.literal("Войти / Зарегистрировать"), b ->
                ModNetwork.CHANNEL.sendToServer(new TabletAuthPacket(passwordField.getValue())))
                .bounds(cx - 90, cy + 12, 180, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = width / 2 - 140, y = height / 2 - 90;
        g.fill(x, y, x + 280, y + 180, 0xDD0B192C);
        g.drawCenteredString(font, "КПК МВД РФ", width / 2, y + 16, 0xFF4FC3F7);
        g.drawCenteredString(font, "Введите пароль (первый вход = регистрация)", width / 2, y + 34, 0xFFAAAAAA);
        if (!error.isEmpty()) {
            g.drawCenteredString(font, error, width / 2, height / 2 + 44, 0xFFFF5555);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
'@

# ---------------- GUI: Tablet Main ----------------
Write-File "src/main/java/com/mvd/wheel/client/gui/TabletMainScreen.java" @'
package com.mvd.wheel.client.gui;

import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import com.mvd.wheel.network.SaveDocumentPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TabletMainScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private UUID selectedUuid = null;
    private String selectedName = "";
    private boolean passportTab = true;
    private int page = 0;
    private boolean pendingOverwrite = false;

    private final List<EditBox> passFields = new ArrayList<>();
    private final List<EditBox> licFields = new ArrayList<>();
    private final List<Button> passFieldButtons = new ArrayList<>();
    private final List<Button> listButtons = new ArrayList<>();
    private Button saveBtn;
    private Button tabPassBtn, tabLicBtn;
    private String status = "";

    public TabletMainScreen(List<UUID> uuids, List<String> names) {
        super(Component.literal("КПК МВД"));
        this.uuids = uuids;
        this.names = names;
    }

    @Override
    protected void init() {
        listButtons.clear();
        passFields.clear();
        licFields.clear();
        passFieldButtons.clear();

        int leftX = 20, topY = 60;
        int cx = width / 2, cy = height / 2;

        // Tabs
        tabPassBtn = new Button.Builder(Component.literal("Паспорт"), b -> {
            passportTab = true; pendingOverwrite = false; updateVisibility();
        }).bounds(cx - 90, 25, 90, 20).build();
        addRenderableWidget(tabPassBtn);

        tabLicBtn = new Button.Builder(Component.literal("Права"), b -> {
            passportTab = false; pendingOverwrite = false; updateVisibility();
        }).bounds(cx, 25, 90, 20).build();
        addRenderableWidget(tabLicBtn);

        // Player list buttons (8 per page)
        int perPage = 8;
        int start = page * perPage;
        for (int i = 0; i < perPage && start + i < uuids.size(); i++) {
            int idx = start + i;
            UUID u = uuids.get(idx);
            String n = names.get(idx);
            Button pb = new Button.Builder(Component.literal(n), b -> selectPlayer(u, n))
                    .bounds(leftX, topY + i * 24, 110, 20).build();
            listButtons.add(pb);
            addRenderableWidget(pb);
        }

        addRenderableWidget(new Button.Builder(Component.literal("<"), b -> {
            if (page > 0) { page--; rebuildWidgets(); }
        }).bounds(leftX, topY + 200, 50, 20).build());

        addRenderableWidget(new Button.Builder(Component.literal(">"), b -> {
            if ((page + 1) * perPage < uuids.size()) { page++; rebuildWidgets(); }
        }).bounds(leftX + 60, topY + 200, 50, 20).build());

        // Passport fields
        String[] pKeys = {"Series","Surname","Name","Patronymic","Gender","BirthDate","BirthPlace","IssuedBy","IssueDate"};
        int fy = 70;
        for (String k : pKeys) {
            EditBox eb = new EditBox(font, cx - 100, fy, 150, 16, Component.literal(k));
            passFields.add(eb);
            addRenderableWidget(eb);
            Button b = new Button.Builder(Component.literal("..."), x -> {}).bounds(cx - 120, fy, 16, 16).build();
            passFieldButtons.add(b);
            addRenderableWidget(b);
            fy += 19;
        }

        // License fields
        String[] lKeys = {"Series","FullName","BirthDate","Categories","IssueDate","ExpiryDate","IssuedBy"};
        fy = 70;
        for (String k : lKeys) {
            EditBox eb = new EditBox(font, cx - 100, fy, 150, 16, Component.literal(k));
            licFields.add(eb);
            addRenderableWidget(eb);
            fy += 22;
        }

        saveBtn = new Button.Builder(Component.literal("Сохранить"), b -> onSave())
                .bounds(cx - 80, height - 35, 160, 20).build();
        addRenderableWidget(saveBtn);

        updateVisibility();
    }

    private void selectPlayer(UUID u, String n) {
        selectedUuid = u;
        selectedName = n;
        pendingOverwrite = false;
        status = "Загрузка...";
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(u));
    }

    public void onPlayerDataReceived(UUID target, CompoundTag all) {
        if (selectedUuid == null || !selectedUuid.equals(target)) return;
        CompoundTag p = all.getCompound("Passport");
        if (!p.isEmpty()) {
            passFields.get(0).setValue(p.getString("Series"));
            passFields.get(1).setValue(p.getString("Surname"));
            passFields.get(2).setValue(p.getString("Name"));
            passFields.get(3).setValue(p.getString("Patronymic"));
            passFields.get(4).setValue(p.getString("Gender"));
            passFields.get(5).setValue(p.getString("BirthDate"));
            passFields.get(6).setValue(p.getString("BirthPlace"));
            passFields.get(7).setValue(p.getString("IssuedBy"));
            passFields.get(8).setValue(p.getString("IssueDate"));
        }
        CompoundTag l = all.getCompound("License");
        if (!l.isEmpty()) {
            licFields.get(0).setValue(l.getString("Series"));
            licFields.get(1).setValue(l.getString("FullName"));
            licFields.get(2).setValue(l.getString("BirthDate"));
            licFields.get(3).setValue(l.getString("Categories"));
            licFields.get(4).setValue(l.getString("IssueDate"));
            licFields.get(5).setValue(l.getString("ExpiryDate"));
            licFields.get(6).setValue(l.getString("IssuedBy"));
        }
        status = "Данные загружены: " + selectedName;
    }

    private void updateVisibility() {
        for (int i = 0; i < passFields.size(); i++) {
            passFields.get(i).setVisible(passportTab);
            passFieldButtons.get(i).setVisible(passportTab);
        }
        for (EditBox eb : licFields) eb.setVisible(!passportTab);
        if (tabPassBtn != null) tabPassBtn.active = !passportTab;
        if (tabLicBtn != null) tabLicBtn.active = passportTab;
        if (saveBtn != null) saveBtn.setMessage(Component.literal(pendingOverwrite ? "Перезаписать?" : "Сохранить"));
    }

    private void onSave() {
        if (selectedUuid == null) { status = "Выберите игрока слева"; return; }
        CompoundTag tag = new CompoundTag();
        if (passportTab) {
            tag.putString("Series", passFields.get(0).getValue().trim());
            tag.putString("Surname", passFields.get(1).getValue().trim());
            tag.putString("Name", passFields.get(2).getValue().trim());
            tag.putString("Patronymic", passFields.get(3).getValue().trim());
            tag.putString("Gender", passFields.get(4).getValue().trim());
            tag.putString("BirthDate", passFields.get(5).getValue().trim());
            tag.putString("BirthPlace", passFields.get(6).getValue().trim());
            tag.putString("IssuedBy", passFields.get(7).getValue().trim());
            tag.putString("IssueDate", passFields.get(8).getValue().trim());
        } else {
            tag.putString("Series", licFields.get(0).getValue().trim());
            tag.putString("FullName", licFields.get(1).getValue().trim());
            tag.putString("BirthDate", licFields.get(2).getValue().trim());
            tag.putString("Categories", licFields.get(3).getValue().trim());
            tag.putString("IssueDate", licFields.get(4).getValue().trim());
            tag.putString("ExpiryDate", licFields.get(5).getValue().trim());
            tag.putString("IssuedBy", licFields.get(6).getValue().trim());
        }
        if (!pendingOverwrite) {
            pendingOverwrite = true;
            saveBtn.setMessage(Component.literal("Перезаписать?"));
            return;
        }
        pendingOverwrite = false;
        saveBtn.setMessage(Component.literal("Сохранить"));
        ModNetwork.CHANNEL.sendToServer(new SaveDocumentPacket(selectedUuid, passportTab, tag));
        status = "Отправлено на сервер";
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        g.fill(0, 0, width, height, 0xCC0B192C);
        g.drawString(font, "КПК МВД | Список игроков:", 20, 42, 0xFF4FC3F7);
        g.drawString(font, "Выбран: " + (selectedName.isEmpty() ? "—" : selectedName), width / 2 - 100, 50, 0xFFFFD54F);
        if (!status.isEmpty()) g.drawString(font, status, 20, height - 25, 0xFFAAAAAA);

        // Field labels
        int cx = width / 2;
        String[] pLabels = {"Серия (6 цифр)","Фамилия","Имя","Отчество","Пол (М/Ж)","Дата рожд.","Место рожд.","Кем выдан","Дата выдачи"};
        String[] lLabels = {"Серия/номер","ФИО","Дата рожд.","Категории","Дата выдачи","Действ. до","Кем выдано"};
        if (passportTab) {
            for (int i = 0; i < pLabels.length; i++) g.drawString(font, pLabels[i], cx - 160, 74 + i * 19, 0xFFFFFF);
        } else {
            for (int i = 0; i < lLabels.length; i++) g.drawString(font, lLabels[i], cx - 160, 74 + i * 22, 0xFFFFFF);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
'@

# ---------------- Icon generation ----------------
try {
    Add-Type -AssemblyName System.Drawing
    $pngPath = Join-Path $PSScriptRoot "src/main/resources/assets/mvdwheel/textures/item/mvd_tablet.png"
    $dir = Split-Path $pngPath -Parent
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
    $bmp = New-Object System.Drawing.Bitmap 16,16
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.Clear([System.Drawing.Color]::FromArgb(20,35,60))
    $brush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(0,200,255))
    $g.FillRectangle($brush, 2, 2, 12, 9)
    $g.FillRectangle($brush, 6, 12, 4, 2)
    $bmp.Save($pngPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Host "  created mvd_tablet.png"
} catch {
    Write-Host "  (skip png icon: $($_.Exception.Message))"
}

Write-Host ""
Write-Host "=== DONE ==="
Write-Host "Next: git add . ; git commit -m 'init: MVD Interaction Wheel' ; git push"