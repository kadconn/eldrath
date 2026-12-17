package com.eldrath.rpg;

/** Raças jogáveis. Bônus em ordem: FOR, DES, CON, INT, SAB, CAR. */
public enum Race {
    HUMANO(1, 1, 1, 1, 1, 1),
    ELFO(0, 3, 0, 2, 1, 0),
    ANAO(2, 0, 3, 0, 1, 0),
    ORC(3, 0, 3, 0, 0, 0),
    HALFLING(0, 3, 0, 0, 1, 2);

    public final int[] bonus;

    Race(int... b) { this.bonus = b; }

    public String key() { return "race.eldrath." + name().toLowerCase(); }
    public String descKey() { return key() + ".desc"; }
    public String passiveKey() { return key() + ".passive"; }

    public static Race of(int i) { return values()[Math.floorMod(i, values().length)]; }
}
