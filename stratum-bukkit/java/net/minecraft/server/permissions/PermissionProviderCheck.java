// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.server.permissions;

import java.util.function.Predicate;

public record PermissionProviderCheck<T extends PermissionSetSupplier>(PermissionCheck test) implements Predicate<T> {
    @Override
    public boolean test(T t) {
        return test.check(t.permissions());
    }
    public static final PermissionProviderCheck<?> ALWAYS_PASS =
        new PermissionProviderCheck<>(PermissionCheck.AlwaysPass.INSTANCE);

    @SuppressWarnings("unchecked")
    public <S extends PermissionSetSupplier> PermissionProviderCheck<S> cast() {
        return (PermissionProviderCheck<S>) this;
    }
}
