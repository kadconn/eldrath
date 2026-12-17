package com.eldrath.rpg;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Armazena a ficha de todos os jogadores no mundo (sobrevive a morte e relogin). */
public class EldrathState extends PersistentState {
    private final Map<UUID, PlayerProfile> profiles = new HashMap<>();

    public static final PersistentState.Type<EldrathState> TYPE =
            new PersistentState.Type<>(EldrathState::new, EldrathState::fromNbt, null);

    public static EldrathState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "eldrath_profiles");
    }

    public PlayerProfile profile(UUID id) {
        return profiles.computeIfAbsent(id, k -> new PlayerProfile());
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        NbtList list = new NbtList();
        for (Map.Entry<UUID, PlayerProfile> e : profiles.entrySet()) {
            NbtCompound c = e.getValue().toNbt();
            c.putUuid("uuid", e.getKey());
            list.add(c);
        }
        nbt.put("profiles", list);
        return nbt;
    }

    public static EldrathState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        EldrathState s = new EldrathState();
        NbtList list = nbt.getList("profiles", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound c = list.getCompound(i);
            s.profiles.put(c.getUuid("uuid"), PlayerProfile.fromNbt(c));
        }
        return s;
    }
}
