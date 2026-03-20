package com.silkycoders1.jsystemssilkycodders1.loan.application;

import com.silkycoders1.jsystemssilkycodders1.loan.domain.RecommendationStatus;

import java.util.List;

public record ScoringResult(
		RecommendationStatus status,
		int score,
		List<String> topFactors,
		String explanation,
		String nextSteps,
		String ruleSetVersion) {
}
