package com.silkycoders1.jsystemssilkycodders1.loan.application;

import com.silkycoders1.jsystemssilkycodders1.loan.api.RecordEmployeeActionRequest;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.EmployeeActionType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmployeeActionValidationServiceTests {

	private final EmployeeActionValidationService service = new EmployeeActionValidationService();

	@Test
	void validateShouldRejectOverrideWithoutReason() {
		var request = new RecordEmployeeActionRequest(EmployeeActionType.OVERRIDE_RECOMMENDATION, "demo-employee-1", null, null);

		assertThatThrownBy(() -> service.validate(request))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("override reason");
	}
}
