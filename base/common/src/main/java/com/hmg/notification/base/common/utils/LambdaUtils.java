package com.hmg.notification.base.common.utils;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.apache.commons.lang3.function.TriFunction;

public class LambdaUtils {

  public static <T1, T2> Consumer<LambdaTuple2<T1, T2>> consume(
      final BiConsumer<T1, T2> tupleConsume) {
    return (LambdaTuple2<T1, T2> tuple) -> tupleConsume.accept(tuple.elem1, tuple.elem2);
  }

  public static <T1, T2> Predicate<LambdaTuple2<T1, T2>> predicate(
      final BiFunction<T1, T2, Boolean> tupleFunction) {
    return (LambdaTuple2<T1, T2> tuple) -> tupleFunction.apply(tuple.elem1, tuple.elem2);
  }

  public static <T1, T2, R> Function<LambdaTuple2<T1, T2>, R> function(
      final BiFunction<T1, T2, R> tupleFunction) {
    return (LambdaTuple2<T1, T2> tuple) -> tupleFunction.apply(tuple.elem1, tuple.elem2);
  }

  public static <T1, T2, T3, R> Function<LambdaTuple3<T1, T2, T3>, R> function(
      final TriFunction<T1, T2, T3, R> tupleFunction) {
    return (LambdaTuple3<T1, T2, T3> tuple) ->
        tupleFunction.apply(tuple.elem1, tuple.elem2, tuple.elem3);
  }

  public static <K, V> LambdaTuple2<K, V> tuples(final Map.Entry<K, V> mapEntry) {
    return tuples(mapEntry.getKey(), mapEntry.getValue());
  }

  public static <T1, T2> LambdaTuple2<T1, T2> tuples(final T1 elem1, final T2 elem2) {
    return new LambdaTuple2<>(elem1, elem2);
  }

  public static <T1, T2, T3> LambdaTuple3<T1, T2, T3> tuples(
      final T1 elem1, final T2 elem2, final T3 elem3) {
    return new LambdaTuple3<>(elem1, elem2, elem3);
  }

  public static <K, V> Collector<LambdaTuple2<K, V>, ?, Map<K, V>> toMap() {
    return Collectors.toMap(LambdaTuple2::elem1, LambdaTuple2::elem2);
  }

  public static <K, V, RV> Collector<LambdaTuple2<K, V>, ?, Map<K, RV>> toMap(final Function<V, RV> valueFunction) {
    return Collectors.toMap(LambdaTuple2::elem1, tuple -> valueFunction.apply(tuple.elem2));
  }

  public record LambdaTuple2<T1, T2>(T1 elem1, T2 elem2) {

  }

  public record LambdaTuple3<T1, T2, T3>(T1 elem1, T2 elem2, T3 elem3) {

  }
}
