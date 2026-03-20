package com.silkycoders1.jsystemssilkycodders1.loan.api;

import com.silkycoders1.jsystemssilkycodders1.loan.domain.IntentLabel;

public record DetectIntentResponse(
		String sessionId,
		IntentLabel intentLabel,
		double intentConfidence,
		boolean showLoanForm,
		String assistantMessage) {
}
