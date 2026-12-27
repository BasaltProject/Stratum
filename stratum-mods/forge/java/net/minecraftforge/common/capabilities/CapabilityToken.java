package net.minecraftforge.common.capabilities;

import java.lang.reflect.ParameterizedType;

/** Forge's build rewrites each subclass to name its type; this reads the same name from the generic signature. */
public abstract class CapabilityToken<T> {
    protected CapabilityToken() {}

    protected final String getType() {
        java.lang.reflect.Type type = ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
        java.lang.reflect.Type raw = type instanceof ParameterizedType generic ? generic.getRawType() : type;
        return ((Class<?>) raw).getName().replace('.', '/');
    }

    @Override
    public String toString() {
        return "CapabilityToken[" + getType() + "]";
    }
}
