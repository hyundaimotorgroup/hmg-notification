package com.hmg.notification.base.common.utils;

import java.lang.reflect.Field;

public class ObjectUtils {

  private ObjectUtils() {
  }

  public static boolean isAllFieldsNull(Object object) {
    if (object == null) {
      return true;
    }

    for (Field field : object.getClass().getDeclaredFields()) {
      field.setAccessible(true);
      try {
        if (field.get(object) != null) {
          return false;
        }
      } catch (IllegalAccessException e) {
        return false;
      }
    }

    return true;
  }

}