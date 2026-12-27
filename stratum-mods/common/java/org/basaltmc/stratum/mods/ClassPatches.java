package org.basaltmc.stratum.mods;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

/** The changes a loader's game build makes to platform classes, applied to Basalt's. */
public final class ClassPatches {
    private ClassPatches() {}

    public static UnaryOperator<byte[]> edit(Consumer<ClassNode> change) {
        return bytes -> {
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, 0);
            change.accept(node);
            ClassWriter writer = new ClassWriter(0);
            node.accept(writer);
            return writer.toByteArray();
        };
    }

    /** Extension interfaces, whose default methods are what the loader's build adds to a class. */
    public static UnaryOperator<byte[]> implement(List<String> interfaces) {
        return edit(node -> interfaces.stream().filter(name -> !node.interfaces.contains(name))
            .forEach(node.interfaces::add));
    }
}
