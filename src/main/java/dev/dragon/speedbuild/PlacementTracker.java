package dev.dragon.speedbuild;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Tracks pending vanilla block placements until the server confirms them. */
public final class PlacementTracker {
    private record PlacementKey(long position, Direction side) {}

    private final Map<PlacementKey, Long> pending = new HashMap<>();

    public boolean isPending(BlockPos pos, Direction side, long now, long timeoutMs) {
        if (timeoutMs <= 0) { pending.clear(); return false; }
        prune(now, timeoutMs);
        Long sentAt = pending.get(new PlacementKey(pos.asLong(), side));
        return sentAt != null && now - sentAt < timeoutMs;
    }

    public void mark(BlockPos pos, Direction side, long now) {
        if (pending.size() > 512) pending.clear();
        pending.put(new PlacementKey(pos.asLong(), side), now);
    }

    public void confirm(BlockPos pos) {
        long packed = pos.asLong();
        pending.keySet().removeIf(key -> key.position() == packed);
    }

    public void clear() { pending.clear(); }

    private void prune(long now, long timeoutMs) {
        Iterator<Map.Entry<PlacementKey, Long>> iterator = pending.entrySet().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().getValue() >= timeoutMs) iterator.remove();
        }
    }
}