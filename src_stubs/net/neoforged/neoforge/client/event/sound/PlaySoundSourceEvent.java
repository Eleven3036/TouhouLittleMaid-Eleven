package net.neoforged.neoforge.client.event.sound;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Nullable;

public class PlaySoundSourceEvent extends Event {
    @Nullable
    private final SoundInstance sound;
    @Nullable
    private final Channel channel;

    public PlaySoundSourceEvent(@Nullable SoundInstance sound, @Nullable Channel channel) {
        this.sound = sound;
        this.channel = channel;
    }

    @Nullable
    public SoundInstance getSound() {
        return sound;
    }

    @Nullable
    public Channel getChannel() {
        return channel;
    }
}
