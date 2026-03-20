package com.silkycoders1.jsystemssilkycodders1.loan.api;

import java.util.List;

public record LoanRecommendationResponse(
		String applicationId,
		String status,
		int score,
		List<String> topFactors,
		String explanation,
		String nextSteps) {
}
