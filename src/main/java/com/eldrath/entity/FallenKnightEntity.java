package com.eldrath.entity;

import com.eldrath.registry.ModItems;
import com.eldrath.registry.ModSounds;
import net.minecraft.entity.Entity;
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
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

/** Cavaleiro Caído: escudo que bloqueia 75% do dano frontal (machados o quebram) e golpe de escudo atordoante. */
public class FallenKnightEntity extends EldrathMob {
    private int shieldDown;
    private int bashCd = 60;

    public FallenKnightEntity(EntityType<? extends FallenKnightEntity> type, World world) {
        super(type, world, 28, 10);
        setSounds(ModSounds.FALLEN_KNIGHT_AMBIENT, ModSounds.FALLEN_KNIGHT_HURT, ModSounds.FALLEN_KNIGHT_DEATH, ModSounds.FALLEN_KNIGHT_STEP);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.23)
                .add(EntityAttributes.GENERIC_ARMOR, 6)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.3)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new ShieldBashGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient) {
            Entity att = source.getAttacker();
            if (shieldDown <= 0 && att instanceof LivingEntity le) {
                ItemStack hand = le.getMainHandStack();
                if (hand.getItem() instanceof AxeItem || hand.isOf(ModItems.ORC_CLEAVER)) {
                    shieldDown = 100;
                    setFlag(FLAG_SPECIAL, true);
                    this.playSound(ModSounds.FALLEN_KNIGHT_SHIELD_BLOCK, 1f, 0.6f);
                }
            }
            if (shieldDown <= 0 && !source.isOf(DamageTypes.MAGIC) && !source.isOf(DamageTypes.INDIRECT_MAGIC)) {
                Vec3d pos = source.getPosition();
                if (pos != null) {
                    Vec3d to = new Vec3d(pos.x - getX(), 0, pos.z - getZ());
                    if (to.lengthSquared() > 1.0E-4) {
                        Vec3d face = Vec3d.fromPolar(0, this.getYaw());
                        if (face.dotProduct(to.normalize()) > 0.35) {
                            amount *= 0.25f;
                            this.playSound(ModSounds.FALLEN_KNIGHT_SHIELD_BLOCK, 1f, 1f);
                        }
                    }
                }
            }
        }
        return super.damage(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (bashCd > 0) bashCd--;
            if (shieldDown > 0 && --shieldDown == 0) setFlag(FLAG_SPECIAL, false);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) { super.writeCustomDataToNbt(nbt); nbt.putInt("ShieldDown", shieldDown); }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        shieldDown = nbt.getInt("ShieldDown");
        setFlag(FLAG_SPECIAL, shieldDown > 0);
    }

    static class ShieldBashGoal extends Goal {
        private final FallenKnightEntity m;
        private int t;
        ShieldBashGoal(FallenKnightEntity m) { this.m = m; setControls(EnumSet.of(Control.MOVE, Control.LOOK)); }
        @Override public boolean canStart() {
            LivingEntity tg = m.getTarget();
            return tg != null && tg.isAlive() && m.bashCd <= 0 && m.shieldDown <= 0 && m.squaredDistanceTo(tg) < 9 && m.getRandom().nextInt(6) == 0;
        }
        @Override public boolean shouldContinue() { return t < 16; }
        @Override public void start() { t = 0; m.setFlag(FLAG_CAST, true); m.getNavigation().stop(); }
        @Override public void tick() {
            LivingEntity tg = m.getTarget();
            if (tg != null) m.getLookControl().lookAt(tg, 30f, 30f);
            t++;
            if (t == 8) {
                m.startAttackAnim(10);
                if (tg != null && m.squaredDistanceTo(tg) < 12) {
                    tg.damage(m.getWorld().getDamageSources().mobAttack(m), 5f);
                    tg.takeKnockback(1.1, m.getX() - tg.getX(), m.getZ() - tg.getZ());
                    tg.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 2));
                    m.playSound(ModSounds.FALLEN_KNIGHT_SHIELD_BASH, 1f, 1f);
                }
            }
        }
        @Override public void stop() { m.setFlag(FLAG_CAST, false); m.bashCd = 140; }
    }
}
