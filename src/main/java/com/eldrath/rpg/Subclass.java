package com.eldrath.rpg;

/** Subclasses (liberadas no nível 10). Cada classe possui duas. */
public enum Subclass {
    CAVALEIRO(RpgClass.GUERREIRO),
    BERSERKER(RpgClass.GUERREIRO),
    PIROMANTE(RpgClass.MAGO),
    CRIOMANTE(RpgClass.MAGO),
    ASSASSINO(RpgClass.LADINO),
    ENVENENADOR(RpgClass.LADINO),
    PALADINO(RpgClass.CLERIGO),
    SACERDOTE(RpgClass.CLERIGO);

    public final RpgClass parent;

    Subclass(RpgClass parent) { this.parent = parent; }

    public String key() { return "sub.eldrath." + name().toLowerCase(); }
    public String descKey() { return key() + ".desc"; }

    public static Subclass of(int i) {
        if (i < 0 || i >= values().length) return null;
        return values()[i];
    }
}
