package com.eldrath.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

/** Base para mobs voadores (espectro e gárgula). */
public abstract class EldrathFlyer extends EldrathMob {
    protected int attackCd;

    protected EldrathFlyer(EntityType<? extends HostileEntity> type, World world, int rpgXp, int vanillaXp) {
        super(type, world, rpgXp, vanillaXp);
        this.moveControl = new FlightMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    @Override
    protected EntityNavigation createNavigation(World world) {
        BirdNavigation nav = new BirdNavigation(this, world);
        nav.setCanPathThroughDoors(false);
        nav.setCanSwim(false);
        nav.setCanEnterOpenDoors(true);
        return nav;
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, net.minecraft.entity.damage.DamageSource damageSource) { return false; }

    protected double chaseSpeed() { return 1.1; }
    protected double attackReach() { return 2.6; }

    @Override
    public void tick() {
        super.tick();
        if (attackCd > 0) attackCd--;
    }

    /** Persegue o alvo voando e ataca ao encostar. */
    public static class ChaseGoal extends Goal {
        private final EldrathFlyer m;
        public ChaseGoal(EldrathFlyer m) { this.m = m; setControls(EnumSet.of(Control.MOVE)); }
        @Override public boolean canStart() { LivingEntity t = m.getTarget(); return t != null && t.isAlive(); }
        @Override public boolean shouldContinue() { return canStart(); }
        @Override public void tick() {
            LivingEntity t = m.getTarget();
            if (t == null) return;
            m.getLookControl().lookAt(t, 30f, 30f);
            m.getMoveControl().moveTo(t.getX(), t.getY() + t.getHeight() * 0.5, t.getZ(), m.chaseSpeed());
            if (m.attackCd <= 0 && m.squaredDistanceTo(t) < m.attackReach() * m.attackReach()) {
                m.attackCd = 24;
                m.tryAttack(t);
            }
        }
    }

    /** Vagueia pelo ar. */
    public static class WanderGoal extends Goal {
        private final EldrathFlyer m;
        public WanderGoal(EldrathFlyer m) { this.m = m; setControls(EnumSet.of(Control.MOVE)); }
        @Override public boolean canStart() { return !m.getMoveControl().isMoving() && m.getRandom().nextInt(8) == 0; }
        @Override public boolean shouldContinue() { return false; }
        @Override public void start() {
            BlockPos o = m.getBlockPos();
            for (int i = 0; i < 6; i++) {
                BlockPos p = o.add(m.getRandom().nextInt(15) - 7, m.getRandom().nextInt(7) - 3, m.getRandom().nextInt(15) - 7);
                if (m.getWorld().isAir(p)) {
                    m.getMoveControl().moveTo(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 0.8);
                    return;
                }
            }
        }
    }
}
