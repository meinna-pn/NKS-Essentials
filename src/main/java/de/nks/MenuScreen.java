package de.nks;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Text.literal("NKS Essentials")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 40;
        addDrawableChild(ButtonWidget.builder(Text.literal("Eigenes Pack bauen"),
            b -> client.setScreen(new MixScreen(this))).dimensions(x, y + 104, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(dropText(), b -> {
            NKS.dropProtection = !NKS.dropProtection;
            b.setMessage(dropText());
        }).dimensions(x, y, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(scaleText(), b -> {
            NKS.itemScale = NKS.itemScale >= 1.5f ? 0.5f : NKS.itemScale + 0.25f;
            b.setMessage(scaleText());
        }).dimensions(x, y + 26, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Texturepacks"),
            b -> client.setScreen(new PackScreen(this))).dimensions(x, y + 52, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Einstellungen"),
            btn -> client.setScreen(new SettingsScreen(this))).dimensions(x, y + 78, 200, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme.draw(context, textRenderer, width / 2 - 115, height / 2 - 72, 230, 208);
    }

    private Text dropText() { return Text.literal("Drop Protection: " + (NKS.dropProtection ? "AN" : "AUS")); }
    private Text scaleText() { return Text.literal("Item-Größe in der Hand: " + Math.round(NKS.itemScale * 100) + "%"); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "§a§lNKS §f§lEssentials", width / 2, height / 2 - 62, 0xFFFFFFFF);
    }

    @Override
    public void removed() { NKS.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
