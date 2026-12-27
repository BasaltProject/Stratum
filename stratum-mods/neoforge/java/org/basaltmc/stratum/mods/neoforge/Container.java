package org.basaltmc.stratum.mods.neoforge;

import java.util.List;
import java.util.Map;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.jarcontents.JarContents;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.locating.IModFile;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.basaltmc.stratum.mods.ModInfo;

final class Container extends ModContainer {
    private final IEventBus bus = BusBuilder.builder().markerType(IModBusEvent.class).allowPerPhasePost().build();

    Container(ModInfo mod) {
        super(info(mod));
    }

    @Override
    public IEventBus getEventBus() {
        return bus;
    }

    private static Object contents(ModInfo mod) {
        try {
            return JarContents.ofPath(mod.jar.path());
        } catch (java.io.IOException failure) {
            throw new java.io.UncheckedIOException(failure);
        }
    }

    private static Object modFile(ModInfo mod) {
        return java.lang.reflect.Proxy.newProxyInstance(IModFile.class.getClassLoader(),
            new Class<?>[] {IModFile.class}, (proxy, method, arguments) -> switch (method.getName()) {
                case "getFilePath" -> mod.jar.path();
                case "getContents" -> contents(mod);
                case "getFileName" -> mod.jar.fileName();
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == arguments[0];
                case "toString" -> mod.jar.fileName();
                default -> method.getReturnType() == boolean.class ? Boolean.FALSE : null;
            });
    }

    private static IModInfo info(ModInfo mod) {
        Object[] self = new Object[1];
        Object file = java.lang.reflect.Proxy.newProxyInstance(IModFileInfo.class.getClassLoader(),
            new Class<?>[] {IModFileInfo.class}, (proxy, method, arguments) -> switch (method.getName()) {
                case "getMods" -> List.of((IModInfo) self[0]);
                case "getFile" -> modFile(mod);
                case "getFileProperties" -> Map.of();
                case "versionString" -> mod.version;
                case "moduleName" -> mod.id;
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == arguments[0];
                case "toString" -> mod.jar.fileName();
                default -> method.getReturnType() == boolean.class ? Boolean.FALSE : null;
            });
        self[0] = java.lang.reflect.Proxy.newProxyInstance(IModInfo.class.getClassLoader(),
            new Class<?>[] {IModInfo.class}, (proxy, method, arguments) -> switch (method.getName()) {
                case "getModId", "getNamespace" -> mod.id;
                case "getDisplayName" -> mod.name;
                case "getDescription" -> "";
                case "getVersion" -> new DefaultArtifactVersion(mod.version);
                case "getDependencies", "getForgeFeatures" -> List.of();
                case "getModProperties" -> Map.of();
                case "getUpdateURL", "getModURL", "getLogoFile" -> java.util.Optional.empty();
                case "getOwningFile" -> file;
                case "getLogoBlur" -> false;
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == arguments[0];
                case "toString" -> mod.toString();
                default -> method.getReturnType() == boolean.class ? Boolean.FALSE : null;
            });
        return (IModInfo) self[0];
    }
}
