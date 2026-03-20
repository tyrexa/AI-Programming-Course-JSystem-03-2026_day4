package com.silkycoders1.jsystemssilkycodders1.loan.api;

import com.silkycoders1.jsystemssilkycodders1.loan.application.ValidationError;

import java.util.List;

public record SubmitLoanApplicationResponse(
		boolean valid,
		List<ValidationError> validationErrors,
		LoanRecommendationResponse recommendation) {
}
