// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft;
import org.slf4j.Logger;
import java.lang.Thread.UncaughtExceptionHandler;
public class DefaultUncaughtExceptionHandlerWithName implements UncaughtExceptionHandler {
    private final Logger log;
    public DefaultUncaughtExceptionHandlerWithName(Logger logger) {
        this.log = logger;
    }
    public void uncaughtException(Thread t, Throwable e) {
        log.error("Caught previously unhandled exception in {}", t.getName(), e);
    }
}
