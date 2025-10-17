package roman.dev.starter.log.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;
import roman.dev.starter.log.aspect.CachedAspect;
import roman.dev.starter.log.aspect.HttpOutcomeRequestLogAspect;
import roman.dev.starter.log.aspect.LogDatasourceErrorAspect;
import roman.dev.starter.log.aspect.MetricAspect;
import roman.dev.starter.log.service.CacheService;
import roman.dev.starter.log.service.LoggingService;

@Slf4j
@Configuration
@EnableAspectJAutoProxy
@EnableScheduling
@ConditionalOnClass(name = "org.aspectj.lang.annotation.Aspect")
public class LogAspectAutoConfiguration {

    public LogAspectAutoConfiguration() {
        log.info("=== LogAspectAutoConfiguration инициализирована ===");
    }

    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    @ConditionalOnMissingBean
    public CacheService cacheService() {
        log.info("Создан CacheService");
        return new CacheService();
    }

    @Bean
    @ConditionalOnBean(LoggingService.class)
    public LogDatasourceErrorAspect logDatasourceErrorAspect(
            LoggingService loggingService,
            ObjectMapper objectMapper
    ) {
        log.info("Создан LogDatasourceErrorAspect");
        return new LogDatasourceErrorAspect(loggingService, objectMapper);
    }

    @Bean
    @ConditionalOnBean(LoggingService.class)
    public HttpOutcomeRequestLogAspect httpOutcomeRequestLogAspect(
            LoggingService loggingService,
            ObjectMapper objectMapper
    ) {
        log.info("Создан HttpOutcomeRequestLogAspect");
        return new HttpOutcomeRequestLogAspect(loggingService, objectMapper);
    }

    @Bean
    @ConditionalOnBean(LoggingService.class)
    public MetricAspect metricAspect(
            LoggingService loggingService,
            ObjectMapper objectMapper
    ) {
        log.info("Создан MetricAspect");
        return new MetricAspect(loggingService, objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public CachedAspect cachedAspect(CacheService cacheService) {
        log.info("Создан CachedAspect");
        return new CachedAspect(cacheService);
    }
}
