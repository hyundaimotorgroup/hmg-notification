package com.hmg.notification.integration.batch.config;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum Region {
    APNS2("apns2"),
    EC1("ec1"),
    UW2("uw2");

    private final String key;

    Region(String key) {
        this.key = key;
    }

    public static Region fromKey(String key) {
        return Arrays.stream(values())
                .filter(r -> r.key.equals(key))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown region key: " + key));
    }
}
