package com.silkycoders1.jsystemssilkycodders1.loan.domain;

public enum RecommendationStatus {
	APPROVE("Approve"),
	REJECT("Reject"),
	NEEDS_VERIFICATION("Needs Verification");

	private final String apiValue;

	RecommendationStatus(String apiValue) {
		this.apiValue = apiValue;
	}

	public String apiValue() {
		return apiValue;
	}
}
