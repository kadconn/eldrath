package com.eldrath.entity;

import com.eldrath.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

/** Mago Corrompido: mantém distância, lança bolas sombrias e se teletransporta ao ser ferido. */
public class CorruptedMageEntity extends EldrathMob {
    private int tpCd;
    private int castCd = 30;

    public CorruptedMageEntity(EntityType<? extends CorruptedMageEntity> type, World world) {
        super(type, world, 32, 12);
        setSounds(ModSounds.CORRUPTED_MAGE_AMBIENT, ModSounds.CORRUPTED_MAGE_HURT, ModSounds.CORRUPTED_MAGE_DEATH, null);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 26)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.26)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new CastBoltGoal(this));
        this.goalSelector.add(2, new FleeEntityGoal<>(this, PlayerEntity.class, 6f, 1.0, 1.25));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 10f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (tpCd > 0) tpCd--;
        if (castCd > 0) castCd--;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean r = super.damage(source, amount);
        if (r && !this.getWorld().isClient && tpCd <= 0 && this.isAlive() && getRandom().nextFloat() < 0.6f) {
            tpCd = 160;
            Vec3d from = getPos();
            for (int i = 0; i < 16; i++) {
                double x = getX() + (getRandom().nextDouble() - 0.5) * 20;
                double z = getZ() + (getRandom().nextDouble() - 0.5) * 20;
                double y = getY() + getRandom().nextInt(5) - 2;
                if (Math.abs(x - getX()) < 5 && Math.abs(z - getZ()) < 5) continue;
                if (this.teleport(x, y, z, false)) {
                    particles(ParticleTypes.PORTAL, from.x, from.y + 1, from.z, 30, 0.4, 0.3);
                    particles(ParticleTypes.PORTAL, getX(), getY() + 1, getZ(), 30, 0.4, 0.3);
                    this.playSound(ModSounds.CORRUPTED_MAGE_TELEPORT, 1f, 1f);
                    break;
                }
            }
        }
        return r;
    }

    static class CastBoltGoal extends Goal {
        private final CorruptedMageEntity m;
        private int t;
        CastBoltGoal(CorruptedMageEntity m) { this.m = m; setControls(EnumSet.of(Control.LOOK)); }
        @Override public boolean canStart() {
            LivingEntity tg = m.getTarget();
            return tg != null && tg.isAlive() && m.castCd <= 0 && m.squaredDistanceTo(tg) < 18 * 18 && m.getVisibilityCache().canSee(tg);
        }
        @Override public boolean shouldContinue() { return t < 14; }
        @Override public void start() { t = 0; m.setFlag(FLAG_CAST, true); }
        @Override public void tick() {
            LivingEntity tg = m.getTarget();
            if (tg == null) { t = 99; return; }
            m.getLookControl().lookAt(tg, 40f, 40f);
            t++;
            if (t < 12) m.particles(ParticleTypes.WITCH, m.getX(), m.getY() + 2.2, m.getZ(), 2, 0.2, 0.0);
            if (t == 12) {
                Vec3d from = new Vec3d(m.getX(), m.getEyeY() - 0.2, m.getZ());
                Vec3d dir = new Vec3d(tg.getX() - from.x, tg.getBodyY(0.5) - from.y, tg.getZ() - from.z);
                SpellBoltEntity.fire(m.getWorld(), m, from, dir, SpellBoltEntity.Element.SHADOW, 5f, 1.1f);
                m.playSound(ModSounds.CORRUPTED_MAGE_CAST, 1f, 1f);
                m.startAttackAnim(10);
            }
        }
        @Override public void stop() { m.setFlag(FLAG_CAST, false); m.castCd = 45; }
    }
}
