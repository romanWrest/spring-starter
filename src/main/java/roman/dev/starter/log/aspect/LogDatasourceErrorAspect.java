package roman.dev.starter.log.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import roman.dev.starter.log.annotation.LogDatasourceError;
import roman.dev.starter.log.dto.ServiceLogMessage;
import roman.dev.starter.log.service.LoggingService;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogDatasourceErrorAspect {

    private final LoggingService loggingService;
    private final ObjectMapper objectMapper;

    @AfterThrowing(
            pointcut = "@annotation(logDatasourceError)",
            throwing = "exception"
    )
    public void handleDatasourceError(
            JoinPoint joinPoint,
            LogDatasourceError logDatasourceError,
            Throwable exception
    ) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String methodSignature = signature.toShortString();

            String inputParameters = getInputParameters(joinPoint);

            String stackTrace = getStackTrace(exception);

            ServiceLogMessage logMessage = ServiceLogMessage.builder()
                    .timestamp(LocalDateTime.now())
                    .methodSignature(methodSignature)
                    .exceptionMessage(exception.getMessage())
                    .exceptionStackTrace(stackTrace)
                    .inputParameters(inputParameters)
                    .build();

            String logType = logDatasourceError.logType();

            loggingService.logToConsole(logMessage, logType);

            loggingService.sendLog(logMessage, logType);

        } catch (Exception e) {
            log.error("Критическая ошибка в аспекте LogDatasourceErrorAspect: {}", e.getMessage(), e);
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

    private String getStackTrace(Throwable throwable) {
        try {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            throwable.printStackTrace(pw);
            return sw.toString();
        } catch (Exception e) {
            log.warn("Не удалось получить stack trace: {}", e.getMessage());
            return throwable.toString();
        }
    }
}
