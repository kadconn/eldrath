package com.eldrath.item;

import com.eldrath.registry.ModSounds;
import com.eldrath.rpg.RpgEvents;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

import java.util.List;

/** Poções de vida, mana e o Elixir da Fúria. */
public class RpgPotionItem extends Item {
    public enum Kind { HEALTH, MANA, MIGHT }

    private final Kind kind;
    private final int amount;

    public RpgPotionItem(Kind kind, int amount, Settings settings) {
        super(settings.food(new FoodComponent.Builder().nutrition(0).saturationModifier(0f).alwaysEdible().build()));
        this.kind = kind;
        this.amount = amount;
    }

    @Override public UseAction getUseAction(ItemStack stack) { return UseAction.DRINK; }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack res = super.finishUsing(stack, world, user);
        if (!world.isClient) {
            switch (kind) {
                case HEALTH -> {
                    user.heal(amount);
                    world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.POTION_DRINK, SoundCategory.PLAYERS, 1f, 1f);
                    if (world instanceof ServerWorld sw) sw.spawnParticles(ParticleTypes.HEART, user.getX(), user.getY() + 1.5, user.getZ(), 5, 0.3, 0.3, 0.3, 0.0);
                }
                case MANA -> {
                    if (user instanceof ServerPlayerEntity sp) RpgEvents.addMana(sp, amount);
                    world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.MANA_DRINK, SoundCategory.PLAYERS, 1f, 1f);
                    if (world instanceof ServerWorld sw) sw.spawnParticles(ParticleTypes.ENCHANT, user.getX(), user.getY() + 1.2, user.getZ(), 25, 0.4, 0.5, 0.4, 0.5);
                }
                case MIGHT -> {
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 2400, 1));
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 2400, 0));
                    world.playSound(null, user.getX(), user.getY(), user.getZ(), ModSounds.POTION_DRINK, SoundCategory.PLAYERS, 1f, 0.7f);
                }
            }
        }
        if (user instanceof PlayerEntity p && !p.getAbilities().creativeMode) {
            if (res.isEmpty()) return new ItemStack(Items.GLASS_BOTTLE);
            p.getInventory().offerOrDrop(new ItemStack(Items.GLASS_BOTTLE));
        }
        return res;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        switch (kind) {
            case HEALTH -> tooltip.add(Text.translatable("tooltip.eldrath.potion.health", amount).formatted(Formatting.RED));
            case MANA -> tooltip.add(Text.translatable("tooltip.eldrath.potion.mana", amount).formatted(Formatting.AQUA));
            case MIGHT -> tooltip.add(Text.translatable("tooltip.eldrath.potion.might").formatted(Formatting.GOLD));
        }
    }
}
