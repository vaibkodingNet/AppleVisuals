package dev.applevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Координаты макета 1280x720; рисуем в реальных пикселях, чтобы углы были гладкими. */
public class Gfx {
    final DrawContext c;
    final float k, w, h, guiScale;

    Gfx(DrawContext c) {
        this.c = c;
        var win = MinecraftClient.getInstance().getWindow();
        guiScale = (float) win.getScaleFactor();
        k = Math.min(win.getFramebufferWidth() / 1280f, win.getFramebufferHeight() / 720f);
        w = win.getFramebufferWidth() / k;
        h = win.getFramebufferHeight() / k;
        c.getMatrices().pushMatrix();
        c.getMatrices().scale(1 / guiScale, 1 / guiScale);
    }

    void end() { c.getMatrices().popMatrix(); }

    void rect(float x, float y, float width, float height, float radius, int color) {
        int x1 = Math.round(x * k), y1 = Math.round(y * k);
        int x2 = Math.round((x + width) * k), y2 = Math.round((y + height) * k);
        int r = Math.min(Math.round(radius * k), Math.min(x2 - x1, y2 - y1) / 2);
        c.fill(x1, y1 + r, x2, y2 - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - .5, inset = r - Math.sqrt(r * r - d * d);
            int full = (int) Math.ceil(inset);
            int edge = ((int) ((color >>> 24) * (full - inset)) << 24) | (color & 0xFFFFFF);
            for (int row : new int[]{y1 + i, y2 - 1 - i}) {
                c.fill(x1 + full, row, x2 - full, row + 1, color);
                if (full > 0) {
                    c.fill(x1 + full - 1, row, x1 + full, row + 1, edge);
                    c.fill(x2 - full, row, x2 - full + 1, row + 1, edge);
                }
            }
        }
    }

    void text(String s, float x, float y, float size, int color) {
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(Math.round(x * k), Math.round(y * k));
        c.getMatrices().scale(size * k, size * k);
        c.drawText(MinecraftClient.getInstance().textRenderer, s, 0, 0, color, false);
        c.getMatrices().popMatrix();
    }

    float textWidth(String s, float size) { return MinecraftClient.getInstance().textRenderer.getWidth(s) * size; }
}
