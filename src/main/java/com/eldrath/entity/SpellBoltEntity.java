package com.eldrath.entity;

import com.eldrath.registry.ModEntities;
import com.eldrath.registry.ModSounds;
import com.eldrath.rpg.SkillExecutor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Projétil mágico (invisível, só partículas). Usado por cajados, habilidades e mobs. */
public class SpellBoltEntity extends ProjectileEntity {
    public enum Element { ARCANE, FIRE, ICE, SHADOW, HOLY }

    private static final TrackedData<Integer> ELEMENT = DataTracker.registerData(SpellBoltEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private float damage = 5f;
    private int life;

    public SpellBoltEntity(EntityType<? extends SpellBoltEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public static void fire(World w, LivingEntity owner, Vec3d from, Vec3d dir, Element el, float dmg, float speed) {
        SpellBoltEntity b = new SpellBoltEntity(ModEntities.SPELL_BOLT, w);
        b.setOwner(owner);
        b.setPosition(from.x, from.y, from.z);
        b.configure(el, dmg);
        b.setVelocity(dir.normalize().multiply(speed));
        w.spawnEntity(b);
    }

    public void configure(Element e, float damage) {
        this.dataTracker.set(ELEMENT, e.ordinal());
        this.damage = damage;
    }

    public Element getElement() { return Element.values()[Math.floorMod(this.dataTracker.get(ELEMENT), Element.values().length)]; }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(ELEMENT, 0);
    }

    @Override
    protected boolean canHit(Entity e) {
        if (!super.canHit(e)) return false;
        Entity o = this.getOwner();
        if (o instanceof PlayerEntity p) return e instanceof LivingEntity le && SkillExecutor.isEnemy(p, le);
        if (o instanceof MobEntity) return e instanceof PlayerEntity;
        return true;
    }

    private ParticleEffect trail() {
        return switch (getElement()) {
            case ARCANE -> ParticleTypes.WITCH;
            case FIRE -> ParticleTypes.FLAME;
            case ICE -> ParticleTypes.SNOWFLAKE;
            case SHADOW -> ParticleTypes.SMOKE;
            case HOLY -> ParticleTypes.END_ROD;
        };
    }

    @Override
    public void tick() {
        super.tick();
        World w = this.getWorld();
        Vec3d v = this.getVelocity();
        if (!w.isClient) {
            HitResult hit = ProjectileUtil.getCollision(this, this::canHit);
            if (hit.getType() != HitResult.Type.MISS) {
                this.onCollision(hit);
                if (this.isRemoved()) return;
            }
        }
        this.setPosition(this.getX() + v.x, this.getY() + v.y, this.getZ() + v.z);
        if (w.isClient) {
            for (int i = 0; i < 2; i++) {
                w.addParticle(trail(), this.getX() - v.x * i * 0.5, this.getY() - v.y * i * 0.5, this.getZ() - v.z * i * 0.5, 0, 0, 0);
            }
            if (getElement() == Element.SHADOW) w.addParticle(ParticleTypes.SOUL, this.getX(), this.getY(), this.getZ(), 0, 0.01, 0);
        } else if (++life > 60) {
            this.discard();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult r) {
        Entity t = r.getEntity();
        if (t instanceof LivingEntity le && this.getWorld() instanceof ServerWorld sw) {
            Element el = getElement();
            DamageSource src = sw.getDamageSources().indirectMagic(this, this.getOwner());
            float d = damage;
            if (el == Element.HOLY && le.getType().isIn(EntityTypeTags.UNDEAD)) d *= 1.8f;
            le.damage(src, d);
            switch (el) {
                case FIRE -> le.setOnFireFor(4);
                case ICE -> { le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1)); le.setFrozenTicks(100); }
                case SHADOW -> le.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60, 0));
                default -> {}
            }
        }
        impact(r.getPos());
        this.discard();
    }

    @Override
    protected void onBlockHit(BlockHitResult r) {
        impact(r.getPos());
        this.discard();
    }

    private void impact(Vec3d p) {
        if (!(this.getWorld() instanceof ServerWorld sw)) return;
        sw.spawnParticles(trail(), p.x, p.y, p.z, 14, 0.25, 0.25, 0.25, 0.06);
        if (getElement() == Element.FIRE) sw.spawnParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 4, 0.2, 0.2, 0.2, 0.0);
        SoundEvent s = ModSounds.SPELL_IMPACT;
        sw.playSound(null, p.x, p.y, p.z, s, SoundCategory.NEUTRAL, 0.7f, 0.9f + this.random.nextFloat() * 0.3f);
    }
}
