package com.eldrath.registry;

import com.eldrath.EldrathMod;
import net.minecraft.block.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.intprovider.UniformIntProvider;

public final class ModBlocks {
    private ModBlocks() {}
    private static <T extends Block> T reg(String name, T block) {
        return Registry.register(Registries.BLOCK, EldrathMod.id(name), block);
    }
    public static final Block MITHRIL_ORE = reg("mithril_ore", new ExperienceDroppingBlock(UniformIntProvider.create(2, 5), AbstractBlock.Settings.create().strength(3.5f, 4.0f).requiresTool().sounds(BlockSoundGroup.STONE)));
    public static final Block DEEPSLATE_MITHRIL_ORE = reg("deepslate_mithril_ore", new ExperienceDroppingBlock(UniformIntProvider.create(3, 6), AbstractBlock.Settings.create().strength(4.5f, 4.0f).requiresTool().sounds(BlockSoundGroup.DEEPSLATE)));
    public static final Block MITHRIL_BLOCK = reg("mithril_block", new Block(AbstractBlock.Settings.create().strength(5.0f, 6.0f).requiresTool().sounds(BlockSoundGroup.METAL)));
    public static final Block RUNIC_BRICKS = reg("runic_bricks", new Block(AbstractBlock.Settings.create().strength(2.5f, 8.0f).requiresTool().sounds(BlockSoundGroup.DEEPSLATE_BRICKS)));
    public static final Block RUNIC_LANTERN = reg("runic_lantern", new Block(AbstractBlock.Settings.create().strength(1.5f, 3.0f).requiresTool().luminance(state -> 13).sounds(BlockSoundGroup.GLASS)));
    public static void init() {}
}
