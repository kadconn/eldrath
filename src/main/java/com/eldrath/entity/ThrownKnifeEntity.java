package com.eldrath.entity;

import com.eldrath.registry.ModEntities;
import com.eldrath.registry.ModItems;
import com.eldrath.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/** Adaga de arremesso (jogador e bandidos). */
public class ThrownKnifeEntity extends ThrownItemEntity {
    private float damage = 5f;
    private boolean poison;

    public ThrownKnifeEntity(EntityType<? extends ThrownKnifeEntity> type, World world) { super(type, world); }

    public ThrownKnifeEntity(World world, LivingEntity owner) { super(ModEntities.THROWN_KNIFE, owner, world); }

    public ThrownKnifeEntity damage(float d, boolean poison) { this.damage = d; this.poison = poison; return this; }

    @Override protected Item getDefaultItem() { return ModItems.THROWING_KNIFE; }

    @Override
    protected void onEntityHit(EntityHitResult r) {
        super.onEntityHit(r);
        Entity e = r.getEntity();
        e.damage(this.getWorld().getDamageSources().thrown(this, this.getOwner()), damage);
        if (poison && e instanceof LivingEntity le) le.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60, 0));
        this.getWorld().playSound(null, e.getX(), e.getY(), e.getZ(), ModSounds.KNIFE_HIT, SoundCategory.NEUTRAL, 0.8f, 1f);
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (!this.getWorld().isClient) this.discard();
    }
}
