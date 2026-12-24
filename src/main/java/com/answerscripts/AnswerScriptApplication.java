package com.answerscripts;

import java.util.Map;
import java.util.TimeZone;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@OpenAPIDefinition(info = @Info(
        title = "Answer Script App API",
        version = "1.0",
        description = "API for answer-script submission, exam management, and evaluation workflows."))
public class AnswerScriptApplication {

    // Java on Windows reports these old zone names. PostgreSQL builds without the legacy names refuse
    // the connection, because the JDBC driver sends the JVM time zone when it connects.
    private static final Map<String, String> CURRENT_ZONE_NAMES = Map.of(
            "Asia/Calcutta", "Asia/Kolkata",
            "Asia/Katmandu", "Asia/Kathmandu",
            "Asia/Rangoon", "Asia/Yangon",
            "America/Buenos_Aires", "America/Argentina/Buenos_Aires");

    public static void main(String[] args) {
        String currentName = CURRENT_ZONE_NAMES.get(TimeZone.getDefault().getID());
        if (currentName != null) TimeZone.setDefault(TimeZone.getTimeZone(currentName));
        SpringApplication.run(AnswerScriptApplication.class, args);
    }
}
