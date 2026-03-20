package com.silkycoders1.jsystemssilkycodders1.loan.api;

import com.silkycoders1.jsystemssilkycodders1.loan.domain.IdentifierType;

public record PrefillCustomerResponse(
		String customerId,
		String fullName,
		IdentifierType identifierType,
		String identifierValue,
		String customerType,
		String employmentStatus,
		Integer employmentMonths,
		Double monthlyIncomeNet,
		Double monthlyExpenses,
		Double existingLiabilitiesTotal,
		Boolean hasIncomeVerification,
		Integer creditHistoryLengthMonths,
		Integer latePayments12m,
		Boolean delinquencyFlag) {
}
