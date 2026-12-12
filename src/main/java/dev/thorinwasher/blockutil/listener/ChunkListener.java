package dev.thorinwasher.blockutil.listener;

import dev.thorinwasher.blockutil.BlockUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkUnloadEvent;

public record ChunkListener(BlockUtil blockUtil) implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    void onChunkOnload(ChunkUnloadEvent event) {
        blockUtil.unloadChunk(event.getChunk());
    }
}
