package com.eldrath.item;

import com.eldrath.registry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.item.Items;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

import java.util.function.Supplier;

public enum EldrathToolMaterial implements ToolMaterial {
    RECRUIT(250, 5.0f, 0.0f, 8, () -> Ingredient.ofItems(Items.IRON_INGOT), BlockTags.INCORRECT_FOR_IRON_TOOL),
    MITHRIL(1200, 8.0f, 2.0f, 18, () -> Ingredient.ofItems(ModItems.MITHRIL_INGOT), BlockTags.INCORRECT_FOR_DIAMOND_TOOL),
    DARK(900, 6.0f, 1.5f, 12, () -> Ingredient.ofItems(ModItems.DARK_ESSENCE), BlockTags.INCORRECT_FOR_IRON_TOOL),
    TITAN(1800, 6.0f, 3.0f, 10, () -> Ingredient.ofItems(ModItems.GOLEM_CORE), BlockTags.INCORRECT_FOR_DIAMOND_TOOL),
    ROYAL(2600, 8.0f, 4.0f, 22, () -> Ingredient.ofItems(ModItems.KING_SIGIL), BlockTags.INCORRECT_FOR_NETHERITE_TOOL);

    private final int durability;
    private final float speed;
    private final float damage;
    private final int enchant;
    private final Supplier<Ingredient> repair;
    private final TagKey<Block> inverse;

    EldrathToolMaterial(int durability, float speed, float damage, int enchant, Supplier<Ingredient> repair, TagKey<Block> inverse) {
        this.durability = durability; this.speed = speed; this.damage = damage; this.enchant = enchant; this.repair = repair; this.inverse = inverse;
    }

    @Override public int getDurability() { return durability; }
    @Override public float getMiningSpeedMultiplier() { return speed; }
    @Override public float getAttackDamage() { return damage; }
    @Override public TagKey<Block> getInverseTag() { return inverse; }
    @Override public int getEnchantability() { return enchant; }
    @Override public Ingredient getRepairIngredient() { return repair.get(); }
}
