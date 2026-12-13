package com.rishabh.Bookmyshowbackend.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables non-blocking @Async operations (e.g., emails) and @Scheduled background jobs (e.g., seat lock cleanup).
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {
}
