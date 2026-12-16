package dev.linhvu.example;

import java.util.Scanner;
import java.util.UUID;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Bean
	ApplicationRunner go(ChatClient chatClient, ToolConfirmationHandler confirmationHandler) {
		return args -> {
			String sessionId = UUID.randomUUID().toString();

			System.out.println("How can I help?\n");

			try (Scanner scanner = new Scanner(System.in)) {
				while (true) {
					System.out.print("> ");
					if (!scanner.hasNextLine()) break; // to avoid infinite loops in tests
					var input = scanner.nextLine();
					if (input.isBlank()) continue; // allows user to hit return without error

					ChatResponse response = chatClient.prompt(input)
							.advisors(SessionAdvisors.session(sessionId))
							.call()
							.chatResponse();

					response = confirmationHandler.handle(response, scanner, sessionId);

					String answer = response.getResult().getOutput().getText();

					System.out.println("\n - " + answer);
				}
			}
		};
	}
}
