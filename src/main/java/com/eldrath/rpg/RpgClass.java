package com.eldrath.rpg;

/** Classes jogáveis. */
public enum RpgClass {
    GUERREIRO(Attr.FOR, 0xD9452F),
    MAGO(Attr.INT, 0x4B7BFF),
    LADINO(Attr.DES, 0x6FCF5A),
    CLERIGO(Attr.SAB, 0xF2D45C);

    public final Attr primary;
    public final int color;

    RpgClass(Attr primary, int color) { this.primary = primary; this.color = color; }

    public String key() { return "class.eldrath." + name().toLowerCase(); }
    public String descKey() { return key() + ".desc"; }

    public static RpgClass of(int i) { return values()[Math.floorMod(i, values().length)]; }
}
