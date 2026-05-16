package com.tipecom.product.cache;

public final class CacheConstants {

    private CacheConstants() {}

    // Spring Cache names (Caffeine L1)
    public static final String PRODUCTS_CACHE = "products";
    public static final String PRODUCT_BY_ID_CACHE = "productById";
    public static final String PRODUCTS_BY_CATEGORY_CACHE = "productsByCategory";

    // Redis key prefixes (L2)
    public static final String REDIS_PRODUCT_PREFIX  = "pes:product:";
    public static final String REDIS_PRODUCTS_PREFIX = "pes:products:";
    public static final String REDIS_CATEGORY_PREFIX = "pes:category:";
}
