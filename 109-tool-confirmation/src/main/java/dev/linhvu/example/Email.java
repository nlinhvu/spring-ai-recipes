package dev.linhvu.example;

public record Email(
		String recipient,
		String subject,
		String body) {}
