// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.validation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.nio.file.attribute.BasicFileAttributes;

public class DirectoryValidator {
    private final PathMatcher symlinkTargetAllowList;

    public DirectoryValidator(PathMatcher symlinkTargetAllowList) {
        this.symlinkTargetAllowList = symlinkTargetAllowList;
    }

    public void validateSymlink(Path path, List<ForbiddenLinkInfo> issues) throws IOException {
        Path target = Files.readSymbolicLink(path);
        if (!symlinkTargetAllowList.matches(target)) {
            issues.add(new ForbiddenLinkInfo(path, target));
        }
    }

    public List<ForbiddenLinkInfo> validateSymlink(Path path) throws IOException {
        List<ForbiddenLinkInfo> issues = new ArrayList<>();
        validateSymlink(path, issues);
        return issues;
    }

    public List<ForbiddenLinkInfo> validateDirectory(Path directory, boolean allowTopSymlink) throws IOException {
        List<ForbiddenLinkInfo> issues = new ArrayList<>();
        if (Files.isSymbolicLink(directory)) {
            if (!allowTopSymlink) {
                validateSymlink(directory, issues);
                return issues;
            }
            directory = directory.toRealPath();
        }
        validateKnownDirectory(directory, issues);
        return issues;
    }

    public void validateKnownDirectory(Path directory, List<ForbiddenLinkInfo> issues) throws IOException {
        try (Stream<Path> walk = Files.walk(directory)) {
            for (Path entry : (Iterable<Path>) walk::iterator) {
                if (Files.isSymbolicLink(entry)) {
                    validateSymlink(entry, issues);
                }
            }
        }
    }
    public Path validateAndResolveLink(Path path) throws IOException, ContentValidationException {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.validation.DirectoryValidator#validateAndResolveLink");
    }
    public Path validateAndResolveLink(Path path, BasicFileAttributes attributes) throws IOException, ContentValidationException {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.validation.DirectoryValidator#validateAndResolveLink");
    }
    public void validateKnownDirectory(Path directory) throws IOException, ContentValidationException {
    }
}
