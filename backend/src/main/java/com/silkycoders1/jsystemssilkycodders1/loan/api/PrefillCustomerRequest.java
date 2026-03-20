package com.silkycoders1.jsystemssilkycodders1.loan.api;

import com.silkycoders1.jsystemssilkycodders1.loan.domain.IdentifierType;

public record PrefillCustomerRequest(
		String sessionId,
		String employeeId,
		IdentifierType identifierType,
		String identifierValue) {
}
