package com.structurescout.client;

import java.util.List;

/** Kết quả hiển thị trên HUD. */
public final class Info {
    public final List<String> structures;   // tên các structure người chơi đang đứng trong
    public final boolean exact;             // true = lấy từ integrated server (singleplayer)
    public final boolean trial;             // có trial chamber không
    public final int spawners, ominousSpawners, vaults, ominousVaults;
    public final boolean complete;          // false = còn chunk chưa tải, số liệu có thể thiếu

    public Info(List<String> structures, boolean exact, boolean trial,
                int spawners, int ominousSpawners, int vaults, int ominousVaults, boolean complete) {
        this.structures = structures; this.exact = exact; this.trial = trial;
        this.spawners = spawners; this.ominousSpawners = ominousSpawners;
        this.vaults = vaults; this.ominousVaults = ominousVaults; this.complete = complete;
    }
}
