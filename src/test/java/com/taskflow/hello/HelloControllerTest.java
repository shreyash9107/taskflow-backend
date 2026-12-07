package com.taskflow.hello;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HelloController.class)
class HelloControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void greetsTheGivenName() throws Exception {
		mockMvc.perform(get("/api/hello").param("name", "Shreyash"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("Hello, Shreyash!"))
				.andExpect(jsonPath("$.timestamp").exists());
	}

	@Test
	void defaultsToWorldWhenNameIsMissing() throws Exception {
		mockMvc.perform(get("/api/hello"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("Hello, world!"));
	}

	@Test
	void rejectsPost() throws Exception {
		mockMvc.perform(post("/api/hello"))
				.andExpect(status().isMethodNotAllowed());
	}
}
