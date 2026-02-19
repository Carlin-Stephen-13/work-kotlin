package com.focusmode.manager;

/**
 * FocusSessionManager
 * Central source of truth for all Focus Mode session state.
 * Backed by SharedPreferences so state survives process death.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0002\b\f\n\u0002\u0010\u0002\n\u0002\b\u0007\u0018\u0000 ,2\u00020\u0001:\u0001,B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010%\u001a\u00020&J\u000e\u0010\'\u001a\u00020\u000e2\u0006\u0010(\u001a\u00020\u0019J\u001c\u0010)\u001a\u00020&2\u0006\u0010*\u001a\u00020\u00062\f\u0010+\u001a\b\u0012\u0004\u0012\u00020\u00190\u0018R$\u0010\u0007\u001a\u00020\u00062\u0006\u0010\u0005\u001a\u00020\u00068F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b\b\u0010\t\"\u0004\b\n\u0010\u000bR\u000e\u0010\f\u001a\u00020\rX\u0082\u0004\u00a2\u0006\u0002\n\u0000R$\u0010\u000f\u001a\u00020\u000e2\u0006\u0010\u0005\u001a\u00020\u000e8F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b\u000f\u0010\u0010\"\u0004\b\u0011\u0010\u0012R\u0011\u0010\u0013\u001a\u00020\u000e8F\u00a2\u0006\u0006\u001a\u0004\b\u0013\u0010\u0010R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0011\u0010\u0016\u001a\u00020\u00068F\u00a2\u0006\u0006\u001a\u0004\b\u0017\u0010\tR0\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00190\u00182\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00190\u00188F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b\u001b\u0010\u001c\"\u0004\b\u001d\u0010\u001eR$\u0010\u001f\u001a\u00020\u00062\u0006\u0010\u0005\u001a\u00020\u00068F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b \u0010\t\"\u0004\b!\u0010\u000bR$\u0010\"\u001a\u00020\u00062\u0006\u0010\u0005\u001a\u00020\u00068F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b#\u0010\t\"\u0004\b$\u0010\u000b\u00a8\u0006-"}, d2 = {"Lcom/focusmode/manager/FocusSessionManager;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "value", "", "focusSessionDuration", "getFocusSessionDuration", "()J", "setFocusSessionDuration", "(J)V", "gson", "Lcom/google/gson/Gson;", "", "isFocusModeEnabled", "()Z", "setFocusModeEnabled", "(Z)V", "isSessionExpired", "prefs", "Landroid/content/SharedPreferences;", "remainingTimeMs", "getRemainingTimeMs", "", "", "selectedAppPackages", "getSelectedAppPackages", "()Ljava/util/List;", "setSelectedAppPackages", "(Ljava/util/List;)V", "sessionEndTime", "getSessionEndTime", "setSessionEndTime", "sessionStartTime", "getSessionStartTime", "setSessionStartTime", "endSession", "", "isAppBlocked", "packageName", "startSession", "durationMs", "packages", "Companion", "app_debug"})
public final class FocusSessionManager {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS_NAME = "focus_session_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_IS_FOCUS_ENABLED = "isFocusModeEnabled";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_SELECTED_PACKAGES = "selectedAppPackages";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_SESSION_DURATION = "focusSessionDuration";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_SESSION_END_TIME = "sessionEndTime";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_SESSION_START_TIME = "sessionStartTime";
    @kotlin.jvm.Volatile()
    @org.jetbrains.annotations.Nullable()
    private static volatile com.focusmode.manager.FocusSessionManager instance;
    @org.jetbrains.annotations.NotNull()
    private final android.content.SharedPreferences prefs = null;
    @org.jetbrains.annotations.NotNull()
    private final com.google.gson.Gson gson = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.focusmode.manager.FocusSessionManager.Companion Companion = null;
    
    private FocusSessionManager(android.content.Context context) {
        super();
    }
    
    public final boolean isFocusModeEnabled() {
        return false;
    }
    
    public final void setFocusModeEnabled(boolean value) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<java.lang.String> getSelectedAppPackages() {
        return null;
    }
    
    public final void setSelectedAppPackages(@org.jetbrains.annotations.NotNull()
    java.util.List<java.lang.String> value) {
    }
    
    public final long getFocusSessionDuration() {
        return 0L;
    }
    
    public final void setFocusSessionDuration(long value) {
    }
    
    public final long getSessionStartTime() {
        return 0L;
    }
    
    public final void setSessionStartTime(long value) {
    }
    
    public final long getSessionEndTime() {
        return 0L;
    }
    
    public final void setSessionEndTime(long value) {
    }
    
    public final long getRemainingTimeMs() {
        return 0L;
    }
    
    public final boolean isSessionExpired() {
        return false;
    }
    
    public final void startSession(long durationMs, @org.jetbrains.annotations.NotNull()
    java.util.List<java.lang.String> packages) {
    }
    
    public final void endSession() {
    }
    
    public final boolean isAppBlocked(@org.jetbrains.annotations.NotNull()
    java.lang.String packageName) {
        return false;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\f\u001a\u00020\u000b2\u0006\u0010\r\u001a\u00020\u000eR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000f"}, d2 = {"Lcom/focusmode/manager/FocusSessionManager$Companion;", "", "()V", "KEY_IS_FOCUS_ENABLED", "", "KEY_SELECTED_PACKAGES", "KEY_SESSION_DURATION", "KEY_SESSION_END_TIME", "KEY_SESSION_START_TIME", "PREFS_NAME", "instance", "Lcom/focusmode/manager/FocusSessionManager;", "getInstance", "context", "Landroid/content/Context;", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.focusmode.manager.FocusSessionManager getInstance(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
    }
}