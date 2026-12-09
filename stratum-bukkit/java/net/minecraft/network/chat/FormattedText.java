// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.network.chat;

import java.util.List;
import java.util.Optional;
import net.minecraft.util.Unit;

public interface FormattedText {
    Optional<Unit> STOP_ITERATION = Optional.of(Unit.INSTANCE);
    FormattedText EMPTY = new FormattedText() {
        @Override
        public <T> Optional<T> visit(ContentConsumer<T> output) {
            return Optional.empty();
        }

        @Override
        public <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle) {
            return Optional.empty();
        }
    };

    <T> Optional<T> visit(ContentConsumer<T> output);

    <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle);

    static FormattedText of(String text) {
        return new FormattedText() {
            @Override
            public <T> Optional<T> visit(ContentConsumer<T> output) {
                return output.accept(text);
            }

            @Override
            public <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle) {
                return output.accept(parentStyle, text);
            }
        };
    }

    static FormattedText of(String text, Style style) {
        return new FormattedText() {
            @Override
            public <T> Optional<T> visit(ContentConsumer<T> output) {
                return output.accept(text);
            }

            @Override
            public <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle) {
                return output.accept(style.applyTo(parentStyle), text);
            }
        };
    }

    static FormattedText composite(FormattedText... parts) {
        return composite(List.of(parts));
    }

    static FormattedText composite(List<? extends FormattedText> parts) {
        return new FormattedText() {
            @Override
            public <T> Optional<T> visit(ContentConsumer<T> output) {
                for (FormattedText part : parts) {
                    Optional<T> result = part.visit(output);
                    if (result.isPresent()) {
                        return result;
                    }
                }
                return Optional.empty();
            }

            @Override
            public <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle) {
                for (FormattedText part : parts) {
                    Optional<T> result = part.visit(output, parentStyle);
                    if (result.isPresent()) {
                        return result;
                    }
                }
                return Optional.empty();
            }
        };
    }

    default String getString() {
        StringBuilder builder = new StringBuilder();
        visit(content -> {
            builder.append(content);
            return Optional.empty();
        });
        return builder.toString();
    }

    interface ContentConsumer<T> {
        Optional<T> accept(String contents);
            default FormattedText.ContentConsumer<T> bounded(int limit, T terminator) {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.network.chat.FormattedText.ContentConsumer#bounded");
        }
}

    interface StyledContentConsumer<T> {
        Optional<T> accept(Style style, String contents);
            default FormattedText.StyledContentConsumer<T> bounded(int limit, T terminator) {
            throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.network.chat.FormattedText.StyledContentConsumer#bounded");
        }
}
    int DEFAULT_MAX_ITERATION = 0;
    default <T> Optional<T> visitUnbounded(FormattedText.ContentConsumer<T> output) {
        return java.util.Optional.empty();
    }
    default <T> Optional<T> visitUnbounded(FormattedText.StyledContentConsumer<T> output, Style parentStyle) {
        return java.util.Optional.empty();
    }
    default <T> Optional<T> visit(FormattedText.ContentConsumer<T> output, T terminator) {
        return java.util.Optional.empty();
    }
    default void visitWithoutResult(FormattedText.ContentConsumer<Unit> ouput) {
    }
    default <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> output, T terminator, Style parentStyle) {
        return java.util.Optional.empty();
    }
    default void visitWithoutResult(FormattedText.StyledContentConsumer<Unit> ouput, Style parentStyle) {
    }
    default String getString(int limit) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.network.chat.FormattedText#getString");
    }
}
