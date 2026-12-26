package com.phms;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable(named = "PHMS_INTEGRATION", matches = "true")
@SpringBootTest
class PhmsApplicationTests {

	@Test
	void contextLoads() {
	}

}
