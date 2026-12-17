package com.eldrath.net;

import com.eldrath.registry.ModItems;
import com.eldrath.registry.ModSounds;
import com.eldrath.rpg.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Lógica de servidor para os pacotes do cliente. */
public final class NetServer {
    private NetServer() {}

    public static void init() {
        ServerPlayNetworking.registerGlobalReceiver(Payloads.CreatePayload.ID, (payload, ctx) -> create(ctx.player(), payload));
        ServerPlayNetworking.registerGlobalReceiver(Payloads.SpendPayload.ID, (payload, ctx) -> {
            ServerPlayerEntity p = ctx.player();
            PlayerProfile pr = RpgEvents.profile(p);
            if (!pr.created || pr.points <= 0 || payload.attr() < 0 || payload.attr() >= Attr.COUNT) return;
            pr.alloc[payload.attr()]++;
            pr.points--;
            RpgEvents.apply(p);
            RpgEvents.save(p);
            sync(p);
            p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), ModSounds.POINT_SPENT, SoundCategory.PLAYERS, 0.7f, 1f);
        });
        ServerPlayNetworking.registerGlobalReceiver(Payloads.SubclassPayload.ID, (payload, ctx) -> {
            ServerPlayerEntity p = ctx.player();
            PlayerProfile pr = RpgEvents.profile(p);
            Subclass s = Subclass.of(payload.sub());
            if (!pr.created || s == null || pr.sub >= 0 || pr.level < RpgMath.SUBCLASS_LEVEL || s.parent != pr.cls()) return;
            pr.sub = s.ordinal();
            RpgEvents.apply(p);
            RpgEvents.save(p);
            sync(p);
            p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), ModSounds.SUBCLASS_CHOSEN, SoundCategory.PLAYERS, 1f, 1f);
            p.networkHandler.sendPacket(new TitleFadeS2CPacket(5, 50, 15));
            p.networkHandler.sendPacket(new TitleS2CPacket(Text.translatable(s.key()).formatted(Formatting.LIGHT_PURPLE)));
            p.networkHandler.sendPacket(new SubtitleS2CPacket(Text.translatable("msg.eldrath.subclass_chosen")));
        });
        ServerPlayNetworking.registerGlobalReceiver(Payloads.CastPayload.ID, (payload, ctx) -> SkillExecutor.cast(ctx.player(), payload.slot()));
    }

    public static void sync(ServerPlayerEntity p) {
        PlayerProfile pr = RpgEvents.profile(p);
        pr.lastSentMana = (int) pr.mana;
        long now = p.getWorld().getTime();
        int[] cd = new int[3];
        for (int i = 0; i < 3; i++) cd[i] = (int) Math.max(0, pr.cdEnd[i] - now);
        ServerPlayNetworking.send(p, new Payloads.SyncPayload(pr, cd));
    }

    private static String sanitize(String n) {
        StringBuilder sb = new StringBuilder();
        for (char c : n.toCharArray()) if (Character.isLetterOrDigit(c) || c == ' ' || c == '\'' || c == '-') sb.append(c);
        return sb.toString().trim().replaceAll("\\s+", " ");
    }

    private static void create(ServerPlayerEntity p, Payloads.CreatePayload d) {
        PlayerProfile pr = RpgEvents.profile(p);
        if (pr.created) return;
        String name = sanitize(d.name());
        if (name.length() < 3 || name.length() > 16) return;
        int sum = 0;
        for (int a : d.alloc()) { if (a < 0 || a > RpgMath.START_POINTS) return; sum += a; }
        if (sum > RpgMath.START_POINTS) return;
        pr.resetAll();
        pr.created = true;
        pr.name = name;
        pr.race = Math.floorMod(d.race(), Race.values().length);
        pr.clazz = Math.floorMod(d.clazz(), RpgClass.values().length);
        for (int i = 0; i < Attr.COUNT; i++) pr.alloc[i] = d.alloc()[i];
        pr.points = RpgMath.START_POINTS - sum;
        RpgEvents.apply(p);
        pr.mana = RpgMath.maxMana(pr, RelicBonus.of(p.getOffHandStack()));
        p.setHealth(p.getMaxHealth());
        giveKit(p, pr.cls());
        RpgEvents.save(p);
        sync(p);
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), ModSounds.CHAR_CREATED, SoundCategory.PLAYERS, 1f, 1f);
        p.networkHandler.sendPacket(new TitleFadeS2CPacket(10, 70, 20));
        p.networkHandler.sendPacket(new TitleS2CPacket(Text.translatable("msg.eldrath.welcome", name).formatted(Formatting.GOLD)));
        p.networkHandler.sendPacket(new SubtitleS2CPacket(Text.translatable("msg.eldrath.welcome_sub", Text.translatable(pr.race().key()), Text.translatable(pr.cls().key()))));
    }

    private static void give(ServerPlayerEntity p, net.minecraft.item.Item i, int n) { p.getInventory().offerOrDrop(new ItemStack(i, n)); }

    private static void giveKit(ServerPlayerEntity p, RpgClass c) {
        switch (c) {
            case GUERREIRO -> { give(p, ModItems.RECRUIT_SWORD, 1); give(p, ModItems.HEALTH_POTION, 3); }
            case MAGO -> { give(p, ModItems.APPRENTICE_STAFF, 1); give(p, ModItems.MANA_POTION, 3); give(p, ModItems.HEALTH_POTION, 1); }
            case LADINO -> { give(p, ModItems.ROGUE_KNIFE, 1); give(p, ModItems.THROWING_KNIFE, 8); give(p, ModItems.HEALTH_POTION, 2); }
            case CLERIGO -> { give(p, ModItems.ACOLYTE_MACE, 1); give(p, ModItems.HEALTH_POTION, 2); give(p, ModItems.MANA_POTION, 2); }
        }
        give(p, Items.BREAD, 8);
        give(p, ModItems.SCROLL_EXPERIENCE, 1);
    }
}
