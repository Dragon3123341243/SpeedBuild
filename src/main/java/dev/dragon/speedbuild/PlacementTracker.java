package dev.dragon.speedbuild;

import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Keeps a short lock for each destination until the server confirms the block
 * or the configured timeout expires. A camera/target change must not erase it.
 */
public final class PlacementTracker {
    private final Map<Long, Long> pending = new HashMap<>();

    public boolean isPending(BlockPos pos, long now, long timeoutMs) {
        if (timeoutMs <= 0) return false;
        prune(now, timeoutMs);
        Long sentAt = pending.get(pos.asLong());
        return sentAt != null && now - sentAt < timeoutMs;
    }

    public void mark(BlockPos pos, long now) {
        if (pending.size() > 256) pending.clear();
        pending.put(pos.asLong(), now);
    }

    /** Called only for a server block-update packet, never for local prediction. */
    public void confirm(BlockPos pos) {
        pending.remove(pos.asLong());
    }

    public void clear() {
        pending.clear();
    }

    private void prune(long now, long timeoutMs) {
        Iterator<Map.Entry<Long, Long>> iterator = pending.entrySet().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().getValue() >= timeoutMs) iterator.remove();
        }
    }
}
