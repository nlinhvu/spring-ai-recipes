package dev.linhvu.example;

import java.util.Scanner;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.RunIdentification;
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
	ApplicationRunner go(Agent<String, GameSelections> agent) {
		return args -> {
			System.out.println("How can I help?\n");

			try (Scanner scanner = new Scanner(System.in)) {
				while (true) {
					System.out.print("> ");
					if (!scanner.hasNextLine()) break; // to avoid infinite loops in tests
					var input = scanner.nextLine();
					if (input.isBlank()) continue; // allows user to hit return without error

					GameSelections answer = agent
							.result(input, RunIdentification.forSession("userId:conversationId"))
							.output();

					for (GameSelection selection : answer.selections()) {
						System.out.println("\n - " + selection.title());
						System.out.println("   Up to " + selection.playerCount() + " players");
						System.out.println("   Play time: " + selection.estimatedPlayTimeMinutes() + " minutes");
						System.out.println("   Reason: " + selection.reason());
					}
				}
			}
		};
	}
}
