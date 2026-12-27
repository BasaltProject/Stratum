package org.basaltmc.stratum.mods.fabric;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;

/** Entrypoints by key, each created once when first asked for. */
public final class Entrypoints {
    private final Map<String, List<Declared>> byKey = new HashMap<>();
    private final Map<String, LanguageAdapter> adapters = new HashMap<>();

    public Entrypoints() {
        adapters.put("default", new Plain());
    }

    void add(ModContainer mod, String key, String adapter, String value) {
        byKey.computeIfAbsent(key, ignored -> new ArrayList<>()).add(new Declared(mod, adapter, value));
    }

    void adapter(String name, String type) throws ReflectiveOperationException {
        adapters.put(name, (LanguageAdapter) Class.forName(type, true, ClassLoader.getSystemClassLoader())
            .getDeclaredConstructor().newInstance());
    }

    @SuppressWarnings("unchecked")
    public <T> List<EntrypointContainer<T>> get(String key, Class<T> type) {
        List<EntrypointContainer<T>> result = new ArrayList<>();
        for (Declared declared : byKey.getOrDefault(key, List.of())) {
            result.add(new EntrypointContainer<T>() {
                @Override
                public T getEntrypoint() {
                    return (T) declared.instance(type);
                }

                @Override
                public ModContainer getProvider() {
                    return declared.mod;
                }

                @Override
                public String getDefinition() {
                    return declared.value;
                }
            });
        }
        return result;
    }

    private final class Declared {
        private final ModContainer mod;
        private final String adapter;
        private final String value;
        private final Map<Class<?>, Object> made = new HashMap<>();

        private Declared(ModContainer mod, String adapter, String value) {
            this.mod = mod;
            this.adapter = adapter;
            this.value = value;
        }

        private synchronized Object instance(Class<?> type) {
            Object existing = made.get(type);
            if (existing != null) {
                return existing;
            }
            LanguageAdapter language = adapters.get(adapter);
            if (language == null) {
                throw new IllegalStateException(value + " needs the language adapter " + adapter + ", which is missing");
            }
            try {
                Object created = language.create(mod, value, type);
                made.put(type, created);
                return created;
            } catch (LanguageAdapterException failure) {
                throw new IllegalStateException("Could not create " + value, failure);
            }
        }
    }

    /** {@code a.B}, {@code a.B::field} or {@code a.B::method}, as the official default adapter reads them. */
    private static final class Plain implements LanguageAdapter {
        @Override
        public <T> T create(ModContainer mod, String value, Class<T> type) throws LanguageAdapterException {
            int split = value.indexOf("::");
            String owner = split < 0 ? value : value.substring(0, split);
            try {
                Class<?> found = Class.forName(owner, true, ClassLoader.getSystemClassLoader());
                if (split < 0) {
                    var constructor = found.getDeclaredConstructor();
                    constructor.setAccessible(true);
                    return type.cast(constructor.newInstance());
                }
                String member = value.substring(split + 2);
                for (Field field : found.getDeclaredFields()) {
                    if (field.getName().equals(member) && Modifier.isStatic(field.getModifiers())) {
                        field.setAccessible(true);
                        return type.cast(field.get(null));
                    }
                }
                for (Method method : found.getDeclaredMethods()) {
                    if (method.getName().equals(member)) {
                        return type.cast(forwarding(found, method, type));
                    }
                }
                throw new LanguageAdapterException("No member " + member + " in " + owner);
            } catch (ReflectiveOperationException failure) {
                throw new LanguageAdapterException(failure);
            }
        }

        private static Object forwarding(Class<?> owner, Method target, Class<?> type)
            throws ReflectiveOperationException {
            Object instance = null;
            if (!Modifier.isStatic(target.getModifiers())) {
                var constructor = owner.getDeclaredConstructor();
                constructor.setAccessible(true);
                instance = constructor.newInstance();
            }
            Object receiver = instance;
            target.setAccessible(true);
            return java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (proxy, method, arguments) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return switch (method.getName()) {
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == arguments[0];
                            default -> owner.getName() + "::" + target.getName();
                        };
                    }
                    try {
                        return target.invoke(receiver, arguments);
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
        }
    }
}
