package com.silkycoders1.jsystemssilkycodders1.loan.application;

import com.silkycoders1.jsystemssilkycodders1.loan.api.SubmitLoanApplicationRequest;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.IdentifierType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoanApplicationValidationServiceTests {

	private final LoanApplicationValidationService service = new LoanApplicationValidationService();

	@Test
	void validateShouldReturnFieldErrorsForMissingAndOutOfRangeValues() {
		var request = new SubmitLoanApplicationRequest(
				"session-1",
				"demo-employee-1",
				IdentifierType.PESEL,
				"",
				"PERSONAL_LOAN",
				999,
				0,
				null,
				null,
				null,
				null,
				null,
				null,
				null,
				null,
				null);

		var result = service.validate(request);

		assertThat(result).extracting(ValidationError::field)
				.contains("identifierValue", "requestedAmount", "requestedTermMonths", "declaredPurpose");
	}
}
