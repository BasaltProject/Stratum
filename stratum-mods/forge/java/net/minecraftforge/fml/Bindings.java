package net.minecraftforge.fml;

import java.util.ServiceLoader;
import java.util.function.Supplier;
import net.minecraftforge.fml.config.IConfigEvent;

/** Finds Forge's bindings on the class path; the official class looks in the module layer of Forge's launcher. */
public final class Bindings {
    private static final IBindingsProvider kProvider =
        ServiceLoader.load(IBindingsProvider.class, Bindings.class.getClassLoader()).findFirst()
            .orElseThrow(() -> new IllegalStateException("Could not find bindings provider"));

    private Bindings() {}

    public static Supplier<I18NParser> getMessageParser() {
        return kProvider.getMessageParser();
    }

    public static Supplier<IConfigEvent.ConfigConfig> getConfigConfiguration() {
        return kProvider.getConfigConfiguration();
    }
}
