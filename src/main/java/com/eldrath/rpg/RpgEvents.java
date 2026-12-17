package com.eldrath.rpg;

import com.eldrath.EldrathMod;
import com.eldrath.entity.EldrathMob;
import com.eldrath.entity.KingValdrikEntity;
import com.eldrath.net.NetServer;
import com.eldrath.registry.ModItems;
import com.eldrath.registry.ModSounds;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.entity.attribute.EntityAttribute;

/** Eventos do sistema RPG: ticks, atributos, XP, esquiva, regeneração de mana. */
public final class RpgEvents {
    private RpgEvents() {}

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Tasks.tick();
            SkillExecutor.tick(server);
            int t = server.getTicks();
            if (t % 10 == 0) {
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) tickPlayer(p, t);
            }
            if (t % 200 == 0) EldrathState.get(server).markDirty();
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.getPlayer();
            if (profile(p).created) apply(p);
            NetServer.sync(p);
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldP, newP, alive) -> { apply(newP); NetServer.sync(newP); });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(RpgEvents::allowDamage);
        ServerLivingEntityEvents.AFTER_DEATH.register(RpgEvents::afterDeath);
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> Tasks.clear());
    }

    public static PlayerProfile profile(ServerPlayerEntity p) {
        return EldrathState.get(p.getServer()).profile(p.getUuid());
    }

    public static void save(ServerPlayerEntity p) { EldrathState.get(p.getServer()).markDirty(); }

    // ------------------------------------------------------------ mana
    public static boolean tryUseMana(ServerPlayerEntity p, int cost) {
        PlayerProfile pr = profile(p);
        if (!pr.created || cost <= 0) return true;
        if (pr.mana < cost) { p.sendMessage(Text.translatable("msg.eldrath.no_mana"), true); return false; }
        pr.mana -= cost;
        NetServer.sync(p);
        return true;
    }

    public static void addMana(ServerPlayerEntity p, float amount) {
        PlayerProfile pr = profile(p);
        if (!pr.created) return;
        pr.mana = Math.min(RpgMath.maxMana(pr, RelicBonus.of(p.getOffHandStack())), pr.mana + amount);
        NetServer.sync(p);
    }

    public static float powerOf(ServerPlayerEntity p) {
        PlayerProfile pr = profile(p);
        return pr.created ? RpgMath.power(pr, RelicBonus.of(p.getOffHandStack())) : 1f;
    }

    public static float spellPowerOf(ServerPlayerEntity p) {
        PlayerProfile pr = profile(p);
        return pr.created ? RpgMath.spellPower(pr, RelicBonus.of(p.getOffHandStack())) : 1f;
    }

    private static void tickPlayer(ServerPlayerEntity p, int serverTick) {
        PlayerProfile pr = profile(p);
        if (!pr.created) return;
        RelicBonus rb = RelicBonus.of(p.getOffHandStack());
        float max = RpgMath.maxMana(pr, rb);
        if (pr.mana < max) pr.mana = Math.min(max, pr.mana + RpgMath.manaRegen(pr, rb) * 0.5f);
        else if (pr.mana > max) pr.mana = max;
        if (serverTick % 40 == 0) apply(p);
        if ((int) pr.mana != pr.lastSentMana) NetServer.sync(p);
    }

    // ------------------------------------------------------------ atributos
    private static void setMod(ServerPlayerEntity p, RegistryEntry<EntityAttribute> attr, String name, double value, EntityAttributeModifier.Operation op) {
        EntityAttributeInstance inst = p.getAttributeInstance(attr);
        if (inst == null) return;
        Identifier id = EldrathMod.id(name);
        EntityAttributeModifier cur = inst.getModifier(id);
        if (Math.abs(value) < 1.0E-9) { if (cur != null) inst.removeModifier(id); return; }
        if (cur != null && Math.abs(cur.value() - value) < 1.0E-9 && cur.operation() == op) return;
        if (cur != null) inst.removeModifier(id);
        inst.addTemporaryModifier(new EntityAttributeModifier(id, value, op));
    }

    public static void apply(ServerPlayerEntity p) {
        PlayerProfile pr = profile(p);
        boolean c = pr.created;
        RelicBonus rb = RelicBonus.of(p.getOffHandStack());
        var add = EntityAttributeModifier.Operation.ADD_VALUE;
        var mulBase = EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE;
        var mulTotal = EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        setMod(p, EntityAttributes.GENERIC_MAX_HEALTH, "rpg_health", c ? RpgMath.maxHealthBonus(pr, rb) : 0, add);
        setMod(p, EntityAttributes.GENERIC_ATTACK_DAMAGE, "rpg_attack", c ? RpgMath.attackBonus(pr) : 0, add);
        setMod(p, EntityAttributes.GENERIC_ATTACK_DAMAGE, "rpg_attack_mult", c ? RpgMath.attackMultiplier(pr) : 0, mulTotal);
        setMod(p, EntityAttributes.GENERIC_ATTACK_SPEED, "rpg_atkspd", c ? RpgMath.attackSpeedBonus(pr) : 0, mulBase);
        setMod(p, EntityAttributes.GENERIC_MOVEMENT_SPEED, "rpg_speed", c ? RpgMath.moveSpeedMult(pr) : 0, mulBase);
        // bônus de equipamento (independente da ficha)
        boolean mithrilSet = p.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.MITHRIL_HELMET) && p.getEquippedStack(EquipmentSlot.CHEST).isOf(ModItems.MITHRIL_CHESTPLATE)
                && p.getEquippedStack(EquipmentSlot.LEGS).isOf(ModItems.MITHRIL_LEGGINGS) && p.getEquippedStack(EquipmentSlot.FEET).isOf(ModItems.MITHRIL_BOOTS);
        setMod(p, EntityAttributes.GENERIC_ARMOR, "rpg_armor", (c ? RpgMath.armorBonus(pr, rb) : 0) + (mithrilSet ? 2 : 0), add);
        setMod(p, EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, "rpg_kb", c ? RpgMath.knockbackRes(pr) : 0, add);
        setMod(p, EntityAttributes.GENERIC_LUCK, "rpg_luck", c ? RpgMath.luck(pr) : 0, add);
        setMod(p, EntityAttributes.GENERIC_MAX_HEALTH, "gear_health", p.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.KING_CROWN) ? 6 : 0, add);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    // ------------------------------------------------------------ dano / morte
    private static boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof ServerPlayerEntity v && amount > 0 && source.getAttacker() != null) {
            PlayerProfile pr = profile(v);
            if (pr.created) {
                float d = RpgMath.dodge(pr, RelicBonus.of(v.getOffHandStack()));
                if (d > 0 && v.getRandom().nextFloat() < d) {
                    ((ServerWorld) v.getWorld()).spawnParticles(ParticleTypes.CLOUD, v.getX(), v.getY() + 1, v.getZ(), 8, 0.3, 0.4, 0.3, 0.05);
                    v.sendMessage(Text.translatable("msg.eldrath.dodge").formatted(Formatting.YELLOW), true);
                    return false;
                }
            }
        }
        if (source.getAttacker() instanceof ServerPlayerEntity a && !(entity instanceof PlayerEntity) && amount > 0) {
            PlayerProfile pr = profile(a);
            if (pr.created && pr.furyUntil > a.getWorld().getTime()) a.heal(amount * 0.25f);
        }
        return true;
    }

    private static void afterDeath(LivingEntity entity, DamageSource source) {
        if (!(source.getAttacker() instanceof ServerPlayerEntity sp) || entity instanceof PlayerEntity || entity instanceof KingValdrikEntity) return;
        int xp;
        if (entity instanceof EldrathMob m) xp = m.getRpgXp();
        else if (entity instanceof Monster) xp = Math.max(3, (int) (entity.getMaxHealth() / 3f));
        else xp = 0;
        if (xp > 0) grantXp(sp, xp);
    }

    // ------------------------------------------------------------ XP e níveis
    public static void grantXp(ServerPlayerEntity p, int amount) {
        PlayerProfile pr = profile(p);
        if (!pr.created || amount <= 0) return;
        if (pr.level >= RpgMath.MAX_LEVEL) return;
        int gain = Math.max(1, Math.round(amount * RpgMath.xpMultiplier(pr)));
        pr.xp += gain;
        boolean leveled = false;
        while (pr.level < RpgMath.MAX_LEVEL && pr.xp >= RpgMath.xpForNext(pr.level)) {
            pr.xp -= RpgMath.xpForNext(pr.level);
            pr.level++;
            pr.points += RpgMath.POINTS_PER_LEVEL;
            leveled = true;
            levelUp(p, pr);
        }
        if (pr.level >= RpgMath.MAX_LEVEL) pr.xp = 0;
        p.sendMessage(Text.translatable("msg.eldrath.xp_gain", gain).formatted(Formatting.GREEN), true);
        if (leveled) apply(p);
        save(p);
        NetServer.sync(p);
    }

    private static void levelUp(ServerPlayerEntity p, PlayerProfile pr) {
        p.networkHandler.sendPacket(new TitleFadeS2CPacket(5, 50, 15));
        p.networkHandler.sendPacket(new TitleS2CPacket(Text.translatable("msg.eldrath.level_up", pr.level).formatted(Formatting.GOLD)));
        p.networkHandler.sendPacket(new SubtitleS2CPacket(Text.translatable("msg.eldrath.level_up_sub", RpgMath.POINTS_PER_LEVEL).formatted(Formatting.YELLOW)));
        ServerWorld w = (ServerWorld) p.getWorld();
        w.playSound(null, p.getX(), p.getY(), p.getZ(), ModSounds.LEVEL_UP, SoundCategory.PLAYERS, 1f, 1f);
        w.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1, p.getZ(), 40, 0.5, 0.8, 0.5, 0.3);
        pr.mana = RpgMath.maxMana(pr, RelicBonus.of(p.getOffHandStack()));
        p.heal(p.getMaxHealth());
        if (pr.level == 3 || pr.level == 5) p.sendMessage(Text.translatable("msg.eldrath.skill_unlocked").formatted(Formatting.AQUA), false);
        if (pr.level == RpgMath.SUBCLASS_LEVEL && pr.sub < 0) p.sendMessage(Text.translatable("msg.eldrath.subclass_available").formatted(Formatting.LIGHT_PURPLE), false);
    }

    public static void respec(ServerPlayerEntity p) {
        PlayerProfile pr = profile(p);
        if (!pr.created) return;
        pr.alloc = new int[Attr.COUNT];
        pr.points = RpgMath.pointsEarned(pr.level);
        pr.sub = -1;
        apply(p);
        save(p);
        NetServer.sync(p);
        p.sendMessage(Text.translatable("msg.eldrath.respec").formatted(Formatting.LIGHT_PURPLE), false);
    }
}
