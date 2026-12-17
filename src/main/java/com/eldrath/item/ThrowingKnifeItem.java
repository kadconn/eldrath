package com.eldrath.item;

import com.eldrath.entity.ThrownKnifeEntity;
import com.eldrath.registry.ModSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class ThrowingKnifeItem extends Item {
    public ThrowingKnifeItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        world.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.KNIFE_THROW, SoundCategory.PLAYERS, 0.8f, 1f);
        if (!world.isClient) {
            ThrownKnifeEntity k = new ThrownKnifeEntity(world, player).damage(5.5f, false);
            k.setItem(stack.copyWithCount(1));
            k.setVelocity(player, player.getPitch(), player.getYaw(), 0f, 1.9f, 1f);
            world.spawnEntity(k);
        }
        player.getItemCooldownManager().set(this, 8);
        if (!player.isCreative()) stack.decrement(1);
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.eldrath.knife").formatted(Formatting.GRAY));
    }
}
