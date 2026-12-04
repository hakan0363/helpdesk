package com.ithelpdesk.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides the single shared {@link Clock} of the application.
 *
 * <p>Time-based rules (response deadline, reopen window, auto-close) never call
 * {@code now()} themselves. They receive this clock, so tests can replace it
 * with {@code Clock.fixed(...)} and check exact boundaries.
 */
@Configuration
public class ClockConfig {

	@Bean
	public Clock clock() {
		return Clock.systemUTC();
	}

}
