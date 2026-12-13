package com.api.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "eureka.client.enabled=false")
class ApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
