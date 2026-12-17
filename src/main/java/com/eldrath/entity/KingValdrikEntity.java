package com.eldrath.entity;

import com.eldrath.EldrathMod;
import com.eldrath.registry.ModEntities;
import com.eldrath.registry.ModSounds;
import com.eldrath.rpg.RpgEvents;
import com.eldrath.rpg.Tasks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Valdrik, o Rei Amaldiçoado — chefe em 3 fases.
 * Fase 1: espadada pesada + Onda Sombria (linha no chão, pule!).
 * 66% e 33%: Barreira das Almas — fica invulnerável, volta ao trono e invoca servos; só cai quando todos morrerem.
 * Fase 2: + Rajada de Bolas Sombrias.
 * Fase 3: fúria, Chuva de Almas (marcadores no chão com aviso) e Drenar Vida (puxa e drena).
 */
public class KingValdrikEntity extends EldrathMob {
    private static final Identifier RAGE_SPD = EldrathMod.id("king_rage_speed");
    private final ServerBossBar bossBar = new ServerBossBar(this.getDisplayName(), BossBar.Color.PURPLE, BossBar.Style.NOTCHED_10);

    private int phase = 1;
    private boolean barrier;
    private int barrierTicks;
    private final Set<UUID> minions = new HashSet<>();
    private BlockPos home;
    private int idle;
    private int waveCd = 100, boltCd = 120, rainCd = 200, drainCd = 300;
    private int action;       // 0 nada, 1 onda (preparo), 2 onda (correndo), 3 drenar
    private int actionTicks;
    private Vec3d waveDir = Vec3d.ZERO;
    private Vec3d waveOrigin = Vec3d.ZERO;
    private final Set<UUID> waveHit = new HashSet<>();

    public KingValdrikEntity(EntityType<? extends KingValdrikEntity> type, World world) {
        super(type, world, 2500, 500);
        setSounds(ModSounds.KING_VALDRIK_AMBIENT, ModSounds.KING_VALDRIK_HURT, ModSounds.KING_VALDRIK_DEATH, ModSounds.RUNE_GOLEM_STEP);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 420)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.GENERIC_ARMOR, 10)
                .add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 4)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
    }

    public boolean isBarrier() { return barrier; }

    // ---------------- combate ----------------
    @Override
    public boolean tryAttack(Entity target) {
        if (barrier || action != 0) return false;
        return super.tryAttack(target);
    }

    @Override
    protected void onHit(LivingEntity t) {
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60, 0));
        this.playSound(ModSounds.KING_VALDRIK_SLAM, 1.2f, 1.1f);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (barrier && !source.isOf(DamageTypes.OUT_OF_WORLD) && !source.isOf(DamageTypes.GENERIC_KILL)) {
            if (!this.getWorld().isClient) {
                particles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 6, 0.6, 0.02);
                if (this.age % 6 == 0) this.playSound(ModSounds.KING_VALDRIK_BARRIER_DOWN, 0.4f, 1.6f);
            }
            return false;
        }
        return super.damage(source, amount);
    }

    @Override
    public boolean canHaveStatusEffect(StatusEffectInstance effect) {
        return effect.getEffectType() != StatusEffects.WITHER && effect.getEffectType() != StatusEffects.POISON && super.canHaveStatusEffect(effect);
    }

    // ---------------- barra de chefe ----------------
    @Override public void onStartedTrackingBy(ServerPlayerEntity p) { super.onStartedTrackingBy(p); bossBar.addPlayer(p); }
    @Override public void onStoppedTrackingBy(ServerPlayerEntity p) { super.onStoppedTrackingBy(p); bossBar.removePlayer(p); }
    @Override public void setCustomName(Text name) { super.setCustomName(name); bossBar.setName(this.getDisplayName()); }

    @Override
    public void remove(Entity.RemovalReason reason) {
        super.remove(reason);
        bossBar.clearPlayers();
    }

    // ---------------- lógica principal ----------------
    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            if (hasFlag(FLAG_SPECIAL) && this.age % 3 == 0) {
                this.getWorld().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX() + (random.nextDouble() - 0.5) * 2, getY() + random.nextDouble() * 3, getZ() + (random.nextDouble() - 0.5) * 2, 0, 0.03, 0);
            }
            return;
        }
        ServerWorld sw = (ServerWorld) this.getWorld();
        bossBar.setPercent(this.getHealth() / this.getMaxHealth());
        if (home == null) home = this.getBlockPos();
        if (waveCd > 0) waveCd--;
        if (boltCd > 0) boltCd--;
        if (rainCd > 0) rainCd--;
        if (drainCd > 0) drainCd--;

        LivingEntity target = getTarget();
        if (target == null) {
            if (++idle > 400 && (phase > 1 || this.getHealth() < this.getMaxHealth())) resetFight(sw);
        } else {
            idle = 0;
            if (this.age % 560 == 1) sw.playSound(null, getX(), getY(), getZ(), ModSounds.BOSS_THEME, SoundCategory.RECORDS, 5f, 1f);
        }

        float hp = this.getHealth() / this.getMaxHealth();
        if (!barrier) {
            if (phase == 1 && hp <= 0.66f) { phase = 2; bossBar.setColor(BossBar.Color.RED); startBarrier(sw, 1); }
            else if (phase == 2 && hp <= 0.33f) { phase = 3; bossBar.setColor(BossBar.Color.WHITE); startBarrier(sw, 2); }
        }
        if (phase >= 3 && !hasFlag(FLAG_RAGE)) setFlag(FLAG_RAGE, true);
        if (hasFlag(FLAG_RAGE) && this.age % 20 == 0) {
            EntityAttributeInstance s = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            if (s != null && !s.hasModifier(RAGE_SPD)) s.addTemporaryModifier(new EntityAttributeModifier(RAGE_SPD, 0.05, EntityAttributeModifier.Operation.ADD_VALUE));
        }

        if (barrier) { tickBarrier(sw, target); return; }
        if (target == null) return;

        if (action != 0) { runAction(sw, target); return; }

        double d2 = this.squaredDistanceTo(target);
        boolean sees = this.getVisibilityCache().canSee(target);
        if (phase >= 3 && drainCd <= 0 && d2 < 14 * 14) startDrain();
        else if (phase >= 3 && rainCd <= 0 && d2 < 30 * 30) startRain(sw);
        else if (phase >= 2 && boltCd <= 0 && sees && d2 > 25 && d2 < 24 * 24) fireBolts(sw, target);
        else if (waveCd <= 0 && d2 > 9 && d2 < 16 * 16) startWave(target);
    }

    // ---- Barreira das Almas ----
    private void startBarrier(ServerWorld sw, int wave) {
        barrier = true;
        barrierTicks = 0;
        action = 0;
        setFlag(FLAG_SPECIAL, true);
        setFlag(FLAG_CAST, false);
        this.getNavigation().stop();
        if (home != null) this.teleport(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, false);
        this.playSound(ModSounds.KING_VALDRIK_PHASE, 3f, 1f);
        this.playSound(ModSounds.KING_VALDRIK_BARRIER_UP, 3f, 1f);
        particles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 80, 1.5, 0.1);
        minions.clear();
        List<EntityType<? extends MobEntity>> spawn = new ArrayList<>();
        if (wave == 1) { for (int i = 0; i < 4; i++) spawn.add(ModEntities.FALLEN_KNIGHT); }
        else { for (int i = 0; i < 3; i++) spawn.add(ModEntities.WRAITH); for (int i = 0; i < 2; i++) spawn.add(ModEntities.SHADOW_CULTIST); }
        LivingEntity tg = getTarget();
        for (int i = 0; i < spawn.size(); i++) {
            MobEntity e = spawn.get(i).create(sw);
            if (e == null) continue;
            double ang = Math.PI * 2 * i / spawn.size();
            e.refreshPositionAndAngles(getX() + Math.cos(ang) * 6, getY() + 0.2, getZ() + Math.sin(ang) * 6, (float) (ang * 57.29578), 0f);
            e.setPersistent();
            if (tg != null) e.setTarget(tg);
            sw.spawnEntity(e);
            minions.add(e.getUuid());
            sw.spawnParticles(ParticleTypes.SOUL, e.getX(), e.getY() + 1, e.getZ(), 20, 0.4, 0.5, 0.4, 0.02);
        }
        this.playSound(ModSounds.KING_VALDRIK_SUMMON, 3f, 1f);
    }

    private void tickBarrier(ServerWorld sw, LivingEntity target) {
        barrierTicks++;
        this.getNavigation().stop();
        if (target != null) this.getLookControl().lookAt(target, 30f, 30f);
        if (barrierTicks % 10 == 0) {
            double a = barrierTicks * 0.4;
            for (int i = 0; i < 6; i++) {
                double ang = a + i * Math.PI / 3;
                sw.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() + Math.cos(ang) * 1.6, getY() + 0.3 + (barrierTicks % 40) * 0.07, getZ() + Math.sin(ang) * 1.6, 1, 0, 0, 0, 0);
            }
            minions.removeIf(id -> { Entity e = sw.getEntity(id); return e == null || !e.isAlive(); });
        }
        if (barrierTicks % 50 == 0 && target != null) {
            Vec3d from = new Vec3d(getX(), getEyeY() - 0.3, getZ());
            SpellBoltEntity.fire(sw, this, from, new Vec3d(target.getX() - from.x, target.getBodyY(0.5) - from.y, target.getZ() - from.z), SpellBoltEntity.Element.SHADOW, 6f, 1.0f);
            this.playSound(ModSounds.KING_VALDRIK_BOLT, 1.5f, 1f);
        }
        if (minions.isEmpty() || barrierTicks > 900) endBarrier(sw);
    }

    private void endBarrier(ServerWorld sw) {
        barrier = false;
        setFlag(FLAG_SPECIAL, false);
        this.playSound(ModSounds.KING_VALDRIK_BARRIER_DOWN, 3f, 1f);
        this.playSound(ModSounds.KING_VALDRIK_ROAR, 3f, 1f);
        particles(ParticleTypes.EXPLOSION, getX(), getY() + 1.5, getZ(), 8, 1.5, 0.0);
        for (PlayerEntity p : playersNear(9)) {
            p.takeKnockback(1.6, getX() - p.getX(), getZ() - p.getZ());
            p.addVelocity(0, 0.5, 0);
            p.velocityModified = true;
        }
        for (UUID id : minions) { Entity e = sw.getEntity(id); if (e != null && e.isAlive() && barrierTicks > 900) e.discard(); }
        minions.clear();
        waveCd = 60; boltCd = 60; rainCd = 140; drainCd = 240;
    }

    // ---- Onda Sombria ----
    private void startWave(LivingEntity target) {
        action = 1; actionTicks = 0;
        setFlag(FLAG_CAST, true);
        this.getNavigation().stop();
        this.playSound(ModSounds.KING_VALDRIK_ROAR, 2f, 1.3f);
    }

    // ---- Rajada de Bolas ----
    private void fireBolts(ServerWorld sw, LivingEntity target) {
        int n = phase >= 3 ? 5 : 3;
        Vec3d from = new Vec3d(getX(), getEyeY() - 0.3, getZ());
        Vec3d base = new Vec3d(target.getX() - from.x, target.getBodyY(0.5) - from.y, target.getZ() - from.z).normalize();
        for (int i = 0; i < n; i++) {
            double off = (i - (n - 1) / 2.0) * 0.21;
            SpellBoltEntity.fire(sw, this, from, base.rotateY((float) off), SpellBoltEntity.Element.SHADOW, 7f, 1.15f);
        }
        this.playSound(ModSounds.KING_VALDRIK_BOLT, 2f, 0.9f);
        startAttackAnim(12);
        boltCd = phase >= 3 ? 70 : 110;
    }

    // ---- Drenar Vida ----
    private void startDrain() {
        action = 3; actionTicks = 0;
        setFlag(FLAG_CAST, true);
        this.getNavigation().stop();
        this.playSound(ModSounds.KING_VALDRIK_DRAIN, 3f, 1f);
    }

    // ---- Chuva de Almas ----
    private void startRain(ServerWorld sw) {
        rainCd = 300;
        startAttackAnim(20);
        this.playSound(ModSounds.KING_VALDRIK_RAIN_WARN, 3f, 1f);
        List<PlayerEntity> ps = this.getWorld().getEntitiesByClass(PlayerEntity.class, this.getBoundingBox().expand(30), p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
        for (PlayerEntity p : ps) {
            for (int k = 0; k < 3; k++) {
                final double x = p.getX() + (k == 0 ? 0 : (getRandom().nextDouble() - 0.5) * 10);
                final double z = p.getZ() + (k == 0 ? 0 : (getRandom().nextDouble() - 0.5) * 10);
                final double y = p.getY();
                for (int t = 0; t < 40; t += 4) {
                    final int tt = t;
                    Tasks.later(t, () -> {
                        double r = 2.8 - tt * 0.02;
                        for (int i = 0; i < 14; i++) {
                            double ang = Math.PI * 2 * i / 14;
                            sw.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, x + Math.cos(ang) * r, y + 0.1, z + Math.sin(ang) * r, 1, 0, 0, 0, 0);
                        }
                    });
                }
                Tasks.later(40, () -> {
                    sw.spawnParticles(ParticleTypes.EXPLOSION, x, y + 0.5, z, 3, 0.8, 0.3, 0.8, 0.0);
                    sw.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.5, z, 50, 1.2, 1.0, 1.2, 0.15);
                    sw.playSound(null, x, y, z, ModSounds.KING_VALDRIK_RAIN_HIT, SoundCategory.HOSTILE, 1.6f, 1f);
                    for (PlayerEntity pl : sw.getEntitiesByClass(PlayerEntity.class, new Box(x - 2.8, y - 1.5, z - 2.8, x + 2.8, y + 3, z + 2.8), q -> q.isAlive() && !q.isSpectator())) {
                        pl.damage(sw.getDamageSources().magic(), 14f);
                    }
                });
            }
        }
    }

    private void runAction(ServerWorld sw, LivingEntity target) {
        this.getNavigation().stop();
        actionTicks++;
        if (action == 1) {
            this.getLookControl().lookAt(target, 40f, 40f);
            if (actionTicks % 5 == 0) particles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.2, getZ(), 12, 0.8, 0.02);
            if (actionTicks >= 22) {
                Vec3d d = new Vec3d(target.getX() - getX(), 0, target.getZ() - getZ());
                waveDir = d.lengthSquared() < 1e-4 ? new Vec3d(1, 0, 0) : d.normalize();
                waveOrigin = getPos();
                waveHit.clear();
                action = 2; actionTicks = 0;
                startAttackAnim(14);
                this.playSound(ModSounds.KING_VALDRIK_WAVE, 3f, 1f);
            }
        } else if (action == 2) {
            Vec3d pos = waveOrigin.add(waveDir.multiply(1.5 + actionTicks));
            sw.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y + 0.2, pos.z, 14, 0.6, 0.15, 0.6, 0.04);
            sw.spawnParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y + 0.3, pos.z, 4, 0.4, 0.2, 0.4, 0.02);
            for (PlayerEntity p : sw.getEntitiesByClass(PlayerEntity.class, new Box(pos.x - 1.6, pos.y - 1.0, pos.z - 1.6, pos.x + 1.6, pos.y + 2.2, pos.z + 1.6), q -> q.isAlive() && !q.isSpectator())) {
                if (waveHit.add(p.getUuid())) {
                    p.damage(sw.getDamageSources().mobAttack(this), 11f);
                    p.addVelocity(0, 0.65, 0);
                    p.velocityModified = true;
                }
            }
            if (actionTicks >= 15) { action = 0; setFlag(FLAG_CAST, false); waveCd = phase >= 3 ? 90 : 140; }
        } else if (action == 3) {
            this.getLookControl().lookAt(target, 40f, 40f);
            if (actionTicks % 10 == 0) {
                for (PlayerEntity p : playersNear(10)) {
                    Vec3d pull = new Vec3d(getX() - p.getX(), 0, getZ() - p.getZ());
                    if (pull.lengthSquared() > 1e-4) pull = pull.normalize().multiply(0.3);
                    p.addVelocity(pull.x, 0.05, pull.z);
                    p.velocityModified = true;
                    p.damage(sw.getDamageSources().magic(), 2.5f);
                    this.heal(2.5f);
                    for (int i = 0; i <= 8; i++) {
                        double f = i / 8.0;
                        sw.spawnParticles(ParticleTypes.SOUL, p.getX() + (getX() - p.getX()) * f, p.getY() + 1 + (getY() + 1.5 - p.getY() - 1) * f, p.getZ() + (getZ() - p.getZ()) * f, 1, 0, 0, 0, 0);
                    }
                }
            }
            if (actionTicks >= 100) { action = 0; setFlag(FLAG_CAST, false); drainCd = 380; }
        }
    }

    // ---- Reset / morte ----
    private void resetFight(ServerWorld sw) {
        phase = 1; barrier = false; action = 0; idle = 0;
        setFlag(FLAG_SPECIAL, false); setFlag(FLAG_CAST, false); setFlag(FLAG_RAGE, false);
        bossBar.setColor(BossBar.Color.PURPLE);
        this.setHealth(this.getMaxHealth());
        for (UUID id : minions) { Entity e = sw.getEntity(id); if (e != null) e.discard(); }
        minions.clear();
        EntityAttributeInstance s = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (s != null) s.removeModifier(RAGE_SPD);
        waveCd = 100; boltCd = 120; rainCd = 200; drainCd = 300;
        if (home != null) this.teleport(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, false);
    }

    @Override
    public void onDeath(DamageSource source) {
        if (this.getWorld() instanceof ServerWorld sw) {
            for (UUID id : minions) { Entity e = sw.getEntity(id); if (e != null) e.discard(); }
            minions.clear();
            for (ServerPlayerEntity p : sw.getEntitiesByClass(ServerPlayerEntity.class, this.getBoundingBox().expand(64), q -> q.isAlive())) {
                RpgEvents.grantXp(p, getRpgXp());
                p.sendMessage(Text.translatable("msg.eldrath.boss_defeated"), false);
            }
            bossBar.clearPlayers();
        }
        super.onDeath(source);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Phase", phase);
        if (home != null) nbt.putLong("Home", home.asLong());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        phase = Math.max(1, nbt.getInt("Phase"));
        if (nbt.contains("Home")) home = BlockPos.fromLong(nbt.getLong("Home"));
        if (this.hasCustomName()) bossBar.setName(this.getDisplayName());
        bossBar.setColor(phase == 1 ? BossBar.Color.PURPLE : phase == 2 ? BossBar.Color.RED : BossBar.Color.WHITE);
        barrier = false;
    }
}
