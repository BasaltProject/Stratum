// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.slf4j.Logger;
import java.util.Comparator;

public interface ProblemReporter {
    ProblemReporter DISCARDING = new ProblemReporter() {
        @Override
        public ProblemReporter forChild(PathElement path) {
            return this;
        }

        @Override
        public void report(Problem problem) {}
    };

    ProblemReporter forChild(PathElement path);

    void report(Problem problem);

    class Collector implements ProblemReporter {
        public static final PathElement EMPTY_ROOT = () -> "";
        private final Collector parent;
        private final PathElement path;
        private final Map<PathElement, Collector> children = new LinkedHashMap<>();
        private final List<Problem> problems = new ArrayList<>();

        public Collector() {
            this(EMPTY_ROOT);
        }

        public Collector(PathElement root) {
            this.parent = null;
            this.path = root;
        }

        private Collector(Collector parent, PathElement path) {
            this.parent = parent;
            this.path = path;
        }

        @Override
        public synchronized ProblemReporter forChild(PathElement path) {
            return children.computeIfAbsent(path, element -> new Collector(this, element));
        }

        @Override
        public synchronized void report(Problem problem) {
            problems.add(problem);
        }

        public synchronized boolean isEmpty() {
            return problems.isEmpty() && children.values().stream().allMatch(Collector::isEmpty);
        }

        public synchronized boolean hasFatalProblems() {
            return problems.stream().anyMatch(Problem::isFatal)
                || children.values().stream().anyMatch(Collector::hasFatalProblems);
        }

        private String pathString() {
            StringBuilder out = new StringBuilder();
            List<String> parts = new ArrayList<>();
            for (Collector node = this; node != null; node = node.parent) {
                parts.add(0, node.path.get());
            }
            for (String part : parts) {
                out.append(part);
            }
            return out.toString();
        }

        public synchronized void forEach(BiConsumer<String, Problem> output) {
            for (Problem problem : problems) {
                output.accept(pathString(), problem);
            }
            for (Collector child : children.values()) {
                child.forEach(output);
            }
        }

        public String getReport() {
            StringBuilder report = new StringBuilder();
            forEach((path, problem) -> report.append(path).append(": ").append(problem.description()).append('\n'));
            return report.toString();
        }

        public String getTreeReport() {
            return getReport();
        }
            static record Entry(Collector source, Problem problem) {
        }
        static record ProblemTreeNode(PathElement element, List<Problem> problems, Map<PathElement, ProblemTreeNode> children) {
            public ProblemTreeNode(PathElement pathElement) {
                this((PathElement) null, (List) null, (Map) null); throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.util.ProblemReporter.Collector.ProblemTreeNode#<init>");
            }
            public ProblemTreeNode child(PathElement id) {
                throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.util.ProblemReporter.Collector.ProblemTreeNode#child");
            }
            public List<String> getLines() {
                throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.util.ProblemReporter.Collector.ProblemTreeNode#getLines");
            }
        }
        public Collector(boolean onlyErrors) {
            
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.util.ProblemReporter.Collector#<init>");
        }
        public Collector(ProblemReporter.PathElement root, boolean onlyErrors) {
            
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.util.ProblemReporter.Collector#<init>");
        }
        private Collector(ProblemReporter.Collector parent, ProblemReporter.PathElement path, boolean onlyErrors) {
            
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.util.ProblemReporter.Collector#<init>");
        }
        public boolean hasAnyProblems() {
            return false;
        }
        public boolean hasErrors() {
            return false;
        }
}

    record FieldPathElement(String name) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return "." + name;
        }
    }

    record IndexedFieldPathElement(String name, int index) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return "." + name + "[" + index + "]";
        }
    }

    interface PathElement {
        String get();
    }

    interface Problem {
        String description();

        default boolean isFatal() {
            return false;
        }
            Comparator<ProblemReporter.Problem> ERROR_FIRST = null;
        default boolean isError() {
            return false;
        }
        default String descriptionWithLevel() {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.util.ProblemReporter.Problem#descriptionWithLevel");
        }
}

    record RootFieldPathElement(String name) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return name;
        }
    }

    record RootElementPathElement(ResourceKey<?> id) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return "{" + id.identifier() + "@" + id.registry() + "}";
        }
    }

    record IndexedPathElement(int index) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return "[" + index + "]";
        }
    }

    record MapEntryPathElement(String name, String key) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return "." + name + "[" + key + "]";
        }
    }

    record ElementReferencePathElement(ResourceKey<?> id) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return "->{" + id.identifier() + "@" + id.registry() + "}";
        }
    }

    record CollectionReferencePathElement(TagKey<?> id) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return "->#{" + id.location() + "@" + id.registry() + "}";
        }
    }

    class ScopedCollector extends Collector implements AutoCloseable {
        private final Logger logger;

        public ScopedCollector(Logger logger) {
            this.logger = logger;
        }

        public ScopedCollector(PathElement root, Logger logger) {
            super(root);
            this.logger = logger;
        }

        @Override
        public void close() {
            if (!isEmpty()) {
                logger.warn("Encountered problems:\n{}", getReport());
            }
        }
    }
    default void reportWarning(ProblemReporter.Warning warning) {
    }
    default void reportError(ProblemReporter.Error error) {
    }
    interface Error extends ProblemReporter.Problem {
        default boolean isError() {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.util.ProblemReporter.Error#isError");
        }
    }
    interface Warning extends ProblemReporter.Problem {
        default boolean isError() {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.util.ProblemReporter.Warning#isError");
        }
    }
}
