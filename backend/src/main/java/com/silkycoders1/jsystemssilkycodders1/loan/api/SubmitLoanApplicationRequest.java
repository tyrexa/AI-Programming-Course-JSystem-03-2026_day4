package com.silkycoders1.jsystemssilkycodders1.loan.api;

import com.silkycoders1.jsystemssilkycodders1.loan.domain.IdentifierType;

public record SubmitLoanApplicationRequest(
		String sessionId,
		String employeeId,
		IdentifierType identifierType,
		String identifierValue,
		String loanType,
		Integer requestedAmount,
		Integer requestedTermMonths,
		String declaredPurpose,
		String fullName,
		String employmentStatus,
		Integer employmentMonths,
		Double monthlyIncomeNet,
		Double monthlyExpenses,
		Double existingLiabilitiesTotal,
		Boolean hasIncomeVerification,
		Integer creditHistoryLengthMonths) {
}
