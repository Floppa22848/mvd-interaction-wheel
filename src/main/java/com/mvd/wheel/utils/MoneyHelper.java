package com.mvd.wheel.utils;

import com.mvd.wheel.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class MoneyHelper {
    public static int getValue(Item item) {
        if (item == ModItems.COIN_1.get()) return 1;
        if (item == ModItems.COIN_5.get()) return 5;
        if (item == ModItems.COIN_10.get()) return 10;
        if (item == ModItems.NOTE_50.get()) return 50;
        if (item == ModItems.NOTE_100.get()) return 100;
        if (item == ModItems.NOTE_200.get()) return 200;
        if (item == ModItems.NOTE_500.get()) return 500;
        if (item == ModItems.NOTE_1000.get()) return 1000;
        if (item == ModItems.NOTE_2000.get()) return 2000;
        if (item == ModItems.NOTE_5000.get()) return 5000;
        return 0;
    }

    public static Item getNoteItem(int amount) {
        return switch (amount) {
            case 50 -> ModItems.NOTE_50.get();
            case 100 -> ModItems.NOTE_100.get();
            case 200 -> ModItems.NOTE_200.get();
            case 500 -> ModItems.NOTE_500.get();
            case 1000 -> ModItems.NOTE_1000.get();
            case 2000 -> ModItems.NOTE_2000.get();
            case 5000 -> ModItems.NOTE_5000.get();
            default -> null;
        };
    }

    public static ItemStack getMoneyStack(int amount) {
        Item it = getNoteItem(amount);
        return it == null ? ItemStack.EMPTY : new ItemStack(it, 1);
    }
}