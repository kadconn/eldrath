package com.eldrath.client.render;

import net.minecraft.client.model.*;

/** Gerado automaticamente a partir das especificações de cubóides dos mobs (mesma fonte das texturas). */
public final class ModelFactory {
    private ModelFactory() {}

    public static TexturedModelData create(String id) {
        return switch (id) {
            case "fallen_knight" -> fallen_knight();
            case "goblin_thief" -> goblin_thief();
            case "orc_brute" -> orc_brute();
            case "frost_wolf" -> frost_wolf();
            case "corrupted_mage" -> corrupted_mage();
            case "bandit_thrower" -> bandit_thrower();
            case "rune_golem" -> rune_golem();
            case "wraith" -> wraith();
            case "shadow_cultist" -> shadow_cultist();
            case "gargoyle" -> gargoyle();
            case "king_valdrik" -> king_valdrik();
            default -> throw new IllegalArgumentException("Modelo desconhecido: " + id);
        };
    }

    private static TexturedModelData fallen_knight() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("head", ModelPartBuilder.create().uv(30, 0).cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f).uv(52, 17).cuboid(-1.0f, -11.0f, -5.0f, 2.0f, 3.0f, 10.0f), ModelTransform.pivot(0.0f, 0.0f, 0.0f));
        r.addChild("body", ModelPartBuilder.create().uv(62, 0).cuboid(-4.0f, -12.0f, -2.0f, 8.0f, 12.0f, 4.0f).uv(76, 17).cuboid(-3.0f, -11.0f, -3.0f, 6.0f, 10.0f, 1.0f).uv(22, 33).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 2.0f, 4.0f), ModelTransform.pivot(0.0f, 12.0f, 0.0f));
        r.addChild("right_arm", ModelPartBuilder.create().uv(86, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f).uv(90, 17).cuboid(-3.0f, -2.0f, -3.0f, 5.0f, 3.0f, 6.0f).uv(0, 0).cuboid(1.0f, 9.0f, -14.0f, 1.0f, 3.0f, 14.0f).uv(46, 33).cuboid(-1.0f, 8.0f, -3.0f, 5.0f, 5.0f, 1.0f), ModelTransform.pivot(-6.0f, 2.0f, 0.0f));
        r.addChild("left_arm", ModelPartBuilder.create().uv(102, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f).uv(0, 33).cuboid(-2.0f, -2.0f, -3.0f, 5.0f, 3.0f, 6.0f), ModelTransform.pivot(6.0f, 2.0f, 0.0f));
        r.addChild("right_leg", ModelPartBuilder.create().uv(0, 17).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(-2.0f, 12.0f, 0.0f));
        r.addChild("left_leg", ModelPartBuilder.create().uv(16, 17).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(2.0f, 12.0f, 0.0f));
        r.addChild("shield", ModelPartBuilder.create().uv(32, 17).cuboid(-4.0f, 1.0f, -5.0f, 9.0f, 13.0f, 1.0f).uv(58, 33).cuboid(-1.0f, 6.0f, -6.0f, 3.0f, 3.0f, 1.0f), ModelTransform.pivot(6.0f, 2.0f, 0.0f));
        return TexturedModelData.of(md, 128, 48);
    }
    private static TexturedModelData goblin_thief() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0f, -9.0f, -4.0f, 10.0f, 9.0f, 9.0f).uv(72, 18).cuboid(-9.0f, -6.0f, -1.0f, 4.0f, 2.0f, 1.0f).uv(82, 18).cuboid(5.0f, -6.0f, -1.0f, 4.0f, 2.0f, 1.0f).uv(66, 18).cuboid(-1.0f, -4.0f, -5.0f, 2.0f, 3.0f, 1.0f), ModelTransform.pivot(0.0f, 7.0f, 0.0f));
        r.addChild("body", ModelPartBuilder.create().uv(38, 0).cuboid(-4.0f, -9.0f, -2.0f, 8.0f, 9.0f, 4.0f).uv(28, 18).cuboid(-4.0f, -2.0f, -2.0f, 8.0f, 2.0f, 4.0f), ModelTransform.pivot(0.0f, 16.0f, 0.0f));
        r.addChild("right_arm", ModelPartBuilder.create().uv(82, 0).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 9.0f, 3.0f).uv(12, 18).cuboid(-1.0f, 7.0f, -9.0f, 1.0f, 2.0f, 7.0f), ModelTransform.pivot(-5.0f, 8.0f, 0.0f));
        r.addChild("left_arm", ModelPartBuilder.create().uv(94, 0).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 9.0f, 3.0f), ModelTransform.pivot(5.0f, 8.0f, 0.0f));
        r.addChild("right_leg", ModelPartBuilder.create().uv(106, 0).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f), ModelTransform.pivot(-2.0f, 16.0f, 0.0f));
        r.addChild("left_leg", ModelPartBuilder.create().uv(0, 18).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f), ModelTransform.pivot(2.0f, 16.0f, 0.0f));
        r.addChild("sack", ModelPartBuilder.create().uv(62, 0).cuboid(-3.0f, 1.0f, 0.0f, 6.0f, 9.0f, 4.0f).uv(52, 18).cuboid(-2.0f, -1.0f, 0.0f, 4.0f, 2.0f, 3.0f), ModelTransform.pivot(0.0f, 8.0f, 2.0f));
        return TexturedModelData.of(md, 128, 32);
    }
    private static TexturedModelData orc_brute() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("head", ModelPartBuilder.create().uv(0, 21).cuboid(-4.0f, -8.0f, -5.0f, 8.0f, 8.0f, 8.0f).uv(112, 37).cuboid(-3.0f, -3.0f, -6.0f, 1.0f, 3.0f, 1.0f).uv(116, 37).cuboid(2.0f, -3.0f, -6.0f, 1.0f, 3.0f, 1.0f).uv(0, 37).cuboid(-5.0f, -8.0f, -5.0f, 10.0f, 2.0f, 9.0f), ModelTransform.pivot(0.0f, -4.0f, 0.0f));
        r.addChild("body", ModelPartBuilder.create().uv(40, 0).cuboid(-6.0f, -14.0f, -3.0f, 12.0f, 14.0f, 6.0f).uv(38, 37).cuboid(-6.0f, -2.0f, -4.0f, 12.0f, 3.0f, 8.0f).uv(86, 37).cuboid(-4.0f, -9.0f, -4.0f, 8.0f, 6.0f, 1.0f), ModelTransform.pivot(0.0f, 10.0f, 0.0f));
        r.addChild("right_arm", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5f, 0.0f, -2.5f, 5.0f, 16.0f, 5.0f).uv(46, 21).cuboid(-3.0f, -3.0f, -4.0f, 7.0f, 4.0f, 8.0f).uv(78, 37).cuboid(0.0f, 12.0f, -1.0f, 2.0f, 6.0f, 2.0f).uv(116, 0).cuboid(-1.0f, 6.0f, -8.0f, 2.0f, 16.0f, 1.0f).uv(32, 21).cuboid(-2.0f, 5.0f, -9.0f, 4.0f, 10.0f, 3.0f), ModelTransform.pivot(-9.0f, -3.0f, 0.0f));
        r.addChild("left_arm", ModelPartBuilder.create().uv(20, 0).cuboid(-2.5f, 0.0f, -2.5f, 5.0f, 16.0f, 5.0f).uv(76, 21).cuboid(-4.0f, -3.0f, -4.0f, 7.0f, 4.0f, 8.0f).uv(104, 37).cuboid(1.0f, -5.0f, -1.0f, 2.0f, 3.0f, 2.0f), ModelTransform.pivot(9.0f, -3.0f, 0.0f));
        r.addChild("right_leg", ModelPartBuilder.create().uv(76, 0).cuboid(-2.5f, 0.0f, -2.5f, 5.0f, 14.0f, 5.0f), ModelTransform.pivot(-3.0f, 10.0f, 0.0f));
        r.addChild("left_leg", ModelPartBuilder.create().uv(96, 0).cuboid(-2.5f, 0.0f, -2.5f, 5.0f, 14.0f, 5.0f), ModelTransform.pivot(3.0f, 10.0f, 0.0f));
        return TexturedModelData.of(md, 128, 48);
    }
    private static TexturedModelData frost_wolf() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0f, -7.0f, -6.0f, 6.0f, 7.0f, 12.0f).uv(36, 0).cuboid(-4.0f, -9.0f, -8.0f, 8.0f, 8.0f, 4.0f).uv(42, 19).cuboid(-1.0f, -10.0f, -4.0f, 2.0f, 3.0f, 2.0f).uv(20, 19).cuboid(-1.0f, -11.0f, 0.0f, 2.0f, 4.0f, 2.0f).uv(50, 19).cuboid(-1.0f, -10.0f, 4.0f, 2.0f, 3.0f, 2.0f), ModelTransform.pivot(0.0f, 16.0f, 0.0f));
        r.addChild("head", ModelPartBuilder.create().uv(60, 0).cuboid(-3.0f, -3.0f, -4.0f, 6.0f, 6.0f, 5.0f).uv(28, 19).cuboid(-2.0f, 0.0f, -7.0f, 4.0f, 3.0f, 3.0f).uv(78, 19).cuboid(-1.0f, 0.0f, -8.0f, 2.0f, 1.0f, 1.0f).uv(66, 19).cuboid(-3.0f, -5.0f, -2.0f, 2.0f, 2.0f, 1.0f).uv(72, 19).cuboid(1.0f, -5.0f, -2.0f, 2.0f, 2.0f, 1.0f), ModelTransform.pivot(0.0f, 11.0f, -7.0f));
        r.addChild("tail", ModelPartBuilder.create().uv(12, 19).cuboid(-1.0f, -1.0f, 0.0f, 2.0f, 7.0f, 2.0f).uv(58, 19).cuboid(-1.0f, 6.0f, 1.0f, 2.0f, 3.0f, 2.0f), ModelTransform.pivot(0.0f, 10.0f, 6.0f));
        r.addChild("right_front_leg", ModelPartBuilder.create().uv(82, 0).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f), ModelTransform.pivot(-2.0f, 16.0f, -5.0f));
        r.addChild("left_front_leg", ModelPartBuilder.create().uv(94, 0).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f), ModelTransform.pivot(2.0f, 16.0f, -5.0f));
        r.addChild("right_hind_leg", ModelPartBuilder.create().uv(106, 0).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f), ModelTransform.pivot(-2.0f, 16.0f, 5.0f));
        r.addChild("left_hind_leg", ModelPartBuilder.create().uv(0, 19).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f), ModelTransform.pivot(2.0f, 16.0f, 5.0f));
        return TexturedModelData.of(md, 128, 32);
    }
    private static TexturedModelData corrupted_mage() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("head", ModelPartBuilder.create().uv(40, 0).cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f).uv(32, 28).cuboid(-6.0f, -9.0f, -6.0f, 12.0f, 1.0f, 12.0f).uv(80, 28).cuboid(-4.0f, -13.0f, -4.0f, 8.0f, 4.0f, 8.0f).uv(112, 28).cuboid(-2.0f, -17.0f, -2.0f, 4.0f, 4.0f, 4.0f).uv(64, 44).cuboid(-1.0f, -19.0f, -1.0f, 2.0f, 2.0f, 2.0f), ModelTransform.pivot(0.0f, 0.0f, 0.0f));
        r.addChild("body", ModelPartBuilder.create().uv(72, 0).cuboid(-4.0f, -12.0f, -2.0f, 8.0f, 12.0f, 4.0f).uv(8, 0).cuboid(-5.0f, 0.0f, -3.0f, 10.0f, 12.0f, 6.0f).uv(32, 44).cuboid(-5.0f, 11.0f, -3.0f, 10.0f, 1.0f, 6.0f), ModelTransform.pivot(0.0f, 12.0f, 0.0f));
        r.addChild("right_arm", ModelPartBuilder.create().uv(96, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f).uv(0, 0).cuboid(-2.0f, -6.0f, -1.0f, 2.0f, 26.0f, 2.0f).uv(0, 44).cuboid(-3.0f, -10.0f, -2.0f, 4.0f, 4.0f, 4.0f), ModelTransform.pivot(-6.0f, 2.0f, 0.0f));
        r.addChild("left_arm", ModelPartBuilder.create().uv(112, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f).uv(16, 44).cuboid(-2.0f, 9.0f, -2.0f, 4.0f, 4.0f, 4.0f), ModelTransform.pivot(6.0f, 2.0f, 0.0f));
        r.addChild("right_leg", ModelPartBuilder.create().uv(0, 28).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(-2.0f, 12.0f, 0.0f));
        r.addChild("left_leg", ModelPartBuilder.create().uv(16, 28).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(2.0f, 12.0f, 0.0f));
        return TexturedModelData.of(md, 128, 56);
    }
    private static TexturedModelData bandit_thrower() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f).uv(0, 16).cuboid(-5.0f, -9.0f, -5.0f, 10.0f, 4.0f, 10.0f).uv(40, 16).cuboid(-5.0f, -3.0f, -5.0f, 10.0f, 3.0f, 10.0f), ModelTransform.pivot(0.0f, 0.0f, 0.0f));
        r.addChild("body", ModelPartBuilder.create().uv(32, 0).cuboid(-4.0f, -12.0f, -2.0f, 8.0f, 12.0f, 4.0f).uv(0, 30).cuboid(-4.0f, -5.0f, -3.0f, 8.0f, 2.0f, 1.0f).uv(80, 16).cuboid(-4.0f, -10.0f, 2.0f, 8.0f, 10.0f, 1.0f), ModelTransform.pivot(0.0f, 12.0f, 0.0f));
        r.addChild("right_arm", ModelPartBuilder.create().uv(56, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f).uv(98, 16).cuboid(-1.0f, 10.0f, -6.0f, 1.0f, 2.0f, 6.0f), ModelTransform.pivot(-6.0f, 2.0f, 0.0f));
        r.addChild("left_arm", ModelPartBuilder.create().uv(72, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(6.0f, 2.0f, 0.0f));
        r.addChild("right_leg", ModelPartBuilder.create().uv(88, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(-2.0f, 12.0f, 0.0f));
        r.addChild("left_leg", ModelPartBuilder.create().uv(104, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(2.0f, 12.0f, 0.0f));
        return TexturedModelData.of(md, 128, 40);
    }
    private static TexturedModelData rune_golem() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("head", ModelPartBuilder.create().uv(24, 26).cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f).uv(34, 57).cuboid(-5.0f, -7.0f, -5.0f, 10.0f, 2.0f, 1.0f), ModelTransform.pivot(0.0f, -6.0f, 0.0f));
        r.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0f, -16.0f, -5.0f, 16.0f, 16.0f, 10.0f).uv(0, 46).cuboid(-9.0f, -16.0f, -4.0f, 18.0f, 3.0f, 8.0f), ModelTransform.pivot(0.0f, 10.0f, 0.0f));
        r.addChild("core_off", ModelPartBuilder.create().uv(20, 57).cuboid(-3.0f, -4.0f, -6.0f, 6.0f, 6.0f, 1.0f), ModelTransform.pivot(0.0f, 2.0f, 0.0f));
        r.addChild("core_on", ModelPartBuilder.create().uv(0, 57).cuboid(-4.0f, -5.0f, -7.0f, 8.0f, 8.0f, 2.0f), ModelTransform.pivot(0.0f, 2.0f, 0.0f));
        r.addChild("right_arm", ModelPartBuilder.create().uv(52, 0).cuboid(-3.0f, -2.0f, -3.0f, 6.0f, 18.0f, 6.0f).uv(56, 26).cuboid(-4.0f, 14.0f, -4.0f, 8.0f, 6.0f, 8.0f).uv(52, 46).cuboid(-4.0f, -3.0f, -4.0f, 8.0f, 3.0f, 8.0f), ModelTransform.pivot(-11.0f, -4.0f, 0.0f));
        r.addChild("left_arm", ModelPartBuilder.create().uv(76, 0).cuboid(-3.0f, -2.0f, -3.0f, 6.0f, 18.0f, 6.0f).uv(88, 26).cuboid(-4.0f, 14.0f, -4.0f, 8.0f, 6.0f, 8.0f).uv(84, 46).cuboid(-4.0f, -3.0f, -4.0f, 8.0f, 3.0f, 8.0f), ModelTransform.pivot(11.0f, -4.0f, 0.0f));
        r.addChild("right_leg", ModelPartBuilder.create().uv(100, 0).cuboid(-3.0f, 0.0f, -3.0f, 6.0f, 14.0f, 6.0f), ModelTransform.pivot(-4.0f, 10.0f, 0.0f));
        r.addChild("left_leg", ModelPartBuilder.create().uv(0, 26).cuboid(-3.0f, 0.0f, -3.0f, 6.0f, 14.0f, 6.0f), ModelTransform.pivot(4.0f, 10.0f, 0.0f));
        return TexturedModelData.of(md, 128, 72);
    }
    private static TexturedModelData wraith() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f).uv(72, 0).cuboid(-5.0f, -8.0f, -5.0f, 10.0f, 2.0f, 10.0f), ModelTransform.pivot(0.0f, 4.0f, 0.0f));
        r.addChild("body", ModelPartBuilder.create().uv(48, 0).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 10.0f, 4.0f).uv(0, 16).cuboid(-3.0f, 10.0f, -2.0f, 6.0f, 4.0f, 4.0f).uv(20, 16).cuboid(-2.0f, 14.0f, -1.0f, 4.0f, 3.0f, 2.0f).uv(52, 16).cuboid(-1.0f, 17.0f, 0.0f, 2.0f, 3.0f, 1.0f), ModelTransform.pivot(0.0f, 4.0f, 0.0f));
        r.addChild("right_arm", ModelPartBuilder.create().uv(32, 0).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 13.0f, 2.0f).uv(32, 16).cuboid(-2.0f, 13.0f, -2.0f, 4.0f, 4.0f, 1.0f), ModelTransform.pivot(-5.0f, 5.0f, 0.0f));
        r.addChild("left_arm", ModelPartBuilder.create().uv(40, 0).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 13.0f, 2.0f).uv(42, 16).cuboid(-2.0f, 13.0f, -2.0f, 4.0f, 4.0f, 1.0f), ModelTransform.pivot(5.0f, 5.0f, 0.0f));
        return TexturedModelData.of(md, 128, 24);
    }
    private static TexturedModelData shadow_cultist() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0f, -9.0f, -5.0f, 10.0f, 9.0f, 10.0f).uv(86, 19).cuboid(-1.0f, -11.0f, -1.0f, 2.0f, 2.0f, 2.0f), ModelTransform.pivot(0.0f, 0.0f, 0.0f));
        r.addChild("body", ModelPartBuilder.create().uv(72, 0).cuboid(-4.0f, -12.0f, -2.0f, 8.0f, 12.0f, 4.0f).uv(40, 0).cuboid(-5.0f, 0.0f, -3.0f, 10.0f, 12.0f, 6.0f).uv(94, 19).cuboid(-1.0f, -8.0f, -3.0f, 2.0f, 2.0f, 1.0f).uv(32, 19).cuboid(-4.0f, -12.0f, -3.0f, 8.0f, 2.0f, 6.0f), ModelTransform.pivot(0.0f, 12.0f, 0.0f));
        r.addChild("right_arm", ModelPartBuilder.create().uv(96, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f).uv(60, 19).cuboid(0.0f, 12.0f, -7.0f, 1.0f, 2.0f, 6.0f), ModelTransform.pivot(-6.0f, 2.0f, 0.0f));
        r.addChild("left_arm", ModelPartBuilder.create().uv(112, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f).uv(74, 19).cuboid(-2.0f, 10.0f, -1.0f, 3.0f, 3.0f, 3.0f), ModelTransform.pivot(6.0f, 2.0f, 0.0f));
        r.addChild("right_leg", ModelPartBuilder.create().uv(0, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(-2.0f, 12.0f, 0.0f));
        r.addChild("left_leg", ModelPartBuilder.create().uv(16, 19).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(2.0f, 12.0f, 0.0f));
        return TexturedModelData.of(md, 128, 40);
    }
    private static TexturedModelData gargoyle() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("head", ModelPartBuilder.create().uv(64, 0).cuboid(-4.0f, -7.0f, -4.0f, 8.0f, 7.0f, 8.0f).uv(56, 33).cuboid(-3.0f, -2.0f, -5.0f, 6.0f, 2.0f, 1.0f).uv(66, 18).cuboid(-5.0f, -11.0f, -3.0f, 2.0f, 5.0f, 2.0f).uv(74, 18).cuboid(3.0f, -11.0f, -3.0f, 2.0f, 5.0f, 2.0f), ModelTransform.pivot(0.0f, 2.0f, 0.0f));
        r.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0f, -12.0f, -3.0f, 10.0f, 12.0f, 6.0f).uv(82, 18).cuboid(-4.0f, -13.0f, -3.0f, 8.0f, 1.0f, 6.0f), ModelTransform.pivot(0.0f, 14.0f, 0.0f));
        r.addChild("right_wing", ModelPartBuilder.create().uv(0, 33).cuboid(-12.0f, 0.0f, -1.0f, 12.0f, 2.0f, 2.0f).uv(96, 0).cuboid(-12.0f, 1.0f, -1.0f, 12.0f, 14.0f, 1.0f), ModelTransform.pivot(-4.0f, 4.0f, 3.0f));
        r.addChild("left_wing", ModelPartBuilder.create().uv(28, 33).cuboid(0.0f, 0.0f, -1.0f, 12.0f, 2.0f, 2.0f).uv(0, 18).cuboid(0.0f, 1.0f, -1.0f, 12.0f, 14.0f, 1.0f), ModelTransform.pivot(4.0f, 4.0f, 3.0f));
        r.addChild("tail", ModelPartBuilder.create().uv(58, 18).cuboid(-1.0f, 0.0f, 0.0f, 2.0f, 8.0f, 2.0f).uv(110, 18).cuboid(-1.0f, 7.0f, 1.0f, 2.0f, 3.0f, 2.0f), ModelTransform.pivot(0.0f, 12.0f, 3.0f));
        r.addChild("right_arm", ModelPartBuilder.create().uv(32, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(-7.0f, 4.0f, 0.0f));
        r.addChild("left_arm", ModelPartBuilder.create().uv(48, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(7.0f, 4.0f, 0.0f));
        r.addChild("right_leg", ModelPartBuilder.create().uv(26, 18).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 10.0f, 4.0f), ModelTransform.pivot(-3.0f, 14.0f, 0.0f));
        r.addChild("left_leg", ModelPartBuilder.create().uv(42, 18).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 10.0f, 4.0f), ModelTransform.pivot(3.0f, 14.0f, 0.0f));
        return TexturedModelData.of(md, 128, 40);
    }
    private static TexturedModelData king_valdrik() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        r.addChild("head", ModelPartBuilder.create().uv(0, 33).cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f).uv(0, 49).cuboid(-5.0f, -10.0f, -5.0f, 10.0f, 2.0f, 10.0f).uv(40, 72).cuboid(-5.0f, -13.0f, -5.0f, 2.0f, 3.0f, 2.0f).uv(48, 72).cuboid(3.0f, -13.0f, -5.0f, 2.0f, 3.0f, 2.0f).uv(56, 72).cuboid(-5.0f, -13.0f, 3.0f, 2.0f, 3.0f, 2.0f).uv(64, 72).cuboid(3.0f, -13.0f, 3.0f, 2.0f, 3.0f, 2.0f).uv(16, 72).cuboid(-1.0f, -14.0f, -1.0f, 2.0f, 4.0f, 2.0f).uv(72, 72).cuboid(-5.0f, -8.0f, -5.0f, 10.0f, 4.0f, 1.0f), ModelTransform.pivot(0.0f, 0.0f, 0.0f));
        r.addChild("body", ModelPartBuilder.create().uv(86, 0).cuboid(-5.0f, -12.0f, -3.0f, 10.0f, 12.0f, 6.0f).uv(32, 61).cuboid(-4.0f, -10.0f, -4.0f, 8.0f, 8.0f, 1.0f).uv(0, 61).cuboid(-5.0f, -1.0f, -3.0f, 10.0f, 5.0f, 6.0f).uv(50, 61).cuboid(-6.0f, -12.0f, -3.0f, 12.0f, 2.0f, 6.0f), ModelTransform.pivot(0.0f, 12.0f, 0.0f));
        r.addChild("cape", ModelPartBuilder.create().uv(60, 0).cuboid(-6.0f, 0.0f, 0.0f, 12.0f, 23.0f, 1.0f), ModelTransform.pivot(0.0f, 1.0f, 3.0f));
        r.addChild("right_arm", ModelPartBuilder.create().uv(32, 33).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f).uv(40, 49).cuboid(-5.0f, -3.0f, -4.0f, 6.0f, 4.0f, 8.0f).uv(24, 72).cuboid(-4.0f, -6.0f, -1.0f, 2.0f, 4.0f, 2.0f).uv(86, 61).cuboid(1.0f, 10.0f, -1.0f, 2.0f, 6.0f, 2.0f).uv(94, 61).cuboid(-1.0f, 16.0f, -3.0f, 6.0f, 2.0f, 6.0f).uv(0, 0).cuboid(1.0f, 10.0f, -30.0f, 2.0f, 5.0f, 28.0f).uv(68, 49).cuboid(0.0f, 8.0f, -33.0f, 4.0f, 9.0f, 3.0f), ModelTransform.pivot(-7.0f, 2.0f, 0.0f));
        r.addChild("left_arm", ModelPartBuilder.create().uv(48, 33).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f).uv(82, 49).cuboid(-1.0f, -3.0f, -4.0f, 6.0f, 4.0f, 8.0f).uv(32, 72).cuboid(2.0f, -6.0f, -1.0f, 2.0f, 4.0f, 2.0f).uv(0, 72).cuboid(1.0f, 14.0f, -3.0f, 4.0f, 4.0f, 4.0f), ModelTransform.pivot(7.0f, 2.0f, 0.0f));
        r.addChild("right_leg", ModelPartBuilder.create().uv(64, 33).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(-2.0f, 12.0f, 0.0f));
        r.addChild("left_leg", ModelPartBuilder.create().uv(80, 33).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f), ModelTransform.pivot(2.0f, 12.0f, 0.0f));
        return TexturedModelData.of(md, 128, 80);
    }
}
