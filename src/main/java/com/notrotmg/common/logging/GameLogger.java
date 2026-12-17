package com.notrotmg.common.logging;

import java.text.SimpleDateFormat;
import java.util.Date;

public final class GameLogger {
    private static final GameLogger instance = new GameLogger();
    SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");
    private boolean enabled = true;

    private GameLogger() {
    }

    public static GameLogger getInstance() {
        return instance;
    }

    public synchronized void log(String message) {
        if (!enabled) {
            return;
        }
        Date date = new Date();
        System.out.println(formatter.format(date) + " " + message);
    }

    public synchronized void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
