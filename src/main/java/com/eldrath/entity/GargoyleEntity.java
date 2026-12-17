package com.eldrath.entity;

import com.eldrath.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;

/**
 * Gárgula: fica imóvel e invulnerável como estátua até alguém se aproximar. Acordada, mergulha em alta velocidade,
 * tem pele de pedra (-30% de dano fora do mergulho) e, perto da morte, volta a ser pedra para se regenerar uma vez.
 */
public class GargoyleEntity extends EldrathFlyer {
    private int diveCd = 60;
    private int diveTicks;
    private int hibTicks;
    private boolean hibernated;

    public GargoyleEntity(EntityType<? extends GargoyleEntity> type, World world) {
        super(type, world, 50, 20);
        setSounds(ModSounds.GARGOYLE_AMBIENT, ModSounds.GARGOYLE_HURT, ModSounds.GARGOYLE_DEATH, null);
        this.setNoGravity(false);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 64)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.GENERIC_FLYING_SPEED, 0.7)
                .add(EntityAttributes.GENERIC_ARMOR, 4)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.5)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32);
    }

    public boolean isDormant() { return !hasFlag(FLAG_AWAKE); }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new ChaseGoal(this));
        this.goalSelector.add(5, new WanderGoal(this));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override protected boolean isImmobile() { return isDormant() || super.isImmobile(); }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (isDormant() && !source.isOf(DamageTypes.OUT_OF_WORLD) && !source.isOf(DamageTypes.GENERIC_KILL)) return true;
        return super.isInvulnerableTo(source);
    }

    @Override public boolean isPushable() { return !isDormant() && super.isPushable(); }
    @Override protected double chaseSpeed() { return diveTicks > 0 ? 2.1 : 1.0; }
    @Override protected SoundEvent getAmbientSound() { return isDormant() ? null : sAmbient; }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!isDormant() && diveTicks <= 0 && !source.isOf(DamageTypes.MAGIC) && !source.isOf(DamageTypes.INDIRECT_MAGIC)) amount *= 0.7f;
        return super.damage(source, amount);
    }

    @Override
    protected void onHit(LivingEntity t) {
        if (diveTicks > 0) {
            t.damage(this.getWorld().getDamageSources().mobAttack(this), 4f);
            t.takeKnockback(0.8, getX() - t.getX(), getZ() - t.getZ());
        }
    }

    private void awaken(boolean withSound) {
        setFlag(FLAG_AWAKE, true);
        this.setNoGravity(true);
        if (withSound) this.playSound(ModSounds.GARGOYLE_AWAKEN, 1.6f, 1f);
        particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 1, getZ(), 12, 0.5, 0.02);
        particles(ParticleTypes.CRIT, getX(), getY() + 1, getZ(), 25, 0.6, 0.2);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        boolean dormant = isDormant();
        this.setNoGravity(!dormant);
        if (dormant) {
            if (hibTicks > 0) {
                hibTicks--;
                this.heal(0.14f);
                if (hibTicks == 0) awaken(true);
            } else if (this.age % 10 == 0) {
                PlayerEntity p = this.getWorld().getClosestPlayer(getX(), getY(), getZ(), 9, true);
                if (p != null && !p.isSpectator()) awaken(true);
            }
            return;
        }
        if (diveCd > 0) diveCd--;
        if (diveTicks > 0) diveTicks--;
        LivingEntity t = getTarget();
        if (t != null && diveCd <= 0 && diveTicks <= 0) {
            double d2 = squaredDistanceTo(t);
            if (d2 > 16 && d2 < 14 * 14) {
                diveTicks = 26; diveCd = 120;
                this.playSound(ModSounds.GARGOYLE_DIVE, 1.5f, 1f);
            }
        }
        if (this.age % 12 == 0) this.playSound(ModSounds.GARGOYLE_WING, 0.6f, 1f);
        if (!hibernated && this.getHealth() < this.getMaxHealth() * 0.25f) {
            hibernated = true;
            hibTicks = 120;
            setFlag(FLAG_AWAKE, false);
            setTarget(null);
            this.playSound(ModSounds.GARGOYLE_AWAKEN, 1f, 0.5f);
        }
    }
}
