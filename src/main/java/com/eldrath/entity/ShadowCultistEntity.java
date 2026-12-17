package com.eldrath.entity;

import com.eldrath.registry.ModEntities;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.List;

/** Cultista das Sombras: cura aliados em ritual (mate-o primeiro!), amaldiçoa no golpe e invoca um espectro com pouca vida. */
public class ShadowCultistEntity extends EldrathMob {
    private int ritualCd = 80;
    private int castTicks;
    private boolean summoned;

    public ShadowCultistEntity(EntityType<? extends ShadowCultistEntity> type, World world) {
        super(type, world, 36, 12);
        setSounds(ModSounds.SHADOW_CULTIST_AMBIENT, ModSounds.SHADOW_CULTIST_HURT, ModSounds.SHADOW_CULTIST_DEATH, null);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 32)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.26)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 30);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void onHit(LivingEntity t) {
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 0));
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 120, 0));
        this.playSound(ModSounds.SHADOW_CULTIST_CURSE, 1f, 1f);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        if (castTicks > 0 && --castTicks == 0) setFlag(FLAG_CAST, false);
        if (ritualCd > 0) ritualCd--;
        if (ritualCd <= 0 && getTarget() != null) {
            List<HostileEntity> hurt = this.getWorld().getEntitiesByClass(HostileEntity.class, this.getBoundingBox().expand(12),
                    e -> e != this && e.isAlive() && !(e instanceof KingValdrikEntity) && e.getHealth() < e.getMaxHealth() * 0.75f);
            if (!hurt.isEmpty()) {
                HostileEntity ally = hurt.get(0);
                for (HostileEntity h : hurt) if (h.getHealth() < ally.getHealth()) ally = h;
                ally.heal(8f);
                ritualCd = 140;
                setFlag(FLAG_CAST, true);
                castTicks = 20;
                startAttackAnim(12);
                this.playSound(ModSounds.SHADOW_CULTIST_RITUAL, 1.2f, 1f);
                if (this.getWorld() instanceof ServerWorld sw) {
                    for (int i = 0; i <= 14; i++) {
                        double f = i / 14.0;
                        sw.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() + (ally.getX() - getX()) * f, getY() + 1.5 + (ally.getY() + 1 - getY() - 1.5) * f, getZ() + (ally.getZ() - getZ()) * f, 1, 0, 0, 0, 0);
                    }
                    sw.spawnParticles(ParticleTypes.HEART, ally.getX(), ally.getY() + 1.5, ally.getZ(), 4, 0.3, 0.3, 0.3, 0.0);
                }
            } else {
                ritualCd = 40;
            }
        }
        if (!summoned && this.getHealth() < this.getMaxHealth() * 0.5f) {
            summoned = true;
            WraithEntity w = ModEntities.WRAITH.create(this.getWorld());
            if (w != null) {
                w.refreshPositionAndAngles(getX() + 1.5, getY() + 0.5, getZ(), getYaw(), 0f);
                w.setTarget(getTarget());
                this.getWorld().spawnEntity(w);
                this.playSound(ModSounds.SHADOW_CULTIST_SUMMON, 1.5f, 1f);
                particles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 30, 0.8, 0.05);
            }
        }
    }

    @Override public void writeCustomDataToNbt(NbtCompound nbt) { super.writeCustomDataToNbt(nbt); nbt.putBoolean("Summoned", summoned); }
    @Override public void readCustomDataFromNbt(NbtCompound nbt) { super.readCustomDataFromNbt(nbt); summoned = nbt.getBoolean("Summoned"); }
}
