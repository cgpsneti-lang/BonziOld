package com.bonziold.companion;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class PowerMenuService extends AccessibilityService {
    private static volatile PowerMenuService instance;
    @Override protected void onServiceConnected() { instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { /* No event is examined or stored. */ }
    @Override public void onInterrupt() {}
    @Override public boolean onUnbind(android.content.Intent intent) { instance = null; return super.onUnbind(intent); }
    @Override public void onDestroy() { instance = null; super.onDestroy(); }
    public static boolean available() { return instance != null; }
    public static boolean openMenu() {
        PowerMenuService service = instance;
        return service != null && service.performGlobalAction(GLOBAL_ACTION_POWER_DIALOG);
    }
}
