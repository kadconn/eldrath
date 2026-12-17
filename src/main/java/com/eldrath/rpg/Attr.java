package com.eldrath.rpg;

/** Os seis atributos do personagem. */
public enum Attr {
    FOR, DES, CON, INT, SAB, CAR;

    public String key() { return "attr.eldrath." + name().toLowerCase(); }
    public String descKey() { return key() + ".desc"; }
    public static final int COUNT = values().length;
}
