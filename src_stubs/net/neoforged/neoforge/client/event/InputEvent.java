package net.neoforged.neoforge.client.event;

import net.minecraft.client.input.KeyEvent;
import net.neoforged.bus.api.Event;

public class InputEvent extends Event {
    public static class Key extends InputEvent {
        private final int action;
        private final KeyEvent keyEvent;

        public Key(int action, KeyEvent keyEvent) {
            this.action = action;
            this.keyEvent = keyEvent;
        }

        public int getAction() {
            return action;
        }

        public KeyEvent getKeyEvent() {
            return keyEvent;
        }
    }
}
