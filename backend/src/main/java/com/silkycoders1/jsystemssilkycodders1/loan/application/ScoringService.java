package com.silkycoders1.jsystemssilkycodders1.loan.application;

import com.silkycoders1.jsystemssilkycodders1.loan.domain.CustomerFinancialSnapshot;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.RecommendationStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ScoringService {

	public ScoringResult score(CustomerFinancialSnapshot snapshot, double requestedAmount, int requestedTermMonths) {
		var projectedInstallment = requestedAmount / Math.max(requestedTermMonths, 1) * 1.08;
		var income = snapshot.monthlyIncomeNet() == null ? 0D : snapshot.monthlyIncomeNet();
		var expenses = snapshot.monthlyExpenses() == null ? 0D : snapshot.monthlyExpenses();
		var liabilities = snapshot.existingLiabilitiesTotal() == null ? 0D : snapshot.existingLiabilitiesTotal();
		var employmentMonths = snapshot.employmentMonths() == null ? 0 : snapshot.employmentMonths();
		var latePayments = snapshot.latePayments12m() == null ? 0 : snapshot.latePayments12m();
		var delinquency = Boolean.TRUE.equals(snapshot.delinquencyFlag());
		var hasIncomeVerification = Boolean.TRUE.equals(snapshot.hasIncomeVerification());
		var creditHistoryMonths = snapshot.creditHistoryLengthMonths() == null ? 0 : snapshot.creditHistoryLengthMonths();
		var disposableIncome = income - expenses - liabilities;
		var debtToIncome = income <= 0 ? 1D : (liabilities + projectedInstallment) / income;

		var score = 100;
		var factors = new ArrayList<String>();
		var nextSteps = new ArrayList<String>();
		RecommendationStatus status;

		if (!hasIncomeVerification) {
			score -= 20;
			factors.add("Income verification is missing.");
			nextSteps.add("Collect latest income documentation.");
		}
		if (employmentMonths < 6) {
			score -= 15;
			factors.add("Employment history is shorter than six months.");
			nextSteps.add("Confirm employment duration with updated evidence.");
		}
		if (delinquency || latePayments >= 2) {
			score -= 40;
			factors.add("Recent repayment issues materially increase risk.");
		}
		if (debtToIncome > 0.55) {
			score -= 25;
			factors.add("Debt-to-income ratio exceeds the MVP threshold.");
		}
		if (disposableIncome < projectedInstallment) {
			score -= 25;
			factors.add("Disposable income does not cover the projected installment.");
		}
		if (!delinquency && latePayments == 0 && creditHistoryMonths > 24) {
			score += 10;
			factors.add("Clean repayment history supports the application.");
		}

		if (snapshot.employmentStatus() == null || income <= 0) {
			status = RecommendationStatus.NEEDS_VERIFICATION;
			nextSteps.add("Confirm employment status and net income.");
		} else if (!hasIncomeVerification || employmentMonths < 6) {
			status = RecommendationStatus.NEEDS_VERIFICATION;
		} else if (delinquency || latePayments >= 2 || debtToIncome > 0.55 || disposableIncome < projectedInstallment) {
			status = RecommendationStatus.REJECT;
		} else if (debtToIncome <= 0.35 && creditHistoryMonths >= 24) {
			status = RecommendationStatus.APPROVE;
		} else {
			status = RecommendationStatus.NEEDS_VERIFICATION;
			nextSteps.add("Review affordability and supporting evidence manually.");
		}

		if (factors.isEmpty()) {
			factors.add("The application data is limited and needs manual assessment.");
		}

		var explanation = switch (status) {
			case APPROVE -> "Affordability and repayment history are strong enough for a preliminary approval recommendation.";
			case REJECT -> "The current financial profile does not meet the MVP affordability and repayment thresholds.";
			case NEEDS_VERIFICATION -> "The application needs additional review before a reliable recommendation can be finalized.";
		};

		if (nextSteps.isEmpty()) {
			nextSteps.add(status == RecommendationStatus.APPROVE
					? "Proceed with the standard internal approval steps."
					: "Escalate the case for manual verification.");
		}

		return new ScoringResult(status, score, List.copyOf(factors), explanation, String.join(" ", nextSteps), "mvp-rules-v1");
	}
}
