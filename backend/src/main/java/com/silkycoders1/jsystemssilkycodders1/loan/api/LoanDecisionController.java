package com.silkycoders1.jsystemssilkycodders1.loan.api;

import com.silkycoders1.jsystemssilkycodders1.loan.application.LoanDecisionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loan")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class LoanDecisionController {

	private final LoanDecisionService loanDecisionService;

	public LoanDecisionController(LoanDecisionService loanDecisionService) {
		this.loanDecisionService = loanDecisionService;
	}

	@PostMapping("/intents")
	public DetectIntentResponse detectIntent(@RequestBody DetectIntentRequest request) {
		return loanDecisionService.detectIntent(request);
	}

	@PostMapping("/prefill")
	public PrefillCustomerResponse prefillCustomer(@RequestBody PrefillCustomerRequest request) {
		return loanDecisionService.prefillCustomer(request);
	}

	@PostMapping("/applications")
	public SubmitLoanApplicationResponse submitApplication(@RequestBody SubmitLoanApplicationRequest request) {
		return loanDecisionService.submitApplication(request);
	}

	@PostMapping("/applications/{applicationId}/actions")
	public RecordEmployeeActionResponse recordEmployeeAction(
			@PathVariable String applicationId,
			@RequestBody RecordEmployeeActionRequest request) {
		return loanDecisionService.recordEmployeeAction(applicationId, request);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException exception) {
		return ResponseEntity.badRequest().body(exception.getMessage());
	}
}
