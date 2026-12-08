package net.neoforged.bus.api;

public abstract class Event implements ICancellableEvent {
    private boolean canceled;

    @Override
    public boolean isCanceled() {
        return canceled;
    }

    @Override
    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }
}
