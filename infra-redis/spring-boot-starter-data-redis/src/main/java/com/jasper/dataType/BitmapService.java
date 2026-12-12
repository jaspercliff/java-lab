package com.jasper.dataType;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.jasper.result.ApiResult;

import lombok.RequiredArgsConstructor;

/**
 * @author jasper
 * @since 2026-12-11 23:29:39 <br>
 */
@Service
@RequiredArgsConstructor
public class BitmapService {

    private final StringRedisTemplate redisTemplate;

    /**
     * SETBIT sign:1001 0 1
     *
     * @return 该位原来的值，首次写入返回 false
     */
    public ApiResult<Boolean> setbit(String key, long offset, boolean value) {
        Boolean isSuccess = redisTemplate.opsForValue().setBit(key, offset, value);
        return ApiResult.success(isSuccess);
    }

    /** getbit sign:1001 0 */
    public ApiResult<Boolean> getbit(String key, long offset) {
        Boolean bit = redisTemplate.opsForValue().getBit(key, offset);
        return ApiResult.success(bit);
    }

    /** size返回的是字节数，bitcount返回的是1的个数 */
    public long size(String key) {
        return redisTemplate.opsForValue().size(key);
    }

    public long bitcount(String key) {
        byte[] keyBytes = redisTemplate.getStringSerializer().serialize(key);
        return redisTemplate.execute(
                (RedisCallback<Long>) connection -> connection.stringCommands().bitCount(keyBytes));
    }

    /** bitcount sing:1001 0 1 前俩个字节 */
    public long bitcount(String key, int start, int end) {
        byte[] keyBytes = redisTemplate.getStringSerializer().serialize(key);
        return redisTemplate.execute(
                (RedisCallback<Long>) connection -> connection.stringCommands().bitCount(keyBytes, start, end));
    }

    /**
     * BITOP AND result sign:1001 sign:1002 BITCOUNT result
     *
     * @return 目标bitmap的字符串长度 字节
     */
    public Long bitOpAnd(String destination, String key1, String key2) {
        return redisTemplate.execute(
                (RedisCallback<Long>)
                        connection ->
                                connection
                                        .stringCommands()
                                        .bitOp(
                                                RedisStringCommands.BitOperation.AND,
                                                destination.getBytes(StandardCharsets.UTF_8),
                                                key1.getBytes(StandardCharsets.UTF_8),
                                                key2.getBytes(StandardCharsets.UTF_8)));
    }

    /** bitpos lab:test 1 第一个1的偏移量 */
    public Long bitPos(String key, boolean bit) {
        byte[] keyBytes = redisTemplate.getStringSerializer().serialize(key);
        return redisTemplate.execute(
                (RedisCallback<Long>) connection -> connection.stringCommands().bitPos(keyBytes, bit));
    }

    /**
     * BITFIELD key SET u8 0 10
     *
     * @return 被覆盖的旧值，key 不存在时返回 0
     */
    public List<Long> bitFieldSet(String key, BitFieldSubCommands.BitFieldType type, long offset, long value) {
        return bitField(key, BitFieldSubCommands.create().set(type).valueAt(offset).to(value));
    }

    /**
     * BITFIELD key GET u8 0
     *
     * <p>从指定偏移读取一个 8 位无符号整数。
     */
    public List<Long> bitFieldGet(String key, BitFieldSubCommands.BitFieldType type, long offset) {
        return bitField(key, BitFieldSubCommands.create().get(type).valueAt(offset));
    }

    /**
     * BITFIELD key INCRBY u8 0 1
     *
     * <p>未指定 OVERFLOW 时 Redis 默认使用 WRAP。
     *
     * @return 自增后的新值
     */
    public List<Long> bitFieldIncrBy(String key, BitFieldSubCommands.BitFieldType type, long offset, long increment) {
        return bitField(key, BitFieldSubCommands.create().incr(type).valueAt(offset).by(increment));
    }

    /**
     * BITFIELD key OVERFLOW SAT INCRBY u8 0 1
     *
     * <p>WRAP：溢出后回绕；SAT：饱和到最大/最小值；FAIL：溢出时不执行，结果返回 null。
     */
    public List<Long> bitFieldIncrBy(
            String key,
            BitFieldSubCommands.BitFieldType type,
            long offset,
            long increment,
            BitFieldSubCommands.BitFieldIncrBy.Overflow overflow) {
        return bitField(key, BitFieldSubCommands.create().incr(type).valueAt(offset).overflow(overflow).by(increment));
    }

    /**
     * 一条 BITFIELD 命令执行多个子命令，返回顺序与子命令顺序一致。
     *
     * <pre>
     * BITFIELD user:info:1001 SET u8 0 10 SET u8 8 2 SET u16 16 1000
     * </pre>
     */
    public List<Long> bitField(String key, BitFieldSubCommands subCommands) {
        return redisTemplate.opsForValue().bitField(key, subCommands);
    }
}
