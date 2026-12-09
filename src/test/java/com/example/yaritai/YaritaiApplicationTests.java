package com.example.yaritai;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "yaritai.data-file=target/test-items.json")
class YaritaiApplicationTests {

	@Test
	void contextLoads() {
	}

}
