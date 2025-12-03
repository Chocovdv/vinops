package com.vinops.common.controllers;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {
	
	@GetMapping("/health")
	public Map<String, Object> health(){
		Map<String, Object> body = new HashMap<>();
		body.put("status", "OK");
		body.put("app", "vinops");
		body.put("timestamp", Instant.now().toString());
		return body;
	}
}
