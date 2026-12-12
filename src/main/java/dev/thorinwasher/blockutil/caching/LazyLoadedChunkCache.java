package dev.thorinwasher.blockutil.caching;

import dev.thorinwasher.blockutil.util.Logger;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class LazyLoadedChunkCache {

    private final Chunk chunk;
    private final NamespacedKey pdcKey;
    private IntSet tracked = null;
    boolean warned = false;

    public LazyLoadedChunkCache(Chunk chunk, NamespacedKey pdcKey) {
        this.chunk = chunk;
        this.pdcKey = pdcKey;
    }

    private void ensureLoaded() {
        if (tracked != null) {
            return;
        }
        if (!chunk.isLoaded()) {
            warned = true;
            Logger.logWarn("Tried to access an unloaded chunk: Ensure the chunk is loaded");
            return;
        }
        int[] entries = chunk.getPersistentDataContainer().get(pdcKey, PersistentDataType.INTEGER_ARRAY);
        if (entries == null) {
            tracked = new IntOpenHashSet();
            return;
        }
        this.tracked = new IntOpenHashSet();
        for (int entry : entries) {
            tracked.add(entry);
        }
    }

    public void write() {
        if (!chunk.isLoaded()) {
            warned = true;
            Logger.logWarn("Tried to access an unloaded chunk: Ensure the chunk is loaded");
            return;
        }
        PersistentDataContainer pdc = chunk.getPersistentDataContainer();
        if (tracked.isEmpty()) {
            pdc.remove(pdcKey);
        } else {
            pdc.set(pdcKey, PersistentDataType.INTEGER_ARRAY, tracked.toIntArray());
        }
    }

    public void remove(Block block) {
        ensureLoaded();
        int packed = pack(block);
        if (!tracked.contains(packed)) {
            return;
        }
        tracked.remove(packed);
        write();
    }

    public void add(Block block) {
        ensureLoaded();
        int packed = pack(block);
        if (tracked.contains(packed)) {
            return;
        }
        tracked.add(packed);
        write();
    }

    public boolean contains(Block block) {
        ensureLoaded();
        return tracked.contains(pack(block));
    }

    private static int pack(Block block) {
        return (block.getY() << 8) | ((block.getX() & 15) << 4) | (block.getZ() & 15);
    }

}
