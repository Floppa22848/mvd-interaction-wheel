package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.DocFont;
import com.mvd.wheel.utils.DocValidator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class DocumentScreen extends Screen {
    private final Player target;
    private final int docType;
    private CompoundTag data;
    private ResourceLocation skin;

    public DocumentScreen(Player target, int docType) {
        super(Component.literal(switch (docType) {
            case 0 -> "Паспорт РФ";
            case 1 -> "Водительское удостоверение";
            case 2 -> "Лицензия на оружие";
            case 3 -> "Удостоверение Гос. Служащего";
            default -> "Документ";
        }));
        this.target = target;
        this.docType = docType;
    }

    @Override
    protected void init() {
        CompoundTag all = ClientDocCache.get(target.getUUID());
        if (all != null) {
            data = switch (docType) {
                case 0 -> all.getCompound("Passport");
                case 1 -> all.getCompound("License");
                case 2 -> all.getCompound("WeaponLicense");
                case 3 -> all.getCompound("GovId");
                default -> all.getCompound("Passport");
            };
        }
        if (target instanceof AbstractClientPlayer acp) {
            skin = acp.getSkinTextureLocation();
        } else {
            skin = DefaultPlayerSkin.getDefaultSkin(target.getUUID());
        }
    }

    private String trim(String s, int maxWidth) {
        return Minecraft.getInstance().font.plainSubstrByWidth(s, maxWidth);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int w = Math.min(400, width - 16);
        int h = Math.min(280, height - 16);
        int x = (width - w) / 2;
        int y = (height - h) / 2;

        int outer, inner, header;
        String title1, title2;
        if (docType == 0) {
            outer = 0xFF6B1E1E; inner = 0xFFF3E9D2; header = 0xFF7A2020;
            title1 = "РОССИЙСКАЯ ФЕДЕРАЦИЯ"; title2 = "ПАСПОРТ ГРАЖДАНИНА РФ";
        } else if (docType == 1) {
            outer = 0xFF1C4F82; inner = 0xFFF8FBFF; header = 0xFF2B6CB0;
            title1 = "РОССИЙСКАЯ ФЕДЕРАЦИЯ"; title2 = "ВОДИТЕЛЬСКОЕ УДОСТОВЕРЕНИЕ";
        } else if (docType == 2) {
            outer = 0xFF3B4A3F; inner = 0xFFF2F5EE; header = 0xFF344E41;
            title1 = "РОССИЙСКАЯ ФЕДЕРАЦИЯ"; title2 = "ЛИЦЕНЗИЯ НА ОРУЖИЕ";
        } else {
            outer = 0xFF1F3A5F; inner = 0xFFF0F4F8; header = 0xFF2C5282;
            title1 = "РОССИЙСКАЯ ФЕДЕРАЦИЯ"; title2 = "УДОСТОВЕРЕНИЕ ГОС. СЛУЖАЩЕГО";
        }

        g.fill(x, y, x + w, y + h, outer);
        g.fill(x + 6, y + 6, x + w - 6, y + h - 6, inner);
        g.fill(x + 6, y + 6, x + w - 6, y + 40, header);

        DocFont.drawCentered(g, title1, width / 2, y + 11, 0xFFFFFFFF);
        DocFont.drawCentered(g, title2, width / 2, y + 24, 0xFFFFFFFF);

        if (data == null || data.isEmpty()) {
            DocFont.drawCentered(g, "Нет данных", width / 2, height / 2, 0xFF333333);
            return;
        }

        int faceSize = 28;
        int faceX = x + w - faceSize - 14;
        int faceY = y + 44;
        g.fill(faceX - 2, faceY - 2, faceX + faceSize + 2, faceY + faceSize + 2, 0xFF222222);
        PlayerFaceRenderer.draw(g, skin, faceX, faceY, faceSize);

        int textCol = 0xFF1A1A1A;
        int textMaxW = w - faceSize - 48;
        int line = y + 48;
        boolean expired = false;

        if (docType == 0) {
            DocFont.draw(g, trim("Серия: " + data.getString("Series"), textMaxW), x + 14, line, textCol); line += 15;
            DocFont.draw(g, trim("Фамилия: " + data.getString("Surname"), textMaxW), x + 14, line, textCol); line += 15;
            DocFont.draw(g, trim("Имя: " + data.getString("Name"), textMaxW), x + 14, line, textCol); line += 15;
            DocFont.draw(g, trim("Отчество: " + data.getString("Patronymic"), textMaxW), x + 14, line, textCol); line += 15;
            DocFont.draw(g, trim("Пол: " + data.getString("Gender"), textMaxW), x + 14, line, textCol); line += 15;
            DocFont.draw(g, trim("Дата рождения: " + data.getString("BirthDate"), textMaxW), x + 14, line, textCol); line += 15;
            DocFont.draw(g, trim("Место рождения: " + data.getString("BirthPlace"), textMaxW), x + 14, line, textCol); line += 15;
            DocFont.draw(g, trim("Кем выдан: " + data.getString("IssuedBy"), textMaxW), x + 14, line, textCol); line += 15;
            DocFont.draw(g, trim("Дата выдачи: " + data.getString("IssueDate"), textMaxW), x + 14, line, textCol); line += 15;
            DocFont.draw(g, "Срок действия: бессрочно", x + 14, line, textCol);
        } else if (docType == 1) {
            expired = DocValidator.isExpired(data.getString("ExpiryDate"));
            DocFont.draw(g, trim("Серия/номер: " + data.getString("Series"), textMaxW), x + 14, line, textCol); line += 17;
            DocFont.draw(g, trim("ФИО: " + data.getString("FullName"), textMaxW), x + 14, line, textCol); line += 17;
            DocFont.draw(g, trim("Дата рождения: " + data.getString("BirthDate"), textMaxW), x + 14, line, textCol); line += 17;
            DocFont.draw(g, trim("Категории: " + data.getString("Categories"), textMaxW), x + 14, line, textCol); line += 17;
            DocFont.draw(g, trim("Дата выдачи: " + data.getString("IssueDate"), textMaxW), x + 14, line, textCol); line += 17;
            DocFont.draw(g, trim("Действительно до: " + data.getString("ExpiryDate"), textMaxW), x + 14, line,
                    expired ? 0xFFCC0000 : textCol); line += 17;
            DocFont.draw(g, trim("Кем выдано: " + data.getString("IssuedBy"), textMaxW), x + 14, line, textCol);
        } else if (docType == 2) {
            expired = DocValidator.isExpired(data.getString("ExpiryDate"));
            DocFont.draw(g, trim("Серия/номер: " + data.getString("Series"), textMaxW), x + 14, line, textCol); line += 17;
            DocFont.draw(g, trim("ФИО: " + data.getString("FullName"), textMaxW), x + 14, line, textCol); line += 17;
            DocFont.draw(g, trim("Дата рождения: " + data.getString("BirthDate"), textMaxW), x + 14, line, textCol); line += 17;
            DocFont.draw(g, trim("Тип оружия: " + data.getString("WeaponType"), textMaxW), x + 14, line, textCol); line += 17;
            DocFont.draw(g, trim("Дата выдачи: " + data.getString("IssueDate"), textMaxW), x + 14, line, textCol); line += 17;
            DocFont.draw(g, trim("Действительно до: " + data.getString("ExpiryDate"), textMaxW), x + 14, line,
                    expired ? 0xFFCC0000 : textCol); line += 17;
            DocFont.draw(g, trim("Кем выдано: " + data.getString("IssuedBy"), textMaxW), x + 14, line, textCol);
        } else {
            expired = DocValidator.isExpired(data.getString("ExpiryDate"));
            DocFont.draw(g, trim("ФИО: " + data.getString("FullName"), textMaxW), x + 14, line, textCol); line += 18;
            DocFont.draw(g, trim("Служба: " + data.getString("Service"), textMaxW), x + 14, line, textCol); line += 18;
            DocFont.draw(g, trim("Выдан: " + data.getString("IssueDate"), textMaxW), x + 14, line, textCol); line += 18;
            DocFont.draw(g, trim("Действителен до: " + data.getString("ExpiryDate"), textMaxW), x + 14, line,
                    expired ? 0xFFCC0000 : textCol); line += 18;
            DocFont.draw(g, trim("Звание: " + data.getString("Rank"), textMaxW), x + 14, line, textCol);
        }

        String stampText;
        int stampColor;
        if (docType == 0) {
            stampText = "МВД РФ"; stampColor = 0xFFB22222;
        } else if (expired) {
            stampText = "ПРОСРОЧЕНО"; stampColor = 0xFFCC0000;
        } else if (docType == 2) {
            stampText = "РАЗРЕШЕНО"; stampColor = 0xFF2E7D32;
        } else {
            stampText = "ДЕЙСТВИТЕЛЬНО"; stampColor = 0xFF2E7D32;
        }

        int tw = DocFont.width(stampText) + 8;
        int sx = x + w - tw - 14;
        int sy = y + h - 64;
        g.fill(sx, sy, sx + tw, sy + 18, 0x22000000);
        UiStyle.drawBorder(g, sx, sy, tw, 18, stampColor);
        DocFont.draw(g, stampText, sx + 4, sy + 5, stampColor);

        DocFont.drawCentered(g, "Владелец: " + target.getName().getString(),
                width / 2, y + h - 18, 0xFF333333);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}