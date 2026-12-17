package com.eldrath.registry;

import com.eldrath.EldrathMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public final class ModItemGroup {
    private ModItemGroup() {}

    public static void init() {
        Registry.register(Registries.ITEM_GROUP, EldrathMod.id("main"), FabricItemGroup.builder()
                .icon(() -> new ItemStack(ModItems.KING_CROWN))
                .displayName(Text.translatable("itemGroup.eldrath.main"))
                .entries((ctx, entries) -> ModItems.ALL.forEach(entries::add))
                .build());
    }
}
