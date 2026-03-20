package com.silkycoders1.jsystemssilkycodders1.loan.domain;

public record CustomerFinancialSnapshot(
		String customerId,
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
