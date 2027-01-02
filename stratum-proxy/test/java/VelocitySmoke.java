import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import org.slf4j.Logger;

public final class VelocitySmoke {
    private final Logger logger;

    @Inject
    public VelocitySmoke(Logger logger) {
        this.logger = logger;
    }

    @Subscribe
    public void started(ProxyInitializeEvent event) {
        logger.info("velocity plugin runs on {}", System.getProperty("java.vm.name"));
    }
}
