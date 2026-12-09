// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.server.permissions;

import java.util.function.Predicate;

public record PermissionProviderCheck<T extends PermissionSetSupplier>(PermissionCheck test) implements Predicate<T> {
    @Override
    public boolean test(T t) {
        return test.check(t.permissions());
    }
    public static final PermissionProviderCheck<?> ALWAYS_PASS = null;
    public <S extends PermissionSetSupplier> PermissionProviderCheck<S> cast() {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.server.permissions.PermissionProviderCheck#cast");
    }
}
