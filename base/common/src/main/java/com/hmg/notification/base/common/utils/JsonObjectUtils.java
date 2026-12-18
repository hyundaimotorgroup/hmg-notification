package com.hmg.notification.base.common.utils;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONException;
import org.json.JSONObject;

@Slf4j
public class JsonObjectUtils {

  public static void putIfAbsent(
      final boolean isValueNull,
      final JSONObject jsonObject,
      final String[] keys,
      BiFunction<JSONObject, String, JSONObject> putFunctor) {
    if (isValueNull) {
      return;
    }
    var jsonIter = jsonObject;
    for (var key : Arrays.copyOf(keys, keys.length - 1)) {
      if (!jsonIter.has(key) || jsonIter.isNull(key)) {
        final var newJson = new JSONObject();
        jsonIter.put(key, newJson);
        jsonIter = newJson;
      } else {
        try {
          jsonIter = jsonIter.getJSONObject(key);
        } catch (JSONException e) {
          log.debug(
              "One of key path {} already defines value other than json object",
              List.of(keys));
          return;
        }
      }
    }
    final var lastKey = keys[keys.length - 1];
    log.debug("Last key is {} {}", lastKey, jsonIter.has(lastKey));
    if (jsonIter.has(lastKey) && !jsonIter.isNull(lastKey)) {
      return;
    }
    putFunctor.apply(jsonIter, lastKey);
  }

}
