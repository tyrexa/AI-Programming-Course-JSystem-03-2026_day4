package com.silkycoders1.jsystemssilkycodders1.loan.application;

import com.silkycoders1.jsystemssilkycodders1.loan.api.RecordEmployeeActionRequest;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.EmployeeActionType;
import org.springframework.stereotype.Service;

@Service
public class EmployeeActionValidationService {

	public void validate(RecordEmployeeActionRequest request) {
		if (request.action() == null) {
			throw new IllegalArgumentException("employee action is required");
		}
		if (request.action() == EmployeeActionType.OVERRIDE_RECOMMENDATION
				&& (request.overrideReason() == null || request.overrideReason().isBlank())) {
			throw new IllegalArgumentException("override reason is required");
		}
	}
}
