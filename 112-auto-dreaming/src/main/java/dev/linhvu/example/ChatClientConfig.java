package dev.linhvu.example;

import org.springaicommunity.agent.advisors.AutoMemoryToolsAdvisor;
import org.springaicommunity.agent.dream.AutoDreamAdvisor;
import org.springaicommunity.agent.dream.AutoDreamService;
import org.springaicommunity.agent.dream.DreamTriggers;
import org.zalando.logbook.Logbook;
import org.zalando.logbook.okhttp.LogbookInterceptor;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientBuilderCustomizer;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.http.okhttp.OpenAiHttpClientBuilderCustomizer;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

	@Bean
	ChatClient chatClient(ChatClient.Builder chatClientBuilder) {
		return chatClientBuilder.build();
	}

	@Bean
	OpenAiHttpClientBuilderCustomizer logbookCustomizer(Logbook logbook) {
		return builder -> builder.interceptor(new LogbookInterceptor(logbook)); // OkHttp Interceptor
	}

	@Bean
	SessionRepository sessionRepository() {
		return InMemorySessionRepository.builder().build();
	}

	@Bean
	ChatClientBuilderCustomizer chatMemoryCustomizer(SessionService sessionService) {
		return builder -> builder.defaultAdvisors(SessionAdvisors.builder(sessionService).build());
	}

	@Bean
	ChatClientBuilderCustomizer longTermMemoryCustomizer(@Value("${agent.memories.dir}") String rootMemoriesDirectory) {
		return builder -> {
			builder.defaultAdvisors(
					AutoMemoryToolsAdvisor.builder()
							.memoriesRootDirectory(rootMemoriesDirectory)
							.build()
			);
		};
	}

//	@Bean
//	ChatClientBuilderCustomizer addAutoDreamService(ChatModel model, @Value("${agent.memories.dir}") String rootMemoriesDirectory) {
//		return builder -> {
//			AutoDreamService dreamService = AutoDreamService.builder(ChatClient.builder(model)).build();
//
//			AutoDreamAdvisor dreamAdvisor =
//					AutoDreamAdvisor.builder()
//							.memoriesRootDirectory(rootMemoriesDirectory)
//							.dreamService(dreamService)
//							.dreamTrigger(DreamTriggers.hoursAndSessions(24, 5))
//							.build();
//
//			builder.defaultAdvisors(dreamAdvisor);
//		};
//	}
}
