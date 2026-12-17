package com.eldrath.registry;

import com.eldrath.EldrathMod;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ModArmorMaterials {
    private ModArmorMaterials() {}

    public static final RegistryEntry<ArmorMaterial> MITHRIL = reg("mithril", 3, 6, 8, 3, 11, 18, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 1.5f, 0.0f, () -> Ingredient.ofItems(ModItems.MITHRIL_INGOT));
    public static final RegistryEntry<ArmorMaterial> DARK_KNIGHT = reg("dark_knight", 3, 6, 7, 3, 10, 12, SoundEvents.ITEM_ARMOR_EQUIP_IRON, 2.0f, 0.05f, () -> Ingredient.ofItems(ModItems.DARK_ESSENCE));
    public static final RegistryEntry<ArmorMaterial> KING = reg("king", 6, 6, 8, 6, 12, 25, SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE, 3.0f, 0.1f, () -> Ingredient.ofItems(ModItems.KING_SIGIL));

    private static RegistryEntry<ArmorMaterial> reg(String name, int boots, int legs, int chest, int helmet, int body, int enchant,
                                                    RegistryEntry<SoundEvent> sound, float toughness, float kb, Supplier<Ingredient> repair) {
        Map<ArmorItem.Type, Integer> def = new EnumMap<>(ArmorItem.Type.class);
        def.put(ArmorItem.Type.BOOTS, boots);
        def.put(ArmorItem.Type.LEGGINGS, legs);
        def.put(ArmorItem.Type.CHESTPLATE, chest);
        def.put(ArmorItem.Type.HELMET, helmet);
        def.put(ArmorItem.Type.BODY, body);
        Identifier id = EldrathMod.id(name);
        List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(id));
        return Registry.registerReference(Registries.ARMOR_MATERIAL, id, new ArmorMaterial(def, enchant, sound, repair, layers, toughness, kb));
    }

    public static void init() {}
}
