package com.eldrath.client.screen;

import com.eldrath.client.ClientProfile;
import com.eldrath.client.EldrathClient;
import com.eldrath.net.Payloads;
import com.eldrath.rpg.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Menu de perfil (tecla P): ficha, atributos, habilidades, classe/raça/subclasse. */
public class ProfileScreen extends Screen {
    private static final int W = 340, H = 226;
    private int left, top, tab;
    private final List<ButtonWidget> plus = new ArrayList<>();
    private final List<ButtonWidget> tabs = new ArrayList<>();
    private final List<ButtonWidget> subs = new ArrayList<>();
    private final List<Subclass> subOptions = new ArrayList<>();

    public ProfileScreen() { super(Text.translatable("gui.eldrath.profile.title")); }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        plus.clear(); tabs.clear(); subs.clear(); subOptions.clear();
        String[] keys = {"gui.eldrath.tab.attrs", "gui.eldrath.tab.skills", "gui.eldrath.tab.class"};
        for (int i = 0; i < 3; i++) {
            final int t = i;
            ButtonWidget b = ButtonWidget.builder(Text.translatable(keys[i]), btn -> { tab = t; refresh(); })
                    .dimensions(left + 140 + i * 66, top + 8, 64, 16).build();
            tabs.add(addDrawableChild(b));
        }
        for (Attr a : Attr.values()) {
            final int idx = a.ordinal();
            ButtonWidget b = ButtonWidget.builder(Text.literal("+"), btn -> ClientPlayNetworking.send(new Payloads.SpendPayload(idx)))
                    .dimensions(left + W - 30, top + 34 + idx * 19, 18, 16).build();
            plus.add(addDrawableChild(b));
        }
        PlayerProfile p = ClientProfile.profile;
        if (p.created) {
            for (Subclass s : Subclass.values()) if (s.parent == p.cls()) subOptions.add(s);
        }
        for (int i = 0; i < subOptions.size(); i++) {
            final Subclass s = subOptions.get(i);
            ButtonWidget b = ButtonWidget.builder(Text.translatable(s.key()), btn -> ClientPlayNetworking.send(new Payloads.SubclassPayload(s.ordinal())))
                    .dimensions(left + 142 + i * 95, top + 172, 92, 18).build();
            subs.add(addDrawableChild(b));
        }
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.eldrath.close"), btn -> close()).dimensions(left + W - 84, top + H - 24, 76, 16).build());
        refresh();
    }

    private void refresh() {
        PlayerProfile p = ClientProfile.profile;
        for (int i = 0; i < tabs.size(); i++) tabs.get(i).active = i != tab;
        for (ButtonWidget b : plus) { b.visible = tab == 0; b.active = p.points > 0; }
        boolean canPick = tab == 2 && p.created && p.sub < 0 && p.level >= RpgMath.SUBCLASS_LEVEL;
        for (ButtonWidget b : subs) { b.visible = canPick; }
    }

    @Override
    public void tick() { refresh(); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        super.renderBackground(ctx, mx, my, delta);
        UiUtil.panel(ctx, left, top, W, H);
        ctx.fill(left + 130, top + 6, left + 131, top + H - 6, 0xFF6A5025);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = textRenderer;
        PlayerProfile p = ClientProfile.profile;
        if (!p.created || mc.player == null) return;
        RelicBonus rb = RelicBonus.of(mc.player.getOffHandStack());
        RpgClass cls = p.cls();
        int lx = left + 10, y = top + 10;

        // ---- coluna esquerda: identidade ----
        ctx.drawText(tr, Text.literal(p.name), lx, y, 0xFFFFD84A, true); y += 12;
        ctx.drawText(tr, Text.translatable(p.race().key()), lx, y, 0xFFCFCFCF, false); y += 10;
        ctx.drawText(tr, Text.translatable(cls.key()), lx, y, 0xFF000000 | cls.color, false); y += 10;
        Subclass sub = p.subclass();
        ctx.drawText(tr, sub != null ? Text.translatable(sub.key()) : Text.translatable("gui.eldrath.no_subclass"), lx, y, sub != null ? 0xFFC890FF : 0xFF777777, false); y += 14;
        ctx.drawText(tr, Text.translatable("gui.eldrath.level", p.level), lx, y, 0xFFFFFFFF, true); y += 11;
        int need = RpgMath.xpForNext(p.level);
        UiUtil.bar(ctx, lx, y, 108, 6, p.level >= RpgMath.MAX_LEVEL ? 1f : p.xp / (float) need, 0xFF8AE03C); y += 8;
        ctx.drawText(tr, p.level >= RpgMath.MAX_LEVEL ? Text.translatable("gui.eldrath.max_level") : Text.literal("XP " + p.xp + " / " + need), lx, y, 0xFFAAAAAA, false); y += 14;
        float maxMana = RpgMath.maxMana(p, rb);
        UiUtil.bar(ctx, lx, y, 108, 6, p.mana / Math.max(1f, maxMana), 0xFF3C6EFF); y += 8;
        ctx.drawText(tr, Text.translatable("gui.eldrath.mana", (int) p.mana, (int) maxMana), lx, y, 0xFF8FB0FF, false); y += 12;
        UiUtil.bar(ctx, lx, y, 108, 6, mc.player.getHealth() / mc.player.getMaxHealth(), 0xFFE03C3C); y += 8;
        ctx.drawText(tr, Text.translatable("gui.eldrath.health", (int) mc.player.getHealth(), (int) mc.player.getMaxHealth()), lx, y, 0xFFFF9090, false); y += 14;
        ctx.drawText(tr, Text.translatable("gui.eldrath.points", p.points), lx, y, p.points > 0 ? 0xFFFFD84A : 0xFF888888, true); y += 14;
        ctx.drawText(tr, Text.translatable("gui.eldrath.hint_keys"), lx, y, 0xFF777777, false);
        UiUtil.wrapped(ctx, tr, Text.translatable("gui.eldrath.hint_keys2"), lx, y + 10, 112, 0xFF666666, 4);

        int rx = left + 140;
        switch (tab) {
            case 0 -> drawAttrs(ctx, tr, p, rb, rx);
            case 1 -> drawSkills(ctx, tr, p, rx);
            default -> drawClass(ctx, tr, p, rx);
        }
    }

    private void drawAttrs(DrawContext ctx, TextRenderer tr, PlayerProfile p, RelicBonus rb, int rx) {
        for (Attr a : Attr.values()) {
            int y = top + 38 + a.ordinal() * 19;
            int base = 5, race = p.race().bonus[a.ordinal()], alloc = p.alloc[a.ordinal()];
            boolean primary = p.cls().primary == a;
            ctx.drawText(tr, Text.translatable(a.key()), rx, y, primary ? 0xFFFFD84A : 0xFFFFFFFF, true);
            ctx.drawText(tr, Text.literal(String.valueOf(p.total(a))), rx + 66, y, 0xFF6FE06F, true);
            ctx.drawText(tr, Text.literal("(" + base + (race != 0 ? " +" + race : "") + (alloc != 0 ? " +" + alloc : "") + ")"), rx + 84, y, 0xFF888888, false);
        }
        int y = top + 156;
        ctx.fill(rx, y - 3, left + W - 12, y - 2, 0xFF6A5025);
        float hp = 20 + RpgMath.maxHealthBonus(p, rb);
        String[][] rows = {
                {Text.translatable("gui.eldrath.stat.hp").getString(), String.format("%.0f", hp)},
                {Text.translatable("gui.eldrath.stat.mana").getString(), String.format("%.0f", RpgMath.maxMana(p, rb))},
                {Text.translatable("gui.eldrath.stat.regen").getString(), String.format("%.1f/s", RpgMath.manaRegen(p, rb))},
                {Text.translatable("gui.eldrath.stat.attack").getString(), String.format("+%.1f", RpgMath.attackBonus(p))},
                {Text.translatable("gui.eldrath.stat.power").getString(), String.format("x%.2f", RpgMath.power(p, rb))},
                {Text.translatable("gui.eldrath.stat.dodge").getString(), String.format("%.0f%%", RpgMath.dodge(p, rb) * 100)},
                {Text.translatable("gui.eldrath.stat.speed").getString(), String.format("+%.0f%%", RpgMath.moveSpeedMult(p) * 100)},
                {Text.translatable("gui.eldrath.stat.xp").getString(), String.format("+%.0f%%", (RpgMath.xpMultiplier(p) - 1) * 100)},
        };
        for (int i = 0; i < rows.length; i++) {
            int cx = rx + (i % 2) * 94, cy = y + (i / 2) * 11;
            ctx.drawText(tr, Text.literal(rows[i][0] + ": "), cx, cy, 0xFFAAAAAA, false);
            ctx.drawText(tr, Text.literal(rows[i][1]), cx + tr.getWidth(rows[i][0] + ": "), cy, 0xFFFFFFFF, false);
        }
        UiUtil.wrapped(ctx, tr, Text.translatable("gui.eldrath.attr_hint"), rx, y + 48, 190, 0xFF777777, 2);
    }

    private void drawSkills(DrawContext ctx, TextRenderer tr, PlayerProfile p, int rx) {
        for (int i = 0; i < 3; i++) {
            Skill s = Skill.forSlot(p, i);
            int y = top + 34 + i * 54;
            if (s == null) continue;
            boolean locked = p.level < s.minLevel;
            ctx.fill(rx - 2, y - 2, left + W - 10, y + 48, 0x18FFFFFF);
            Text key = EldrathClient.skillKeys[i].getBoundKeyLocalizedText();
            ctx.drawText(tr, Text.translatable(s.key()), rx, y, locked ? 0xFF777777 : 0xFFFFD84A, true);
            ctx.drawText(tr, Text.literal("[").append(key).append("]"), rx + 130, y, 0xFF9FD0FF, false);
            ctx.drawText(tr, Text.translatable("gui.eldrath.skill.cost", s.mana, s.cooldown / 20), rx, y + 11, 0xFF8FB0FF, false);
            if (locked) ctx.drawText(tr, Text.translatable("gui.eldrath.skill.locked", s.minLevel), rx + 100, y + 11, 0xFFE06060, false);
            else if (s.sub != null) ctx.drawText(tr, Text.translatable(s.sub.key()), rx + 100, y + 11, 0xFFC890FF, false);
            UiUtil.wrapped(ctx, tr, Text.translatable(s.descKey()), rx, y + 23, 186, 0xFFBBBBBB, 3);
        }
    }

    private void drawClass(DrawContext ctx, TextRenderer tr, PlayerProfile p, int rx) {
        RpgClass c = p.cls();
        int y = top + 34;
        ctx.drawText(tr, Text.translatable(c.key()), rx, y, 0xFF000000 | c.color, true); y += 11;
        y = UiUtil.wrapped(ctx, tr, Text.translatable(c.descKey()), rx, y, 186, 0xFFBBBBBB, 3) + 4;
        ctx.drawText(tr, Text.translatable(p.race().key()), rx, y, 0xFFFFFFFF, true); y += 11;
        y = UiUtil.wrapped(ctx, tr, Text.translatable(p.race().passiveKey()), rx, y, 186, 0xFF9FE09F, 3) + 4;
        Subclass s = p.subclass();
        if (s != null) {
            ctx.drawText(tr, Text.translatable(s.key()), rx, y, 0xFFC890FF, true); y += 11;
            UiUtil.wrapped(ctx, tr, Text.translatable(s.descKey()), rx, y, 186, 0xFFBBBBBB, 4);
        } else if (p.level >= RpgMath.SUBCLASS_LEVEL) {
            ctx.drawText(tr, Text.translatable("gui.eldrath.choose_sub"), rx, y, 0xFFFFD84A, true);
            for (int i = 0; i < subOptions.size(); i++) {
                UiUtil.wrapped(ctx, tr, Text.translatable(subOptions.get(i).descKey()), rx + i * 95, top + 194, 92, 0xFF999999, 3);
            }
        } else {
            ctx.drawText(tr, Text.translatable("gui.eldrath.sub_locked", RpgMath.SUBCLASS_LEVEL), rx, y, 0xFF777777, false);
        }
    }

    @Override public boolean shouldPause() { return false; }
}
