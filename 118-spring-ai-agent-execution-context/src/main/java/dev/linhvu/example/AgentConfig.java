package dev.linhvu.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.zalando.logbook.Logbook;
import org.zalando.logbook.okhttp.LogbookInterceptor;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.AgentLifecycleEvent;
import org.springframework.ai.agent.AgentListener;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.graph.GraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.agent.serialization.SerializableStorage;
import org.springframework.ai.agent.session.SessionFeature;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;
import org.springframework.ai.openai.http.okhttp.OpenAiHttpClientBuilderCustomizer;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

	private static final Logger log = LoggerFactory.getLogger(AgentConfig.class);

	private static final SerializableStorage.Key<String> QUESTION =
			SerializableStorage.Key.of("question", String.class);

	@Bean
	OpenAiHttpClientBuilderCustomizer logbookCustomizer(Logbook logbook) {
		return builder -> builder.interceptor(new LogbookInterceptor(logbook)); // OkHttp Interceptor
	}

	@Bean
	SessionRepository sessionRepository() {
		return InMemorySessionRepository.builder().build();
	}

	@Bean
	Agent<String, SupportCategory> classificationAgent(ChatClient.Builder builder) {

		ChatClient chatClient = builder
				.defaultSystem("""
				Classify the customer's support question
				into exactly one of the following categories:
			
				- BILLING: Charges, payments, invoices, and refunds.
				- TECHNICAL: Product usage, errors, and troubleshooting.
				""")
				.build();

		return ChatClientAgent.of(chatClient, SupportCategory.class);
	}

	@Bean
	Agent<String, String> billingAgent(ChatClient.Builder builder) {

		ChatClient chatClient = builder
				.defaultSystem("""
						You are a billing support assistant.
						Write a brief, helpful response to the customer.
						Do not promise refunds. Say that the billing team will review the account.
						""")
				.build();

		return ChatClientAgent.of(chatClient);
	}

	@Bean
	Agent<String, String> technicalAgent(
			ChatClient.Builder builder) {

		ChatClient chatClient = builder
				.defaultSystem("""
						You are a technical support assistant.
						Write a brief, helpful response to the customer.
						Suggest one or two practical troubleshooting steps or
						ask if they have tried turning it off and then back on again.
						""")
				.build();

		return ChatClientAgent.of(chatClient);
	}

	@Bean
	Agent<String, String> customerSupportAgent(
			SessionService sessionService,
			Agent<String, SupportCategory> classificationAgent,
			@Qualifier("billingAgent") Agent<String, String> billingAgent,
			@Qualifier("technicalAgent") Agent<String, String> technicalAgent) {

		Node<String, String> captureQuestion = captureQuestion();
		Node<String, SupportCategory> classify = AgentNodes.subAgent("classify", classificationAgent);
		Node<SupportCategory, String> restoreBilling = restoreQuestion("restoreBilling");
		Node<String, String> billing = AgentNodes.subAgent("billing", billingAgent);
		Node<SupportCategory, String> restoreTechnical = restoreQuestion("restoreTechnical");
		Node<String, String> technical = AgentNodes.subAgent("technical", technicalAgent);

		Graph<String, String> graph = Graph.builder()
				.inputType(String.class)
				.outputType(String.class)
				.build(g -> g
						.edge(g.start, captureQuestion)
						.edge(captureQuestion, classify)
						.conditionalEdge(classify, restoreBilling, c -> c == SupportCategory.BILLING)
						.conditionalEdge(classify, restoreTechnical, c -> c == SupportCategory.TECHNICAL)
						.edge(restoreBilling, billing)
						.edge(restoreTechnical, technical)
						.edge(billing, g.end)
						.edge(technical, g.end));

		return GraphAgent.builder(graph)
				.name("customerSupport")
				.description("Handles customer support requests")
				.enable(new SessionFeature(
						sessionService,
						new TurnCountTrigger(20),
						WindowCompactionStrategy.builder()
								.lastTurns(10)
								.build()))
				.listener(AgentListener.of(
						AgentLifecycleEvent.AgentStartedEvent.class,
						event -> {
							if (!event.path().isEmpty()) {
								log.info("Invoking agent: {}", event.path());
							}
						}
				))
				.build();
	}

	private Node<String, String> captureQuestion() {
		 return AgentNodes.builder("captureQuestion")
				.inputType(String.class)
				.outputType(String.class)
				.action((question, ctx) -> {
					ctx.getStorage().set(QUESTION, question);
					return question;
				})
				.build();
	}

	private Node<SupportCategory, String> restoreQuestion(String name) {
		return AgentNodes.builder(name)
				.inputType(SupportCategory.class)
				.outputType(String.class)
				.action((_, ctx) -> ctx.getStorage().get(QUESTION))
				.build();
	}
}