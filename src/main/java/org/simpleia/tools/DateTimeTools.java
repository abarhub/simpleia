package org.simpleia.tools;


import org.simpleia.vo.DateTimeVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DateTimeTools {


    private static final Logger LOGGER = LoggerFactory.getLogger(DateTimeTools.class);

//    @Tool(description = "Get the current date and heure in the user's timezone")
//    public String getCurrentDateTime() {
//        LOGGER.info("getCurrentDateTime");
//        return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
//    }

    @Tool(description = "Get the current date and heure in the user's timezone with 24 hours format")
    public DateTimeVo getCurrentDateTime() {
        LOGGER.info("getCurrentDateTime");
        LocalDateTime now = LocalDateTime.now();
        var res = new DateTimeVo(now.toLocalDate().toString(), now.toLocalTime().toString());
        LOGGER.info("res: {}", res);
        return res;
    }

}
