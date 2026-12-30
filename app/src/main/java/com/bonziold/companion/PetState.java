package com.bonziold.companion;
import android.os.SystemClock;
final class PetState {
    static volatile boolean speaking = false;
    static volatile String action = "walk";
    static volatile long until = 0;
    static void act(String name, long duration) {
        action = name;
        until = duration <= 0 ? Long.MAX_VALUE : SystemClock.uptimeMillis() + duration;
    }
    static String mode() { return SystemClock.uptimeMillis() <= until ? action : "walk"; }
}
