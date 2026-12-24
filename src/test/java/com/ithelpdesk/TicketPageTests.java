package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TicketPageTests {
	@Autowired TestRestTemplate client;

	@Test
	void servesTicketWorkspaceAndItsStaticAssets() {
		var page = client.getForEntity("/", String.class);
		assertThat(page.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(MediaType.TEXT_HTML.isCompatibleWith(page.getHeaders().getContentType())).isTrue();
		assertThat(page.getBody()).contains("New ticket", "User ID", "Role", "tickets.js", "tickets.css");
		for (String path : new String[]{"/tickets.js", "/tickets.css"}) {
			var asset = client.getForEntity(path, String.class);
			assertThat(asset.getStatusCode()).as(path).isEqualTo(HttpStatus.OK);
			assertThat(asset.getBody()).isNotBlank();
		}
	}
}
