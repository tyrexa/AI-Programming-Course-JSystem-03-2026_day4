package com.silkycoders1.jsystemssilkycodders1.loan.application;

import com.silkycoders1.jsystemssilkycodders1.loan.domain.IntentLabel;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IntentDetectionServiceTests {

	private final IntentDetectionService service = new IntentDetectionService();

	@Test
	void detectShouldTriggerLoanFlowWhenLoanRequestIsExplicit() {
		var result = service.detect("I want to apply for a personal loan of 20000");

		assertThat(result.intentLabel()).isEqualTo(IntentLabel.LOAN_APPLICATION);
		assertThat(result.showLoanForm()).isTrue();
		assertThat(result.intentConfidence()).isGreaterThanOrEqualTo(0.75);
	}

	@Test
	void detectShouldKeepGeneralChatForNonLoanMessage() {
		var result = service.detect("What are your branch opening hours tomorrow?");

		assertThat(result.intentLabel()).isEqualTo(IntentLabel.GENERAL_QUESTION);
		assertThat(result.showLoanForm()).isFalse();
		assertThat(result.intentConfidence()).isLessThan(0.75);
	}
}
