package com.eldrath.registry;

import com.eldrath.EldrathMod;
import com.eldrath.entity.SpellBoltEntity;
import com.eldrath.item.*;
import net.minecraft.item.*;
import net.minecraft.util.Rarity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import java.util.ArrayList;
import java.util.List;

/** Gerado automaticamente: registro de todos os itens do mod. */
public final class ModItems {
    private ModItems() {}
    public static final List<Item> ALL = new ArrayList<>();

    private static <T extends Item> T reg(String name, T item) {
        Registry.register(Registries.ITEM, EldrathMod.id(name), item);
        ALL.add(item);
        return item;
    }

    public static final Item MITHRIL_ORE = reg("mithril_ore", new BlockItem(ModBlocks.MITHRIL_ORE, new Item.Settings()));
    public static final Item DEEPSLATE_MITHRIL_ORE = reg("deepslate_mithril_ore", new BlockItem(ModBlocks.DEEPSLATE_MITHRIL_ORE, new Item.Settings()));
    public static final Item MITHRIL_BLOCK = reg("mithril_block", new BlockItem(ModBlocks.MITHRIL_BLOCK, new Item.Settings()));
    public static final Item RUNIC_BRICKS = reg("runic_bricks", new BlockItem(ModBlocks.RUNIC_BRICKS, new Item.Settings()));
    public static final Item RUNIC_LANTERN = reg("runic_lantern", new BlockItem(ModBlocks.RUNIC_LANTERN, new Item.Settings()));
    public static final Item RAW_MITHRIL = reg("raw_mithril", new Item(new Item.Settings()));
    public static final Item MITHRIL_INGOT = reg("mithril_ingot", new Item(new Item.Settings()));
    public static final Item RUNIC_SHARD = reg("runic_shard", new Item(new Item.Settings()));
    public static final Item DARK_ESSENCE = reg("dark_essence", new Item(new Item.Settings()));
    public static final Item FROST_PELT = reg("frost_pelt", new Item(new Item.Settings()));
    public static final Item ORC_TUSK = reg("orc_tusk", new Item(new Item.Settings()));
    public static final Item GOLEM_CORE = reg("golem_core", new Item(new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item ECTOPLASM = reg("ectoplasm", new Item(new Item.Settings()));
    public static final Item GARGOYLE_HORN = reg("gargoyle_horn", new Item(new Item.Settings()));
    public static final Item ANCIENT_COIN = reg("ancient_coin", new Item(new Item.Settings()));
    public static final Item KING_SIGIL = reg("king_sigil", new Item(new Item.Settings().rarity(Rarity.EPIC)));
    public static final Item ARCANE_DUST = reg("arcane_dust", new Item(new Item.Settings()));
    public static final Item HEALTH_POTION = reg("health_potion", new RpgPotionItem(RpgPotionItem.Kind.HEALTH, 10, new Item.Settings().maxCount(16)));
    public static final Item GREATER_HEALTH_POTION = reg("greater_health_potion", new RpgPotionItem(RpgPotionItem.Kind.HEALTH, 24, new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item MANA_POTION = reg("mana_potion", new RpgPotionItem(RpgPotionItem.Kind.MANA, 40, new Item.Settings().maxCount(16)));
    public static final Item GREATER_MANA_POTION = reg("greater_mana_potion", new RpgPotionItem(RpgPotionItem.Kind.MANA, 100, new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item ELIXIR_OF_MIGHT = reg("elixir_of_might", new RpgPotionItem(RpgPotionItem.Kind.MIGHT, 0, new Item.Settings().maxCount(16).rarity(Rarity.RARE)));
    public static final Item SCROLL_EXPERIENCE = reg("scroll_experience", new ScrollItem(ScrollItem.Kind.EXPERIENCE, new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item SCROLL_OBLIVION = reg("scroll_oblivion", new ScrollItem(ScrollItem.Kind.OBLIVION, new Item.Settings().maxCount(4).rarity(Rarity.RARE)));
    public static final Item RECRUIT_SWORD = reg("recruit_sword", new RpgWeaponItem(EldrathToolMaterial.RECRUIT, 3, -2.4f, RpgWeaponItem.Ability.NONE, RpgWeaponItem.OnHit.NONE, new Item.Settings()));
    public static final Item MITHRIL_SWORD = reg("mithril_sword", new RpgWeaponItem(EldrathToolMaterial.MITHRIL, 3, -2.4f, RpgWeaponItem.Ability.SPECTRAL_SLASH, RpgWeaponItem.OnHit.NONE, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item KNIGHT_BLADE = reg("knight_blade", new RpgWeaponItem(EldrathToolMaterial.DARK, 4, -2.5f, RpgWeaponItem.Ability.LIFE_STANCE, RpgWeaponItem.OnHit.LIFESTEAL, new Item.Settings().rarity(Rarity.RARE)));
    public static final Item ORC_CLEAVER = reg("orc_cleaver", new RpgWeaponItem(EldrathToolMaterial.DARK, 6, -3.1f, RpgWeaponItem.Ability.WILD_SPIN, RpgWeaponItem.OnHit.NONE, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item TITAN_HAMMER = reg("titan_hammer", new RpgWeaponItem(EldrathToolMaterial.TITAN, 8, -3.3f, RpgWeaponItem.Ability.TITAN_SLAM, RpgWeaponItem.OnHit.NONE, new Item.Settings().rarity(Rarity.RARE)));
    public static final Item FROSTFANG_DAGGER = reg("frostfang_dagger", new RpgWeaponItem(EldrathToolMaterial.MITHRIL, 1, -1.6f, RpgWeaponItem.Ability.FROST_STEP, RpgWeaponItem.OnHit.FREEZE, new Item.Settings().rarity(Rarity.RARE)));
    public static final Item VENOM_DAGGER = reg("venom_dagger", new RpgWeaponItem(EldrathToolMaterial.RECRUIT, 1, -1.6f, RpgWeaponItem.Ability.NONE, RpgWeaponItem.OnHit.POISON, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item ROGUE_KNIFE = reg("rogue_knife", new RpgWeaponItem(EldrathToolMaterial.RECRUIT, 1, -1.8f, RpgWeaponItem.Ability.NONE, RpgWeaponItem.OnHit.NONE, new Item.Settings()));
    public static final Item HOLY_SPEAR = reg("holy_spear", new RpgWeaponItem(EldrathToolMaterial.MITHRIL, 4, -2.6f, RpgWeaponItem.Ability.HOLY_CHARGE, RpgWeaponItem.OnHit.NONE, new Item.Settings().rarity(Rarity.RARE)));
    public static final Item SHADOW_SCYTHE = reg("shadow_scythe", new RpgWeaponItem(EldrathToolMaterial.DARK, 5, -2.8f, RpgWeaponItem.Ability.SOUL_DRAIN, RpgWeaponItem.OnHit.NONE, new Item.Settings().rarity(Rarity.RARE)));
    public static final Item KING_GREATSWORD = reg("king_greatsword", new RpgWeaponItem(EldrathToolMaterial.ROYAL, 9, -3.0f, RpgWeaponItem.Ability.KING_WAVE, RpgWeaponItem.OnHit.WITHER, new Item.Settings().rarity(Rarity.EPIC)));
    public static final Item ACOLYTE_MACE = reg("acolyte_mace", new RpgWeaponItem(EldrathToolMaterial.RECRUIT, 3, -2.8f, RpgWeaponItem.Ability.HEAL_PULSE, RpgWeaponItem.OnHit.NONE, new Item.Settings()));
    public static final Item THROWING_KNIFE = reg("throwing_knife", new ThrowingKnifeItem(new Item.Settings().maxCount(16)));
    public static final Item APPRENTICE_STAFF = reg("apprentice_staff", new StaffItem(SpellBoltEntity.Element.ARCANE, 6, 5f, 12, new Item.Settings().maxCount(1)));
    public static final Item FLAME_STAFF = reg("flame_staff", new StaffItem(SpellBoltEntity.Element.FIRE, 8, 6f, 14, new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item FROST_STAFF = reg("frost_staff", new StaffItem(SpellBoltEntity.Element.ICE, 8, 5f, 14, new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item SHADOW_STAFF = reg("shadow_staff", new StaffItem(SpellBoltEntity.Element.SHADOW, 9, 7f, 16, new Item.Settings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item HOLY_STAFF = reg("holy_staff", new StaffItem(SpellBoltEntity.Element.HOLY, 10, 6f, 16, new Item.Settings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item LIFE_AMULET = reg("life_amulet", new RelicItem(6, 0, 0f, 0f, 0f, 0, new Item.Settings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item MANA_RING = reg("mana_ring", new RelicItem(0, 30, 0.5f, 0f, 0f, 0, new Item.Settings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item ARCANIST_RING = reg("arcanist_ring", new RelicItem(0, 10, 0f, 0.1f, 0f, 0, new Item.Settings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item GOLEM_TALISMAN = reg("golem_talisman", new RelicItem(0, 0, 0f, 0f, 0f, 4, new Item.Settings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item WRAITH_PENDANT = reg("wraith_pendant", new RelicItem(0, 0, 0f, 0f, 0.08f, 0, new Item.Settings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item MITHRIL_HELMET = reg("mithril_helmet", new ArmorItem(ModArmorMaterials.MITHRIL, ArmorItem.Type.HELMET, new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(33)).rarity(Rarity.UNCOMMON)));
    public static final Item MITHRIL_CHESTPLATE = reg("mithril_chestplate", new ArmorItem(ModArmorMaterials.MITHRIL, ArmorItem.Type.CHESTPLATE, new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(33)).rarity(Rarity.UNCOMMON)));
    public static final Item MITHRIL_LEGGINGS = reg("mithril_leggings", new ArmorItem(ModArmorMaterials.MITHRIL, ArmorItem.Type.LEGGINGS, new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(33)).rarity(Rarity.UNCOMMON)));
    public static final Item MITHRIL_BOOTS = reg("mithril_boots", new ArmorItem(ModArmorMaterials.MITHRIL, ArmorItem.Type.BOOTS, new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(33)).rarity(Rarity.UNCOMMON)));
    public static final Item DARK_KNIGHT_HELMET = reg("dark_knight_helmet", new ArmorItem(ModArmorMaterials.DARK_KNIGHT, ArmorItem.Type.HELMET, new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(37)).rarity(Rarity.RARE)));
    public static final Item DARK_KNIGHT_CHESTPLATE = reg("dark_knight_chestplate", new ArmorItem(ModArmorMaterials.DARK_KNIGHT, ArmorItem.Type.CHESTPLATE, new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(37)).rarity(Rarity.RARE)));
    public static final Item DARK_KNIGHT_LEGGINGS = reg("dark_knight_leggings", new ArmorItem(ModArmorMaterials.DARK_KNIGHT, ArmorItem.Type.LEGGINGS, new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(37)).rarity(Rarity.RARE)));
    public static final Item DARK_KNIGHT_BOOTS = reg("dark_knight_boots", new ArmorItem(ModArmorMaterials.DARK_KNIGHT, ArmorItem.Type.BOOTS, new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(37)).rarity(Rarity.RARE)));
    public static final Item KING_CROWN = reg("king_crown", new ArmorItem(ModArmorMaterials.KING, ArmorItem.Type.HELMET, new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(45)).rarity(Rarity.EPIC).fireproof()));
    public static final Item FALLEN_KNIGHT_SPAWN_EGG = reg("fallen_knight_spawn_egg", new SpawnEggItem(ModEntities.FALLEN_KNIGHT, 0x7d8390, 0x7a1f28, new Item.Settings()));
    public static final Item GOBLIN_THIEF_SPAWN_EGG = reg("goblin_thief_spawn_egg", new SpawnEggItem(ModEntities.GOBLIN_THIEF, 0x5f9a45, 0x6e4b2d, new Item.Settings()));
    public static final Item ORC_BRUTE_SPAWN_EGG = reg("orc_brute_spawn_egg", new SpawnEggItem(ModEntities.ORC_BRUTE, 0x69875a, 0xe0d9bd, new Item.Settings()));
    public static final Item FROST_WOLF_SPAWN_EGG = reg("frost_wolf_spawn_egg", new SpawnEggItem(ModEntities.FROST_WOLF, 0xb8cdd9, 0x5fd0ee, new Item.Settings()));
    public static final Item CORRUPTED_MAGE_SPAWN_EGG = reg("corrupted_mage_spawn_egg", new SpawnEggItem(ModEntities.CORRUPTED_MAGE, 0x46286e, 0xdc3cff, new Item.Settings()));
    public static final Item BANDIT_THROWER_SPAWN_EGG = reg("bandit_thrower_spawn_egg", new SpawnEggItem(ModEntities.BANDIT_THROWER, 0x6e5032, 0x962828, new Item.Settings()));
    public static final Item RUNE_GOLEM_SPAWN_EGG = reg("rune_golem_spawn_egg", new SpawnEggItem(ModEntities.RUNE_GOLEM, 0x6e6e73, 0x5adcff, new Item.Settings()));
    public static final Item WRAITH_SPAWN_EGG = reg("wraith_spawn_egg", new SpawnEggItem(ModEntities.WRAITH, 0x323c5a, 0xb4ffff, new Item.Settings()));
    public static final Item SHADOW_CULTIST_SPAWN_EGG = reg("shadow_cultist_spawn_egg", new SpawnEggItem(ModEntities.SHADOW_CULTIST, 0x3c141e, 0xff3c3c, new Item.Settings()));
    public static final Item GARGOYLE_SPAWN_EGG = reg("gargoyle_spawn_egg", new SpawnEggItem(ModEntities.GARGOYLE, 0x68686f, 0xff8c28, new Item.Settings()));
    public static final Item KING_VALDRIK_SPAWN_EGG = reg("king_valdrik_spawn_egg", new SpawnEggItem(ModEntities.KING_VALDRIK, 0x23232d, 0x78ffaa, new Item.Settings()));

    public static void init() {}
}
