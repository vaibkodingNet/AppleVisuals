package dev.applevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class Notch {
    private static String message = "";
    private static long until, last;
    private static float width = 230;

    static void notify(String s) { message = s; until = System.currentTimeMillis() + 1500; }

    static void render(DrawContext ctx) {
        var mc = MinecraftClient.getInstance();
        if (!AppleVisuals.NOTCH.on || mc.options.hudHidden) return;
        long now = System.currentTimeMillis();
        boolean msg = now < until;
        float target = msg ? 340 : 230;
        float dt = Math.min(now - last, 100) / 1000f;
        last = now;
        width = AppleVisuals.ANIMATIONS.on ? width + (target - width) * Math.min(1, dt * (8 + AppleVisuals.speed * 6)) : target;

        Gfx g = new Gfx(ctx);
        float x = (g.w - width) / 2;
        g.rect(x, -12, width, 42, 12, 0xFF000000); // верх уходит за экран
        g.rect(g.w / 2 - 5, 5, 10, 10, 5, 0xFF15151C); // камера
        g.rect(g.w / 2 - 2, 8, 4, 4, 2, 0xFF1D3557);
        String left = msg ? message : "AppleVisuals";
        String right = mc.getCurrentFps() + " FPS";
        g.text(left, x + 14, 11, 1.1f, msg ? AppleVisuals.accent() : 0xFFFFFFFF);
        g.text(right, x + width - 14 - g.textWidth(right, 1.1f), 11, 1.1f, 0xFFB0B0B8);
        g.end();
    }
}
