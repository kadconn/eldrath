package com.eldrath;

import com.eldrath.command.EldrathCommand;
import com.eldrath.net.NetServer;
import com.eldrath.net.Payloads;
import com.eldrath.registry.*;
import com.eldrath.rpg.RpgEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Eldrath: Crônicas Medievais — ponto de entrada do servidor/comum. */
public class EldrathMod implements ModInitializer {
    public static final String MOD_ID = "eldrath";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) { return Identifier.of(MOD_ID, path); }

    @Override
    public void onInitialize() {
        ModSounds.init();
        ModBlocks.init();
        ModEntities.init();
        ModArmorMaterials.init();
        ModItems.init();
        ModItemGroup.init();
        Payloads.registerTypes();
        NetServer.init();
        RpgEvents.init();
        EldrathCommand.init();
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.UNDERGROUND_ORES,
                RegistryKey.of(RegistryKeys.PLACED_FEATURE, id("mithril_ore")));
        LOGGER.info("Eldrath: Crônicas Medievais carregado. Que comece a aventura!");
    }
}
