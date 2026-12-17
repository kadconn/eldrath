package com.eldrath.client.render;

import com.eldrath.entity.EldrathMob;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.function.Function;

/** Modelo genérico dos mobs do Eldrath: as partes vêm de ModelFactory (gerado) e as animações daqui. */
public class EldrathModel<T extends EldrathMob> extends EntityModel<T> {
    private static final float DEG = 0.017453292f;

    private final ModelPart root;
    private final String kind;
    private final ModelPart head, body, rArm, lArm, rLeg, lLeg, shield, sack, coreOn, coreOff, cape, tail, rWing, lWing;
    private final ModelPart rfLeg, lfLeg, rhLeg, lhLeg;
    private float alpha = 1f;

    private static Function<Identifier, RenderLayer> layerFor(String kind) {
        return kind.equals("wraith") ? RenderLayer::getEntityTranslucent : RenderLayer::getEntityCutoutNoCull;
    }

    private ModelPart part(String n) { return root.hasChild(n) ? root.getChild(n) : null; }

    public EldrathModel(ModelPart root, String kind) {
        super(layerFor(kind));
        this.root = root;
        this.kind = kind;
        head = part("head"); body = part("body");
        rArm = part("right_arm"); lArm = part("left_arm"); rLeg = part("right_leg"); lLeg = part("left_leg");
        shield = part("shield"); sack = part("sack"); coreOn = part("core_on"); coreOff = part("core_off");
        cape = part("cape"); tail = part("tail"); rWing = part("right_wing"); lWing = part("left_wing");
        rfLeg = part("right_front_leg"); lfLeg = part("left_front_leg"); rhLeg = part("right_hind_leg"); lhLeg = part("left_hind_leg");
    }

    private static void rot(ModelPart p, float pitch, float yaw, float roll) {
        if (p == null) return;
        p.pitch = pitch; p.yaw = yaw; p.roll = roll;
    }

    @Override
    public void setAngles(T e, float limbAngle, float limbDist, float age, float headYaw, float headPitch) {
        root.pivotY = 0f;
        float atk = e.getAttackTicks() > 0 ? Math.min(1f, 1f - e.getAttackTicks() / (float) EldrathMob.ATTACK_ANIM) : -1f;
        boolean cast = e.hasFlag(EldrathMob.FLAG_CAST);
        boolean special = e.hasFlag(EldrathMob.FLAG_SPECIAL);
        boolean awake = e.hasFlag(EldrathMob.FLAG_AWAKE);
        alpha = 1f;
        float swing = MathHelper.cos(limbAngle * 0.6662f) * limbDist;
        float slash = atk >= 0 ? MathHelper.sin(atk * MathHelper.PI) : 0f;
        float idle = MathHelper.sin(age * 0.067f) * 0.05f;
        rot(head, headPitch * DEG, headYaw * DEG, 0);
        rot(body, 0, 0, 0);

        switch (kind) {
            case "quad" -> {
                rot(rfLeg, swing * 1.3f, 0, 0); rot(lfLeg, -swing * 1.3f, 0, 0);
                rot(rhLeg, -swing * 1.3f, 0, 0); rot(lhLeg, swing * 1.3f, 0, 0);
                rot(tail, 0.6f + MathHelper.sin(age * 0.12f) * 0.1f + limbDist * 0.4f, MathHelper.sin(age * 0.09f) * 0.15f, 0);
                if (cast) rot(head, -0.9f + MathHelper.sin(age * 0.3f) * 0.05f, 0, 0);
                else if (atk >= 0) rot(head, headPitch * DEG + 0.55f * slash, headYaw * DEG, 0);
            }
            case "wraith" -> {
                root.pivotY = MathHelper.sin(age * 0.12f) * 1.5f - 1.5f;
                rot(body, 0.15f + limbDist * 0.4f, 0, MathHelper.sin(age * 0.08f) * 0.05f);
                rot(rArm, -0.9f + MathHelper.sin(age * 0.1f) * 0.12f - 1.0f * slash, -0.15f, 0.25f);
                rot(lArm, -0.9f - MathHelper.sin(age * 0.1f) * 0.12f - 1.0f * slash, 0.15f, -0.25f);
                alpha = special ? 0.3f : 0.85f;
            }
            case "gargoyle" -> {
                if (!awake) {
                    rot(head, 0.35f, 0, 0);
                    rot(rArm, -0.9f, 0.6f, 0); rot(lArm, -0.9f, -0.6f, 0);
                    rot(rWing, 0, 0, 0.15f); rot(lWing, 0, 0, -0.15f);
                    rot(rLeg, -0.2f, 0, 0); rot(lLeg, -0.2f, 0, 0);
                    rot(tail, 0.4f, 0, 0);
                } else {
                    float flap = MathHelper.sin(age * 0.55f);
                    rot(rWing, 0, 0.1f, -0.35f - flap * 0.8f); rot(lWing, 0, -0.1f, 0.35f + flap * 0.8f);
                    rot(rArm, -0.6f - 1.6f * slash, 0, 0.2f); rot(lArm, -0.6f - 1.6f * slash, 0, -0.2f);
                    rot(rLeg, 0.3f + swing * 0.5f, 0, 0); rot(lLeg, 0.3f - swing * 0.5f, 0, 0);
                    rot(tail, 0.5f + MathHelper.sin(age * 0.2f) * 0.2f, 0, 0);
                    root.pivotY = MathHelper.sin(age * 0.25f) * 1.0f;
                }
            }
            case "golem" -> {
                rot(head, headPitch * DEG * 0.6f, headYaw * DEG * 0.6f, 0);
                rot(rLeg, swing * 0.9f, 0, 0); rot(lLeg, -swing * 0.9f, 0, 0);
                rot(rArm, -swing * 0.6f - 2.4f * slash, 0, 0.06f + idle); rot(lArm, swing * 0.6f - 2.4f * slash, 0, -0.06f - idle);
                rot(body, 0.08f * slash, 0, 0);
                if (coreOn != null) coreOn.visible = special;
                if (coreOff != null) coreOff.visible = !special;
            }
            default -> { // knight, goblin, biped, caster, king
                rot(rLeg, swing * 1.4f, 0, 0); rot(lLeg, -swing * 1.4f, 0, 0);
                float rp = -swing * 1.0f, lp = swing * 1.0f;
                float rr = 0.05f + idle, lr = -0.05f - idle;
                float ry = 0f;
                if (kind.equals("caster")) { rp = -0.35f; lp = -0.35f; }
                if (cast) {
                    float up = kind.equals("biped") || kind.equals("king") ? -2.6f : -1.75f;
                    rp = up + MathHelper.sin(age * 0.25f) * 0.08f; lp = up + MathHelper.sin(age * 0.25f + 1f) * 0.08f;
                    rr = 0.12f; lr = -0.12f;
                }
                if (atk >= 0) { rp = -2.1f * slash - 0.2f; ry = -0.3f * slash; rot(body, 0, 0.25f * slash, 0); }
                if (kind.equals("king") && special) { rp = -1.4f; lp = -1.4f; rr = 0.3f; lr = -0.3f; }
                rot(rArm, rp, ry, rr); rot(lArm, lp, 0, lr);
                if (kind.equals("knight")) {
                    if (shield != null) {
                        shield.visible = !special;
                        shield.pitch = lArm.pitch; shield.yaw = lArm.yaw; shield.roll = lArm.roll;
                    }
                    if (cast) { rot(lArm, -1.6f, 0, 0); if (shield != null) { shield.pitch = -1.6f; shield.yaw = 0; shield.roll = 0; } }
                }
                if (kind.equals("goblin") && sack != null) sack.visible = special;
                if (kind.equals("king") && cape != null) rot(cape, 0.08f + limbDist * 0.7f + MathHelper.sin(age * 0.1f) * 0.04f, 0, 0);
            }
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        int c = color;
        if (alpha < 1f) c = ((int) (alpha * 255f) << 24) | (color & 0x00FFFFFF);
        root.render(matrices, vertices, light, overlay, c);
    }
}
