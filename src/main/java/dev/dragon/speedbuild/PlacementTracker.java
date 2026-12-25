package dev.dragon.speedbuild;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class PlacementTracker {
    private record PlacementKey(long pos, Direction side) {}
    private final Map<PlacementKey, Long> pending = new HashMap<>();

    public boolean isPending(BlockPos pos, Direction side, long now, long timeoutMs) {
        prune(now, timeoutMs);
        Long sentAt = pending.get(new PlacementKey(pos.asLong(), side));
        return sentAt != null && now - sentAt < timeoutMs;
    }

    public void mark(BlockPos pos, Direction side, long now) {
        pending.put(new PlacementKey(pos.asLong(), side), now);
    }

    /** Called only for a server block-update packet, never for local prediction. */
    public void confirm(BlockPos pos) {
        long packed = pos.asLong();
        pending.keySet().removeIf(key -> key.pos() == packed);
    }

    public void clear() {
        pending.clear();
    }

    private void prune(long now, long timeoutMs) {
        Iterator<Map.Entry<PlacementKey, Long>> iterator = pending.entrySet().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().getValue() >= timeoutMs) iterator.remove();
        }
    }
}
