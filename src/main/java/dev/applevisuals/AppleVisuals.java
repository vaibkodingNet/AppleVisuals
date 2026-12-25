package dev.applevisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import java.nio.file.*;
import java.util.*;

public class AppleVisuals implements ClientModInitializer {
    public static final Module ANIMATIONS = new Module("Visuals", "Animations", "Smooth menu and notch", true, 82);
    public static final Module PARTICLES = new Module("Visuals", "Particles", "Particles around you", false, -1);
    public static final Module NOTCH = new Module("Utility", "Notch", "MacBook Pro watermark", true, -1);
    public static final List<Module> MODULES = List.of(ANIMATIONS, PARTICLES, NOTCH);
    public static final int[] ACCENTS = {0xFF0A84FF, 0xFFBF5AF2, 0xFFFF375F, 0xFF30D158, 0xFFFF9F0A};
    public static int accent = 0, speed = 1;

    public static int accent() { return ACCENTS[accent]; }

    public static void toggle(Module m) {
        m.on = !m.on;
        Notch.notify(m.name + (m.on ? " ON" : " OFF"));
        save();
    }

    @Override
    public void onInitializeClient() {
        load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.applevisuals.menu",
                InputUtil.Type.KEYSYM, 344 /* Right Shift */,
                KeyBinding.Category.create(Identifier.of("applevisuals", "main"))));
        HudElementRegistry.addLast(Identifier.of("applevisuals", "notch"), (ctx, tick) -> Notch.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new MenuScreen());
            for (Module m : MODULES) {
                boolean down = mc.currentScreen == null && m.key > 0 && InputUtil.isKeyPressed(mc.getWindow(), m.key);
                if (down && !m.held) toggle(m);
                m.held = down;
            }
            particles(mc);
            if (mc.currentScreen != null && mc.currentScreen.getClass() == TitleScreen.class) mc.setScreen(new MainMenu());
        });
    }

    private static void particles(MinecraftClient mc) {
        if (!PARTICLES.on || mc.player == null || mc.world == null || mc.isPaused()) return;
        var r = mc.world.random;
        mc.world.addParticleClient(ParticleTypes.END_ROD,
                mc.player.getX() + (r.nextDouble() - .5) * 8, mc.player.getY() + r.nextDouble() * 3,
                mc.player.getZ() + (r.nextDouble() - .5) * 8, 0, .01, 0);
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("applevisuals.properties"); }

    public static void save() {
        Properties p = new Properties();
        for (Module m : MODULES) p.setProperty(m.name, m.on + "," + m.key);
        p.setProperty("accent", "" + accent);
        p.setProperty("speed", "" + speed);
        try (var out = Files.newOutputStream(file())) { p.store(out, null); } catch (Exception e) { e.printStackTrace(); }
    }

    private static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(file())) {
            p.load(in);
            for (Module m : MODULES) {
                String[] v = p.getProperty(m.name, m.on + "," + m.key).split(",");
                m.on = Boolean.parseBoolean(v[0]); m.key = Integer.parseInt(v[1]);
            }
            accent = Math.floorMod(Integer.parseInt(p.getProperty("accent", "0")), ACCENTS.length);
            speed = Math.floorMod(Integer.parseInt(p.getProperty("speed", "1")), 3);
        } catch (Exception e) { e.printStackTrace(); }
    }
}
