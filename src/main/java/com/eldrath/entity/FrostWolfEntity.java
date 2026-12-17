package com.eldrath.entity;

import com.eldrath.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.World;

import java.util.List;

/** Lobo Gélido: ataca em matilha, uiva para fortalecer os aliados e congela quem morde. */
public class FrostWolfEntity extends EldrathMob {
    private int howlCd = 200;

    public FrostWolfEntity(EntityType<? extends FrostWolfEntity> type, World world) {
        super(type, world, 18, 8);
        setSounds(ModSounds.FROST_WOLF_AMBIENT, ModSounds.FROST_WOLF_HURT, ModSounds.FROST_WOLF_DEATH, null);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 26)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32);
    }

    @Override public boolean canFreeze() { return false; }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new LeapAtTargetGoal(this, 0.4f));
        this.goalSelector.add(3, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.9));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 10f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this).setGroupRevenge());
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void onHit(LivingEntity t) {
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
        t.setFrozenTicks(Math.min(t.getFrozenTicks() + 60, 200));
        this.playSound(ModSounds.FROST_WOLF_BITE, 1f, 1f);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        if (howlCd > 0) howlCd--;
        LivingEntity tg = getTarget();
        if (howlCd <= 0 && tg != null) {
            howlCd = 400;
            setFlag(FLAG_CAST, true);
            this.playSound(ModSounds.FROST_WOLF_HOWL, 2f, 1f);
            List<FrostWolfEntity> pack = this.getWorld().getEntitiesByClass(FrostWolfEntity.class, this.getBoundingBox().expand(18), w -> w.isAlive());
            for (FrostWolfEntity w : pack) {
                w.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 1));
                w.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 0));
                if (w.getTarget() == null) w.setTarget(tg);
                w.particles(ParticleTypes.SNOWFLAKE, w.getX(), w.getY() + 1, w.getZ(), 10, 0.4, 0.02);
            }
        }
        if (hasFlag(FLAG_CAST) && howlCd < 370) setFlag(FLAG_CAST, false);
    }
}
