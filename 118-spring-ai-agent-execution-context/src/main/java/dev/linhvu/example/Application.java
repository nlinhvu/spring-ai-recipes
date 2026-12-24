package dev.linhvu.example;

import java.util.Scanner;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.AgentRunResult;
import org.springframework.ai.agent.RunIdentification;
import org.springframework.beans.factory.annotation.Qualifier;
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
	ApplicationRunner go(@Qualifier("customerSupportAgent") Agent<String, String> agent) {
		return args -> {
			System.out.println("How can I help?\n");

			try (Scanner scanner = new Scanner(System.in)) {
				while (true) {
					System.out.print("> ");
					if (!scanner.hasNextLine()) break;
					String input = scanner.nextLine();
					if (input.isBlank()) continue;

					AgentRunResult<String> supportResult = agent.result(input, RunIdentification.forSession("userId:conversationId"));
					String answer = supportResult.output();

					System.out.println("\n - " + answer);
				}
			}
		};
	}
}
