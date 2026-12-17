package com.eldrath.entity;

import com.eldrath.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/** Goblin Ladrão: rouba itens do inventário no golpe e foge. Mate-o antes que escape para recuperar o item. */
public class GoblinThiefEntity extends EldrathMob {
    private ItemStack stolen = ItemStack.EMPTY;
    private int fleeTicks;

    public GoblinThiefEntity(EntityType<? extends GoblinThiefEntity> type, World world) {
        super(type, world, 14, 6);
        setSounds(ModSounds.GOBLIN_THIEF_AMBIENT, ModSounds.GOBLIN_THIEF_HURT, ModSounds.GOBLIN_THIEF_DEATH, null);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 16)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.36)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28);
    }

    public boolean hasLoot() { return !stolen.isEmpty(); }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new FleeGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.2, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.9));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        this.goalSelector.add(6, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void setTarget(LivingEntity target) {
        if (hasLoot() && target != null) return;
        super.setTarget(target);
    }

    @Override
    protected void onHit(LivingEntity t) {
        if (!(t instanceof ServerPlayerEntity p) || hasLoot() || getRandom().nextFloat() > 0.75f) return;
        PlayerInventory inv = p.getInventory();
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < inv.main.size(); i++) if (!inv.main.get(i).isEmpty()) slots.add(i);
        if (slots.isEmpty()) return;
        int s = slots.get(getRandom().nextInt(slots.size()));
        ItemStack st = inv.main.get(s);
        stolen = st.split(Math.min(st.getCount(), 16));
        fleeTicks = 600;
        setFlag(FLAG_SPECIAL, true);
        setTarget(null);
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 600, 1));
        this.playSound(ModSounds.GOBLIN_THIEF_LAUGH, 1.2f, 1f);
        p.sendMessage(Text.translatable("msg.eldrath.stolen", stolen.getName()), false);
    }

    @Override
    public void onDeath(DamageSource source) {
        if (!this.getWorld().isClient && hasLoot()) {
            this.dropStack(stolen);
            stolen = ItemStack.EMPTY;
            setFlag(FLAG_SPECIAL, false);
        }
        super.onDeath(source);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("FleeTicks", fleeTicks);
        if (hasLoot()) nbt.put("Stolen", stolen.encode(this.getRegistryManager()));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        fleeTicks = nbt.getInt("FleeTicks");
        if (nbt.contains("Stolen")) {
            ItemStack.fromNbt(this.getRegistryManager(), nbt.get("Stolen")).ifPresent(s -> stolen = s);
        }
        setFlag(FLAG_SPECIAL, hasLoot());
    }

    static class FleeGoal extends Goal {
        private final GoblinThiefEntity m;
        FleeGoal(GoblinThiefEntity m) { this.m = m; setControls(EnumSet.of(Control.MOVE)); }
        @Override public boolean canStart() { return m.hasLoot(); }
        @Override public boolean shouldContinue() { return m.hasLoot(); }
        @Override public void tick() {
            if (--m.fleeTicks <= 0) {
                m.particles(ParticleTypes.POOF, m.getX(), m.getY() + 0.5, m.getZ(), 20, 0.3, 0.05);
                m.playSound(ModSounds.GOBLIN_THIEF_FLEE, 1f, 1f);
                m.discard();
                return;
            }
            if (m.getNavigation().isIdle() || m.age % 20 == 0) {
                PlayerEntity pl = m.getWorld().getClosestPlayer(m, 32);
                Vec3d away = pl == null ? new Vec3d(m.getRandom().nextDouble() - 0.5, 0, m.getRandom().nextDouble() - 0.5)
                        : new Vec3d(m.getX() - pl.getX(), 0, m.getZ() - pl.getZ());
                if (away.lengthSquared() < 1.0E-4) away = new Vec3d(1, 0, 0);
                away = away.normalize().multiply(12);
                m.getNavigation().startMovingTo(m.getX() + away.x + (m.getRandom().nextDouble() - 0.5) * 6, m.getY(),
                        m.getZ() + away.z + (m.getRandom().nextDouble() - 0.5) * 6, 1.5);
            }
        }
    }
}
