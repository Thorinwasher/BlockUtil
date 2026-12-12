package dev.thorinwasher.blockutil.listener;

import dev.thorinwasher.blockutil.BlockUtil;
import dev.thorinwasher.blockutil.api.event.TrackedBlockDropEvent;
import dev.thorinwasher.blockutil.util.BlockHelper;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.util.BlockVector;

import java.util.List;

public class BlockEventListener implements Listener {

    private final BlockUtil api;

    public BlockEventListener(BlockUtil api) {
        this.api = api;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    void onBlockDropItem(BlockDropItemEvent event) {
        if (!api.isTracked(event.getBlock())) {
            return;
        }
        TrackedBlockDropEvent trackedBlockDropEvent = api.newBlockDropDisable(event.getBlockState());
        if (trackedBlockDropEvent.disableDrops()) {
            List<Item> items = event.getItems();
            items.clear();
            Location location = event.getBlock().getLocation().toCenterLocation();
            trackedBlockDropEvent.getDropOverride()
                    .stream()
                    .map(itemStack -> {
                        Item item = event.getBlock().getWorld().createEntity(location, Item.class);
                        item.setItemStack(itemStack);
                        return item;
                    })
                    .forEach(items::add);
        }
        api.releaseBlock(event.getBlock());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    void onBlockBreak(BlockBreakEvent event) {
        if (event.isDropItems()) {
            return; // Handled in this#onBlockDropItem
        }
        api.releaseBlock(event.getBlock());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    void onBlockBurn(BlockBurnEvent event) {
        api.releaseBlock(event.getBlock());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    void onBlockFade(BlockFadeEvent event) {
        api.releaseBlock(event.getBlock());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    void onBlockForm(BlockFormEvent event) {
        api.releaseBlock(event.getBlock());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    void onBlockFromTo(BlockFromToEvent event) {
        if (event.getBlock().getType() == Material.DRAGON_EGG) {
            BlockVector delta = event.getToBlock().getLocation().subtract(event.getBlock().getLocation()).toVector().toBlockVector();
            api.moveBlock(event.getBlock(), delta);
            return;
        }
        if (api.isTracked(event.getToBlock())) {
            event.setCancelled(true);
            BlockHelper.breakBlock(event.getToBlock(), api);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    void onLeavesDecay(LeavesDecayEvent event) {
        if (api.isTracked(event.getBlock())) {
            event.setCancelled(true);
            BlockHelper.breakBlock(event.getBlock(), api);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    void onBlockPhysicsEvent(BlockPhysicsEvent event) {
        Block block = event.getBlock();
        if (block.getType().isAir()) {
            return;
        }
        if (block.getBlockData().isSupported(block) || !api.isTracked(block)) {
            return;
        }
        TrackedBlockDropEvent disableDropEvent = api.newBlockDropDisable(event.getBlock().getState());
        if (!disableDropEvent.disableDrops()) {
            return;
        }
        event.setCancelled(true);
        World world = block.getWorld();
        Location location = block.getLocation().toCenterLocation();
        disableDropEvent.getDropOverride().stream()
                .forEach(itemStack -> world.dropItemNaturally(location, itemStack));
        BlockHelper.breakBlock(block, api);
    }
}
