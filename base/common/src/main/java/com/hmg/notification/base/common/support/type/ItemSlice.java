package com.hmg.notification.base.common.support.type;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.Builder;
import org.apache.commons.lang3.stream.Streams;

@Builder
public record ItemSlice<T>(List<T> items, boolean hasNext, boolean hasPrevious) {

  public <R> Stream<R> map(final Function<T, R> mapper) {
    return Streams.of(items).map(mapper);
  }

}