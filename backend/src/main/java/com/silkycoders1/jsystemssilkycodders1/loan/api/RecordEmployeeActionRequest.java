package com.silkycoders1.jsystemssilkycodders1.loan.api;

import com.silkycoders1.jsystemssilkycodders1.loan.domain.EmployeeActionType;

public record RecordEmployeeActionRequest(
		EmployeeActionType action,
		String employeeId,
		String overrideReason,
		String note) {
}
