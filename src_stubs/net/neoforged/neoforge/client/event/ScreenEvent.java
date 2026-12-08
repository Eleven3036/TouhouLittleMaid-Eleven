package net.neoforged.neoforge.client.event;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.bus.api.Event;

public class ScreenEvent extends Event {
    public static class Init extends ScreenEvent {
        public static class Post extends Init {
            private final Screen screen;

            public Post(Screen screen) {
                this.screen = screen;
            }

            public Screen getScreen() {
                return screen;
            }
        }
    }
}
