package de.nks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class NKS implements ClientModInitializer {
    public static boolean dropProtection = false;
    public static float itemScale = 1.0f;
    public static int theme = 0;
    static boolean animation = true;
    static KeyBinding menuKey;
    static final String[] mix = new String[9];
    static { java.util.Arrays.fill(mix, ""); }
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nks.properties");

    @Override
    public void onInitializeClient() {
        load();
        menuKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("NKS Menü", GLFW.GLFW_KEY_Y, KeyBinding.Category.create(Identifier.of("nks", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new MenuScreen());
        });
    }

    static void load() {
        try (Reader r = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(r);
            dropProtection = Boolean.parseBoolean(p.getProperty("drop", "false"));
            itemScale = Float.parseFloat(p.getProperty("scale", "1.0"));
            theme = Integer.parseInt(p.getProperty("theme", "0"));
            animation = Boolean.parseBoolean(p.getProperty("animation", "true"));
            for (int i = 0; i < mix.length; i++) mix[i] = p.getProperty("mix." + i, "");
        } catch (IOException | NumberFormatException ignored) { }
    }

    static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            Properties p = new Properties();
            p.setProperty("drop", String.valueOf(dropProtection));
            p.setProperty("scale", String.valueOf(itemScale));
            p.setProperty("theme", String.valueOf(theme));
            p.setProperty("animation", String.valueOf(animation));
            for (int i = 0; i < mix.length; i++) p.setProperty("mix." + i, mix[i]);
            p.store(w, "NKS Essentials");
        } catch (IOException e) { e.printStackTrace(); }
    }
}
