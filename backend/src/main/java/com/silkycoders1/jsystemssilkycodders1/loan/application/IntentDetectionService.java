package com.silkycoders1.jsystemssilkycodders1.loan.application;

import com.silkycoders1.jsystemssilkycodders1.loan.domain.IntentDetectionResult;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.IntentLabel;
import org.springframework.stereotype.Service;

@Service
public class IntentDetectionService {

	public IntentDetectionResult detect(String message) {
		var normalized = message == null ? "" : message.toLowerCase();
		var loanSignals = normalized.contains("loan")
				|| normalized.contains("credit")
				|| normalized.contains("borrow")
				|| normalized.contains("financing")
				|| normalized.contains("pozycz")
				|| normalized.contains("kredyt")
				|| normalized.contains("finance");

		if (loanSignals) {
			return new IntentDetectionResult(
					IntentLabel.LOAN_APPLICATION,
					0.92,
					true,
					"I can help start the loan application. Please confirm the customer details and complete the form.");
		}

		if (normalized.contains("hours") || normalized.contains("opening") || normalized.contains("branch")) {
			return new IntentDetectionResult(
					IntentLabel.GENERAL_QUESTION,
					0.32,
					false,
					"I can keep the conversation general until the customer is ready to discuss a loan application.");
		}

		return new IntentDetectionResult(
				IntentLabel.OTHER,
				0.24,
				false,
				"I have not detected a loan application request yet.");
	}
}
