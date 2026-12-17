package com.eldrath.rpg;

/** Habilidades ativas. Slot 0 e 1 vêm da classe; o slot 2 vem da subclasse (nível 10) ou da classe (nível 5). */
public enum Skill {
    // ---- Guerreiro ----
    GOLPE_PODEROSO(RpgClass.GUERREIRO, null, 0, 1, 8, 100),
    GRITO_DE_GUERRA(RpgClass.GUERREIRO, null, 1, 3, 15, 500),
    INVESTIDA(RpgClass.GUERREIRO, null, 2, 5, 12, 200),
    ESCUDO_DIVINO(RpgClass.GUERREIRO, Subclass.CAVALEIRO, 2, 10, 20, 600),
    FURIA_SANGRENTA(RpgClass.GUERREIRO, Subclass.BERSERKER, 2, 10, 15, 800),
    // ---- Mago ----
    PROJETIL_ARCANO(RpgClass.MAGO, null, 0, 1, 6, 12),
    NOVA_ARCANA(RpgClass.MAGO, null, 1, 3, 20, 240),
    RELAMPAGO(RpgClass.MAGO, null, 2, 5, 25, 300),
    CHUVA_DE_METEOROS(RpgClass.MAGO, Subclass.PIROMANTE, 2, 10, 40, 700),
    TEMPESTADE_DE_GELO(RpgClass.MAGO, Subclass.CRIOMANTE, 2, 10, 35, 600),
    // ---- Ladino ----
    GOLPE_FURTIVO(RpgClass.LADINO, null, 0, 1, 8, 120),
    BOMBA_DE_FUMACA(RpgClass.LADINO, null, 1, 3, 12, 400),
    DANCA_DAS_LAMINAS(RpgClass.LADINO, null, 2, 5, 15, 240),
    EXECUCAO(RpgClass.LADINO, Subclass.ASSASSINO, 2, 10, 25, 500),
    ARMADILHA_VENENOSA(RpgClass.LADINO, Subclass.ENVENENADOR, 2, 10, 20, 400),
    // ---- Clérigo ----
    CURA_DIVINA(RpgClass.CLERIGO, null, 0, 1, 18, 160),
    LUZ_SAGRADA(RpgClass.CLERIGO, null, 1, 3, 15, 200),
    BENCAO(RpgClass.CLERIGO, null, 2, 5, 22, 600),
    MARTELO_SAGRADO(RpgClass.CLERIGO, Subclass.PALADINO, 2, 10, 25, 300),
    AURA_DE_VIDA(RpgClass.CLERIGO, Subclass.SACERDOTE, 2, 10, 35, 800);

    public final RpgClass cls;
    public final Subclass sub;
    public final int slot;
    public final int minLevel;
    public final int mana;
    public final int cooldown;

    Skill(RpgClass cls, Subclass sub, int slot, int minLevel, int mana, int cooldown) {
        this.cls = cls; this.sub = sub; this.slot = slot; this.minLevel = minLevel; this.mana = mana; this.cooldown = cooldown;
    }

    public String key() { return "skill.eldrath." + name().toLowerCase(); }
    public String descKey() { return key() + ".desc"; }

    /** Habilidade equipada no slot, ou null. */
    public static Skill forSlot(PlayerProfile p, int slot) {
        if (p == null || !p.created) return null;
        RpgClass c = p.cls();
        Subclass s = p.subclass();
        if (slot == 2 && s != null && p.level >= 10) {
            for (Skill k : values()) if (k.sub == s && k.slot == 2) return k;
        }
        for (Skill k : values()) if (k.cls == c && k.sub == null && k.slot == slot) return k;
        return null;
    }
}
