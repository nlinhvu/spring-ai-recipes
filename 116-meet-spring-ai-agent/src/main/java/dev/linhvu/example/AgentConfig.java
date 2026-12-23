package dev.linhvu.example;

import org.zalando.logbook.Logbook;
import org.zalando.logbook.okhttp.LogbookInterceptor;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.session.SessionFeature;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.http.okhttp.OpenAiHttpClientBuilderCustomizer;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

	@Bean
	OpenAiHttpClientBuilderCustomizer logbookCustomizer(Logbook logbook) {
		return builder -> builder.interceptor(new LogbookInterceptor(logbook)); // OkHttp Interceptor
	}

	@Bean
	SessionRepository sessionRepository() {
		return InMemorySessionRepository.builder().build();
	}

	@Bean
	Agent<String, GameSelections> boardGameAgent(ChatClient.Builder builder, SessionService sessionService) {
		ChatClient chatClient = builder
				.defaultSystem("""
						You are a board game expert.
						Recommend board games based on the user's
						preferences, player count, and available time.
						""")
				.build();

		return ChatClientAgent.builder(chatClient)
				.name("boardGameAgent")
				.description("Recommend board games")
				.enable(new SessionFeature(
						sessionService,
						new TurnCountTrigger(20),
						WindowCompactionStrategy.builder()
								.lastTurns(10)
								.build())
				)
				.outputType(GameSelections.class)
				.build();
	}
}
