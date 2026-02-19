package com.focusmode.manager;

/**
 * UsageMonitor
 * Uses UsageStatsManager to determine the currently active foreground app.
 * Requires PACKAGE_USAGE_STATS permission (granted via Settings).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\b\u0010\u000b\u001a\u0004\u0018\u00010\fJ\u0006\u0010\r\u001a\u00020\u000eR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u0005\u001a\u00020\u00068BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\t\u0010\n\u001a\u0004\b\u0007\u0010\b\u00a8\u0006\u000f"}, d2 = {"Lcom/focusmode/manager/UsageMonitor;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "usageStatsManager", "Landroid/app/usage/UsageStatsManager;", "getUsageStatsManager", "()Landroid/app/usage/UsageStatsManager;", "usageStatsManager$delegate", "Lkotlin/Lazy;", "getForegroundApp", "", "hasUsageStatsPermission", "", "app_debug"})
public final class UsageMonitor {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy usageStatsManager$delegate = null;
    
    public UsageMonitor(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    private final android.app.usage.UsageStatsManager getUsageStatsManager() {
        return null;
    }
    
    /**
     * Returns the package name of the app currently in the foreground,
     * or null if it cannot be determined.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getForegroundApp() {
        return null;
    }
    
    /**
     * Checks if the PACKAGE_USAGE_STATS permission has been granted.
     */
    public final boolean hasUsageStatsPermission() {
        return false;
    }
}