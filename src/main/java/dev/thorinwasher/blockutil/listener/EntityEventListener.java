package dev.thorinwasher.blockutil.listener;

import dev.thorinwasher.blockutil.BlockUtil;
import dev.thorinwasher.blockutil.util.BlockHelper;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Wither;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.BlockVector;

import java.util.List;
import java.util.Map;

public record EntityEventListener(BlockUtil blockUtil) implements Listener {

    private static final List<Map<BlockVector, Material>> IRON_GOLEM = List.of(
            Map.of(
                    new BlockVector(0, 0, 0), Material.IRON_BLOCK,
                    new BlockVector(0, 1, 0), Material.IRON_BLOCK,
                    new BlockVector(1, 1, 0), Material.IRON_BLOCK,
                    new BlockVector(-1, 1, 0), Material.IRON_BLOCK,
                    new BlockVector(0, 2, 0), Material.CARVED_PUMPKIN
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.IRON_BLOCK,
                    new BlockVector(0, 1, 0), Material.IRON_BLOCK,
                    new BlockVector(0, 1, 1), Material.IRON_BLOCK,
                    new BlockVector(0, 1, -1), Material.IRON_BLOCK,
                    new BlockVector(0, 2, 0), Material.CARVED_PUMPKIN
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.IRON_BLOCK,
                    new BlockVector(1, 0, 0), Material.IRON_BLOCK,
                    new BlockVector(1, 0, 1), Material.IRON_BLOCK,
                    new BlockVector(1, 0, -1), Material.IRON_BLOCK,
                    new BlockVector(2, 0, 0), Material.CARVED_PUMPKIN
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.IRON_BLOCK,
                    new BlockVector(-1, 0, 0), Material.IRON_BLOCK,
                    new BlockVector(-1, 0, 1), Material.IRON_BLOCK,
                    new BlockVector(-1, 0, -1), Material.IRON_BLOCK,
                    new BlockVector(-2, 0, 0), Material.CARVED_PUMPKIN
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.IRON_BLOCK,
                    new BlockVector(0, 0, 1), Material.IRON_BLOCK,
                    new BlockVector(1, 0, 1), Material.IRON_BLOCK,
                    new BlockVector(-1, 0, 1), Material.IRON_BLOCK,
                    new BlockVector(0, 0, 2), Material.CARVED_PUMPKIN
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.IRON_BLOCK,
                    new BlockVector(0, 0, -1), Material.IRON_BLOCK,
                    new BlockVector(1, 0, -1), Material.IRON_BLOCK,
                    new BlockVector(-1, 0, -1), Material.IRON_BLOCK,
                    new BlockVector(0, 0, -2), Material.CARVED_PUMPKIN
            )
    );

    private static final List<Map<BlockVector, Material>> SNOW_GOLEM = List.of(
            Map.of(
                    new BlockVector(0, 0, 0), Material.SNOW_BLOCK,
                    new BlockVector(0, 1, 0), Material.SNOW_BLOCK,
                    new BlockVector(0, 2, 0), Material.CARVED_PUMPKIN
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.SNOW_BLOCK,
                    new BlockVector(1, 0, 0), Material.SNOW_BLOCK,
                    new BlockVector(2, 0, 0), Material.CARVED_PUMPKIN
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.SNOW_BLOCK,
                    new BlockVector(-1, 0, 0), Material.SNOW_BLOCK,
                    new BlockVector(-2, 0, 0), Material.CARVED_PUMPKIN
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.SNOW_BLOCK,
                    new BlockVector(0, 0, 1), Material.SNOW_BLOCK,
                    new BlockVector(0, 0, 2), Material.CARVED_PUMPKIN
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.SNOW_BLOCK,
                    new BlockVector(0, 0, -1), Material.SNOW_BLOCK,
                    new BlockVector(0, 0, -2), Material.CARVED_PUMPKIN
            )
    );

    private static final List<Map<BlockVector, Material>> WITHER = List.of(
            Map.of(
                    new BlockVector(0, 0, 0), Material.SOUL_SAND,
                    new BlockVector(0, 1, 0), Material.SOUL_SAND,
                    new BlockVector(1, 1, 0), Material.SOUL_SAND,
                    new BlockVector(-1, 1, 0), Material.SOUL_SAND,
                    new BlockVector(1, 2, 0), Material.WITHER_SKELETON_SKULL,
                    new BlockVector(0, 2, 0), Material.WITHER_SKELETON_SKULL,
                    new BlockVector(-1, 2, 0), Material.WITHER_SKELETON_SKULL
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.SOUL_SAND,
                    new BlockVector(0, 1, 0), Material.SOUL_SAND,
                    new BlockVector(0, 1, 1), Material.SOUL_SAND,
                    new BlockVector(0, 1, -1), Material.SOUL_SAND,
                    new BlockVector(0, 2, 1), Material.WITHER_SKELETON_SKULL,
                    new BlockVector(0, 2, 0), Material.WITHER_SKELETON_SKULL,
                    new BlockVector(0, 2, -1), Material.WITHER_SKELETON_SKULL
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.SOUL_SAND,
                    new BlockVector(1, 0, 0), Material.SOUL_SAND,
                    new BlockVector(1, 0, 1), Material.SOUL_SAND,
                    new BlockVector(1, 0, -1), Material.SOUL_SAND,
                    new BlockVector(2, 0, 1), Material.WITHER_SKELETON_WALL_SKULL,
                    new BlockVector(2, 0, 0), Material.WITHER_SKELETON_WALL_SKULL,
                    new BlockVector(2, 0, -1), Material.WITHER_SKELETON_WALL_SKULL
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.SOUL_SAND,
                    new BlockVector(-1, 0, 0), Material.SOUL_SAND,
                    new BlockVector(-1, 0, 1), Material.SOUL_SAND,
                    new BlockVector(-1, 0, -1), Material.SOUL_SAND,
                    new BlockVector(-2, 0, 1), Material.WITHER_SKELETON_WALL_SKULL,
                    new BlockVector(-2, 0, 0), Material.WITHER_SKELETON_WALL_SKULL,
                    new BlockVector(-2, 0, -1), Material.WITHER_SKELETON_WALL_SKULL
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.SOUL_SAND,
                    new BlockVector(0, 0, 1), Material.SOUL_SAND,
                    new BlockVector(1, 0, 1), Material.SOUL_SAND,
                    new BlockVector(-1, 0, 1), Material.SOUL_SAND,
                    new BlockVector(1, 0, 2), Material.WITHER_SKELETON_WALL_SKULL,
                    new BlockVector(0, 0, 2), Material.WITHER_SKELETON_WALL_SKULL,
                    new BlockVector(-1, 0, 2), Material.WITHER_SKELETON_WALL_SKULL
            ),
            Map.of(
                    new BlockVector(0, 0, 0), Material.SOUL_SAND,
                    new BlockVector(0, 0, -1), Material.SOUL_SAND,
                    new BlockVector(1, 0, -1), Material.SOUL_SAND,
                    new BlockVector(-1, 0, -1), Material.SOUL_SAND,
                    new BlockVector(1, 0, -2), Material.WITHER_SKELETON_WALL_SKULL,
                    new BlockVector(0, 0, -2), Material.WITHER_SKELETON_WALL_SKULL,
                    new BlockVector(-1, 0, -2), Material.WITHER_SKELETON_WALL_SKULL
            )
    );


    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    void onMonsterSpawn(CreatureSpawnEvent event) {
        Block baseBlock = event.getLocation().getBlock();
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.BUILD_SNOWMAN
                && checkMob(baseBlock, SNOW_GOLEM)
                && blockUtil.newEntityDisable(event.getEntity()).spawnDisabled()
        ) {
            event.setCancelled(true);
        }
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.BUILD_IRONGOLEM
                && checkMob(baseBlock, IRON_GOLEM)
                && blockUtil.newEntityDisable(event.getEntity()).spawnDisabled()
        ) {
            event.setCancelled(true);
        }
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.BUILD_WITHER
                && checkMob(baseBlock, WITHER)
                && blockUtil.newEntityDisable(event.getEntity()).spawnDisabled()
        ) {
            event.setCancelled(true);
        }
    }

    private boolean checkMob(Block baseBlock, List<Map<BlockVector, Material>> builtMob) {
        for (Map<BlockVector, Material> variant : builtMob) {
            boolean tracked = false;
            boolean noMatch = false;
            for (Map.Entry<BlockVector, Material> entry : variant.entrySet()) {
                Block relative = baseBlock.getRelative(entry.getKey().getBlockX(), entry.getKey().getBlockY(), entry.getKey().getBlockZ());
                if (!entry.getValue().equals(relative.getType())) {
                    noMatch = true;
                    break;
                }
                if (blockUtil.isTracked(relative)) {
                    tracked = true;
                }
            }
            if (!noMatch && tracked) {
                return true;
            }
        }
        return false;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (event.getEntity() instanceof FallingBlock fallingBlock) {
            if (event.getBlock().getType().isAir()) {
                if (event.getEntity().getPersistentDataContainer().has(blockUtil.key())) {
                    blockUtil.trackBlock(event.getBlock());
                }
            } else if (blockUtil.isTracked(event.getBlock())) {
                event.getEntity().getPersistentDataContainer().set(blockUtil.key(), PersistentDataType.BOOLEAN, true);
                fallingBlock.setDropItem(false);
                blockUtil.releaseBlock(event.getBlock());
            }
            return;
        }
        if (event.getEntity() instanceof Wither) {
            if (blockUtil.isTracked(event.getBlock())) {
                BlockHelper.breakBlock(event.getBlock(), blockUtil);
            }
        }
        if (event.getBlock().getType() == Material.FARMLAND) {
            Block up = event.getBlock().getRelative(BlockFace.UP);
            if (blockUtil.isTracked(up)) {
                event.setCancelled(true);
                BlockHelper.breakBlock(up, blockUtil);
                event.getBlock().setBlockData(event.getBlockData());
            }
        }
    }
}
