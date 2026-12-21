package com.hmg.notification.infra.datasource.rdbms.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.springframework.data.jpa.domain.Specification;

public final class SpecBuilder {

  private SpecBuilder() {}

  public static <T> Builder<T> builder(Class<T> type) {
    return new Builder<T>();
  }

  public static class Builder<T> {
    private final List<Specification<T>> specs = new ArrayList<>();

    public void addSpec(Specification<T> spec) {
      if (spec != null) {
        specs.add(spec);
      }
    }

    public Builder<T> and(Specification<T> spec) {
      addSpec(spec);
      return this;
    }

    public <V> Builder<T> ifNonNull(V value,
        Function<V, Specification<T>> specSupplier) {
      if (value != null) {
        addSpec(specSupplier.apply(value));
      }
      return this;
    }

    public <V> Builder<T> between(V lower, V upper, BiFunction<V, V, Specification<T>> specSupplier) {
      if (lower != null && upper != null) {
        addSpec(specSupplier.apply(lower, upper));
      }
      return this;
    }

    public <V> Builder<T> ifNonNullBiDirection(V first, V second, BiFunction<V, V, Specification<T>> specSupplier) {
      if (first != null && second != null) {
        addSpec(specSupplier.apply(first, second));
      }
      return this;
    }

    public Specification<T> build() {
      return Specification.where(Specification.allOf(specs));
    }
  }

}
