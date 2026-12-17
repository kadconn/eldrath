package com.eldrath.entity;

import com.eldrath.registry.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import com.eldrath.EldrathMod;

import java.util.EnumSet;

/** Orc Brutamontes: pancada no chão em área (com aviso) e fúria permanente abaixo de 50% de vida. */
public class OrcBruteEntity extends EldrathMob {
    private static final Identifier RAGE_DMG = EldrathMod.id("orc_rage_damage");
    private static final Identifier RAGE_SPD = EldrathMod.id("orc_rage_speed");
    private int slamCd = 80;

    public OrcBruteEntity(EntityType<? extends OrcBruteEntity> type, World world) {
        super(type, world, 45, 18);
        setSounds(ModSounds.ORC_BRUTE_AMBIENT, ModSounds.ORC_BRUTE_HURT, ModSounds.ORC_BRUTE_DEATH, null);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 72)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                .add(EntityAttributes.GENERIC_ARMOR, 4)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.5)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 30);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new SlamGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        if (slamCd > 0) slamCd--;
        if (this.age % 20 == 0) {
            boolean shouldRage = this.getHealth() < this.getMaxHealth() * 0.5f;
            if (shouldRage && !hasFlag(FLAG_RAGE)) {
                setFlag(FLAG_RAGE, true);
                this.playSound(ModSounds.ORC_BRUTE_ROAR, 1.6f, 1f);
                particles(ParticleTypes.ANGRY_VILLAGER, getX(), getY() + 2, getZ(), 12, 0.6, 0.0);
            }
            applyRage(hasFlag(FLAG_RAGE));
        }
    }

    private void applyRage(boolean on) {
        EntityAttributeInstance d = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        EntityAttributeInstance s = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (d == null || s == null) return;
        if (on && !d.hasModifier(RAGE_DMG)) {
            d.addTemporaryModifier(new EntityAttributeModifier(RAGE_DMG, 4.0, EntityAttributeModifier.Operation.ADD_VALUE));
            s.addTemporaryModifier(new EntityAttributeModifier(RAGE_SPD, 0.05, EntityAttributeModifier.Operation.ADD_VALUE));
        }
    }

    static class SlamGoal extends Goal {
        private final OrcBruteEntity m;
        private int t;
        SlamGoal(OrcBruteEntity m) { this.m = m; setControls(EnumSet.of(Control.MOVE, Control.LOOK)); }
        @Override public boolean canStart() {
            LivingEntity tg = m.getTarget();
            return tg != null && tg.isAlive() && m.slamCd <= 0 && m.squaredDistanceTo(tg) < 20 && m.getRandom().nextInt(5) == 0;
        }
        @Override public boolean shouldContinue() { return t < 26; }
        @Override public void start() { t = 0; m.setFlag(FLAG_CAST, true); m.getNavigation().stop(); }
        @Override public void tick() {
            LivingEntity tg = m.getTarget();
            if (tg != null) m.getLookControl().lookAt(tg, 40f, 40f);
            t++;
            if (t < 18 && t % 6 == 0) m.particles(ParticleTypes.CRIT, m.getX(), m.getY() + 2.4, m.getZ(), 6, 0.4, 0.1);
            if (t == 18) {
                m.startAttackAnim(12);
                m.playSound(ModSounds.ORC_BRUTE_SLAM, 1.5f, 1f);
                BlockPos below = m.getBlockPos().down();
                BlockState bs = m.getWorld().getBlockState(below);
                if (m.getWorld() instanceof ServerWorld sw && !bs.isAir()) {
                    sw.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, bs), m.getX(), m.getY() + 0.2, m.getZ(), 40, 2.0, 0.2, 2.0, 0.1);
                }
                float dmg = m.hasFlag(FLAG_RAGE) ? 12f : 8f;
                for (PlayerEntity p : m.playersNear(4.5)) {
                    p.damage(m.getWorld().getDamageSources().mobAttack(m), dmg);
                    p.takeKnockback(1.0, m.getX() - p.getX(), m.getZ() - p.getZ());
                    p.addVelocity(0, 0.45, 0);
                    p.velocityModified = true;
                }
            }
        }
        @Override public void stop() { m.setFlag(FLAG_CAST, false); m.slamCd = 160; }
    }
}
