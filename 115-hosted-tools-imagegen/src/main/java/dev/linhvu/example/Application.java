package dev.linhvu.example;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.part.MediaPart;
import org.springframework.ai.chat.messages.part.MessagePart;
import org.springframework.ai.chat.messages.part.TextPart;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.content.Media;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.util.FileCopyUtils;

@SpringBootApplication
public class Application {

	private static final Logger log = LoggerFactory.getLogger(Application.class);


	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Bean
	ApplicationRunner go(ChatClient chatClient) {
		return args -> {
			System.out.println("How can I help?\n");

			try (Scanner scanner = new Scanner(System.in)) {
				while (true) {
					System.out.print("> ");
					if (!scanner.hasNextLine()) break; // to avoid infinite loops in tests
					var input = scanner.nextLine();
					if (input.isBlank()) continue; // allows user to hit return without error

					ChatResponse chatResponse = chatClient.prompt(input)
							.advisors(SessionAdvisors.session("userId:conversationId"))
							.call()
							.chatResponse();

					List<MessagePart> parts = chatResponse.getResult().getOutput().getParts();
					for (MessagePart part : parts) {
						String result = handlePart(part);
						if (!result.isBlank()) {
							System.out.println("\n - " + result);
						}
					}
				}
			}
		};
	}

	String handlePart(MessagePart part) {
		return switch (part) {
			case TextPart text when !text.text().isBlank() -> text.text();
			case MediaPart media -> saveImage(media.media());
			default -> "";
		};
	}

	private String saveImage(Media media) {
		try {
			String filename = "generated-image-" + System.currentTimeMillis() + ".png";
			File file = new File(System.getProperty("user.home") + "/Desktop/spring-ai-recipes/115-hosted-tools-imagegen", filename);
			byte[] bytes = media.getDataAsByteArray();
			FileCopyUtils.copy(bytes, file);
			return "Wrote image to " + file.getAbsolutePath();
		} catch (IOException e) {
			return "Failed to save image";
		}
	}

}
