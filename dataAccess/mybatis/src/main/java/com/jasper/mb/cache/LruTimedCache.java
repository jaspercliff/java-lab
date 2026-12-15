package com.jasper.mb.cache;

import org.apache.ibatis.cache.Cache;
import org.apache.ibatis.cache.impl.PerpetualCache;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 知识点：自定义 {@code Cache} 实现，配合 {@code <cache type="...">}。
 *
 * <p>结构：装饰 {@link PerpetualCache}（MyBatis 默认的 HashMap 缓存），外面再叠一层
 * {@link LinkedHashMap}(accessOrder=true) 做 LRU 淘汰 + TTL 过期清理。
 * {@code <cache>} 的 {@code eviction/flushInterval/size/readOnly/blocking} 由
 * MyBatis 的 CacheBuilder 再叠加装饰器（LruCache / ScheduledCache / SerializedCache /
 * BlockingCache / LoggingCache），本类负责最底层的存储与自定义淘汰。</p>
 *
 * <p>坑：必须有 {@code public LruTimedCache(String id)} 构造器（CacheBuilder 反射调用）；
 * {@code <property>} 需要 public setter；二级缓存值在 {@code readOnly=false} 时会被
 * 序列化，缓存对象必须实现 Serializable。</p>
 *
 * <p>「定时清理」这里用惰性策略：每次 put/get 时顺带清理过期项，并提供
 * {@link #cleanExpired()} 供外部调度器（ScheduledExecutorService）定时调用；
 * 教学上等价于定时清理，但避免后台线程干扰测试。</p>
 */
public class LruTimedCache implements Cache {

    private static final AtomicInteger PUT_COUNT = new AtomicInteger();
    private static final AtomicInteger HIT_COUNT = new AtomicInteger();
    private static final AtomicInteger EXPIRE_COUNT = new AtomicInteger();

    private final String id;
    private final PerpetualCache delegate;
    private final LinkedHashMap<Object, CacheEntry> lru;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    private int maxSize = 256;
    private long ttlMs = 60_000L;

    public LruTimedCache(String id) {
        this.id = id;
        this.delegate = new PerpetualCache(id);
        this.lru = new LinkedHashMap<Object, CacheEntry>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Object, CacheEntry> eldest) {
                boolean evict = size() > LruTimedCache.this.maxSize;
                if (evict) {
                    // 关键：LRU 淘汰时必须同步删除 delegate，否则 getObject 会
                    // 从 delegate 里把「已被淘汰」的旧值又捞回来
                    LruTimedCache.this.delegate.removeObject(eldest.getKey());
                }
                return evict;
            }
        };
    }

    /** 由 {@code <cache><property name="maxSize" value="..."/></cache>} 注入。 */
    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public void setTtlMs(long ttlMs) {
        this.ttlMs = ttlMs;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public synchronized void putObject(Object key, Object value) {
        PUT_COUNT.incrementAndGet();
        delegate.putObject(key, value);
        lru.put(key, new CacheEntry(value));
        cleanExpired();
    }

    @Override
    public synchronized Object getObject(Object key) {
        CacheEntry entry = lru.get(key);
        if (entry == null) {
            // 已被 LRU 淘汰 / 从未写入，不再回退 delegate（delegate 与 lru 始终同步）
            return null;
        }
        if (entry.expired(ttlMs)) {
            lru.remove(key);
            delegate.removeObject(key);
            EXPIRE_COUNT.incrementAndGet();
            return null;
        }
        HIT_COUNT.incrementAndGet();
        return entry.value;
    }

    @Override
    public synchronized Object removeObject(Object key) {
        lru.remove(key);
        return delegate.removeObject(key);
    }

    @Override
    public synchronized void clear() {
        delegate.clear();
        lru.clear();
    }

    @Override
    public synchronized int getSize() {
        return delegate.getSize();
    }

    /** 不加 @Override：不同 MyBatis 版本里该方法可能是 default，覆盖即可，两种方式都兼容。 */
    public ReadWriteLock getReadWriteLock() {
        return lock;
    }

    /** 知识点：定时清理入口（可由 ScheduledExecutorService 周期性调用）。 */
    public synchronized void cleanExpired() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<Object, CacheEntry>> it = lru.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Object, CacheEntry> entry = it.next();
            if (entry.getValue().expired(ttlMs, now)) {
                it.remove();
                delegate.removeObject(entry.getKey());
                EXPIRE_COUNT.incrementAndGet();
            }
        }
    }

    private static final class CacheEntry {
        private final Object value;
        private final long createdAt = System.currentTimeMillis();

        private CacheEntry(Object value) {
            this.value = value;
        }

        private boolean expired(long ttlMs) {
            return expired(ttlMs, System.currentTimeMillis());
        }

        private boolean expired(long ttlMs, long now) {
            return ttlMs > 0 && now - createdAt > ttlMs;
        }
    }

    public static int putCount() {
        return PUT_COUNT.get();
    }

    public static int hitCount() {
        return HIT_COUNT.get();
    }

    public static int expireCount() {
        return EXPIRE_COUNT.get();
    }

    public static void reset() {
        PUT_COUNT.set(0);
        HIT_COUNT.set(0);
        EXPIRE_COUNT.set(0);
    }
}
