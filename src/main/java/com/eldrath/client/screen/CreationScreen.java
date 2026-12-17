package com.eldrath.client.screen;

import com.eldrath.client.ClientProfile;
import com.eldrath.net.Payloads;
import com.eldrath.rpg.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Criação de ficha ao entrar no mundo: 1) nome e raça, 2) classe, 3) atributos e confirmação. */
public class CreationScreen extends Screen {
    private static final int W = 340, H = 226;
    private int left, top, page;
    private String name = "";
    private int race, cls;
    private final int[] alloc = new int[Attr.COUNT];
    private TextFieldWidget nameField;
    private ButtonWidget next, confirm;
    private boolean sent;

    public CreationScreen() { super(Text.translatable("gui.eldrath.create.title")); }

    private int pointsLeft() { int s = 0; for (int a : alloc) s += a; return RpgMath.START_POINTS - s; }

    @Override protected void init() { left = (width - W) / 2; top = (height - H) / 2; build(); }

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean shouldPause() { return false; }

    @Override
    public void tick() {
        if (ClientProfile.profile.created) close();
        if (page == 0 && nameField != null && next != null) next.active = validName(nameField.getText());
    }

    private static boolean validName(String n) { String t = n.trim(); return t.length() >= 3 && t.length() <= 16; }

    private Text sel(Text t, boolean selected) { return selected ? t.copy().formatted(Formatting.GOLD, Formatting.BOLD) : t; }

    private void build() {
        if (nameField != null) name = nameField.getText();
        clearChildren();
        nameField = null; next = null; confirm = null;
        if (page == 0) {
            nameField = new TextFieldWidget(textRenderer, left + 20, top + 52, 150, 18, Text.translatable("gui.eldrath.create.name"));
            nameField.setMaxLength(16);
            nameField.setText(name);
            nameField.setPlaceholder(Text.translatable("gui.eldrath.create.name_hint"));
            addDrawableChild(nameField);
            setInitialFocus(nameField);
            for (Race r : Race.values()) {
                final int idx = r.ordinal();
                addDrawableChild(ButtonWidget.builder(sel(Text.translatable(r.key()), idx == race), b -> { race = idx; build(); })
                        .dimensions(left + 20, top + 92 + idx * 21, 150, 18).build());
            }
        } else if (page == 1) {
            for (RpgClass c : RpgClass.values()) {
                final int idx = c.ordinal();
                addDrawableChild(ButtonWidget.builder(sel(Text.translatable(c.key()), idx == cls), b -> { cls = idx; build(); })
                        .dimensions(left + 20, top + 52 + idx * 26, 150, 22).build());
            }
        } else {
            for (Attr a : Attr.values()) {
                final int idx = a.ordinal();
                addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> { if (alloc[idx] > 0) { alloc[idx]--; build(); } })
                        .dimensions(left + 140, top + 50 + idx * 22, 18, 16).build());
                ButtonWidget plus = ButtonWidget.builder(Text.literal("+"), b -> { if (pointsLeft() > 0) { alloc[idx]++; build(); } })
                        .dimensions(left + 196, top + 50 + idx * 22, 18, 16).build();
                plus.active = pointsLeft() > 0;
                addDrawableChild(plus);
            }
        }
        if (page > 0) addDrawableChild(ButtonWidget.builder(Text.translatable("gui.eldrath.create.back"), b -> { page--; build(); })
                .dimensions(left + 20, top + H - 28, 80, 18).build());
        if (page < 2) {
            next = addDrawableChild(ButtonWidget.builder(Text.translatable("gui.eldrath.create.next"), b -> { page++; build(); })
                    .dimensions(left + W - 100, top + H - 28, 80, 18).build());
            next.active = page != 0 || validName(name);
        } else {
            confirm = addDrawableChild(ButtonWidget.builder(Text.translatable("gui.eldrath.create.confirm").formatted(Formatting.GOLD), b -> submit())
                    .dimensions(left + W - 150, top + H - 28, 130, 18).build());
        }
    }

    private void submit() {
        if (sent) return;
        sent = true;
        if (confirm != null) confirm.active = false;
        ClientPlayNetworking.send(new Payloads.CreatePayload(name.trim(), race, cls, alloc.clone()));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        super.renderBackground(ctx, mx, my, delta);
        UiUtil.panel(ctx, left, top, W, H);
        ctx.fill(left + 178, top + 40, left + 179, top + H - 36, 0xFF6A5025);
    }

    private PlayerProfile preview() {
        PlayerProfile t = new PlayerProfile();
        t.race = race; t.clazz = cls; t.level = 1; t.alloc = alloc.clone();
        return t;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        TextRenderer tr = textRenderer;
        ctx.drawCenteredTextWithShadow(tr, Text.translatable("gui.eldrath.create.title"), left + W / 2, top + 10, 0xFFFFD84A);
        ctx.drawCenteredTextWithShadow(tr, Text.translatable("gui.eldrath.create.step", page + 1, 3, Text.translatable("gui.eldrath.create.step" + (page + 1))), left + W / 2, top + 24, 0xFFBBBBBB);
        int rx = left + 188;
        if (page == 0) {
            ctx.drawText(tr, Text.translatable("gui.eldrath.create.name"), left + 20, top + 40, 0xFFFFFFFF, true);
            ctx.drawText(tr, Text.translatable("gui.eldrath.create.race"), left + 20, top + 80, 0xFFFFFFFF, true);
            Race r = Race.of(race);
            int y = top + 44;
            ctx.drawText(tr, Text.translatable(r.key()), rx, y, 0xFFFFD84A, true); y += 12;
            y = UiUtil.wrapped(ctx, tr, Text.translatable(r.descKey()), rx, y, 142, 0xFFBBBBBB, 5) + 4;
            StringBuilder sb = new StringBuilder();
            for (Attr a : Attr.values()) if (r.bonus[a.ordinal()] != 0) sb.append(Text.translatable(a.key()).getString()).append(" +").append(r.bonus[a.ordinal()]).append("  ");
            y = UiUtil.wrapped(ctx, tr, Text.literal(sb.toString()), rx, y, 142, 0xFF6FE06F, 3) + 4;
            UiUtil.wrapped(ctx, tr, Text.translatable(r.passiveKey()), rx, y, 142, 0xFF9FD0FF, 5);
        } else if (page == 1) {
            RpgClass c = RpgClass.of(cls);
            int y = top + 44;
            ctx.drawText(tr, Text.translatable(c.key()), rx, y, 0xFF000000 | c.color, true); y += 12;
            y = UiUtil.wrapped(ctx, tr, Text.translatable(c.descKey()), rx, y, 142, 0xFFBBBBBB, 5) + 4;
            ctx.drawText(tr, Text.translatable("gui.eldrath.create.primary", Text.translatable(c.primary.key())), rx, y, 0xFFFFD84A, false); y += 12;
            ctx.drawText(tr, Text.translatable("gui.eldrath.create.skills"), rx, y, 0xFFFFFFFF, false); y += 10;
            for (int i = 0; i < 3; i++) {
                Skill s = Skill.forSlot(fake(c), i);
                if (s != null) { ctx.drawText(tr, Text.literal("• ").append(Text.translatable(s.key())), rx + 4, y, 0xFF9FD0FF, false); y += 10; }
            }
            y += 2;
            ctx.drawText(tr, Text.translatable("gui.eldrath.create.subs"), rx, y, 0xFFFFFFFF, false); y += 10;
            for (Subclass s : Subclass.values()) if (s.parent == c) { ctx.drawText(tr, Text.literal("• ").append(Text.translatable(s.key())), rx + 4, y, 0xFFC890FF, false); y += 10; }
        } else {
            PlayerProfile t = preview();
            ctx.drawText(tr, Text.translatable("gui.eldrath.create.points", pointsLeft()), left + 20, top + 36, pointsLeft() > 0 ? 0xFFFFD84A : 0xFF6FE06F, true);
            for (Attr a : Attr.values()) {
                int y = top + 52 + a.ordinal() * 22;
                ctx.drawText(tr, Text.translatable(a.key()), left + 20, y, t.cls().primary == a ? 0xFFFFD84A : 0xFFFFFFFF, true);
                ctx.drawCenteredTextWithShadow(tr, Text.literal(String.valueOf(t.total(a))), left + 177, y, 0xFF6FE06F);
            }
            int y = top + 44;
            ctx.drawText(tr, Text.literal(name.trim()), rx, y, 0xFFFFD84A, true); y += 11;
            ctx.drawText(tr, Text.translatable(t.race().key()).append(Text.literal(" • ")).append(Text.translatable(t.cls().key())), rx, y, 0xFFCCCCCC, false); y += 16;
            RelicBonus rb = RelicBonus.NONE;
            String[][] rows = {
                    {"gui.eldrath.stat.hp", String.valueOf((int) (20 + RpgMath.maxHealthBonus(t, rb)))},
                    {"gui.eldrath.stat.mana", String.valueOf((int) RpgMath.maxMana(t, rb))},
                    {"gui.eldrath.stat.regen", String.format("%.1f/s", RpgMath.manaRegen(t, rb))},
                    {"gui.eldrath.stat.attack", String.format("+%.1f", RpgMath.attackBonus(t))},
                    {"gui.eldrath.stat.power", String.format("x%.2f", RpgMath.power(t, rb))},
                    {"gui.eldrath.stat.dodge", String.format("%.0f%%", RpgMath.dodge(t, rb) * 100)},
            };
            for (String[] row : rows) {
                String l = Text.translatable(row[0]).getString() + ": ";
                ctx.drawText(tr, Text.literal(l), rx, y, 0xFFAAAAAA, false);
                ctx.drawText(tr, Text.literal(row[1]), rx + tr.getWidth(l), y, 0xFFFFFFFF, false);
                y += 11;
            }
            UiUtil.wrapped(ctx, tr, Text.translatable("gui.eldrath.create.final_hint"), rx, y + 6, 142, 0xFF888888, 5);
        }
    }

    private static PlayerProfile fake(RpgClass c) {
        PlayerProfile p = new PlayerProfile();
        p.created = true; p.clazz = c.ordinal(); p.level = 99;
        return p;
    }
}
