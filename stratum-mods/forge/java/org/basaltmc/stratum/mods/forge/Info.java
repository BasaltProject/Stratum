package org.basaltmc.stratum.mods.forge;

import java.util.List;
import java.util.Map;
import net.minecraftforge.forgespi.language.IConfigurable;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.language.IModInfo;
import net.minecraftforge.forgespi.locating.IModFile;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.basaltmc.stratum.mods.ModInfo;

final class Info {
    private Info() {}

    private static Object modFile(ModInfo mod) {
        return java.lang.reflect.Proxy.newProxyInstance(IModFile.class.getClassLoader(),
            new Class<?>[] {IModFile.class}, (proxy, method, arguments) -> switch (method.getName()) {
                case "findResource" -> resource(mod, (String[]) arguments[0]);
                case "getFilePath" -> mod.jar.path();
                case "getFileName" -> mod.jar.fileName();
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == arguments[0];
                case "toString" -> mod.jar.fileName();
                default -> method.getReturnType() == boolean.class ? Boolean.FALSE : null;
            });
    }

    private static java.nio.file.Path resource(ModInfo mod, String[] parts) {
        try {
            java.net.URI jar = java.net.URI.create("jar:" + mod.jar.path().toUri());
            java.nio.file.FileSystem files;
            try {
                files = java.nio.file.FileSystems.newFileSystem(jar, Map.of());
            } catch (java.nio.file.FileSystemAlreadyExistsException open) {
                files = java.nio.file.FileSystems.getFileSystem(jar);
            }
            return files.getPath("/", parts);
        } catch (java.io.IOException failure) {
            throw new java.io.UncheckedIOException(failure);
        }
    }

    static IModInfo of(ModInfo mod) {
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
        Object config = java.lang.reflect.Proxy.newProxyInstance(IConfigurable.class.getClassLoader(),
            new Class<?>[] {IConfigurable.class}, (proxy, method, arguments) -> switch (method.getName()) {
                case "getConfigElement" -> java.util.Optional.empty();
                case "getConfigList" -> List.of();
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == arguments[0];
                case "toString" -> mod.id;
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
                case "getConfig" -> config;
                case "getLogoBlur" -> false;
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == arguments[0];
                case "toString" -> mod.toString();
                default -> method.getReturnType() == boolean.class ? Boolean.FALSE : null;
            });
        return (IModInfo) self[0];
    }
}
