package com.taskflow.hello;

import java.time.Instant;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloController {

	@GetMapping("/hello")
	public Greeting hello(@RequestParam(defaultValue = "world") String name) {
		return new Greeting("Hello, " + name + "!", Instant.now());
	}
}
