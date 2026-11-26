package com.hierrofit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync       // DAY 2: allows @Async methods (emails sent in the background)
@EnableScheduling  // DAY 2: allows @Scheduled methods (the email retry job every 5 minutes)
public class HierrofitApplication {

    public static void main(String[] args) {
        SpringApplication.run(HierrofitApplication.class, args);
    }
}
