package com.eldrath.net;

import com.eldrath.EldrathMod;
import com.eldrath.rpg.Attr;
import com.eldrath.rpg.PlayerProfile;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

/** Todos os pacotes de rede do mod. */
public final class Payloads {
    private Payloads() {}

    /** Servidor -> cliente: ficha completa + recargas restantes. */
    public record SyncPayload(PlayerProfile profile, int[] cooldowns) implements CustomPayload {
        public static final CustomPayload.Id<SyncPayload> ID = new CustomPayload.Id<>(EldrathMod.id("sync"));
        public static final PacketCodec<PacketByteBuf, SyncPayload> CODEC = new PacketCodec<>() {
            @Override public SyncPayload decode(PacketByteBuf buf) {
                PlayerProfile p = PlayerProfile.read(buf);
                int[] cd = new int[3];
                for (int i = 0; i < 3; i++) cd[i] = buf.readVarInt();
                return new SyncPayload(p, cd);
            }
            @Override public void encode(PacketByteBuf buf, SyncPayload v) {
                v.profile.write(buf);
                for (int i = 0; i < 3; i++) buf.writeVarInt(v.cooldowns[i]);
            }
        };
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Cliente -> servidor: criar personagem. */
    public record CreatePayload(String name, int race, int clazz, int[] alloc) implements CustomPayload {
        public static final CustomPayload.Id<CreatePayload> ID = new CustomPayload.Id<>(EldrathMod.id("create"));
        public static final PacketCodec<PacketByteBuf, CreatePayload> CODEC = new PacketCodec<>() {
            @Override public CreatePayload decode(PacketByteBuf buf) {
                String n = buf.readString(32);
                int r = buf.readVarInt(), c = buf.readVarInt();
                int[] a = new int[Attr.COUNT];
                for (int i = 0; i < Attr.COUNT; i++) a[i] = buf.readVarInt();
                return new CreatePayload(n, r, c, a);
            }
            @Override public void encode(PacketByteBuf buf, CreatePayload v) {
                buf.writeString(v.name);
                buf.writeVarInt(v.race);
                buf.writeVarInt(v.clazz);
                for (int i = 0; i < Attr.COUNT; i++) buf.writeVarInt(v.alloc[i]);
            }
        };
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Cliente -> servidor: gastar 1 ponto em um atributo. */
    public record SpendPayload(int attr) implements CustomPayload {
        public static final CustomPayload.Id<SpendPayload> ID = new CustomPayload.Id<>(EldrathMod.id("spend"));
        public static final PacketCodec<PacketByteBuf, SpendPayload> CODEC = new PacketCodec<>() {
            @Override public SpendPayload decode(PacketByteBuf buf) { return new SpendPayload(buf.readVarInt()); }
            @Override public void encode(PacketByteBuf buf, SpendPayload v) { buf.writeVarInt(v.attr); }
        };
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Cliente -> servidor: escolher subclasse. */
    public record SubclassPayload(int sub) implements CustomPayload {
        public static final CustomPayload.Id<SubclassPayload> ID = new CustomPayload.Id<>(EldrathMod.id("subclass"));
        public static final PacketCodec<PacketByteBuf, SubclassPayload> CODEC = new PacketCodec<>() {
            @Override public SubclassPayload decode(PacketByteBuf buf) { return new SubclassPayload(buf.readVarInt()); }
            @Override public void encode(PacketByteBuf buf, SubclassPayload v) { buf.writeVarInt(v.sub); }
        };
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Cliente -> servidor: usar habilidade do slot. */
    public record CastPayload(int slot) implements CustomPayload {
        public static final CustomPayload.Id<CastPayload> ID = new CustomPayload.Id<>(EldrathMod.id("cast"));
        public static final PacketCodec<PacketByteBuf, CastPayload> CODEC = new PacketCodec<>() {
            @Override public CastPayload decode(PacketByteBuf buf) { return new CastPayload(buf.readVarInt()); }
            @Override public void encode(PacketByteBuf buf, CastPayload v) { buf.writeVarInt(v.slot); }
        };
        @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    public static void registerTypes() {
        PayloadTypeRegistry.playS2C().register(SyncPayload.ID, SyncPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CreatePayload.ID, CreatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SpendPayload.ID, SpendPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SubclassPayload.ID, SubclassPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CastPayload.ID, CastPayload.CODEC);
    }
}
