package roman.dev.starter.log.aspect;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import roman.dev.starter.log.annotation.Cached;
import roman.dev.starter.log.service.CacheService;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class CachedAspect {

    private final CacheService cacheService;

    @Around("@annotation(cached)")
    public Object cacheResult(ProceedingJoinPoint joinPoint, Cached cached) throws Throwable {
        String cacheName = cached.cacheName();
        String cacheKey = generateCacheKey(joinPoint, cached);

        Object cachedValue = cacheService.get(cacheName, cacheKey);
        if (cachedValue != null) {
            log.debug("Возвращаем значение из кэша для метода {} с ключом {}",
                    joinPoint.getSignature().toShortString(), cacheKey);
            return cachedValue;
        }

        log.debug("Значение не найдено в кэше для метода {}, выполняем запрос к БД",
                joinPoint.getSignature().toShortString());

        Object result = joinPoint.proceed();

        if (result != null) {
            cacheService.put(cacheName, cacheKey, result);
            log.debug("Результат сохранен в кэш {} с ключом {}", cacheName, cacheKey);
        }

        return result;
    }

    private String generateCacheKey(ProceedingJoinPoint joinPoint, Cached cached) {
        Object[] args = joinPoint.getArgs();

        if (args == null || args.length == 0) {
            return joinPoint.getSignature().toShortString();
        }

        if (cached.useFirstParamAsKey() && args.length > 0) {
            Object firstParam = args[0];
            if (firstParam instanceof Long || firstParam instanceof Integer || firstParam instanceof String) {
                return firstParam.toString();
            }
        }

        StringBuilder keyBuilder = new StringBuilder();
        for (Object arg : args) {
            if (arg != null) {
                keyBuilder.append(arg.hashCode()).append("_");
            }
        }

        return keyBuilder.toString();
    }
}
