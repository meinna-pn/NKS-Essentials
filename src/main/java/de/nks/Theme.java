package de.nks;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class Theme {
    static final String[] NAMES = {"Weihnachten", "Sterne", "Winter", "Kirschblüten", "Ohne", "Nether", "Ozean", "Wald"};
    private static final int[] BG = {0xE04A0F17, 0xE00D1438, 0xE012395C, 0xE02D1B47, 0xE01C1C1C, 0xE0330800, 0xE0032B3A, 0xE00F2A14};
    private static final String[] SYMBOL = {"❄", "★", "❄", "✿", "", "✦", "●", "♣"};
    private static final int[] COLOR = {0xFFFFFFFF, 0xFFFFE27A, 0xFFBFE6FF, 0xFFFFB3D1, 0, 0xFFFF8A3D, 0xFF8FE3FF, 0xFF9CE57A};

    static void draw(DrawContext c, TextRenderer t, int x, int y, int w, int h) {
        int i = Math.floorMod(NKS.theme, NAMES.length);
        c.fill(x, y, x + w, y + h, BG[i]);
        if (SYMBOL[i].isEmpty()) return;
        long time = NKS.animation ? System.currentTimeMillis() / 60 : 0;
        for (int n = 0; n < 14; n++) {
            int px = x + 4 + (n * 53) % (w - 12);
            int py = y + 2 + (int) ((time + n * 37L) % (h - 12));
            c.drawText(t, SYMBOL[i], px, py, COLOR[i], false);
        }
    }
}
