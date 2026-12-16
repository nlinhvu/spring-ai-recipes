package dev.linhvu.example;

import java.util.Scanner;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Bean
	ApplicationRunner go(ChatClient chatClient, DreamRunner dreamRunner, @Value("${agent.memories.dir}") String rootMemoriesDirectory) {
		return args -> {
			System.out.println("How can I help?\n");

			try (Scanner scanner = new Scanner(System.in)) {
				while (true) {
					System.out.print("> ");
					if (!scanner.hasNextLine()) break;
					var input = scanner.nextLine();
					if (input.isBlank()) continue;

					if (input.equals("/dream")) {
						dreamRunner.dream(rootMemoriesDirectory);
						System.out.println("Dreaming in the background...");
						continue;
					}

					System.out.println("\n - " +
							chatClient.prompt(input)
									.advisors(SessionAdvisors.session("DEMO"))
									.call()
									.content());
				}
			}
		};
	}

}
