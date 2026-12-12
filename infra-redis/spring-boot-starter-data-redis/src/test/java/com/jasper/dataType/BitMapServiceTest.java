package com.jasper.dataType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.data.redis.connection.BitFieldSubCommands.BitFieldIncrBy.Overflow;
import org.springframework.data.redis.connection.BitFieldSubCommands.BitFieldType;
import org.springframework.data.redis.core.StringRedisTemplate;

import com.jasper.result.ApiResult;

import lombok.extern.slf4j.Slf4j;

/**
 * @author jasper
 * @since 2026-12-12 00:44:11 <br>
 */
@SpringBootTest
@Slf4j
public class BitMapServiceTest {

    private static final String BITMAP_KEY = "lab:test";
    private static final String BITMAP_KEY_1 = "lab:test1";
    private static final String BITMAP_RESULT_KEY = "lab:result";
    private static final String BITFIELD_KEY = "lab:bitfield:test";

    @Autowired private BitmapService bitMapService;

    @Autowired private StringRedisTemplate stringRedisTemplate;

    @BeforeEach
    public void cleanKeys() {
        stringRedisTemplate.delete(List.of(BITMAP_KEY, BITMAP_KEY_1, BITMAP_RESULT_KEY, BITFIELD_KEY));
    }

    @Test
    public void testSetbit() {
        // SETBIT 返回该位原来的值：首次写入时为 false
        ApiResult<Boolean> first = bitMapService.setbit(BITMAP_KEY, 9, true);
        log.info("first: {}", first);
        assertFalse(first.data());

        // 再次写入同一位，旧值已经是 true
        ApiResult<Boolean> second = bitMapService.setbit(BITMAP_KEY, 9, true);
        log.info("second: {}", second);
        assertTrue(second.data());
    }

    @Test
    public void testGetbit() {
        bitMapService.setbit(BITMAP_KEY, 9, true);
        ApiResult<Boolean> result = bitMapService.getbit(BITMAP_KEY, 9);
        log.info("result: {}", result);
        assertTrue(result.data());
    }

    @Test
    public void testSize() {
        bitMapService.setbit(BITMAP_KEY, 7, true);
        long size = bitMapService.size(BITMAP_KEY);
        log.info("size: {}", size);
        // 偏移量 7 落在第一个字节，size 返回字节数
        assertEquals(1L, size);
    }

    @Test
    public void testBitcount() {
        bitMapService.setbit(BITMAP_KEY, 0, true);
        bitMapService.setbit(BITMAP_KEY, 1, true);
        bitMapService.setbit(BITMAP_KEY, 8, true);

        // 只统计第一个字节 [0,0]
        assertEquals(2L, bitMapService.bitcount(BITMAP_KEY, 0, 0));
        // 统计整个 bitmap
        assertEquals(3L, bitMapService.bitcount(BITMAP_KEY));
    }

    @Test
    public void testBitOpAnd() {
        bitMapService.setbit(BITMAP_KEY, 9, true);
        bitMapService.setbit(BITMAP_KEY_1, 9, true);

        Long result = bitMapService.bitOpAnd(BITMAP_RESULT_KEY, BITMAP_KEY, BITMAP_KEY_1);
        // AND 结果的字节长度取参与运算的最长 bitmap
        assertEquals(2L, result);
        assertEquals(1L, bitMapService.bitcount(BITMAP_RESULT_KEY));
        assertTrue(bitMapService.getbit(BITMAP_RESULT_KEY, 9).data());
    }

    @Test
    public void testBitPos() {
        bitMapService.setbit(BITMAP_KEY, 1, true);
        bitMapService.setbit(BITMAP_KEY, 9, true);

        assertEquals(1L, bitMapService.bitPos(BITMAP_KEY, true));
    }

    @Test
    public void testBitFieldSetAndGet() {
        List<Long> oldValues = bitMapService.bitFieldSet(BITFIELD_KEY, BitFieldType.UINT_8, 0, 10);
        // key 不存在时旧值为 0
        assertEquals(List.of(0L), oldValues);

        List<Long> values = bitMapService.bitFieldGet(BITFIELD_KEY, BitFieldType.UINT_8, 0);
        assertEquals(List.of(10L), values);
    }

    @Test
    public void testBitFieldSigned() {
        // 11111111 计算机中负数是用补码表示的
        bitMapService.bitFieldSet(BITFIELD_KEY, BitFieldType.INT_8, 0, -1);

        assertEquals(List.of(-1L), bitMapService.bitFieldGet(BITFIELD_KEY, BitFieldType.INT_8, 0));
    }

    @Test
    public void testBitFieldIncrBy() {
        bitMapService.bitFieldSet(BITFIELD_KEY, BitFieldType.UINT_8, 0, 1);

        List<Long> values = bitMapService.bitFieldIncrBy(BITFIELD_KEY, BitFieldType.UINT_8, 0, 1);
        assertEquals(List.of(2L), values);
    }

    @Test
    public void testBitFieldOverflowWrap() {
        bitMapService.bitFieldSet(BITFIELD_KEY, BitFieldType.UINT_8, 0, 255);

        // 默认 WRAP：255 + 1 回绕为 0
        List<Long> values = bitMapService.bitFieldIncrBy(BITFIELD_KEY, BitFieldType.UINT_8, 0, 1);
        assertEquals(List.of(0L), values);
    }

    @Test
    public void testBitFieldOverflowSat() {
        bitMapService.bitFieldSet(BITFIELD_KEY, BitFieldType.UINT_8, 0, 255);

        // SAT：饱和到最大值，255 + 1 仍为 255
        List<Long> values = bitMapService.bitFieldIncrBy(BITFIELD_KEY, BitFieldType.UINT_8, 0, 1, Overflow.SAT);
        assertEquals(List.of(255L), values);
    }

    @Test
    public void testBitFieldOverflowFail() {
        bitMapService.bitFieldSet(BITFIELD_KEY, BitFieldType.UINT_8, 0, 255);

        // FAIL：溢出时不执行，命令返回 null，原值保持不变
        List<Long> values = bitMapService.bitFieldIncrBy(BITFIELD_KEY, BitFieldType.UINT_8, 0, 1, Overflow.FAIL);
        assertEquals(1, values.size());
        assertNull(values.get(0));
        assertEquals(List.of(255L), bitMapService.bitFieldGet(BITFIELD_KEY, BitFieldType.UINT_8, 0));
    }

    @Test
    public void testBitFieldMultiSubCommands() {
        BitFieldSubCommands setCommands =
                BitFieldSubCommands.create()
                        .set(BitFieldType.UINT_8)
                        .valueAt(0)
                        .to(10)
                        .set(BitFieldType.UINT_8)
                        .valueAt(8)
                        .to(2)
                        .set(BitFieldType.UINT_16)
                        .valueAt(16)
                        .to(1000);

        assertEquals(List.of(0L, 0L, 0L), bitMapService.bitField(BITFIELD_KEY, setCommands));

        BitFieldSubCommands getCommands =
                BitFieldSubCommands.create()
                        .get(BitFieldType.UINT_8)
                        .valueAt(0)
                        .get(BitFieldType.UINT_8)
                        .valueAt(8)
                        .get(BitFieldType.UINT_16)
                        .valueAt(16);

        assertEquals(List.of(10L, 2L, 1000L), bitMapService.bitField(BITFIELD_KEY, getCommands));
    }

    @Test
    public void testBitFieldTypeOffset() {
        bitMapService.bitFieldSet(BITFIELD_KEY, BitFieldType.UINT_8, 0, 10);
        bitMapService.bitFieldSet(BITFIELD_KEY, BitFieldType.UINT_8, 8, 20);

        // #1 表示按类型长度计算的偏移，u8 的 #1 就是第 8 位
        BitFieldSubCommands commands =
                BitFieldSubCommands.create()
                        .get(BitFieldType.UINT_8)
                        .valueAt(BitFieldSubCommands.Offset.offset(1).multipliedByTypeLength());

        assertEquals(List.of(20L), bitMapService.bitField(BITFIELD_KEY, commands));
    }
}
