package com.silkycoders1.jsystemssilkycodders1.loan.application;

import com.silkycoders1.jsystemssilkycodders1.loan.api.*;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.CustomerFinancialSnapshot;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.IdentifierType;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.RecommendationStatus;
import com.silkycoders1.jsystemssilkycodders1.loan.infrastructure.db.LoanJdbcRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class LoanDecisionService {

	private final IntentDetectionService intentDetectionService;
	private final LoanApplicationValidationService loanApplicationValidationService;
	private final EmployeeActionValidationService employeeActionValidationService;
	private final ScoringService scoringService;
	private final LoanJdbcRepository repository;

	public LoanDecisionService(
			IntentDetectionService intentDetectionService,
			LoanApplicationValidationService loanApplicationValidationService,
			EmployeeActionValidationService employeeActionValidationService,
			ScoringService scoringService,
			LoanJdbcRepository repository) {
		this.intentDetectionService = intentDetectionService;
		this.loanApplicationValidationService = loanApplicationValidationService;
		this.employeeActionValidationService = employeeActionValidationService;
		this.scoringService = scoringService;
		this.repository = repository;
	}

	public DetectIntentResponse detectIntent(DetectIntentRequest request) {
		var sessionId = repository.ensureSession(request.sessionId(), request.employeeId());
		var result = intentDetectionService.detect(request.message());

		repository.saveAuditEvent(
				null,
				sessionId,
				"EMPLOYEE",
				request.employeeId(),
				"INTENT_DETECTED",
				Map.of(
						"message", request.message(),
						"intentLabel", result.intentLabel(),
						"intentConfidence", result.intentConfidence()));

		if (result.showLoanForm()) {
			repository.saveAuditEvent(
					null,
					sessionId,
					"SYSTEM",
					request.employeeId(),
					"FORM_DISPLAYED",
					Map.of("intentLabel", result.intentLabel(), "formVersion", "mvp-v1"));
		}

		return new DetectIntentResponse(sessionId, result.intentLabel(), result.intentConfidence(), result.showLoanForm(), result.assistantMessage());
	}

	public PrefillCustomerResponse prefillCustomer(PrefillCustomerRequest request) {
		var sessionId = repository.ensureSession(request.sessionId(), request.employeeId());
		var response = repository.findCustomerByIdentifier(request.identifierType(), request.identifierValue())
				.orElseThrow(() -> new IllegalArgumentException("Customer not found for the provided identifier."));

		repository.saveAuditEvent(
				null,
				sessionId,
				"SYSTEM",
				request.employeeId(),
				"CUSTOMER_DATA_RETRIEVED",
				Map.of(
						"customerId", response.customerId(),
						"identifierType", request.identifierType(),
						"identifierValue", request.identifierValue()));

		return response;
	}

	public SubmitLoanApplicationResponse submitApplication(SubmitLoanApplicationRequest request) {
		var sessionId = repository.ensureSession(request.sessionId(), request.employeeId());
		var validationErrors = loanApplicationValidationService.validate(request);
		if (!validationErrors.isEmpty()) {
			repository.saveAuditEvent(
					null,
					sessionId,
					"EMPLOYEE",
					request.employeeId(),
					"VALIDATION_FAILED",
					Map.of("errors", validationErrors));
			return new SubmitLoanApplicationResponse(false, validationErrors, null);
		}

		var customer = repository.findCustomerByIdentifier(request.identifierType(), request.identifierValue()).orElse(null);
		var snapshot = mergeSnapshot(customer, request);
		var loanProductId = repository.findLoanProductId(request.loanType())
				.orElseThrow(() -> new IllegalArgumentException("Unsupported loan type: " + request.loanType()));
		var applicationId = repository.createLoanApplication(
				sessionId,
				request.employeeId(),
				customer == null ? null : customer.customerId(),
				loanProductId,
				request.requestedAmount(),
				request.requestedTermMonths(),
				request.declaredPurpose(),
				"RECOMMENDATION_GENERATED");

		repository.saveAuditEvent(applicationId, sessionId, "EMPLOYEE", request.employeeId(), "FORM_SUBMITTED", request);
		repository.saveFormSnapshot(applicationId, customer, request, List.of());

		var scoringResult = scoringService.score(snapshot, request.requestedAmount(), request.requestedTermMonths());
		repository.saveAuditEvent(
				applicationId,
				sessionId,
				"SYSTEM",
				request.employeeId(),
				"SCORE_CALCULATED",
				Map.of("score", scoringResult.score(), "status", scoringResult.status().apiValue()));
		repository.saveDecisionResult(
				applicationId,
				scoringResult.score(),
				scoringResult.status().apiValue(),
				scoringResult.topFactors(),
				scoringResult.explanation(),
				scoringResult.nextSteps());
		repository.saveAuditEvent(
				applicationId,
				sessionId,
				"SYSTEM",
				request.employeeId(),
				"RECOMMENDATION_GENERATED",
				Map.of(
						"status", scoringResult.status().apiValue(),
						"topFactors", scoringResult.topFactors(),
						"nextSteps", scoringResult.nextSteps()));

		var recommendation = new LoanRecommendationResponse(
				applicationId,
				scoringResult.status().apiValue(),
				scoringResult.score(),
				scoringResult.topFactors(),
				scoringResult.explanation(),
				scoringResult.nextSteps());
		return new SubmitLoanApplicationResponse(true, List.of(), recommendation);
	}

	public RecordEmployeeActionResponse recordEmployeeAction(String applicationId, RecordEmployeeActionRequest request) {
		employeeActionValidationService.validate(request);
		repository.updateApplicationStatus(applicationId, request.action().name());
		var sessionId = repository.findSessionIdByApplicationId(applicationId)
				.orElseThrow(() -> new IllegalArgumentException("Application not found."));
		repository.saveAuditEvent(
				applicationId,
				sessionId,
				"EMPLOYEE",
				request.employeeId(),
				"EMPLOYEE_ACTION_RECORDED",
				Map.of(
						"action", request.action(),
						"overrideReason", request.overrideReason(),
						"note", request.note()));
		return new RecordEmployeeActionResponse(true);
	}

	private CustomerFinancialSnapshot mergeSnapshot(PrefillCustomerResponse prefill, SubmitLoanApplicationRequest request) {
		if (prefill == null) {
			return new CustomerFinancialSnapshot(
					null,
					request.employmentStatus(),
					request.employmentMonths(),
					request.monthlyIncomeNet(),
					request.monthlyExpenses(),
					request.existingLiabilitiesTotal(),
					request.hasIncomeVerification(),
					request.creditHistoryLengthMonths(),
					0,
					false);
		}

		return new CustomerFinancialSnapshot(
				prefill.customerId(),
				coalesce(request.employmentStatus(), prefill.employmentStatus()),
				coalesce(request.employmentMonths(), prefill.employmentMonths()),
				coalesce(request.monthlyIncomeNet(), prefill.monthlyIncomeNet()),
				coalesce(request.monthlyExpenses(), prefill.monthlyExpenses()),
				coalesce(request.existingLiabilitiesTotal(), prefill.existingLiabilitiesTotal()),
				coalesce(request.hasIncomeVerification(), prefill.hasIncomeVerification()),
				coalesce(request.creditHistoryLengthMonths(), prefill.creditHistoryLengthMonths()),
				prefill.latePayments12m() == null ? 0 : prefill.latePayments12m(),
				Boolean.TRUE.equals(prefill.delinquencyFlag()));
	}

	private <T> T coalesce(T first, T second) {
		return first != null ? first : second;
	}
}
