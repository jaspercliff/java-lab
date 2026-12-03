package com.jasper.creational.builder;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public final class Computer {

    private final String cpu;
    private final String memory;
    private final String disk;
    private final String motherboard;

    // 构造私有，只能由 Builder 创建
    private Computer(final Builder builder) {
        this.cpu = builder.cpu;
        this.memory = builder.memory;
        this.disk = builder.disk;
        this.motherboard = builder.motherboard;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private String cpu;
        private String memory;
        private String disk;
        private String motherboard;

        private Builder() {}

        public Builder cpu(final String cpu) {
            this.cpu = cpu;
            return this;
        }

        public Builder memory(final String memory) {
            this.memory = memory;
            return this;
        }

        public Builder disk(final String disk) {
            this.disk = disk;
            return this;
        }

        public Builder motherboard(final String motherboard) {
            this.motherboard = motherboard;
            return this;
        }

        public Computer build() {
            // 校验集中在 build()，不要只打印日志后继续返回对象
            if (cpu == null) {
                throw new IllegalArgumentException("cpu must not be null");
            }
            if (memory == null) {
                throw new IllegalArgumentException("memory must not be null");
            }
            if (disk == null) {
                throw new IllegalArgumentException("disk must not be null");
            }
            if (motherboard == null) {
                throw new IllegalArgumentException("motherboard must not be null");
            }
            return new Computer(this);
        }
    }
}
