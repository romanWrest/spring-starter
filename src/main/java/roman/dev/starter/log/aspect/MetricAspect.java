package roman.dev.starter.log.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import roman.dev.starter.log.annotation.Metric;
import roman.dev.starter.log.dto.ServiceLogMessage;
import roman.dev.starter.log.service.LoggingService;

import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class MetricAspect {

    private final LoggingService loggingService;
    private final ObjectMapper objectMapper;

    @Value("${aspect.metric.execution-time-limit-ms:1000}")
    private long executionTimeLimitMs;

    @Around("@annotation(metric)")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint, Metric metric) throws Throwable {
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();

            long executionTime = System.currentTimeMillis() - startTime;

            if (executionTime > executionTimeLimitMs) {
                logSlowExecution(joinPoint, executionTime);
            } else {
                log.debug("Метод {} выполнен за {} мс",
                    joinPoint.getSignature().toShortString(), executionTime);
            }

            return result;
        } catch (Throwable throwable) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("Метод {} завершился с ошибкой за {} мс",
                joinPoint.getSignature().toShortString(), executionTime);
            throw throwable;
        }
    }

    private void logSlowExecution(ProceedingJoinPoint joinPoint, long executionTime) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String methodSignature = signature.toShortString();

            String inputParameters = getInputParameters(joinPoint);

            ServiceLogMessage logMessage = ServiceLogMessage.builder()
                    .timestamp(LocalDateTime.now())
                    .methodSignature(methodSignature)
                    .executionTime(executionTime)
                    .inputParameters(inputParameters)
                    .build();

            String logType = "WARNING";

            log.warn("[SLOW EXECUTION] Метод {} выполнялся {} мс (лимит: {} мс). Параметры: {}",
                    methodSignature, executionTime, executionTimeLimitMs, inputParameters);

            loggingService.sendLog(logMessage, logType);

        } catch (Exception e) {
            log.error("Ошибка при логировании медленного выполнения: {}", e.getMessage(), e);
        }
    }

    private String getInputParameters(ProceedingJoinPoint joinPoint) {
        try {
            Object[] args = joinPoint.getArgs();
            if (args == null || args.length == 0) {
                return "Нет параметров";
            }
            return objectMapper.writeValueAsString(args);
        } catch (Exception e) {
            log.warn("Не удалось сериализовать входные параметры: {}", e.getMessage());
            return Arrays.toString(joinPoint.getArgs());
        }
    }
}
