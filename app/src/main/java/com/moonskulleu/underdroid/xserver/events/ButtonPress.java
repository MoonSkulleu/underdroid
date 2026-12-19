package com.moonskulleu.underdroid.xserver.events;

import com.moonskulleu.underdroid.core.Bitmask;
import com.moonskulleu.underdroid.xserver.Window;

public class ButtonPress extends InputDeviceEvent {
    public ButtonPress(byte detail, Window root, Window event, Window child, short rootX, short rootY, short eventX, short eventY, Bitmask state) {
        super(4, detail, root, event, child, rootX, rootY, eventX, eventY, state);
    }
}
