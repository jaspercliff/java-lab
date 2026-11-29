package com.jasper.result;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * Pagination payload shared by all services.
 *
 * @param <T> element type
 */
public record PageResult<T>(List<T> list, Long total, Integer page, Integer size)
        implements Serializable {

    @Serial private static final long serialVersionUID = 1L;

    public static <T> PageResult<T> of(List<T> list, long total, int page, int size) {
        return new PageResult<>(list, total, page, size);
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(List.of(), 0L, page, size);
    }
}
