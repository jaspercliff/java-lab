package com.jasper.utils;

import com.jasper.exception.BusinessException;
import com.jasper.result.ResultCode;

import java.util.Collection;
import java.util.Map;

/** Small utility set shared by all modules. */
public final class CommonUtils {

    private CommonUtils() {}

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static boolean isNotBlank(String value) {
        return !isBlank(value);
    }

    public static String defaultIfBlank(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value;
    }

    /** Ensures the value is not blank, otherwise throws a business exception. */
    public static void requireNotBlank(String value, String message) {
        if (isBlank(value)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, message);
        }
    }

    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    public static boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }

    public static boolean isEmpty(Map<?, ?> map) {
        return map == null || map.isEmpty();
    }

    public static boolean isNotEmpty(Map<?, ?> map) {
        return !isEmpty(map);
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }
}
