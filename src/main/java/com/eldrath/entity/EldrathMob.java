package com.eldrath.entity;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.entity.SpawnReason;
import net.minecraft.world.World;

import java.util.List;

/** Base de todos os mobs do mod: animação de ataque sincronizada, flags para o modelo, sons e XP de RPG. */
public abstract class EldrathMob extends HostileEntity {
    public static final int FLAG_CAST = 1;     // conjurando / preparando ataque
    public static final int FLAG_SPECIAL = 2;  // estado especial (varia por mob)
    public static final int FLAG_RAGE = 4;     // fúria / fase final
    public static final int FLAG_AWAKE = 8;    // gárgula acordada
    public static final int ATTACK_ANIM = 12;

    protected static final TrackedData<Integer> ATTACK_TICKS = DataTracker.registerData(EldrathMob.class, TrackedDataHandlerRegistry.INTEGER);
    protected static final TrackedData<Integer> FLAGS = DataTracker.registerData(EldrathMob.class, TrackedDataHandlerRegistry.INTEGER);

    private final int rpgXp;
    protected SoundEvent sAmbient, sHurt, sDeath, sStep;

    protected EldrathMob(EntityType<? extends HostileEntity> type, World world, int rpgXp, int vanillaXp) {
        super(type, world);
        this.rpgXp = rpgXp;
        this.experiencePoints = vanillaXp;
    }

    protected void setSounds(SoundEvent ambient, SoundEvent hurt, SoundEvent death, SoundEvent step) {
        this.sAmbient = ambient; this.sHurt = hurt; this.sDeath = death; this.sStep = step;
    }

    public int getRpgXp() { return rpgXp; }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(ATTACK_TICKS, 0);
        builder.add(FLAGS, 0);
    }

    public int getAttackTicks() { return this.dataTracker.get(ATTACK_TICKS); }

    public void startAttackAnim(int ticks) {
        if (!this.getWorld().isClient) this.dataTracker.set(ATTACK_TICKS, ticks);
    }

    public boolean hasFlag(int f) { return (this.dataTracker.get(FLAGS) & f) != 0; }

    public void setFlag(int f, boolean on) {
        int v = this.dataTracker.get(FLAGS);
        int n = on ? (v | f) : (v & ~f);
        if (n != v) this.dataTracker.set(FLAGS, n);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            int t = getAttackTicks();
            if (t > 0) this.dataTracker.set(ATTACK_TICKS, t - 1);
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        startAttackAnim(ATTACK_ANIM);
        boolean ok = super.tryAttack(target);
        if (ok && target instanceof LivingEntity le) onHit(le);
        return ok;
    }

    /** Chamado após um ataque corpo a corpo bem-sucedido. */
    protected void onHit(LivingEntity target) {}

    @Override protected SoundEvent getAmbientSound() { return sAmbient; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return sHurt; }
    @Override protected SoundEvent getDeathSound() { return sDeath; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (sStep != null) this.playSound(sStep, 0.6f, 0.9f + this.getRandom().nextFloat() * 0.2f);
        else super.playStepSound(pos, state);
    }

    // ---- Utilidades ----
    public List<PlayerEntity> playersNear(double r) {
        return this.getWorld().getEntitiesByClass(PlayerEntity.class, this.getBoundingBox().expand(r),
                p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && p.squaredDistanceTo(this) <= r * r);
    }

    public void particles(net.minecraft.particle.ParticleEffect type, double x, double y, double z, int count, double spread, double speed) {
        if (this.getWorld() instanceof ServerWorld sw) sw.spawnParticles(type, x, y, z, count, spread, spread, spread, speed);
    }

    // ---- Regras de spawn (spawners de estruturas ignoram luz) ----
    public static boolean darkSpawn(EntityType<? extends EldrathMob> t, ServerWorldAccess w, SpawnReason r, BlockPos p, Random rnd) {
        if (r == SpawnReason.SPAWNER) return w.getDifficulty() != Difficulty.PEACEFUL;
        return HostileEntity.canSpawnInDark(t, w, r, p, rnd);
    }

    public static boolean dayOkSpawn(EntityType<? extends EldrathMob> t, ServerWorldAccess w, SpawnReason r, BlockPos p, Random rnd) {
        if (r == SpawnReason.SPAWNER) return w.getDifficulty() != Difficulty.PEACEFUL;
        return HostileEntity.canSpawnIgnoreLightLevel(t, w, r, p, rnd);
    }

    public static boolean anySpawn(EntityType<? extends EldrathMob> t, ServerWorldAccess w, SpawnReason r, BlockPos p, Random rnd) {
        return w.getDifficulty() != Difficulty.PEACEFUL;
    }
}
