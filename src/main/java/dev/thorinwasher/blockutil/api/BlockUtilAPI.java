package dev.thorinwasher.blockutil.api;

import com.google.common.base.Preconditions;
import dev.thorinwasher.blockutil.BlockUtil;
import dev.thorinwasher.blockutil.api.event.BlockTrackExposedEvent;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BlockVector;

import java.util.function.Consumer;

/**
 * Track blocks. Folia is supported, just make sure you're using the right thread for each operation, is it uses PDC to store
 * the data.
 */
public interface BlockUtilAPI {


    /**
     * Track this block, make it so that no items can be generated from breaking this block.
     *
     * @param block <p>The block to track</p>
     */
    void trackBlock(Block block);

    /**
     * Free this block, make it so that items can be generated from breaking this block.
     *
     * @param block <p>The block to free</p>
     */
    void releaseBlock(Block block);

    /**
     * Check whether the block can drop items, i.e. if it has been tracked
     *
     * @param block <p>The block to check</p>
     * @return <p>True if the block is tracked</p>
     */
    boolean isTracked(Block block);

    /**
     * Move all tracking of a block to a new location.
     *
     * @param from  <p>Original location</p>
     * @param delta <p>The difference the new location and original location</p>
     */
    void moveBlock(Block from, BlockVector delta);

    static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for block util api
     */
    class Builder {


        private String pdcIdentifier = null;
        private Consumer<BlockTrackExposedEvent> dropEventHandler = itemStack -> {
        };
        private Plugin owner = null;

        public Builder withPdcIdentifier(String pdcIdentifier) {
            this.pdcIdentifier = pdcIdentifier;
            return this;
        }

        /**
         * How block drops should be handled
         *
         * @param dropEventHandler A handler for block drop events
         * @return This builder
         */
        public Builder withDropEventHandler(Consumer<BlockTrackExposedEvent> dropEventHandler) {
            Preconditions.checkNotNull(dropEventHandler);
            this.dropEventHandler = dropEventHandler;
            return this;
        }

        /**
         * Register the owning plugin for this. This is required.
         *
         * @param owner Owning plugin
         * @return This builder
         */
        public Builder withPluginOwner(Plugin owner) {
            this.owner = owner;
            return this;
        }

        /**
         * Build a block util API instance
         *
         * @return A new block util api instance
         */
        public BlockUtilAPI build() {
            Preconditions.checkArgument(owner != null, "expected a plugin owner for block util");
            Preconditions.checkArgument(pdcIdentifier != null, "expected an pdc identifier");
            Preconditions.checkArgument(Key.parseableValue(pdcIdentifier), "expected a key value of pattern [a-z0-9_\\-./]+");
            BlockUtil built = new BlockUtil(NamespacedKey.fromString("blockutil/" + pdcIdentifier, owner), dropEventHandler);
            built.registerListeners(owner);
            return built;
        }
    }


}
