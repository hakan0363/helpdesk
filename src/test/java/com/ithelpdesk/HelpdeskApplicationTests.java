package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class HelpdeskApplicationTests {

	@Autowired
	Environment environment;

	@Test
	void loadsMainConfigurationWithTestProfile() {
		assertThat(environment.getProperty("spring.application.name")).isEqualTo("helpdesk");
	}

}
