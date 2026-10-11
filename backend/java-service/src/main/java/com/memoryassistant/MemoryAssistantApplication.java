package com.memoryassistant;

import com.memoryassistant.entity.DemoEntity;
import com.memoryassistant.repository.DemoEntityRepository;
import com.memoryassistant.service.DemoEntityService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MemoryAssistantApplication {

	@Bean
	CommandLineRunner demoData(DemoEntityService service) {
		return args -> service.updateName(1L, "Dirty Checked Test Successful");
	}

	public static void main(String[] args) {
		SpringApplication.run(MemoryAssistantApplication.class, args);
	}

}
