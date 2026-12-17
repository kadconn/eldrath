package com.eldrath.item;

import com.eldrath.entity.SpellBoltEntity;
import com.eldrath.registry.ModSounds;
import com.eldrath.rpg.RpgEvents;
import com.eldrath.rpg.SkillExecutor;
import com.eldrath.rpg.Tasks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Arma corpo a corpo com habilidade ativa (botão direito) e efeito passivo ao acertar. */
public class RpgWeaponItem extends SwordItem {
    public enum Ability {
        NONE(0, 0), SPECTRAL_SLASH(60, 8), LIFE_STANCE(400, 0), WILD_SPIN(160, 10), TITAN_SLAM(240, 15),
        FROST_STEP(200, 10), HOLY_CHARGE(240, 12), SOUL_DRAIN(260, 15), KING_WAVE(160, 20), HEAL_PULSE(300, 15);
        public final int cooldown;
        public final int mana;
        Ability(int cooldown, int mana) { this.cooldown = cooldown; this.mana = mana; }
    }

    public enum OnHit { NONE, LIFESTEAL, FREEZE, POISON, WITHER }

    private final Ability ability;
    private final OnHit onHit;

    public RpgWeaponItem(ToolMaterial material, int damage, float speed, Ability ability, OnHit onHit, Settings settings) {
        super(material, settings.attributeModifiers(SwordItem.createAttributeModifiers(material, damage, speed)));
        this.ability = ability;
        this.onHit = onHit;
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean r = super.postHit(stack, target, attacker);
        if (attacker.getWorld().isClient) return r;
        switch (onHit) {
            case LIFESTEAL -> attacker.heal(1.5f);
            case FREEZE -> { target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1)); target.setFrozenTicks(120); }
            case POISON -> target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 1));
            case WITHER -> target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 80, 1));
            default -> {}
        }
        return r;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (ability == Ability.NONE) return TypedActionResult.pass(stack);
        if (world.isClient) return TypedActionResult.success(stack);
        ServerPlayerEntity sp = (ServerPlayerEntity) player;
        if (sp.getItemCooldownManager().isCoolingDown(this)) return TypedActionResult.fail(stack);
        if (!RpgEvents.tryUseMana(sp, ability.mana)) return TypedActionResult.fail(stack);
        run(sp, (ServerWorld) world);
        sp.getItemCooldownManager().set(this, ability.cooldown);
        stack.damage(1, sp, hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        return TypedActionResult.success(stack, false);
    }

    private void run(ServerPlayerEntity p, ServerWorld w) {
        float pw = RpgEvents.powerOf(p);
        Vec3d look = p.getRotationVec(1f);
        Vec3d flat = new Vec3d(look.x, 0, look.z).normalize();
        switch (ability) {
            case SPECTRAL_SLASH -> {
                SpellBoltEntity.fire(w, p, p.getEyePos().add(look.multiply(0.8)), look, SpellBoltEntity.Element.ARCANE, 8f * pw, 1.7f);
                SkillExecutor.sound(w, p.getPos(), ModSounds.SPELL_ARCANE, 1f, 1.3f);
            }
            case LIFE_STANCE -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 120, 1));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 200, 1));
                SkillExecutor.sound(w, p.getPos(), ModSounds.SHIELD_UP, 1f, 1f);
                SkillExecutor.particles(w, ParticleTypes.END_ROD, p.getPos().add(0, 1, 0), 25, 0.5, 0.05);
            }
            case WILD_SPIN -> {
                for (LivingEntity e : SkillExecutor.near(p, p.getPos(), 3.6)) {
                    SkillExecutor.phys(p, e, 7f * pw);
                    SkillExecutor.pushFrom(p.getPos(), e, 0.8);
                }
                SkillExecutor.particles(w, ParticleTypes.SWEEP_ATTACK, p.getPos().add(0, 1, 0), 8, 1.5, 0.0);
                SkillExecutor.sound(w, p.getPos(), ModSounds.SLASH_HEAVY, 1f, 0.8f);
            }
            case TITAN_SLAM -> {
                for (LivingEntity e : SkillExecutor.near(p, p.getPos(), 5.2)) {
                    SkillExecutor.phys(p, e, 10f * pw);
                    SkillExecutor.pushFrom(p.getPos(), e, 1.1);
                    e.addVelocity(0, 0.5, 0);
                    e.velocityModified = true;
                }
                SkillExecutor.particles(w, ParticleTypes.EXPLOSION, p.getPos().add(flat.multiply(1.5)), 4, 1.2, 0.0);
                SkillExecutor.particles(w, ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getPos().add(0, 0.2, 0), 30, 2.0, 0.05);
                SkillExecutor.sound(w, p.getPos(), ModSounds.HAMMER_SLAM, 1.5f, 1f);
            }
            case FROST_STEP -> {
                SkillExecutor.dash(p, flat, 1.5);
                for (LivingEntity e : SkillExecutor.near(p, p.getPos().add(flat.multiply(2)), 3.2)) {
                    SkillExecutor.magic(p, e, 4f * pw);
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 2));
                    e.setFrozenTicks(140);
                }
                SkillExecutor.particles(w, ParticleTypes.SNOWFLAKE, p.getPos().add(0, 1, 0), 40, 0.8, 0.1);
                SkillExecutor.sound(w, p.getPos(), ModSounds.SPELL_ICE, 1f, 1f);
            }
            case HOLY_CHARGE -> {
                SkillExecutor.startCharge(p, flat, 1.7, 9f * pw, true);
                SkillExecutor.sound(w, p.getPos(), ModSounds.DASH, 1f, 1.2f);
            }
            case SOUL_DRAIN -> {
                int n = 0;
                for (LivingEntity e : SkillExecutor.near(p, p.getPos(), 5.5)) {
                    SkillExecutor.magic(p, e, 5f * pw);
                    if (n++ < 3) p.heal(2f);
                    SkillExecutor.particles(w, ParticleTypes.SOUL, e.getPos().add(0, 1, 0), 8, 0.3, 0.05);
                }
                SkillExecutor.sound(w, p.getPos(), ModSounds.WRAITH_DRAIN, 1f, 1f);
            }
            case KING_WAVE -> {
                final Vec3d origin = p.getPos();
                final Set<UUID> hit = new HashSet<>();
                SkillExecutor.sound(w, origin, ModSounds.KING_VALDRIK_WAVE, 1.6f, 1.1f);
                for (int i = 0; i < 14; i++) {
                    final int step = i;
                    Tasks.later(i, () -> {
                        Vec3d pos = origin.add(flat.multiply(1.5 + step));
                        SkillExecutor.particles(w, ParticleTypes.SOUL_FIRE_FLAME, pos.add(0, 0.2, 0), 12, 0.6, 0.03);
                        for (LivingEntity e : SkillExecutor.near(p, pos, 1.8)) {
                            if (hit.add(e.getUuid())) {
                                SkillExecutor.magic(p, e, 16f * pw);
                                e.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 80, 1));
                                e.addVelocity(0, 0.5, 0);
                                e.velocityModified = true;
                            }
                        }
                    });
                }
            }
            case HEAL_PULSE -> {
                for (PlayerEntity pl : SkillExecutor.alliesNear(p, p.getPos(), 5.5)) pl.heal(6f * pw);
                SkillExecutor.particles(w, ParticleTypes.HEART, p.getPos().add(0, 1.5, 0), 10, 1.0, 0.0);
                SkillExecutor.sound(w, p.getPos(), ModSounds.SPELL_HEAL, 1f, 1f);
            }
            default -> {}
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        if (ability != Ability.NONE) {
            String k = "ability.eldrath." + ability.name().toLowerCase();
            tooltip.add(Text.translatable(k).formatted(Formatting.GOLD));
            tooltip.add(Text.translatable(k + ".desc").formatted(Formatting.GRAY));
            if (ability.mana > 0) tooltip.add(Text.translatable("tooltip.eldrath.mana_cost", ability.mana).formatted(Formatting.AQUA));
            tooltip.add(Text.translatable("tooltip.eldrath.cooldown", ability.cooldown / 20).formatted(Formatting.DARK_AQUA));
        }
        if (onHit != OnHit.NONE) tooltip.add(Text.translatable("onhit.eldrath." + onHit.name().toLowerCase()).formatted(Formatting.DARK_GREEN));
    }
}
