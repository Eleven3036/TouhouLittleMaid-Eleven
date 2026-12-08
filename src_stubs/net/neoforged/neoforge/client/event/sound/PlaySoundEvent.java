package net.neoforged.neoforge.client.event.sound;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Nullable;

public class PlaySoundEvent extends Event {
    @Nullable
    private SoundInstance sound;

    public PlaySoundEvent(@Nullable SoundInstance sound) {
        this.sound = sound;
    }

    @Nullable
    public SoundInstance getSound() {
        return sound;
    }

    public void setSound(@Nullable SoundInstance sound) {
        this.sound = sound;
    }
}
