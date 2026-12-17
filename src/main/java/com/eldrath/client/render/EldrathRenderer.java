package com.eldrath.client.render;

import com.eldrath.EldrathMod;
import com.eldrath.entity.EldrathMob;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class EldrathRenderer<T extends EldrathMob> extends MobEntityRenderer<T, EldrathModel<T>> {
    private final Identifier texture;
    private final float scale;

    public EldrathRenderer(EntityRendererFactory.Context ctx, EntityModelLayer layer, String kind, String id, float shadow, float scale) {
        super(ctx, new EldrathModel<>(ctx.getPart(layer), kind), shadow * scale);
        this.texture = EldrathMod.id("textures/entity/" + id + ".png");
        this.scale = scale;
    }

    @Override public Identifier getTexture(T entity) { return texture; }

    @Override
    protected void scale(T entity, MatrixStack matrices, float amount) {
        matrices.scale(scale, scale, scale);
    }
}
