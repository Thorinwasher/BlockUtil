package dev.thorinwasher.blockutil.api.event;

import org.bukkit.block.BlockState;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

public class BlockTrackExposedEvent {

    private final BlockState block;
    private boolean disableDrops = false;
    private List<ItemStack> dropOverride = List.of();

    @ApiStatus.Internal
    public BlockTrackExposedEvent(BlockState block) {
        this.block = block;
    }

    public BlockState getBlock() {
        return block;
    }

    public List<ItemStack> getDropOverride() {
        return dropOverride;
    }

    public boolean disableDrops() {
        return disableDrops;
    }

    public void setDropOverride(List<ItemStack> dropOverride) {
        this.dropOverride = dropOverride;
    }

    public void setDisableDrops(boolean disableDrops) {
        this.disableDrops = disableDrops;
    }
}
