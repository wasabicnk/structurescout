package com.structurescout.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

final class HudRenderer {
    private static boolean failed;

    private HudRenderer() {}

    private record Line(String text, int color) {}

    static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        if (failed) return;
        try {
            ScoutConfig cfg = ScoutConfig.get();
            Minecraft mc = Minecraft.getInstance();
            if (!cfg.enabled || mc.level == null) return;
            Info info = Scanner.info();
            if (info == null) return;

            List<Line> lines = new ArrayList<>();
            for (String s : info.structures) lines.add(new Line(s, 0xFFFFD866));
            if (info.trial) {
                String ge = info.complete ? "" : "≥ ";
                lines.add(new Line("Trial Spawner: " + ge + info.spawners
                        + (info.ominousSpawners > 0 ? "  (Ominous: " + info.ominousSpawners + ")" : ""), 0xFFE8E8E8));
                lines.add(new Line("Vault: " + ge + info.vaults
                        + (info.ominousVaults > 0 ? "  (Ominous: " + info.ominousVaults + ")" : ""), 0xFFE8E8E8));
                String src = info.exact ? "Structure: chính xác" : "Structure: ước tính từ block";
                lines.add(new Line(src + (info.complete ? "" : " · chưa tải hết chunk"), 0xFF8A8F98));
            }

            Font font = mc.font;
            int w = 0;
            for (Line l : lines) w = Math.max(w, font.width(l.text));
            int pad = 4, lh = 10;
            int bw = w + pad * 2, bh = lines.size() * lh + pad * 2 - 2;
            int sw = mc.getWindow().getGuiScaledWidth();
            int x = cfg.alignRight ? sw - cfg.x - bw : cfg.x;
            int y = cfg.y;

            g.fill(x, y, x + bw, y + bh, 0x90000000);
            g.fill(x, y, x + 2, y + bh, 0xFFFFD866);
            int ty = y + pad;
            for (Line l : lines) {
                g.text(font, l.text, x + pad + 2, ty, l.color, true);
                ty += lh;
            }
        } catch (Throwable t) {
            failed = true; // lỗi render -> tự tắt HUD, không làm crash game
            StructureScoutClient.LOG.error("HUD render lỗi, đã tự tắt overlay", t);
        }
    }
}
