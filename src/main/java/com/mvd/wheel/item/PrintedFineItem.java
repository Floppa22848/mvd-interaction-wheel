package com.mvd.wheel.item;

import net.minecraft.client.Minecraft;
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

import javax.annotation.Nullable;
import java.util.List;

public class PrintedFineItem extends Item {
    public PrintedFineItem(Properties props) { super(props); }
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Minecraft.getInstance().setScreen(new com.mvd.wheel.client.gui.PrintedFineScreen(stack)));
        }
        return InteractionResultHolder.success(stack);
    }
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String text = stack.getOrCreateTag().getString("FineText");
        if (text.isEmpty()) { tooltip.add(Component.literal("§7Пустой бланк")); return; }
        for (String line : text.split("\n")) tooltip.add(Component.literal("§7" + line));
    }
}