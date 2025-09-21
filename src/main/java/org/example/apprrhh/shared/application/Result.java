package org.example.apprrhh.shared.application;

import java.util.Objects;
import java.util.function.Function;

public sealed interface Result<T> permits Result.Ok, Result.Err {
    record Ok<T>(T value) implements Result<T> {}
    record Err<T>(String message) implements Result<T> {}

    default <U> U fold(Function<String,U> onErr, Function<T,U> onOk) {
        return this instanceof Err<T> e ? onErr.apply(e.message())
                : onOk.apply(((Ok<T>) this).value());
    }

    static <T> Result<T> ok(T v){ return new Ok<>(Objects.requireNonNull(v)); }
    static <T> Result<T> err(String m){ return new Err<>(Objects.requireNonNull(m)); }
}
