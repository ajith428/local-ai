package com.garsolutions.localai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class DateTimeTools {

    @Tool
    public String getCurrentDateTime() {
        return ZonedDateTime.now(LocaleContextHolder.getTimeZone().toZoneId())
                .format(DateTimeFormatter.RFC_1123_DATE_TIME);
    }
}
