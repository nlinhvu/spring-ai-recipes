package dev.linhvu.example;

public record GameSelection(
		String title,
		int playerCount,
		int estimatedPlayTimeMinutes,
		String reason) {}
