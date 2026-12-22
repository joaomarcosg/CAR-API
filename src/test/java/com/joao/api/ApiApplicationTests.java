package com.joao.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "google.maps.api-key=test-key")
class ApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
