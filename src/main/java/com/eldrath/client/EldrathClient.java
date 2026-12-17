package com.eldrath.client;

import com.eldrath.EldrathMod;
import com.eldrath.client.render.EldrathRenderer;
import com.eldrath.client.render.ModelFactory;
import com.eldrath.client.screen.CreationScreen;
import com.eldrath.client.screen.ProfileScreen;
import com.eldrath.entity.EldrathMob;
import com.eldrath.net.Payloads;
import com.eldrath.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EntityType;
import org.lwjgl.glfw.GLFW;

public class EldrathClient implements ClientModInitializer {
    public static KeyBinding profileKey;
    public static final KeyBinding[] skillKeys = new KeyBinding[3];

    private static <T extends EldrathMob> void mob(EntityType<T> type, String id, String kind, float shadow, float scale) {
        EntityModelLayer layer = new EntityModelLayer(EldrathMod.id(id), "main");
        EntityModelLayerRegistry.registerModelLayer(layer, () -> ModelFactory.create(id));
        EntityRendererRegistry.register(type, ctx -> new EldrathRenderer<T>(ctx, layer, kind, id, shadow, scale));
    }

    @Override
    public void onInitializeClient() {
        mob(ModEntities.FALLEN_KNIGHT, "fallen_knight", "knight", 0.5f, 1.0f);
        mob(ModEntities.GOBLIN_THIEF, "goblin_thief", "goblin", 0.4f, 0.8f);
        mob(ModEntities.ORC_BRUTE, "orc_brute", "biped", 0.8f, 1.0f);
        mob(ModEntities.FROST_WOLF, "frost_wolf", "quad", 0.6f, 1.3f);
        mob(ModEntities.CORRUPTED_MAGE, "corrupted_mage", "caster", 0.5f, 1.0f);
        mob(ModEntities.BANDIT_THROWER, "bandit_thrower", "biped", 0.5f, 1.0f);
        mob(ModEntities.RUNE_GOLEM, "rune_golem", "golem", 0.9f, 1.15f);
        mob(ModEntities.WRAITH, "wraith", "wraith", 0.3f, 1.0f);
        mob(ModEntities.SHADOW_CULTIST, "shadow_cultist", "caster", 0.5f, 1.0f);
        mob(ModEntities.GARGOYLE, "gargoyle", "gargoyle", 0.6f, 1.0f);
        mob(ModEntities.KING_VALDRIK, "king_valdrik", "king", 0.9f, 1.5f);
        EntityRendererRegistry.register(ModEntities.SPELL_BOLT, EmptyEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.THROWN_KNIFE, FlyingItemEntityRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(Payloads.SyncPayload.ID, (payload, ctx) -> ClientProfile.update(payload.profile(), payload.cooldowns()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientProfile.reset());

        profileKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.eldrath.profile", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, "key.categories.eldrath"));
        skillKeys[0] = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.eldrath.skill1", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.eldrath"));
        skillKeys[1] = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.eldrath.skill2", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.eldrath"));
        skillKeys[2] = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.eldrath.skill3", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.eldrath"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ClientProfile.tick();
            if (mc.player == null || mc.world == null) return;
            boolean created = ClientProfile.profile.created;
            while (profileKey.wasPressed()) {
                if (mc.currentScreen == null && created) mc.setScreen(new ProfileScreen());
            }
            for (int i = 0; i < 3; i++) {
                while (skillKeys[i].wasPressed()) {
                    if (mc.currentScreen == null && created) ClientPlayNetworking.send(new Payloads.CastPayload(i));
                }
            }
            if (!created && ClientProfile.synced && mc.currentScreen == null) mc.setScreen(new CreationScreen());
        });
        HudRenderCallback.EVENT.register(HudOverlay::render);
    }
}
