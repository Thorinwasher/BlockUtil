package dev.thorinwasher.blockutil;

import dev.thorinwasher.blockutil.api.BlockUtilAPI;
import dev.thorinwasher.blockutil.api.event.TrackedBlockDropEvent;
import dev.thorinwasher.blockutil.api.event.TrackedBlockEntitySpawnEvent;
import dev.thorinwasher.blockutil.caching.ChunkPosition;
import dev.thorinwasher.blockutil.caching.LazyLoadedChunkCache;
import dev.thorinwasher.blockutil.listener.BlockEventListener;
import dev.thorinwasher.blockutil.listener.BlockGrowEventListener;
import dev.thorinwasher.blockutil.listener.ChunkListener;
import dev.thorinwasher.blockutil.listener.EntityEventListener;
import dev.thorinwasher.blockutil.listener.ExplodeEventListener;
import dev.thorinwasher.blockutil.listener.PistonEventListener;
import dev.thorinwasher.blockutil.util.BlockHelper;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.util.BlockVector;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

@ApiStatus.Internal
@NullMarked
public class BlockUtil implements BlockUtilAPI {

    private final Map<UUID, Map<ChunkPosition, LazyLoadedChunkCache>> trackedBlocks = new HashMap<>();
    private final Consumer<TrackedBlockDropEvent> dropEventHandler;
    private final Consumer<TrackedBlockEntitySpawnEvent> blockEntitySpawnEventHandler;
    private final NamespacedKey pdcKey;

    public BlockUtil(NamespacedKey pdcKey, Consumer<TrackedBlockDropEvent> dropEventHandler, Consumer<TrackedBlockEntitySpawnEvent> blockEntitySpawnEventHandler) {
        this.dropEventHandler = dropEventHandler;
        this.blockEntitySpawnEventHandler = blockEntitySpawnEventHandler;
        this.pdcKey = pdcKey;
    }

    public void registerListeners(Plugin plugin) {
        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new BlockEventListener(this), plugin);
        pluginManager.registerEvents(new PistonEventListener(this), plugin);
        pluginManager.registerEvents(new ExplodeEventListener(this), plugin);
        pluginManager.registerEvents(new EntityEventListener(this), plugin);
        pluginManager.registerEvents(new BlockGrowEventListener(this), plugin);
        pluginManager.registerEvents(new ChunkListener(this), plugin);
    }

    @Override
    public void trackBlock(Block block) {
        List<Block> blockStructure = BlockHelper.getBlockStructure(block);
        blockStructure.forEach(blockInStructure -> {
            LazyLoadedChunkCache cache = cacheAt(block);
            if (cache.contains(block)) {
                return;
            }
            cache.add(block);
        });
    }

    @Override
    public void releaseBlock(Block block) {
        List<Block> blockStructure = BlockHelper.getBlockStructure(block);
        blockStructure.forEach(blockInStructure -> {
            LazyLoadedChunkCache cache = cacheAt(block);
            if (!cache.contains(blockInStructure)) {
                return;
            }
            cache.remove(block);
        });
    }

    @Override
    public boolean isTracked(Block block) {
        return cacheAt(block).contains(block);
    }

    @Override
    public void moveBlock(Block from, BlockVector delta) {
        LazyLoadedChunkCache cache = cacheAt(from);
        if (!cache.contains(from)) {
            return;
        }
        cache.remove(from);
        Block to = from.getRelative(delta.getBlockX(), delta.getBlockY(), delta.getBlockZ());
        cacheAt(to).add(to);
    }

    public void unloadChunk(Chunk chunk) {
        trackedBlocks.computeIfAbsent(chunk.getWorld().getUID(), ignored -> new ConcurrentHashMap<>())
                .remove(new ChunkPosition(chunk.getX(), chunk.getZ()));
    }

    public TrackedBlockDropEvent newBlockDropDisable(BlockState block) {
        TrackedBlockDropEvent output = new TrackedBlockDropEvent(block);
        dropEventHandler.accept(output);
        return output;
    }

    public TrackedBlockEntitySpawnEvent newEntityDisable(Entity entity) {
        TrackedBlockEntitySpawnEvent output = new TrackedBlockEntitySpawnEvent(entity);
        blockEntitySpawnEventHandler.accept(output);
        return output;
    }

    public NamespacedKey key() {
        return this.pdcKey;
    }

    private LazyLoadedChunkCache cacheAt(Block block) {
        return trackedBlocks.computeIfAbsent(block.getWorld().getUID(), ignored -> new ConcurrentHashMap<>())
                .computeIfAbsent(ChunkPosition.ofBlock(block), ignored -> new LazyLoadedChunkCache(block.getChunk(), pdcKey));
    }
}
