package com.eldrath.item;

import com.eldrath.entity.SpellBoltEntity;
import com.eldrath.registry.ModSounds;
import com.eldrath.rpg.RpgEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/** Cajado: dispara projéteis mágicos gastando mana. */
public class StaffItem extends Item {
    private final SpellBoltEntity.Element element;
    private final int manaCost;
    private final float damage;
    private final int cooldown;

    public StaffItem(SpellBoltEntity.Element element, int manaCost, float damage, int cooldown, Settings settings) {
        super(settings);
        this.element = element; this.manaCost = manaCost; this.damage = damage; this.cooldown = cooldown;
    }

    public static SoundEvent soundFor(SpellBoltEntity.Element e) {
        return switch (e) {
            case ARCANE -> ModSounds.SPELL_ARCANE;
            case FIRE -> ModSounds.SPELL_FIRE;
            case ICE -> ModSounds.SPELL_ICE;
            case SHADOW -> ModSounds.SPELL_SHADOW;
            case HOLY -> ModSounds.SPELL_HOLY;
        };
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        ServerPlayerEntity sp = (ServerPlayerEntity) player;
        if (!RpgEvents.tryUseMana(sp, manaCost)) return TypedActionResult.fail(stack);
        Vec3d look = sp.getRotationVec(1f);
        Vec3d from = sp.getEyePos().add(look.multiply(0.8));
        SpellBoltEntity.fire(world, sp, from, look, element, damage * RpgEvents.spellPowerOf(sp), 1.5f);
        world.playSound(null, sp.getX(), sp.getY(), sp.getZ(), soundFor(element), SoundCategory.PLAYERS, 0.8f, 1f);
        sp.getItemCooldownManager().set(this, cooldown);
        return TypedActionResult.success(stack, false);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.eldrath.staff." + element.name().toLowerCase()).formatted(Formatting.LIGHT_PURPLE));
        tooltip.add(Text.translatable("tooltip.eldrath.staff.dmg", String.format("%.0f", damage)).formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.eldrath.mana_cost", manaCost).formatted(Formatting.AQUA));
    }
}
