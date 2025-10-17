package roman.dev.starter.log.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Slf4j
@Service
public class CacheService {

    @Value("${aspect.cache.ttl-seconds:300}")
    private long ttlSeconds;

    private final Map<String, Map<String, CacheEntry>> cacheStorage = new ConcurrentHashMap<>();

    public Object get(String cacheName, String key) {
        Map<String, CacheEntry> cache = cacheStorage.get(cacheName);
        if (cache == null) {
            return null;
        }

        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return null;
        }

        if (entry.isExpired(ttlSeconds)) {
            cache.remove(key);
            log.debug("Запись с ключом {} удалена из кэша {} (истек TTL)", key, cacheName);
            return null;
        }

        log.debug("Найдена запись в кэше {} с ключом {}", cacheName, key);
        return entry.getValue();
    }

    public void put(String cacheName, String key, Object value) {
        cacheStorage.computeIfAbsent(cacheName, k -> new ConcurrentHashMap<>())
                .put(key, new CacheEntry(value, LocalDateTime.now()));

        log.debug("Запись сохранена в кэш {} с ключом {}", cacheName, key);
    }

    public void evict(String cacheName, String key) {
        Map<String, CacheEntry> cache = cacheStorage.get(cacheName);
        if (cache != null) {
            cache.remove(key);
            log.debug("Запись удалена из кэша {} с ключом {}", cacheName, key);
        }
    }

    public void clear(String cacheName) {
        cacheStorage.remove(cacheName);
        log.info("Кэш {} полностью очищен", cacheName);
    }

    @Scheduled(fixedDelay = 300000)
    public void cleanupExpiredEntries() {
        log.debug("Запуск очистки устаревших записей в кэше");

        int totalRemoved = 0;
        for (Map.Entry<String, Map<String, CacheEntry>> cacheEntry : cacheStorage.entrySet()) {
            String cacheName = cacheEntry.getKey();
            Map<String, CacheEntry> cache = cacheEntry.getValue();

            int removed = (int) cache.entrySet().stream()
                    .filter(entry -> entry.getValue().isExpired(ttlSeconds))
                    .count();

            cache.entrySet().removeIf(entry -> entry.getValue().isExpired(ttlSeconds));
            if (removed > 0) {
                log.debug("Удалено {} устаревших записей из кэша {}", removed, cacheName);
                totalRemoved += removed;
            }
        }

        if (totalRemoved > 0) {
            log.info("Очистка кэша завершена. Всего удалено записей: {}", totalRemoved);
        }
    }

    private static class CacheEntry {
        private final Object value;
        private final LocalDateTime timestamp;

        public CacheEntry(Object value, LocalDateTime timestamp) {
            this.value = value;
            this.timestamp = timestamp;
        }

        public Object getValue() {
            return value;
        }

        public boolean isExpired(long ttlSeconds) {
            return LocalDateTime.now().isAfter(timestamp.plusSeconds(ttlSeconds));
        }
    }
}
