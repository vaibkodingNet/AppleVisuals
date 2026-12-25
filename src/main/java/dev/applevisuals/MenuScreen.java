package dev.applevisuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import java.util.*;

public class MenuScreen extends Screen {
    private static final String[][] GROUPS = {{"General", "Visuals", "Utility"},
            {"Network", "Configs", "Cosmetics", "Friends"}, {"Client", "Color"}, {"Server", "Events", "Items"}};
    private static final int DARK = 0xFF111114, GRAY = 0xFF77777E, WHITE = 0xFFFFFFFF;
    private record Hit(float x, float y, float w, float h, Runnable action) {}
    private final List<Hit> hits = new ArrayList<>(); // в конце списка = выше
    private final Deque<String> back = new ArrayDeque<>(), forward = new ArrayDeque<>();
    private String page = "Visuals", query = null;
    private Module binding;
    private float k = 1, open = 0;
    private long last = System.currentTimeMillis();

    public MenuScreen() { super(Text.literal("AppleVisuals")); }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xE6101014, 0xE622222C);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        float step = Math.min(1, Math.min(now - last, 100) / 1000f * (8 + AppleVisuals.speed * 6));
        last = now;
        if (!AppleVisuals.ANIMATIONS.on) step = 1;
        open += (1 - open) * step;
        hits.clear();

        Gfx g = new Gfx(ctx);
        k = g.k;
        float x = (g.w - 652) / 2, y = (g.h - 438) / 2 + (1 - open) * 30;
        g.rect(x, y, 652, 438, 18, 0xFFF1F1F1);
        g.rect(x + 6, y + 6, 118, 426, 14, 0xFFF7F8F8);
        int[] dots = {0xFFFF5F57, 0xFFFEBC2E, 0xFF28C840};
        for (int i = 0; i < 3; i++) g.rect(x + 14 + i * 17, y + 14, 11, 11, 6, dots[i]);
        hit(x + 14, y + 14, 11, 11, this::close);

        float sy = y + 42;
        for (String[] group : GROUPS) {
            g.text(group[0], x + 14, sy, 1, GRAY);
            sy += 17;
            for (int i = 1; i < group.length; i++, sy += 20) {
                String name = group[i];
                boolean sel = name.equals(page);
                if (sel) g.rect(x + 13, sy - 2, 102, 20, 6, 0xFFE6F1F8);
                int col = sel ? AppleVisuals.accent() : DARK;
                g.rect(x + 20, sy + 4, 8, 8, 3, col);
                g.text(name, x + 35, sy + 4, 1.1f, col);
                hit(x + 13, sy - 2, 102, 20, () -> go(name));
            }
            sy += 11;
        }

        String user = client.getSession().getUsername();
        g.rect(x + 14, y + 403, 22, 22, 11, AppleVisuals.accent());
        g.text(user.substring(0, 1).toUpperCase(), x + 22, y + 410, 1.2f, WHITE);
        g.text(user, x + 43, y + 404, 1.1f, DARK);
        g.text("AppleVisuals 1.0", x + 43, y + 416, .9f, GRAY);

        g.rect(x + 133, y + 7, 56, 26, 13, WHITE);
        g.text("<", x + 144, y + 14, 1.5f, back.isEmpty() ? 0xFFBBBBBB : DARK);
        g.text(">", x + 172, y + 14, 1.5f, forward.isEmpty() ? 0xFFBBBBBB : DARK);
        hit(x + 133, y + 7, 28, 26, () -> move(back, forward));
        hit(x + 161, y + 7, 28, 26, () -> move(forward, back));
        g.text(query == null ? page : "Search: " + query + "_", x + 197, y + 15, 1.3f, DARK);
        g.rect(x + 621, y + 11, 11, 11, 6, DARK); // лупа
        g.rect(x + 623, y + 13, 7, 7, 4, 0xFFF1F1F1);
        g.rect(x + 630, y + 20, 5, 5, 2, DARK);
        hit(x + 614, y + 6, 28, 28, () -> query = query == null ? "" : null);

        int n = 0;
        for (Module m : AppleVisuals.MODULES) {
            boolean show = query == null ? m.category.equals(page) : m.name.toLowerCase().contains(query.toLowerCase());
            if (!show) continue;
            float cx = x + 133 + (n % 2) * 259, cy = y + 48 + (n / 2) * 44;
            n++;
            m.anim += ((m.on ? 1 : 0) - m.anim) * step;
            g.rect(cx, cy, 252, 36, 10, WHITE);
            g.rect(cx + 11, cy + 13, 10, 10, 3, DARK);
            g.text(m.name, cx + 31, cy + 8, 1.1f, DARK);
            g.text(m.desc, cx + 31, cy + 21, .9f, GRAY);
            g.rect(cx + 225, cy + 13, 18, 10, 5, m.on ? AppleVisuals.accent() : 0xFFDDDDDD);
            g.rect(cx + 226 + 6 * m.anim, cy + 14, 10, 8, 4, WHITE);
            hit(cx, cy, 252, 36, () -> AppleVisuals.toggle(m));

            String bind = binding == m ? "..." : keyName(m.key);
            float bx = cx + 197 - g.textWidth(bind, 1);
            g.text(bind, bx, cy + 14, 1, DARK);
            hit(bx - 4, cy + 8, g.textWidth(bind, 1) + 8, 20, () -> binding = m);
            if (m == AppleVisuals.ANIMATIONS) { // шестерёнка: скорость
                g.text("⚙", cx + 207, cy + 13, 1.2f, DARK);
                hit(cx + 202, cy + 8, 18, 20, () -> {
                    AppleVisuals.speed = (AppleVisuals.speed + 1) % 3;
                    Notch.notify("Speed x" + (AppleVisuals.speed + 1));
                    AppleVisuals.save();
                });
            }
        }

        if (query == null && page.equals("Color")) {
            for (int i = 0; i < AppleVisuals.ACCENTS.length; i++) {
                int id = i;
                float cx = x + 140 + i * 40;
                if (i == AppleVisuals.accent) g.rect(cx - 3, y + 52, 34, 34, 17, DARK);
                g.rect(cx, y + 55, 28, 28, 14, AppleVisuals.ACCENTS[i]);
                hit(cx, y + 55, 28, 28, () -> { AppleVisuals.accent = id; AppleVisuals.save(); });
            }
        } else if (n == 0) {
            g.text(query == null ? "Coming soon" : "Nothing found", x + 340, y + 220, 1.2f, GRAY);
        }
        g.end();
    }

    private static String keyName(int key) {
        if (key < 0) return "NONE";
        return net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(key)
                .getLocalizedText().getString().toUpperCase();
    }

    private void hit(float x, float y, float w, float h, Runnable r) { hits.add(new Hit(x, y, w, h, r)); }

    private void go(String name) {
        query = null;
        if (name.equals(page)) return;
        back.push(page);
        forward.clear();
        page = name;
    }

    private void move(Deque<String> from, Deque<String> to) {
        if (from.isEmpty()) return;
        to.push(page);
        page = from.pop();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        double s = client.getWindow().getScaleFactor() / k;
        double mx = click.x() * s, my = click.y() * s;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (mx >= h.x && mx < h.x + h.w && my >= h.y && my < h.y + h.h) {
                h.action.run();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (binding != null) { // Esc или Delete убирает бинд
            binding.key = key == 256 || key == 261 ? -1 : key;
            binding.held = true;
            binding = null;
            AppleVisuals.save();
            return true;
        }
        if (query != null && key == 259) {
            if (!query.isEmpty()) query = query.substring(0, query.length() - 1);
            return true;
        }
        if (key == 344) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (query == null || query.length() >= 20) return false;
        query += Character.toString(input.codepoint());
        return true;
    }
}
