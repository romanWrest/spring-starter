package roman.dev.starter.log.service;

import roman.dev.starter.log.dto.ServiceLogMessage;

public interface LoggingService {

    void sendLog(ServiceLogMessage logMessage, String logType);

    void logToConsole(ServiceLogMessage logMessage, String logType);
}
