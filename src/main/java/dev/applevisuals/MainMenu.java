package dev.applevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MainMenu extends Screen {
    public MainMenu() { super(Text.literal("Главное меню")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 30;
        button("Одиночная игра", x, y, 200, () -> client.setScreen(new SelectWorldScreen(this)));
        button("Сетевая игра", x, y + 24, 200, () -> client.setScreen(new MultiplayerScreen(this)));
        button("Настройки", x, y + 48, 98, () -> client.setScreen(new OptionsScreen(this, client.options)));
        button("Выйти", x + 102, y + 48, 98, client::scheduleStop);
        button("★ Наш Telegram", x, y + 78, 200,
                () -> ConfirmLinkScreen.open(this, "https://t.me/RamirVisuals"));
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    @Override public boolean shouldCloseOnEsc() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xFF0B0B10, 0xFF2A2A44);
        Gfx g = new Gfx(ctx);
        float t = (System.currentTimeMillis() % 20000) / 20000f * 6.2832f;
        g.rect(g.w * .12f + (float) Math.sin(t) * 40, g.h * .15f, 320, 320, 160, 0x180A84FF);
        g.rect(g.w * .65f, g.h * .45f + (float) Math.cos(t) * 40, 360, 360, 180, 0x18BF5AF2);
        g.end();
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        String hello = "Добро пожаловать, " + client.getSession().getUsername();
        float scale = Math.min(2f, (width - 20f) / textRenderer.getWidth(hello));
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(width / 2f, height / 2f - 72);
        ctx.getMatrices().scale(scale, scale);
        ctx.drawCenteredTextWithShadow(textRenderer, hello, 0, 0, 0xFFFFFFFF);
        ctx.getMatrices().popMatrix();
        ctx.drawCenteredTextWithShadow(textRenderer, "Давно не виделись!", width / 2, height / 2 - 48, 0xFFB8B8C8);
    }
}
