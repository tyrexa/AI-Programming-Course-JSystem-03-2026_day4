package com.silkycoders1.jsystemssilkycodders1.loan.application;

import com.silkycoders1.jsystemssilkycodders1.loan.api.SubmitLoanApplicationRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LoanApplicationValidationService {

	public List<ValidationError> validate(SubmitLoanApplicationRequest request) {
		var errors = new ArrayList<ValidationError>();

		if (isBlank(request.identifierValue())) {
			errors.add(new ValidationError("identifierValue", "required", "Customer identifier is required."));
		}
		if (isBlank(request.loanType())) {
			errors.add(new ValidationError("loanType", "required", "Loan type is required."));
		}
		if (request.requestedAmount() == null || request.requestedAmount() < 1000 || request.requestedAmount() > 80000) {
			errors.add(new ValidationError("requestedAmount", "range", "Requested amount must be between 1000 and 80000."));
		}
		if (request.requestedTermMonths() == null || request.requestedTermMonths() < 6 || request.requestedTermMonths() > 84) {
			errors.add(new ValidationError("requestedTermMonths", "range", "Requested term must be between 6 and 84 months."));
		}
		if (isBlank(request.declaredPurpose())) {
			errors.add(new ValidationError("declaredPurpose", "required", "Declared purpose is required."));
		}

		return List.copyOf(errors);
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
