package org.basaltmc.stratum.mods;

import org.basaltmc.stratum.bukkit.Natives;

public final class ModLog {
    private ModLog() {}

    public static void info(String message) {
        Natives.log(1, "Mods", message);
    }

    public static void warn(String message) {
        Natives.log(2, "Mods", message);
    }

    public static void error(String message, Throwable failure) {
        java.io.StringWriter trace = new java.io.StringWriter();
        if (failure != null) {
            failure.printStackTrace(new java.io.PrintWriter(trace));
        }
        Natives.log(3, "Mods", failure == null ? message : message + "\n" + trace);
    }
}
