package com.eldrath.registry;

import com.eldrath.EldrathMod;
import com.eldrath.entity.*;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;

public final class ModEntities {
    private ModEntities() {}

    private static <T extends net.minecraft.entity.Entity> EntityType<T> reg(String name, EntityType.Builder<T> b) {
        return Registry.register(Registries.ENTITY_TYPE, EldrathMod.id(name), b.build(name));
    }

    public static final EntityType<FallenKnightEntity> FALLEN_KNIGHT = reg("fallen_knight",
            EntityType.Builder.create(FallenKnightEntity::new, SpawnGroup.MONSTER).dimensions(0.6f, 1.95f).maxTrackingRange(8));
    public static final EntityType<GoblinThiefEntity> GOBLIN_THIEF = reg("goblin_thief",
            EntityType.Builder.create(GoblinThiefEntity::new, SpawnGroup.MONSTER).dimensions(0.5f, 1.3f).maxTrackingRange(8));
    public static final EntityType<OrcBruteEntity> ORC_BRUTE = reg("orc_brute",
            EntityType.Builder.create(OrcBruteEntity::new, SpawnGroup.MONSTER).dimensions(0.95f, 2.3f).maxTrackingRange(8));
    public static final EntityType<FrostWolfEntity> FROST_WOLF = reg("frost_wolf",
            EntityType.Builder.create(FrostWolfEntity::new, SpawnGroup.MONSTER).dimensions(0.9f, 1.2f).maxTrackingRange(8));
    public static final EntityType<CorruptedMageEntity> CORRUPTED_MAGE = reg("corrupted_mage",
            EntityType.Builder.create(CorruptedMageEntity::new, SpawnGroup.MONSTER).dimensions(0.6f, 2.0f).maxTrackingRange(8));
    public static final EntityType<BanditThrowerEntity> BANDIT_THROWER = reg("bandit_thrower",
            EntityType.Builder.create(BanditThrowerEntity::new, SpawnGroup.MONSTER).dimensions(0.6f, 1.95f).maxTrackingRange(8));
    public static final EntityType<RuneGolemEntity> RUNE_GOLEM = reg("rune_golem",
            EntityType.Builder.create(RuneGolemEntity::new, SpawnGroup.MONSTER).dimensions(1.4f, 2.75f).maxTrackingRange(10));
    public static final EntityType<WraithEntity> WRAITH = reg("wraith",
            EntityType.Builder.create(WraithEntity::new, SpawnGroup.MONSTER).dimensions(0.7f, 1.75f).maxTrackingRange(8));
    public static final EntityType<ShadowCultistEntity> SHADOW_CULTIST = reg("shadow_cultist",
            EntityType.Builder.create(ShadowCultistEntity::new, SpawnGroup.MONSTER).dimensions(0.6f, 2.1f).maxTrackingRange(8));
    public static final EntityType<GargoyleEntity> GARGOYLE = reg("gargoyle",
            EntityType.Builder.create(GargoyleEntity::new, SpawnGroup.MONSTER).dimensions(0.9f, 1.75f).maxTrackingRange(8));
    public static final EntityType<KingValdrikEntity> KING_VALDRIK = reg("king_valdrik",
            EntityType.Builder.create(KingValdrikEntity::new, SpawnGroup.MONSTER).dimensions(1.0f, 3.2f).maxTrackingRange(16).fireImmune());
    public static final EntityType<SpellBoltEntity> SPELL_BOLT = reg("spell_bolt",
            EntityType.Builder.<SpellBoltEntity>create(SpellBoltEntity::new, SpawnGroup.MISC).dimensions(0.3f, 0.3f).maxTrackingRange(6));
    public static final EntityType<ThrownKnifeEntity> THROWN_KNIFE = reg("thrown_knife",
            EntityType.Builder.<ThrownKnifeEntity>create(ThrownKnifeEntity::new, SpawnGroup.MISC).dimensions(0.3f, 0.3f).maxTrackingRange(6));

    public static void init() {
        FabricDefaultAttributeRegistry.register(FALLEN_KNIGHT, FallenKnightEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GOBLIN_THIEF, GoblinThiefEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ORC_BRUTE, OrcBruteEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(FROST_WOLF, FrostWolfEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CORRUPTED_MAGE, CorruptedMageEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(BANDIT_THROWER, BanditThrowerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(RUNE_GOLEM, RuneGolemEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(WRAITH, WraithEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SHADOW_CULTIST, ShadowCultistEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GARGOYLE, GargoyleEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(KING_VALDRIK, KingValdrikEntity.createAttributes());

        // regras de spawn
        SpawnRestriction.register(FALLEN_KNIGHT, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, EldrathMob::darkSpawn);
        SpawnRestriction.register(GOBLIN_THIEF, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, EldrathMob::darkSpawn);
        SpawnRestriction.register(ORC_BRUTE, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, EldrathMob::darkSpawn);
        SpawnRestriction.register(FROST_WOLF, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, EldrathMob::dayOkSpawn);
        SpawnRestriction.register(CORRUPTED_MAGE, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, EldrathMob::darkSpawn);
        SpawnRestriction.register(BANDIT_THROWER, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, EldrathMob::dayOkSpawn);
        SpawnRestriction.register(RUNE_GOLEM, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, EldrathMob::dayOkSpawn);
        SpawnRestriction.register(WRAITH, SpawnLocationTypes.UNRESTRICTED, Heightmap.Type.MOTION_BLOCKING, EldrathMob::darkSpawn);
        SpawnRestriction.register(SHADOW_CULTIST, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, EldrathMob::darkSpawn);
        SpawnRestriction.register(GARGOYLE, SpawnLocationTypes.UNRESTRICTED, Heightmap.Type.MOTION_BLOCKING, EldrathMob::anySpawn);
        SpawnRestriction.register(KING_VALDRIK, SpawnLocationTypes.UNRESTRICTED, Heightmap.Type.MOTION_BLOCKING, EldrathMob::anySpawn);

        // spawn natural
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, FALLEN_KNIGHT, 6, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_FOREST), SpawnGroup.MONSTER, GOBLIN_THIEF, 10, 2, 4);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_JUNGLE), SpawnGroup.MONSTER, GOBLIN_THIEF, 8, 2, 3);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_HILL), SpawnGroup.MONSTER, ORC_BRUTE, 5, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_TAIGA), SpawnGroup.MONSTER, ORC_BRUTE, 4, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.SNOWY_PLAINS, BiomeKeys.SNOWY_TAIGA, BiomeKeys.GROVE, BiomeKeys.SNOWY_SLOPES, BiomeKeys.FROZEN_PEAKS, BiomeKeys.JAGGED_PEAKS, BiomeKeys.ICE_SPIKES, BiomeKeys.TAIGA, BiomeKeys.OLD_GROWTH_PINE_TAIGA),
                SpawnGroup.MONSTER, FROST_WOLF, 14, 3, 5);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_FOREST), SpawnGroup.MONSTER, CORRUPTED_MAGE, 3, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP, BiomeKeys.DARK_FOREST), SpawnGroup.MONSTER, CORRUPTED_MAGE, 4, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.MEADOW, BiomeKeys.DESERT), SpawnGroup.MONSTER, BANDIT_THROWER, 6, 1, 3);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_SAVANNA), SpawnGroup.MONSTER, BANDIT_THROWER, 6, 1, 3);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_BADLANDS), SpawnGroup.MONSTER, BANDIT_THROWER, 6, 1, 3);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_MOUNTAIN), SpawnGroup.MONSTER, RUNE_GOLEM, 1, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, WRAITH, 3, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.DARK_FOREST, BiomeKeys.SWAMP, BiomeKeys.WINDSWEPT_FOREST), SpawnGroup.MONSTER, SHADOW_CULTIST, 2, 1, 2);
    }
}
