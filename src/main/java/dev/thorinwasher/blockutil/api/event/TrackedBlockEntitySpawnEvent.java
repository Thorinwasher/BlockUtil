package dev.thorinwasher.blockutil.api.event;

import org.bukkit.entity.Entity;

public class TrackedBlockEntitySpawnEvent {
    private boolean spawnDisabled = false;
    private final Entity entity;

    public TrackedBlockEntitySpawnEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity entity() {
        return this.entity;
    }

    public boolean spawnDisabled() {
        return spawnDisabled;
    }

    public void setSpawnDisabled(boolean disabled) {
        this.spawnDisabled = disabled;
    }
}
