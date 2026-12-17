package com.eldrath.rpg;

/** Fórmulas de todos os atributos derivados (usadas no servidor e no menu do cliente). */
public final class RpgMath {
    private RpgMath() {}
    public static final int MAX_LEVEL = 50;
    public static final int START_POINTS = 10;
    public static final int POINTS_PER_LEVEL = 3;
    public static final int SUBCLASS_LEVEL = 10;

    public static int xpForNext(int level) { return 40 + 22 * level + 3 * level * level; }
    public static int pointsEarned(int level) { return START_POINTS + POINTS_PER_LEVEL * (level - 1); }

    private static boolean sub(PlayerProfile p, Subclass s) { return p.sub >= 0 && p.subclass() == s && p.level >= SUBCLASS_LEVEL; }
    private static boolean race(PlayerProfile p, Race r) { return p.race() == r; }

    public static float maxHealthBonus(PlayerProfile p, RelicBonus rb) {
        float v = (p.total(Attr.CON) - 5) * 2f + p.level / 2f + rb.hp();
        if (sub(p, Subclass.BERSERKER)) v += 4;
        if (sub(p, Subclass.PALADINO)) v += 4;
        if (race(p, Race.ORC)) v += 2;
        return v;
    }
    public static float maxMana(PlayerProfile p, RelicBonus rb) { return 20 + p.total(Attr.INT) * 5 + p.level * 3 + rb.mana(); }
    public static float manaRegen(PlayerProfile p, RelicBonus rb) {
        float v = 0.6f + p.total(Attr.SAB) * 0.12f + rb.regen();
        if (sub(p, Subclass.SACERDOTE)) v += 0.6f;
        return v;
    }
    public static float attackBonus(PlayerProfile p) {
        float v = (p.total(Attr.FOR) - 5) * 0.3f + p.level * 0.08f;
        if (race(p, Race.ORC)) v += 1f;
        return v;
    }
    public static float attackMultiplier(PlayerProfile p) { return sub(p, Subclass.BERSERKER) ? 0.10f : 0f; }
    public static float attackSpeedBonus(PlayerProfile p) {
        float v = (p.total(Attr.DES) - 5) * 0.025f;
        if (sub(p, Subclass.ASSASSINO)) v += 0.1f;
        return v;
    }
    public static float moveSpeedMult(PlayerProfile p) {
        float v = (p.total(Attr.DES) - 5) * 0.006f;
        if (race(p, Race.ELFO)) v += 0.04f;
        if (sub(p, Subclass.ASSASSINO)) v += 0.08f;
        if (sub(p, Subclass.ENVENENADOR)) v += 0.05f;
        return Math.min(0.35f, Math.max(0f, v));
    }
    public static float armorBonus(PlayerProfile p, RelicBonus rb) {
        float v = (p.total(Attr.CON) - 5) * 0.25f + rb.armor();
        if (sub(p, Subclass.CAVALEIRO)) v += 4;
        if (sub(p, Subclass.PALADINO)) v += 3;
        if (race(p, Race.ANAO)) v += 2;
        return v;
    }
    public static float knockbackRes(PlayerProfile p) {
        float v = 0;
        if (sub(p, Subclass.CAVALEIRO)) v += 0.3f;
        if (race(p, Race.ANAO)) v += 0.2f;
        return Math.min(1f, v);
    }
    public static float luck(PlayerProfile p) {
        float v = (p.total(Attr.CAR) - 5) * 0.25f;
        if (race(p, Race.HALFLING)) v += 1f;
        return v;
    }
    public static float dodge(PlayerProfile p, RelicBonus rb) {
        float v = (p.total(Attr.DES) - 5) * 0.006f + rb.dodge();
        if (race(p, Race.HALFLING)) v += 0.05f;
        return Math.min(0.4f, Math.max(0f, v));
    }
    public static float xpMultiplier(PlayerProfile p) {
        float v = 1f + (p.total(Attr.CAR) - 5) * 0.02f;
        if (race(p, Race.HUMANO)) v += 0.10f;
        return v;
    }
    /** Multiplicador de dano das habilidades e cajados. */
    public static float power(PlayerProfile p, RelicBonus rb) {
        float v = 1f + (p.total(p.cls().primary) - 5) * 0.05f + rb.power();
        if (sub(p, Subclass.PIROMANTE)) v += 0.15f;
        if (sub(p, Subclass.CRIOMANTE)) v += 0.10f;
        if (sub(p, Subclass.SACERDOTE)) v += 0.10f;
        if (race(p, Race.ELFO)) v += 0.05f;
        return v;
    }
    /** Poder mágico para cajados (sempre escala com INT). */
    public static float spellPower(PlayerProfile p, RelicBonus rb) {
        float v = 1f + (p.total(Attr.INT) - 5) * 0.05f + rb.power();
        if (sub(p, Subclass.PIROMANTE)) v += 0.15f;
        if (sub(p, Subclass.CRIOMANTE)) v += 0.10f;
        if (race(p, Race.ELFO)) v += 0.05f;
        return v;
    }
}
