package roman.dev.starter.log.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import roman.dev.starter.log.annotation.HttpOutcomeRequestLog;
import roman.dev.starter.log.dto.ServiceLogMessage;
import roman.dev.starter.log.service.LoggingService;

import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class HttpOutcomeRequestLogAspect {

    private final LoggingService loggingService;
    private final ObjectMapper objectMapper;

    @AfterReturning(
            pointcut = "@annotation(httpOutcomeRequestLog)",
            returning = "result"
    )
    public void logHttpRequest(
            JoinPoint joinPoint,
            HttpOutcomeRequestLog httpOutcomeRequestLog,
            Object result
    ) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String methodSignature = signature.toShortString();

            String inputParameters = getInputParameters(joinPoint);

            String responseBody = getResponseBody(result);

            ServiceLogMessage logMessage = ServiceLogMessage.builder()
                    .timestamp(LocalDateTime.now())
                    .methodSignature(methodSignature)
                    .inputParameters(inputParameters)
                    .responseBody(responseBody)
                    .responseStatus("SUCCESS")
                    .build();

            // тип лога всегда INFO для успешных запросов
            String logType = "INFO";

            log.info("[HTTP Request] {}: Method={}, Params={}, Response={}",
                    logType, methodSignature, inputParameters, responseBody);

            loggingService.sendLog(logMessage, logType);

        } catch (Exception e) {
            log.error("Критическая ошибка в аспекте HttpOutcomeRequestLogAspect: {}", e.getMessage(), e);
        }
    }

    private String getInputParameters(JoinPoint joinPoint) {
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

    private String getResponseBody(Object result) {
        try {
            if (result == null) {
                return "Нет ответа";
            }
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            log.warn("Не удалось сериализовать ответ: {}", e.getMessage());
            return result.toString();
        }
    }
}
