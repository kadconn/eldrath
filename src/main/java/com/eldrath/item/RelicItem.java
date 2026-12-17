package com.eldrath.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Relíquia: segure na mão secundária para receber os bônus. */
public class RelicItem extends Item {
    public final int hp;
    public final int mana;
    public final float regen;
    public final float power;
    public final float dodge;
    public final int armor;

    public RelicItem(int hp, int mana, float regen, float power, float dodge, int armor, Settings settings) {
        super(settings);
        this.hp = hp; this.mana = mana; this.regen = regen; this.power = power; this.dodge = dodge; this.armor = armor;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.eldrath.relic").formatted(Formatting.GOLD));
        if (hp > 0) tooltip.add(Text.translatable("tooltip.eldrath.relic.hp", hp).formatted(Formatting.GREEN));
        if (mana > 0) tooltip.add(Text.translatable("tooltip.eldrath.relic.mana", mana).formatted(Formatting.AQUA));
        if (regen > 0) tooltip.add(Text.translatable("tooltip.eldrath.relic.regen", String.format("%.1f", regen)).formatted(Formatting.AQUA));
        if (power > 0) tooltip.add(Text.translatable("tooltip.eldrath.relic.power", Math.round(power * 100)).formatted(Formatting.LIGHT_PURPLE));
        if (dodge > 0) tooltip.add(Text.translatable("tooltip.eldrath.relic.dodge", Math.round(dodge * 100)).formatted(Formatting.YELLOW));
        if (armor > 0) tooltip.add(Text.translatable("tooltip.eldrath.relic.armor", armor).formatted(Formatting.BLUE));
    }
}
