package com.eldrath.client.screen;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

final class UiUtil {
    private UiUtil() {}

    /** Desenha texto com quebra de linha; devolve o próximo y livre. */
    static int wrapped(DrawContext ctx, TextRenderer tr, Text text, int x, int y, int width, int color, int maxLines) {
        int n = 0;
        for (OrderedText line : tr.wrapLines(text, width)) {
            if (n++ >= maxLines) break;
            ctx.drawText(tr, line, x, y, color, false);
            y += 10;
        }
        return y;
    }

    /** Painel medieval: moldura dourada, fundo escuro e cantos decorados. */
    static void panel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x - 3, y - 3, x + w + 3, y + h + 3, 0xFF2B1B0E);
        ctx.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFFB8933C);
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF4A3218);
        ctx.fill(x, y, x + w, y + h, 0xF0161018);
        ctx.fill(x, y, x + w, y + 1, 0x30FFFFFF);
        int c = 0xFFE8C65A;
        ctx.fill(x - 3, y - 3, x + 5, y - 1, c); ctx.fill(x - 3, y - 3, x - 1, y + 5, c);
        ctx.fill(x + w - 5, y - 3, x + w + 3, y - 1, c); ctx.fill(x + w + 1, y - 3, x + w + 3, y + 5, c);
        ctx.fill(x - 3, y + h + 1, x + 5, y + h + 3, c); ctx.fill(x - 3, y + h - 5, x - 1, y + h + 3, c);
        ctx.fill(x + w - 5, y + h + 1, x + w + 3, y + h + 3, c); ctx.fill(x + w + 1, y + h - 5, x + w + 3, y + h + 3, c);
    }

    static void bar(DrawContext ctx, int x, int y, int w, int h, float frac, int color) {
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        ctx.fill(x, y, x + w, y + h, 0xFF22222A);
        ctx.fill(x, y, x + (int) (w * Math.max(0f, Math.min(1f, frac))), y + h, color);
    }
}
