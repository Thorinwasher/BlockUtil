package dev.thorinwasher.blockutil.caching;

import org.bukkit.block.Block;

public record ChunkPosition(int x, int z) {

    public static ChunkPosition ofBlock(Block block) {
        int x = block.getX();
        int z = block.getZ();
        return new ChunkPosition(x >> 4, z >> 4);
    }
}
