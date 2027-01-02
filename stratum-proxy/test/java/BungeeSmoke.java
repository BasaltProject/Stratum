import net.md_5.bungee.api.plugin.Plugin;

public final class BungeeSmoke extends Plugin {
    @Override
    public void onEnable() {
        getLogger().info("bungee plugin runs on " + System.getProperty("java.vm.name"));
    }
}
