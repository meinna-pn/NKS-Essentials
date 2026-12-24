package de.nks;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private ButtonWidget keyButton;
    private boolean waiting = false;

    public SettingsScreen(Screen parent) {
        super(Text.literal("Einstellungen"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 40;
        addDrawableChild(ButtonWidget.builder(themeText(), b -> {
            NKS.theme = Math.floorMod(NKS.theme + 1, Theme.NAMES.length);
            b.setMessage(themeText());
        }).dimensions(x, y, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(animText(), b -> {
            NKS.animation = !NKS.animation;
            b.setMessage(animText());
        }).dimensions(x, y + 26, 200, 20).build());
        keyButton = addDrawableChild(ButtonWidget.builder(keyText(), b -> {
            waiting = true;
            b.setMessage(Text.literal("§eDrücke eine Taste (Esc = Abbruch)"));
        }).dimensions(x, y + 52, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Zurück"), b -> close())
            .dimensions(x, y + 88, 200, 20).build());
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (!waiting) return super.keyPressed(input);
        waiting = false;
        if (input.key() != GLFW.GLFW_KEY_ESCAPE) {
            NKS.menuKey.setBoundKey(InputUtil.fromKeyCode(input));
            KeyBinding.updateKeysByCode();
            client.options.write();
        }
        keyButton.setMessage(keyText());
        return true;
    }

    private Text themeText() { return Text.literal("Design: " + Theme.NAMES[Math.floorMod(NKS.theme, Theme.NAMES.length)]); }
    private Text animText() { return Text.literal("Animation: " + (NKS.animation ? "AN" : "AUS")); }
    private Text keyText() { return Text.literal("Menü-Taste: ").append(NKS.menuKey.getBoundKeyLocalizedText()); }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme.draw(context, textRenderer, width / 2 - 115, height / 2 - 72, 230, 156);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "§a§lNKS §f§lEinstellungen", width / 2, height / 2 - 62, 0xFFFFFFFF);
    }

    @Override
    public void removed() { NKS.save(); }

    @Override
    public void close() { client.setScreen(parent); }
}
