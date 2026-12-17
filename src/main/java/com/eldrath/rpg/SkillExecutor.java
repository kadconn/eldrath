package com.eldrath.rpg;

import com.eldrath.entity.KingValdrikEntity;
import com.eldrath.entity.SpellBoltEntity;
import com.eldrath.item.StaffItem;
import com.eldrath.net.NetServer;
import com.eldrath.registry.ModEntities;
import com.eldrath.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Execução (no servidor) de todas as habilidades ativas e utilidades compartilhadas com armas. */
public final class SkillExecutor {
    private SkillExecutor() {}

    // ------------------------------------------------------------------ utilidades públicas
    public static boolean isEnemy(PlayerEntity p, LivingEntity e) {
        if (e == p || !e.isAlive() || e instanceof PlayerEntity || e instanceof ArmorStandEntity) return false;
        if (e instanceof TameableEntity t && t.isTamed()) return false;
        if (e instanceof Monster) return true;
        if (e instanceof MobEntity m) return m.getTarget() == p;
        return false;
    }

    public static List<LivingEntity> near(PlayerEntity p, Vec3d c, double r) {
        Box box = new Box(c.x - r, c.y - r, c.z - r, c.x + r, c.y + r, c.z + r);
        return p.getWorld().getEntitiesByClass(LivingEntity.class, box, e -> isEnemy(p, e) && e.squaredDistanceTo(c) <= r * r);
    }

    public static List<PlayerEntity> alliesNear(PlayerEntity p, Vec3d c, double r) {
        Box box = new Box(c.x - r, c.y - r, c.z - r, c.x + r, c.y + r, c.z + r);
        return p.getWorld().getEntitiesByClass(PlayerEntity.class, box, e -> e.isAlive() && !e.isSpectator() && e.squaredDistanceTo(c) <= r * r);
    }

    public static void phys(PlayerEntity p, LivingEntity e, float dmg) { e.damage(p.getWorld().getDamageSources().playerAttack(p), dmg); }
    public static void magic(PlayerEntity p, LivingEntity e, float dmg) { e.damage(p.getWorld().getDamageSources().indirectMagic(p, p), dmg); }

    public static void pushFrom(Vec3d from, LivingEntity e, double strength) {
        e.takeKnockback(strength, from.x - e.getX(), from.z - e.getZ());
        e.velocityModified = true;
    }

    public static void sound(ServerWorld w, Vec3d pos, SoundEvent s, float vol, float pitch) {
        w.playSound(null, pos.x, pos.y, pos.z, s, SoundCategory.PLAYERS, vol, pitch);
    }

    public static void particles(ServerWorld w, ParticleEffect pe, Vec3d pos, int n, double spread, double speed) {
        w.spawnParticles(pe, pos.x, pos.y, pos.z, n, spread, spread, spread, speed);
    }

    public static void dash(ServerPlayerEntity p, Vec3d dir, double speed) {
        p.setVelocity(dir.x * speed, 0.2, dir.z * speed);
        p.velocityModified = true;
        p.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(p));
    }

    // ------------------------------------------------------------------ investidas
    private static final class Charge {
        final long end; final float dmg; final boolean holy; final Set<UUID> hit = new HashSet<>();
        Charge(long end, float dmg, boolean holy) { this.end = end; this.dmg = dmg; this.holy = holy; }
    }
    private static final Map<UUID, Charge> CHARGES = new HashMap<>();

    public static void startCharge(ServerPlayerEntity p, Vec3d dir, double speed, float dmg, boolean holy) {
        dash(p, dir, speed);
        CHARGES.put(p.getUuid(), new Charge(p.getWorld().getTime() + 10, dmg, holy));
    }

    public static void tick(MinecraftServer server) {
        if (CHARGES.isEmpty()) return;
        Iterator<Map.Entry<UUID, Charge>> it = CHARGES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Charge> en = it.next();
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(en.getKey());
            Charge c = en.getValue();
            if (p == null || !p.isAlive() || p.getWorld().getTime() > c.end) { it.remove(); continue; }
            ServerWorld w = (ServerWorld) p.getWorld();
            particles(w, c.holy ? ParticleTypes.END_ROD : ParticleTypes.CLOUD, p.getPos().add(0, 0.8, 0), 4, 0.3, 0.02);
            for (LivingEntity e : near(p, p.getPos().add(0, 0.5, 0), 1.9)) {
                if (c.hit.add(e.getUuid())) {
                    if (c.holy) magic(p, e, c.dmg); else phys(p, e, c.dmg);
                    pushFrom(p.getPos(), e, 1.0);
                    sound(w, e.getPos(), ModSounds.SPELL_IMPACT, 0.8f, 1f);
                }
            }
        }
    }

    // ------------------------------------------------------------------ mira
    private static LivingEntity target(ServerPlayerEntity p, double range, double cos) {
        Vec3d look = p.getRotationVec(1f);
        LivingEntity best = null; double bd = 1e9;
        for (LivingEntity e : near(p, p.getPos(), range)) {
            Vec3d to = e.getEyePos().subtract(p.getEyePos());
            double d = to.length();
            if (d < 0.4) continue;
            if (to.normalize().dotProduct(look) >= cos && d < bd) { best = e; bd = d; }
        }
        return best;
    }

    private static Vec3d aim(ServerPlayerEntity p, double range) {
        LivingEntity t = target(p, range, 0.93);
        if (t != null) return t.getPos();
        HitResult h = p.raycast(range, 1f, false);
        return h.getPos();
    }

    // ------------------------------------------------------------------ lançar
    public static void cast(ServerPlayerEntity p, int slot) {
        if (slot < 0 || slot > 2) return;
        PlayerProfile pr = RpgEvents.profile(p);
        Skill sk = Skill.forSlot(pr, slot);
        if (sk == null) return;
        ServerWorld w = (ServerWorld) p.getWorld();
        if (pr.level < sk.minLevel) { p.sendMessage(Text.translatable("msg.eldrath.skill_locked", sk.minLevel), true); return; }
        long now = w.getTime();
        if (now < pr.cdEnd[slot]) { p.sendMessage(Text.translatable("msg.eldrath.cooldown", String.format("%.1f", (pr.cdEnd[slot] - now) / 20.0)), true); return; }
        if (pr.mana < sk.mana) { p.sendMessage(Text.translatable("msg.eldrath.no_mana"), true); return; }
        float pw = RpgMath.power(pr, RelicBonus.of(p.getOffHandStack()));
        boolean ok = execute(p, w, pr, sk, pw);
        if (!ok) { p.sendMessage(Text.translatable("msg.eldrath.no_target"), true); return; }
        pr.mana -= sk.mana;
        pr.cdEnd[slot] = now + sk.cooldown;
        NetServer.sync(p);
    }

    private static boolean execute(ServerPlayerEntity p, ServerWorld w, PlayerProfile pr, Skill sk, float pw) {
        Vec3d pos = p.getPos();
        Vec3d look = p.getRotationVec(1f);
        Vec3d flat = new Vec3d(look.x, 0, look.z);
        flat = flat.lengthSquared() < 1e-4 ? new Vec3d(0, 0, 1) : flat.normalize();
        final Vec3d dir = flat;
        Subclass sub = pr.subclass();
        switch (sk) {
            // ---------------- GUERREIRO ----------------
            case GOLPE_PODEROSO -> {
                Vec3d c = pos.add(dir.multiply(2.0));
                for (LivingEntity e : near(p, c, 3.2)) { phys(p, e, 8f * pw); pushFrom(pos, e, 1.2); }
                particles(w, ParticleTypes.SWEEP_ATTACK, c.add(0, 1, 0), 6, 1.0, 0.0);
                sound(w, pos, ModSounds.SLASH_HEAVY, 1f, 1f);
            }
            case GRITO_DE_GUERRA -> {
                for (PlayerEntity a : alliesNear(p, pos, 10)) {
                    a.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 400, 0));
                    a.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 0));
                }
                for (LivingEntity e : near(p, pos, 6)) {
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 0));
                    pushFrom(pos, e, 0.7);
                }
                particles(w, ParticleTypes.ANGRY_VILLAGER, pos.add(0, 2, 0), 12, 1.0, 0.0);
                particles(w, ParticleTypes.CLOUD, pos.add(0, 0.5, 0), 30, 2.0, 0.1);
                sound(w, pos, ModSounds.WAR_CRY, 1.5f, 1f);
            }
            case INVESTIDA -> {
                startCharge(p, dir, 1.7, 9f * pw, false);
                sound(w, pos, ModSounds.DASH, 1f, 1f);
            }
            case ESCUDO_DIVINO -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 600, 2));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 160, 1));
                for (PlayerEntity a : alliesNear(p, pos, 6)) if (a != p) a.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 120, 0));
                for (int i = 0; i < 20; i++) {
                    double ang = Math.PI * 2 * i / 20;
                    particles(w, ParticleTypes.END_ROD, pos.add(Math.cos(ang) * 1.3, 0.2 + i * 0.09, Math.sin(ang) * 1.3), 1, 0, 0);
                }
                sound(w, pos, ModSounds.SHIELD_UP, 1.2f, 1f);
            }
            case FURIA_SANGRENTA -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 200, 2));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200, 1));
                pr.furyUntil = w.getTime() + 200;
                particles(w, ParticleTypes.ANGRY_VILLAGER, pos.add(0, 2, 0), 10, 0.6, 0.0);
                particles(w, ParticleTypes.DAMAGE_INDICATOR, pos.add(0, 1, 0), 15, 0.6, 0.1);
                sound(w, pos, ModSounds.WAR_CRY, 1.5f, 0.75f);
            }
            // ---------------- MAGO ----------------
            case PROJETIL_ARCANO -> {
                SpellBoltEntity.Element el = sub == Subclass.PIROMANTE && pr.level >= 10 ? SpellBoltEntity.Element.FIRE
                        : sub == Subclass.CRIOMANTE && pr.level >= 10 ? SpellBoltEntity.Element.ICE : SpellBoltEntity.Element.ARCANE;
                SpellBoltEntity.fire(w, p, p.getEyePos().add(look.multiply(0.8)), look, el, 6f * pw, 1.6f);
                sound(w, pos, StaffItem.soundFor(el), 0.8f, 1.2f);
            }
            case NOVA_ARCANA -> {
                for (LivingEntity e : near(p, pos, 5.5)) {
                    magic(p, e, 9f * pw);
                    pushFrom(pos, e, 1.0);
                    if (sub == Subclass.CRIOMANTE) e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
                }
                for (int i = 0; i < 24; i++) {
                    double ang = Math.PI * 2 * i / 24;
                    particles(w, ParticleTypes.ENCHANT, pos.add(Math.cos(ang) * 4.5, 0.4, Math.sin(ang) * 4.5), 3, 0.2, 0.3);
                }
                particles(w, ParticleTypes.EXPLOSION, pos.add(0, 0.5, 0), 3, 1.5, 0.0);
                sound(w, pos, ModSounds.SPELL_ARCANE, 1.3f, 0.7f);
            }
            case RELAMPAGO -> {
                Vec3d pt = aim(p, 26);
                LightningEntity l = EntityType.LIGHTNING_BOLT.create(w);
                if (l != null) { l.refreshPositionAfterTeleport(pt); l.setCosmetic(true); w.spawnEntity(l); }
                for (LivingEntity e : near(p, pt, 3.6)) { magic(p, e, 14f * pw); e.setOnFireFor(2); }
                sound(w, pt, ModSounds.SPELL_LIGHTNING, 1.6f, 1f);
            }
            case CHUVA_DE_METEOROS -> {
                final Vec3d pt = aim(p, 30);
                sound(w, pos, ModSounds.SPELL_FIRE, 1.2f, 0.7f);
                for (int i = 0; i < 8; i++) {
                    final double ox = (w.random.nextDouble() - 0.5) * 8, oz = (w.random.nextDouble() - 0.5) * 8;
                    final Vec3d mp = pt.add(ox, 0, oz);
                    Tasks.later(i * 8, () -> {
                        sound(w, mp, ModSounds.METEOR_FALL, 1.3f, 1f);
                        for (int k = 0; k < 8; k++) particles(w, ParticleTypes.FLAME, mp.add(0, 14 - k * 1.7, 0), 6, 0.3, 0.02);
                    });
                    Tasks.later(i * 8 + 12, () -> {
                        particles(w, ParticleTypes.EXPLOSION_EMITTER, mp.add(0, 0.5, 0), 1, 0, 0);
                        particles(w, ParticleTypes.FLAME, mp.add(0, 0.5, 0), 40, 1.5, 0.15);
                        particles(w, ParticleTypes.LAVA, mp.add(0, 0.5, 0), 10, 1.0, 0.0);
                        sound(w, mp, ModSounds.METEOR_HIT, 1.6f, 1f);
                        for (LivingEntity e : near(p, mp, 3.4)) { magic(p, e, 11f * pw); e.setOnFireFor(3); pushFrom(mp, e, 0.7); }
                    });
                }
            }
            case TEMPESTADE_DE_GELO -> {
                final Vec3d pt = aim(p, 22);
                sound(w, pt, ModSounds.SPELL_ICE, 1.6f, 0.7f);
                for (int i = 0; i < 10; i++) {
                    Tasks.later(i * 10, () -> {
                        for (int k = 0; k < 30; k++) {
                            double ang = w.random.nextDouble() * Math.PI * 2, r = w.random.nextDouble() * 6;
                            particles(w, ParticleTypes.SNOWFLAKE, pt.add(Math.cos(ang) * r, 0.5 + w.random.nextDouble() * 4, Math.sin(ang) * r), 1, 0.1, 0.02);
                        }
                        for (LivingEntity e : near(p, pt, 6.5)) {
                            magic(p, e, 4f * pw);
                            e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 2));
                            e.setFrozenTicks(160);
                        }
                    });
                }
            }
            // ---------------- LADINO ----------------
            case GOLPE_FURTIVO -> {
                LivingEntity t = target(p, 8, 0.75);
                if (t == null) return false;
                Vec3d tf = Vec3d.fromPolar(0, t.getYaw());
                Vec3d np = t.getPos().subtract(tf.multiply(1.6));
                float yaw = (float) (MathHelper.atan2(t.getZ() - np.z, t.getX() - np.x) * 57.29578) - 90f;
                particles(w, ParticleTypes.SMOKE, pos.add(0, 1, 0), 20, 0.4, 0.02);
                p.networkHandler.requestTeleport(np.x, t.getY(), np.z, yaw, 0f);
                boolean unaware = !(t instanceof MobEntity m && m.getTarget() == p);
                phys(p, t, 8f * pw * (unaware ? 2f : 1f));
                particles(w, ParticleTypes.CRIT, t.getPos().add(0, 1, 0), 15, 0.4, 0.2);
                sound(w, t.getPos(), ModSounds.STAB, 1f, 1f);
            }
            case BOMBA_DE_FUMACA -> {
                for (LivingEntity e : near(p, pos, 5.5)) e.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 80, 0));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 100, 0));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 1));
                particles(w, ParticleTypes.LARGE_SMOKE, pos.add(0, 1, 0), 60, 1.5, 0.03);
                sound(w, pos, ModSounds.SMOKE_BOMB, 1.2f, 1f);
            }
            case DANCA_DAS_LAMINAS -> {
                for (int i = 0; i < 3; i++) {
                    Tasks.later(i * 5, () -> {
                        if (p.isRemoved() || !p.isAlive()) return;
                        Vec3d c = p.getPos();
                        for (LivingEntity e : near(p, c, 3.4)) { phys(p, e, 5f * pw); pushFrom(c, e, 0.4); }
                        particles(w, ParticleTypes.SWEEP_ATTACK, c.add(0, 1, 0), 5, 1.3, 0.0);
                        sound(w, c, ModSounds.SLASH_HEAVY, 0.8f, 1.4f);
                    });
                }
            }
            case EXECUCAO -> {
                LivingEntity t = target(p, 6, 0.8);
                if (t == null) return false;
                float ratio = t.getHealth() / t.getMaxHealth();
                if (ratio < 0.3f && !(t instanceof KingValdrikEntity)) phys(p, t, t.getMaxHealth() * 2f);
                else phys(p, t, (10f + (1f - ratio) * 22f) * pw);
                particles(w, ParticleTypes.CRIT, t.getPos().add(0, 1, 0), 30, 0.5, 0.4);
                particles(w, ParticleTypes.DAMAGE_INDICATOR, t.getPos().add(0, 1.2, 0), 8, 0.3, 0.0);
                sound(w, t.getPos(), ModSounds.STAB, 1.3f, 0.6f);
            }
            case ARMADILHA_VENENOSA -> {
                final Vec3d pt = aim(p, 16);
                sound(w, pt, ModSounds.SMOKE_BOMB, 1f, 1.4f);
                for (int i = 0; i < 16; i++) {
                    Tasks.later(i * 10, () -> {
                        for (int k = 0; k < 12; k++) {
                            double ang = w.random.nextDouble() * Math.PI * 2, r = w.random.nextDouble() * 3.6;
                            particles(w, ParticleTypes.HAPPY_VILLAGER, pt.add(Math.cos(ang) * r, 0.2, Math.sin(ang) * r), 1, 0.1, 0.0);
                            particles(w, ParticleTypes.SPORE_BLOSSOM_AIR, pt.add(Math.cos(ang) * r, 0.6, Math.sin(ang) * r), 1, 0.1, 0.0);
                        }
                        for (LivingEntity e : near(p, pt, 3.8)) {
                            e.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60, 1));
                            e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1));
                        }
                    });
                }
            }
            // ---------------- CLÉRIGO ----------------
            case CURA_DIVINA -> {
                float amount = (6f + pr.total(Attr.SAB) * 0.6f) * pw;
                for (PlayerEntity a : alliesNear(p, pos, 6.5)) {
                    a.heal(amount);
                    particles(w, ParticleTypes.HEART, a.getPos().add(0, 1.6, 0), 4, 0.3, 0.0);
                }
                particles(w, ParticleTypes.HAPPY_VILLAGER, pos.add(0, 1, 0), 25, 1.5, 0.0);
                sound(w, pos, ModSounds.SPELL_HEAL, 1.2f, 1f);
            }
            case LUZ_SAGRADA -> {
                for (LivingEntity e : near(p, pos, 6.5)) {
                    boolean undead = e.getType().isIn(EntityTypeTags.UNDEAD);
                    magic(p, e, 6f * pw * (undead ? 2f : 1f));
                    if (undead) e.setOnFireFor(4);
                }
                for (int i = 0; i < 30; i++) {
                    double ang = Math.PI * 2 * i / 30;
                    particles(w, ParticleTypes.END_ROD, pos.add(Math.cos(ang) * 5.5, 0.3, Math.sin(ang) * 5.5), 1, 0.1, 0.05);
                }
                particles(w, ParticleTypes.END_ROD, pos.add(0, 1, 0), 30, 1.0, 0.2);
                sound(w, pos, ModSounds.SPELL_HOLY, 1.3f, 1f);
            }
            case BENCAO -> {
                for (PlayerEntity a : alliesNear(p, pos, 9)) {
                    a.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 1));
                    a.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 0));
                    a.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 400, 0));
                    particles(w, ParticleTypes.END_ROD, a.getPos().add(0, 1, 0), 15, 0.5, 0.05);
                }
                sound(w, pos, ModSounds.SPELL_HOLY, 1.2f, 1.2f);
            }
            case MARTELO_SAGRADO -> {
                LivingEntity t = target(p, 8, 0.8);
                if (t == null) return false;
                magic(p, t, 14f * pw);
                t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 5));
                t.addVelocity(0, 0.5, 0);
                t.velocityModified = true;
                LightningEntity l = EntityType.LIGHTNING_BOLT.create(w);
                if (l != null) { l.refreshPositionAfterTeleport(t.getPos()); l.setCosmetic(true); w.spawnEntity(l); }
                particles(w, ParticleTypes.END_ROD, t.getPos().add(0, 1, 0), 30, 0.6, 0.3);
                sound(w, t.getPos(), ModSounds.HAMMER_SLAM, 1.3f, 1.2f);
            }
            case AURA_DE_VIDA -> {
                sound(w, pos, ModSounds.SPELL_HEAL, 1.3f, 0.8f);
                for (int i = 0; i < 10; i++) {
                    Tasks.later(i * 20, () -> {
                        if (p.isRemoved() || !p.isAlive()) return;
                        Vec3d c = p.getPos();
                        for (PlayerEntity a : alliesNear(p, c, 8.5)) a.heal(3f * pw);
                        for (LivingEntity e : near(p, c, 8.5)) if (e.getType().isIn(EntityTypeTags.UNDEAD)) magic(p, e, 3f * pw);
                        for (int k = 0; k < 24; k++) {
                            double ang = Math.PI * 2 * k / 24;
                            particles(w, ParticleTypes.HEART, c.add(Math.cos(ang) * 7.5, 0.5, Math.sin(ang) * 7.5), 1, 0.1, 0.0);
                        }
                        particles(w, ParticleTypes.HAPPY_VILLAGER, c.add(0, 1, 0), 15, 2.0, 0.0);
                    });
                }
            }
        }
        return true;
    }
}
