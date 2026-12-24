package de.nks;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.io.InputStream;
import java.util.*;

public class PackScreen extends Screen {
    private static final int PER_PAGE = 4;
    private final Screen parent;
    private final Map<String, Identifier> previews = new HashMap<>();
    private int page = 0;

    public PackScreen(Screen parent) {
        super(Text.literal("Texturepacks"));
        this.parent = parent;
    }

    private List<ResourcePackProfile> packs() {
        return client.getResourcePackManager().getProfiles().stream()
            .filter(p -> p.getId().startsWith("file/")).toList();
    }

    @Override
    protected void init() {
        client.getResourcePackManager().scanPacks();
        List<ResourcePackProfile> all = packs();
        for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < all.size(); i++) {
            ResourcePackProfile pack = all.get(page * PER_PAGE + i);
            boolean on = client.getResourcePackManager().getEnabledIds().contains(pack.getId());
            Text label = Text.literal(on ? "§a✔ " : "").append(pack.getDisplayName());
            addDrawableChild(ButtonWidget.builder(label, b -> toggle(pack.getId()))
                .dimensions(width / 2 - 110, height / 2 - 72 + i * 36, 220, 32).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> { if (page > 0) { page--; clearAndInit(); } })
            .dimensions(width / 2 - 110, height / 2 + 76, 40, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Zurück"), b -> close())
            .dimensions(width / 2 - 60, height / 2 + 76, 120, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> { if ((page + 1) * PER_PAGE < packs().size()) { page++; clearAndInit(); } })
            .dimensions(width / 2 + 70, height / 2 + 76, 40, 20).build());
    }

    private void toggle(String id) {
        ResourcePackManager manager = client.getResourcePackManager();
        List<String> enabled = new ArrayList<>(manager.getEnabledIds());
        if (!enabled.remove(id)) enabled.add(id);
        manager.setEnabledProfiles(enabled);
        client.options.refreshResourcePacks(manager);
        clearAndInit();
    }

    private Identifier preview(ResourcePackProfile profile) {
        if (previews.containsKey(profile.getId())) return previews.get(profile.getId());
        Identifier id = null;
        try (ResourcePack pack = profile.createResourcePack()) {
            InputSupplier<InputStream> png = pack.openRoot("pack.png");
            if (png != null) {
                try (InputStream in = png.get()) {
                    id = Identifier.of("nks", "preview/" + previews.size());
                    client.getTextureManager().registerTexture(id, new NativeImageBackedTexture(() -> "nks pack preview", NativeImage.read(in)));
                }
            }
        } catch (Exception e) { id = null; }
        previews.put(profile.getId(), id);
        return id;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme.draw(context, textRenderer, width / 2 - 158, height / 2 - 102, 286, 204);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "§a§lNKS §f§lTexturepacks", width / 2, height / 2 - 92, 0xFFFFFFFF);
        List<ResourcePackProfile> all = packs();
        if (all.isEmpty()) context.drawCenteredTextWithShadow(textRenderer, "Keine Packs im Ordner resourcepacks", width / 2, height / 2 - 50, 0xFFAAAAAA);
        for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < all.size(); i++) {
            Identifier id = preview(all.get(page * PER_PAGE + i));
            if (id != null) context.drawTexture(RenderPipelines.GUI_TEXTURED, id, width / 2 - 148, height / 2 - 72 + i * 36, 0, 0, 32, 32, 32, 32);
        }
    }

    @Override
    public void close() { client.setScreen(parent); }
}
