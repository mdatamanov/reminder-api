package ru.atamanov.springproject.reminder_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ReminderApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReminderApiApplication.class, args);
	}

}
