package com.eldrath.rpg;

import com.eldrath.item.RelicItem;
import net.minecraft.item.ItemStack;

/** Bônus concedido por uma relíquia segurada na mão secundária. */
public record RelicBonus(int hp, int mana, float regen, float power, float dodge, int armor) {
    public static final RelicBonus NONE = new RelicBonus(0, 0, 0f, 0f, 0f, 0);

    public static RelicBonus of(ItemStack stack) {
        if (stack != null && !stack.isEmpty() && stack.getItem() instanceof RelicItem r) {
            return new RelicBonus(r.hp, r.mana, r.regen, r.power, r.dodge, r.armor);
        }
        return NONE;
    }
}
