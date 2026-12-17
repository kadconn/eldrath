package com.eldrath.client;

import com.eldrath.client.screen.CreationScreen;
import com.eldrath.rpg.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

/** HUD do RPG: nome/nível, barra de mana, barra de XP e as 3 habilidades com recarga. */
public final class HudOverlay {
    private HudOverlay() {}

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerProfile p = ClientProfile.profile;
        if (!p.created || mc.player == null || mc.options.hudHidden || mc.currentScreen instanceof CreationScreen) return;
        TextRenderer tr = mc.textRenderer;
        int h = ctx.getScaledWindowHeight();
        int x = 8, y = h - 78;
        RpgClass cls = p.cls();

        ctx.drawTextWithShadow(tr, Text.literal(p.name + "  ").append(Text.translatable(cls.key())).append(Text.literal("  Nv " + p.level)), x, y, 0xFF000000 | cls.color);
        y += 12;

        // mana
        float max = RpgMath.maxMana(p, RelicBonus.of(mc.player.getOffHandStack()));
        int bw = 110;
        ctx.fill(x - 1, y - 1, x + bw + 1, y + 8, 0xFF101018);
        ctx.fill(x, y, x + (int) (bw * Math.min(1f, p.mana / Math.max(1f, max))), y + 7, 0xFF3C6EFF);
        ctx.fill(x, y, x + bw, y + 2, 0x30FFFFFF);
        ctx.drawText(tr, Text.literal((int) p.mana + "/" + (int) max), x + 3, y, 0xFFFFFFFF, true);
        y += 11;

        // xp
        int need = RpgMath.xpForNext(p.level);
        float frac = p.level >= RpgMath.MAX_LEVEL ? 1f : Math.min(1f, p.xp / (float) need);
        ctx.fill(x - 1, y - 1, x + bw + 1, y + 5, 0xFF101018);
        ctx.fill(x, y, x + (int) (bw * frac), y + 4, 0xFF8AE03C);
        y += 8;
        if (p.points > 0) {
            ctx.drawTextWithShadow(tr, Text.translatable("hud.eldrath.points", p.points), x, y, 0xFFFFD84A);
        }
        y += 11;

        // habilidades
        for (int i = 0; i < 3; i++) {
            int sx = x + i * 26;
            ctx.fill(sx - 1, y - 1, sx + 23, y + 23, 0xFF2A2A34);
            Skill sk = Skill.forSlot(p, i);
            boolean locked = sk == null || p.level < sk.minLevel;
            ctx.fill(sx, y, sx + 22, y + 22, locked ? 0xFF181820 : 0xFF000000 | (cls.color & 0x7F7F7F) + 0x202020);
            if (sk != null) {
                String name = Text.translatable(sk.key()).getString();
                String letter = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
                ctx.drawCenteredTextWithShadow(tr, Text.literal(letter), sx + 11, y + 4, locked ? 0xFF666666 : 0xFFFFFFFF);
                if (locked) ctx.drawCenteredTextWithShadow(tr, Text.literal("Nv" + sk.minLevel), sx + 11, y + 13, 0xFFAA5555);
                else if (p.mana < sk.mana) ctx.fill(sx, y, sx + 22, y + 22, 0x66101040);
                int cd = ClientProfile.cooldowns[i];
                if (cd > 0 && !locked) {
                    int hh = (int) (22f * Math.min(1f, cd / (float) sk.cooldown));
                    ctx.fill(sx, y, sx + 22, y + hh, 0xAA000000);
                    ctx.drawCenteredTextWithShadow(tr, Text.literal(String.format("%.0f", cd / 20f + 0.49f)), sx + 11, y + 7, 0xFFFFFFFF);
                }
            }
            Text key = EldrathClient.skillKeys[i].getBoundKeyLocalizedText();
            ctx.drawText(tr, key, sx + 2, y + 13, 0xFFCCCCCC, true);
            ctx.drawBorder(sx - 1, y - 1, 24, 24, 0xFF000000 | cls.color);
        }
    }
}
