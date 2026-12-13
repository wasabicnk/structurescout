package com.structurescout.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.ArrayList;
import java.util.List;

/**
 * Chỉ hoạt động ở singleplayer: hỏi integrated server (trên luồng server) xem người chơi
 * đang đứng trong structure nào. Server từ xa không gửi dữ liệu này cho client.
 */
final class StructureProbe {
    record Hit(String id, BoundingBox box) {}

    private static volatile List<Hit> latest = null;
    private static volatile boolean busy = false;

    private StructureProbe() {}

    static List<Hit> latest() { return latest; }

    static void clear() { latest = null; }

    static void request(Minecraft mc, ResourceKey<Level> dim, BlockPos pos) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) { latest = null; return; }
        if (busy) return;
        busy = true;
        server.execute(() -> {
            try {
                ServerLevel sl = server.getLevel(dim);
                if (sl == null) { latest = null; return; }
                Registry<Structure> reg = sl.registryAccess().lookupOrThrow(Registries.STRUCTURE);
                List<Hit> hits = new ArrayList<>();
                for (Structure s : reg) {
                    StructureStart start = sl.structureManager().getStructureWithPieceAt(pos, holder -> holder.value() == s);
                    if (start != null && start.isValid()) {
                        hits.add(new Hit(String.valueOf(reg.getKey(s)), start.getBoundingBox()));
                    }
                }
                latest = hits;
            } catch (Throwable t) {
                StructureScoutClient.LOG.warn("Probe lỗi: {}", t.toString());
                latest = null;
            } finally {
                busy = false;
            }
        });
    }
}
