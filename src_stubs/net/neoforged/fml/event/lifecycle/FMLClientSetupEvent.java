package net.neoforged.fml.event.lifecycle;

import java.util.ArrayList;
import java.util.List;
import net.neoforged.bus.api.Event;

public class FMLClientSetupEvent extends Event {
    private final List<Runnable> tasks = new ArrayList<>();

    public void enqueueWork(Runnable runnable) {
        tasks.add(runnable);
        runnable.run();
    }
}
