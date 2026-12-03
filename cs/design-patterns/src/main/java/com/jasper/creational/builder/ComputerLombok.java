package com.jasper.creational.builder;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

/**
 * @author jasper
 * @since 2026-12-02 18:07:26 <br>
 */
@Getter
@ToString
@Builder
public class ComputerLombok {
    @NonNull private final String cpu;
    private final String memory;
    private final String disk;
    private final String motherboard;
}
