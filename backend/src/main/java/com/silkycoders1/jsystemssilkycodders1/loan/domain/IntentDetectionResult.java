package com.silkycoders1.jsystemssilkycodders1.loan.domain;

public record IntentDetectionResult(
		IntentLabel intentLabel,
		double intentConfidence,
		boolean showLoanForm,
		String assistantMessage) {
}
