package com.eldrath.rpg;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;

/** A ficha do personagem. Usada no servidor (persistente) e como cópia no cliente. */
public class PlayerProfile {
    public boolean created;
    public String name = "";
    public int race;
    public int clazz;
    public int sub = -1;
    public int level = 1;
    public int xp;
    public int points;
    public int[] alloc = new int[Attr.COUNT];
    public float mana;

    // transitórios (não salvos)
    public int lastSentMana = -1;
    public long furyUntil;
    public long[] cdEnd = new long[3];

    public Race race() { return Race.of(race); }
    public RpgClass cls() { return RpgClass.of(clazz); }
    public Subclass subclass() { return Subclass.of(sub); }

    public int total(Attr a) { return 5 + race().bonus[a.ordinal()] + alloc[a.ordinal()]; }

    public void resetAll() {
        created = false; name = ""; race = 0; clazz = 0; sub = -1; level = 1; xp = 0; points = 0; mana = 0;
        alloc = new int[Attr.COUNT]; furyUntil = 0; cdEnd = new long[3];
    }

    public NbtCompound toNbt() {
        NbtCompound n = new NbtCompound();
        n.putBoolean("created", created);
        n.putString("name", name);
        n.putInt("race", race);
        n.putInt("class", clazz);
        n.putInt("sub", sub);
        n.putInt("level", level);
        n.putInt("xp", xp);
        n.putInt("points", points);
        n.putIntArray("alloc", alloc);
        n.putFloat("mana", mana);
        return n;
    }

    public static PlayerProfile fromNbt(NbtCompound n) {
        PlayerProfile p = new PlayerProfile();
        p.created = n.getBoolean("created");
        p.name = n.getString("name");
        p.race = n.getInt("race");
        p.clazz = n.getInt("class");
        p.sub = n.contains("sub") ? n.getInt("sub") : -1;
        p.level = Math.max(1, n.getInt("level"));
        p.xp = n.getInt("xp");
        p.points = n.getInt("points");
        int[] a = n.getIntArray("alloc");
        for (int i = 0; i < Attr.COUNT && i < a.length; i++) p.alloc[i] = a[i];
        p.mana = n.getFloat("mana");
        return p;
    }

    public void write(PacketByteBuf buf) {
        buf.writeBoolean(created);
        buf.writeString(name);
        buf.writeVarInt(race);
        buf.writeVarInt(clazz);
        buf.writeVarInt(sub + 1);
        buf.writeVarInt(level);
        buf.writeVarInt(xp);
        buf.writeVarInt(points);
        for (int i = 0; i < Attr.COUNT; i++) buf.writeVarInt(alloc[i]);
        buf.writeFloat(mana);
    }

    public static PlayerProfile read(PacketByteBuf buf) {
        PlayerProfile p = new PlayerProfile();
        p.created = buf.readBoolean();
        p.name = buf.readString(32);
        p.race = buf.readVarInt();
        p.clazz = buf.readVarInt();
        p.sub = buf.readVarInt() - 1;
        p.level = buf.readVarInt();
        p.xp = buf.readVarInt();
        p.points = buf.readVarInt();
        for (int i = 0; i < Attr.COUNT; i++) p.alloc[i] = buf.readVarInt();
        p.mana = buf.readFloat();
        return p;
    }
}
