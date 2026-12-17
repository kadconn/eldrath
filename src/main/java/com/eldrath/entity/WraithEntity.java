package com.eldrath.entity;

import com.eldrath.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;

/** Espectro: voa, alterna entre forma sólida e etérea (imune a dano físico) e drena a vida de quem acerta. */
public class WraithEntity extends EldrathFlyer {
    private int phaseCd = 120;
    private int phaseTicks;

    public WraithEntity(EntityType<? extends WraithEntity> type, World world) {
        super(type, world, 30, 10);
        setSounds(ModSounds.WRAITH_AMBIENT, ModSounds.WRAITH_HURT, ModSounds.WRAITH_DEATH, null);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 24)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.GENERIC_FLYING_SPEED, 0.6)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 30);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new ChaseGoal(this));
        this.goalSelector.add(5, new WanderGoal(this));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public boolean isPhased() { return hasFlag(FLAG_SPECIAL); }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (isPhased() && !source.isOf(DamageTypes.MAGIC) && !source.isOf(DamageTypes.INDIRECT_MAGIC)
                && !source.isIn(DamageTypeTags.IS_FIRE) && !source.isOf(DamageTypes.OUT_OF_WORLD) && !source.isOf(DamageTypes.GENERIC_KILL)) {
            if (!this.getWorld().isClient) {
                particles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 4, 0.3, 0.02);
                this.playSound(ModSounds.WRAITH_PHASE, 0.5f, 1.4f);
            }
            return false;
        }
        return super.damage(source, amount);
    }

    @Override
    protected void onHit(LivingEntity t) {
        this.heal(3f);
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 0));
        this.playSound(ModSounds.WRAITH_DRAIN, 1f, 1f);
        particles(ParticleTypes.SOUL, t.getX(), t.getY() + 1, t.getZ(), 8, 0.3, 0.05);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            if (this.age % 3 == 0) this.getWorld().addParticle(ParticleTypes.SOUL, getX() + (random.nextDouble() - 0.5) * 0.5, getY() + random.nextDouble() * 1.5, getZ() + (random.nextDouble() - 0.5) * 0.5, 0, 0.01, 0);
            return;
        }
        if (phaseTicks > 0) {
            if (--phaseTicks == 0) { setFlag(FLAG_SPECIAL, false); this.playSound(ModSounds.WRAITH_PHASE, 1f, 0.8f); }
        } else if (--phaseCd <= 0) {
            phaseCd = 160;
            phaseTicks = 60;
            setFlag(FLAG_SPECIAL, true);
            this.playSound(ModSounds.WRAITH_PHASE, 1f, 1.2f);
        }
    }
}
