package com.eldrath.entity;

import com.eldrath.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.PickaxeItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.World;

/** Golem Rúnico: o núcleo pulsa; exposto leva dano dobrado, fechado resiste a 50%. Picaretas causam +50% de dano. */
public class RuneGolemEntity extends EldrathMob {
    private static final int CYCLE = 300;
    private static final int EXPOSED_FROM = 220;
    private int coreTimer = 100;

    public RuneGolemEntity(EntityType<? extends RuneGolemEntity> type, World world) {
        super(type, world, 80, 30);
        setSounds(ModSounds.RUNE_GOLEM_AMBIENT, ModSounds.RUNE_GOLEM_HURT, ModSounds.RUNE_GOLEM_DEATH, ModSounds.RUNE_GOLEM_STEP);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 100)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2)
                .add(EntityAttributes.GENERIC_ARMOR, 8)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.7));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        float mult = hasFlag(FLAG_SPECIAL) ? 2.0f : 0.5f;
        Entity a = source.getAttacker();
        if (a instanceof LivingEntity le && le.getMainHandStack().getItem() instanceof PickaxeItem) mult *= 1.5f;
        return super.damage(source, amount * mult);
    }

    @Override
    protected void onHit(LivingEntity t) {
        t.takeKnockback(0.9, getX() - t.getX(), getZ() - t.getZ());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            if (hasFlag(FLAG_SPECIAL) && this.age % 4 == 0) {
                this.getWorld().addParticle(ParticleTypes.END_ROD, getX() + (random.nextDouble() - 0.5) * 0.8, getY() + 1.7 + (random.nextDouble() - 0.5) * 0.5, getZ() + (random.nextDouble() - 0.5) * 0.8, 0, 0.02, 0);
            }
            return;
        }
        coreTimer++;
        if (coreTimer == EXPOSED_FROM) {
            setFlag(FLAG_SPECIAL, true);
            this.playSound(ModSounds.RUNE_GOLEM_CORE_OPEN, 1.5f, 1f);
        }
        if (coreTimer >= CYCLE) {
            coreTimer = 0;
            setFlag(FLAG_SPECIAL, false);
            this.playSound(ModSounds.RUNE_GOLEM_PULSE, 1.8f, 1f);
            startAttackAnim(14);
            particles(ParticleTypes.EXPLOSION, getX(), getY() + 1.2, getZ(), 6, 2.0, 0.0);
            particles(ParticleTypes.END_ROD, getX(), getY() + 1.2, getZ(), 60, 2.5, 0.15);
            for (PlayerEntity p : playersNear(6.5)) {
                p.damage(this.getWorld().getDamageSources().mobAttack(this), 8f);
                p.takeKnockback(1.2, getX() - p.getX(), getZ() - p.getZ());
                p.addVelocity(0, 0.35, 0);
                p.velocityModified = true;
            }
        }
    }
}
