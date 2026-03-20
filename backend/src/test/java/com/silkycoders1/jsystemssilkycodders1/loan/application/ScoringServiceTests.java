package com.silkycoders1.jsystemssilkycodders1.loan.application;

import com.silkycoders1.jsystemssilkycodders1.loan.domain.CustomerFinancialSnapshot;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.RecommendationStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ScoringServiceTests {

	private final ScoringService service = new ScoringService();

	@Test
	void scoreShouldApproveStrongApplicant() {
		var snapshot = new CustomerFinancialSnapshot(
				"customer-1",
				"EMPLOYED",
				36,
				12000D,
				3500D,
				1000D,
				true,
				48,
				0,
				false);

		var result = service.score(snapshot, 20000, 24);

		assertThat(result.status()).isEqualTo(RecommendationStatus.APPROVE);
		assertThat(result.score()).isGreaterThanOrEqualTo(70);
		assertThat(result.topFactors()).isNotEmpty();
	}

	@Test
	void scoreShouldReturnNeedsVerificationWhenIncomeVerificationIsMissing() {
		var snapshot = new CustomerFinancialSnapshot(
				"customer-2",
				"SELF_EMPLOYED",
				24,
				7000D,
				2500D,
				500D,
				false,
				24,
				0,
				false);

		var result = service.score(snapshot, 15000, 24);

		assertThat(result.status()).isEqualTo(RecommendationStatus.NEEDS_VERIFICATION);
		assertThat(result.nextSteps()).contains("income");
	}
}
