package de.nks;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.*;

public class MixScreen extends Screen {
    private final Screen parent;
    private final List<List<String>> choices = new ArrayList<>();
    private String status = "";

    public MixScreen(Screen parent) {
        super(Text.literal("Pack bauen"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        client.getResourcePackManager().scanPacks();
        choices.clear();
        for (int i = 0; i < PackMix.NAMES.length; i++) choices.add(PackMix.sources(client, i));
        for (int i = 0; i < PackMix.NAMES.length; i++) {
            int cat = i;
            addDrawableChild(ButtonWidget.builder(label(cat), b -> {
                List<String> list = choices.get(cat);
                String next = list.get((list.indexOf(NKS.mix[cat]) + 1) % list.size());
                NKS.mix[cat] = next;
                b.setMessage(label(cat));
            }).dimensions(width / 2 - 155 + (i % 2) * 160, height / 2 - 70 + (i / 2) * 24, 150, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("§aPack erstellen"), b -> {
            status = PackMix.build(client);
        }).dimensions(width / 2 - 155, height / 2 + 68, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Zurück"), b -> close())
            .dimensions(width / 2 + 5, height / 2 + 68, 150, 20).build());
    }

    private Text label(int cat) {
        String id = NKS.mix[cat];
        String name = choices.get(cat).contains(id) && !id.isEmpty()
            ? id.substring("file/".length()).replace(".zip", "") : "-";
        String text = PackMix.NAMES[cat] + ": " + name;
        return Text.literal(textRenderer.getWidth(text) > 140 ? textRenderer.trimToWidth(text, 134) + "…" : text);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme.draw(context, textRenderer, width / 2 - 165, height / 2 - 100, 330, 200);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "§a§lNKS §f§lPack bauen", width / 2, height / 2 - 90, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, status, width / 2, height / 2 + 54, 0xFFFFFFFF);
    }

    @Override
    public void removed() { NKS.save(); }

    @Override
    public void close() { client.setScreen(parent); }
}
