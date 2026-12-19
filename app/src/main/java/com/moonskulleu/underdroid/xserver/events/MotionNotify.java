package com.moonskulleu.underdroid.xserver.events;

import com.moonskulleu.underdroid.core.Bitmask;
import com.moonskulleu.underdroid.xserver.Window;

public class MotionNotify extends InputDeviceEvent {
    public MotionNotify(boolean detail, Window root, Window event, Window child, short rootX, short rootY, short eventX, short eventY, Bitmask state) {
        super(6, (byte)(detail ? 1 : 0), root, event, child, rootX, rootY, eventX, eventY, state);
    }
}
