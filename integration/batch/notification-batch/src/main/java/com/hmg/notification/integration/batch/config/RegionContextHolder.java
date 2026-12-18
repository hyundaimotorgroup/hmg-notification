package com.hmg.notification.integration.batch.config;

public class RegionContextHolder {

    private static final ThreadLocal<Region> REGION = new InheritableThreadLocal<>();

    private RegionContextHolder() {
    }

    public static void setRegion(Region region) {
        REGION.set(region);
    }

    public static Region getRegion() {
        Region region = REGION.get();
        return region != null ? region : Region.APNS2;
    }

    public static void clear() {
        REGION.remove();
    }
}
