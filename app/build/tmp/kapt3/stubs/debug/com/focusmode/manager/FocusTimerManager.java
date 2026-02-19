package com.focusmode.manager;

/**
 * FocusTimerManager
 * Manages the countdown timer for the active focus session.
 * Calls onTick every second and onFinish when time is up.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \f2\u00020\u0001:\u0002\f\rB\u0005\u00a2\u0006\u0002\u0010\u0002J\u0006\u0010\u0005\u001a\u00020\u0006J\u0016\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bR\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2 = {"Lcom/focusmode/manager/FocusTimerManager;", "", "()V", "countDownTimer", "Landroid/os/CountDownTimer;", "cancelTimer", "", "startTimer", "durationMillis", "", "callback", "Lcom/focusmode/manager/FocusTimerManager$TimerCallback;", "Companion", "TimerCallback", "app_debug"})
public final class FocusTimerManager {
    @org.jetbrains.annotations.Nullable()
    private android.os.CountDownTimer countDownTimer;
    @org.jetbrains.annotations.NotNull()
    public static final com.focusmode.manager.FocusTimerManager.Companion Companion = null;
    
    public FocusTimerManager() {
        super();
    }
    
    public final void startTimer(long durationMillis, @org.jetbrains.annotations.NotNull()
    com.focusmode.manager.FocusTimerManager.TimerCallback callback) {
    }
    
    public final void cancelTimer() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006J\u000e\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\t\u00a8\u0006\n"}, d2 = {"Lcom/focusmode/manager/FocusTimerManager$Companion;", "", "()V", "formatTime", "", "millis", "", "minutesToMillis", "minutes", "", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String formatTime(long millis) {
            return null;
        }
        
        public final long minutesToMillis(int minutes) {
            return 0L;
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&J\u0010\u0010\u0004\u001a\u00020\u00032\u0006\u0010\u0005\u001a\u00020\u0006H&\u00a8\u0006\u0007"}, d2 = {"Lcom/focusmode/manager/FocusTimerManager$TimerCallback;", "", "onFinish", "", "onTick", "remainingMillis", "", "app_debug"})
    public static abstract interface TimerCallback {
        
        public abstract void onTick(long remainingMillis);
        
        public abstract void onFinish();
    }
}