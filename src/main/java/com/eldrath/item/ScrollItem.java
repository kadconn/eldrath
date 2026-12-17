package com.eldrath.item;

import com.eldrath.registry.ModSounds;
import com.eldrath.rpg.PlayerProfile;
import com.eldrath.rpg.RpgEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/** Pergaminhos: Experiência (dá XP) e Esquecimento (redistribui atributos e subclasse). */
public class ScrollItem extends Item {
    public enum Kind { EXPERIENCE, OBLIVION }

    private final Kind kind;

    public ScrollItem(Kind kind, Settings settings) { super(settings); this.kind = kind; }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        ServerPlayerEntity sp = (ServerPlayerEntity) player;
        PlayerProfile pr = RpgEvents.profile(sp);
        if (!pr.created) {
            sp.sendMessage(Text.translatable("msg.eldrath.no_character"), true);
            return TypedActionResult.fail(stack);
        }
        switch (kind) {
            case EXPERIENCE -> RpgEvents.grantXp(sp, 250 + pr.level * 20);
            case OBLIVION -> RpgEvents.respec(sp);
        }
        world.playSound(null, sp.getX(), sp.getY(), sp.getZ(), ModSounds.SCROLL_READ, SoundCategory.PLAYERS, 1f, 1f);
        if (!player.isCreative()) stack.decrement(1);
        return TypedActionResult.success(stack, false);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable(kind == Kind.EXPERIENCE ? "tooltip.eldrath.scroll.xp" : "tooltip.eldrath.scroll.oblivion").formatted(Formatting.GRAY));
    }
}
