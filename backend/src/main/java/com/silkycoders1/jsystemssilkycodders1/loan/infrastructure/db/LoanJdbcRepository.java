package com.silkycoders1.jsystemssilkycodders1.loan.infrastructure.db;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.silkycoders1.jsystemssilkycodders1.loan.api.PrefillCustomerResponse;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.CustomerFinancialSnapshot;
import com.silkycoders1.jsystemssilkycodders1.loan.domain.IdentifierType;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class LoanJdbcRepository {

	private final NamedParameterJdbcTemplate jdbcTemplate;
	private final ObjectMapper objectMapper;

	public LoanJdbcRepository(NamedParameterJdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
		this.jdbcTemplate = jdbcTemplate;
		this.objectMapper = objectMapper;
	}

	public String ensureSession(String sessionId, String employeeId) {
		var resolvedSessionId = sessionId == null || sessionId.isBlank() ? UUID.randomUUID().toString() : sessionId;
		var count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM chat_sessions WHERE id = :sessionId",
				Map.of("sessionId", resolvedSessionId),
				Integer.class);

		if (count != null && count == 0) {
			jdbcTemplate.update(
					"""
					INSERT INTO chat_sessions (id, employee_id, status, created_at)
					VALUES (:id, :employeeId, :status, :createdAt)
					""",
					new MapSqlParameterSource()
							.addValue("id", resolvedSessionId)
							.addValue("employeeId", normalizeEmployeeId(employeeId))
							.addValue("status", "ACTIVE")
							.addValue("createdAt", LocalDateTime.now()));
		}

		return resolvedSessionId;
	}

	public Optional<PrefillCustomerResponse> findCustomerByIdentifier(IdentifierType identifierType, String identifierValue) {
		var identifierColumn = identifierType == IdentifierType.VAT_ID ? "vat_id" : "pesel";
		var sql = """
				SELECT c.id, c.full_name, c.customer_type, c.pesel, c.vat_id,
				       f.employment_status, f.employment_months, f.monthly_income_net, f.monthly_expenses,
				       f.existing_liabilities_total, f.has_income_verification, f.credit_history_length_months,
				       r.late_payments_12m, r.delinquency_flag
				FROM customers c
				LEFT JOIN customer_financial_profiles f ON f.customer_id = c.id
				LEFT JOIN repayment_history r ON r.customer_id = c.id
				WHERE c.%s = :identifierValue
				""".formatted(identifierColumn);

		var rows = jdbcTemplate.query(sql, Map.of("identifierValue", identifierValue), this::mapPrefill);
		return rows.stream().findFirst();
	}

	public Optional<String> findLoanProductId(String productCode) {
		var rows = jdbcTemplate.queryForList(
				"SELECT id FROM loan_products WHERE product_code = :productCode",
				Map.of("productCode", productCode),
				String.class);
		return rows.stream().findFirst();
	}

	public String createLoanApplication(
			String sessionId,
			String employeeId,
			String customerId,
			String loanProductId,
			int requestedAmount,
			int requestedTermMonths,
			String declaredPurpose,
			String status) {
		var applicationId = UUID.randomUUID().toString();
		jdbcTemplate.update(
				"""
				INSERT INTO loan_applications (
				    id, customer_id, chat_session_id, loan_product_id, requested_amount, requested_term_months,
				    declared_purpose, submitted_by_employee_id, status, created_at
				) VALUES (
				    :id, :customerId, :sessionId, :loanProductId, :requestedAmount, :requestedTermMonths,
				    :declaredPurpose, :employeeId, :status, :createdAt
				)
				""",
				new MapSqlParameterSource()
						.addValue("id", applicationId)
						.addValue("customerId", customerId)
						.addValue("sessionId", sessionId)
						.addValue("loanProductId", loanProductId)
						.addValue("requestedAmount", requestedAmount)
						.addValue("requestedTermMonths", requestedTermMonths)
						.addValue("declaredPurpose", declaredPurpose)
						.addValue("employeeId", normalizeEmployeeId(employeeId))
						.addValue("status", status)
						.addValue("createdAt", LocalDateTime.now()));
		return applicationId;
	}

	public void saveFormSnapshot(String applicationId, Object prefilled, Object submitted, List<?> validationErrors) {
		jdbcTemplate.update(
				"""
				INSERT INTO application_form_snapshots (
				    id, application_id, form_version, prefilled_json, submitted_json, validation_errors_json, created_at
				) VALUES (
				    :id, :applicationId, :formVersion, CAST(:prefilled AS jsonb), CAST(:submitted AS jsonb),
				    CAST(:validationErrors AS jsonb), :createdAt
				)
				""",
				new MapSqlParameterSource()
						.addValue("id", UUID.randomUUID().toString())
						.addValue("applicationId", applicationId)
						.addValue("formVersion", "mvp-v1")
						.addValue("prefilled", toJson(prefilled))
						.addValue("submitted", toJson(submitted))
						.addValue("validationErrors", toJson(validationErrors))
						.addValue("createdAt", LocalDateTime.now()));
	}

	public void saveDecisionResult(String applicationId, int score, String status, List<String> topFactors, String explanation, String nextSteps) {
		jdbcTemplate.update(
				"""
				INSERT INTO decision_results (
				    id, application_id, rule_set_version, deterministic_score, llm_risk_label, llm_confidence,
				    recommendation, top_factors_json, explanation_text, next_steps_text, created_at
				) VALUES (
				    :id, :applicationId, :ruleSetVersion, :score, :riskLabel, :llmConfidence,
				    :recommendation, CAST(:topFactors AS jsonb), :explanationText, :nextStepsText, :createdAt
				)
				""",
				new MapSqlParameterSource()
						.addValue("id", UUID.randomUUID().toString())
						.addValue("applicationId", applicationId)
						.addValue("ruleSetVersion", "mvp-rules-v1")
						.addValue("score", score)
						.addValue("riskLabel", status)
						.addValue("llmConfidence", 0.0)
						.addValue("recommendation", status)
						.addValue("topFactors", toJson(topFactors))
						.addValue("explanationText", explanation)
						.addValue("nextStepsText", nextSteps)
						.addValue("createdAt", LocalDateTime.now()));
	}

	public void updateApplicationStatus(String applicationId, String status) {
		jdbcTemplate.update(
				"UPDATE loan_applications SET status = :status WHERE id = :applicationId",
				Map.of("status", status, "applicationId", applicationId));
	}

	public Optional<String> findSessionIdByApplicationId(String applicationId) {
		var rows = jdbcTemplate.queryForList(
				"SELECT chat_session_id FROM loan_applications WHERE id = :applicationId",
				Map.of("applicationId", applicationId),
				String.class);
		return rows.stream().findFirst();
	}

	public void saveAuditEvent(String applicationId, String sessionId, String actorType, String actorId, String eventType, Object payload) {
		jdbcTemplate.update(
				"""
				INSERT INTO audit_events (
				    id, application_id, chat_session_id, actor_type, actor_id, event_type, payload_json, created_at
				) VALUES (
				    :id, :applicationId, :sessionId, :actorType, :actorId, :eventType, CAST(:payload AS jsonb), :createdAt
				)
				""",
				new MapSqlParameterSource()
						.addValue("id", UUID.randomUUID().toString())
						.addValue("applicationId", applicationId)
						.addValue("sessionId", sessionId)
						.addValue("actorType", actorType)
						.addValue("actorId", normalizeEmployeeId(actorId))
						.addValue("eventType", eventType)
						.addValue("payload", toJson(payload))
						.addValue("createdAt", LocalDateTime.now()));
	}

	public Optional<CustomerFinancialSnapshot> loadMergedSnapshot(String customerId) {
		var rows = jdbcTemplate.query(
				"""
				SELECT f.customer_id, f.employment_status, f.employment_months, f.monthly_income_net, f.monthly_expenses,
				       f.existing_liabilities_total, f.has_income_verification, f.credit_history_length_months,
				       r.late_payments_12m, r.delinquency_flag
				FROM customer_financial_profiles f
				LEFT JOIN repayment_history r ON r.customer_id = f.customer_id
				WHERE f.customer_id = :customerId
				""",
				Map.of("customerId", customerId),
				this::mapSnapshot);
		return rows.stream().findFirst();
	}

	private PrefillCustomerResponse mapPrefill(ResultSet resultSet, int rowNum) throws SQLException {
		var identifierType = resultSet.getString("pesel") != null ? IdentifierType.PESEL : IdentifierType.VAT_ID;
		var identifierValue = identifierType == IdentifierType.PESEL ? resultSet.getString("pesel") : resultSet.getString("vat_id");
		return new PrefillCustomerResponse(
				resultSet.getString("id"),
				resultSet.getString("full_name"),
				identifierType,
				identifierValue,
				resultSet.getString("customer_type"),
				resultSet.getString("employment_status"),
				nullableInteger(resultSet, "employment_months"),
				nullableDouble(resultSet, "monthly_income_net"),
				nullableDouble(resultSet, "monthly_expenses"),
				nullableDouble(resultSet, "existing_liabilities_total"),
				(Boolean) resultSet.getObject("has_income_verification"),
				nullableInteger(resultSet, "credit_history_length_months"),
				nullableInteger(resultSet, "late_payments_12m"),
				(Boolean) resultSet.getObject("delinquency_flag"));
	}

	private CustomerFinancialSnapshot mapSnapshot(ResultSet resultSet, int rowNum) throws SQLException {
		return new CustomerFinancialSnapshot(
				resultSet.getString("customer_id"),
				resultSet.getString("employment_status"),
				nullableInteger(resultSet, "employment_months"),
				nullableDouble(resultSet, "monthly_income_net"),
				nullableDouble(resultSet, "monthly_expenses"),
				nullableDouble(resultSet, "existing_liabilities_total"),
				(Boolean) resultSet.getObject("has_income_verification"),
				nullableInteger(resultSet, "credit_history_length_months"),
				nullableInteger(resultSet, "late_payments_12m"),
				(Boolean) resultSet.getObject("delinquency_flag"));
	}

	private Integer nullableInteger(ResultSet resultSet, String column) throws SQLException {
		var value = (Integer) resultSet.getObject(column);
		return resultSet.wasNull() ? null : value;
	}

	private Double nullableDouble(ResultSet resultSet, String column) throws SQLException {
		var value = resultSet.getBigDecimal(column);
		return value == null ? null : value.doubleValue();
	}

	private String toJson(Object value) {
		try {
			return objectMapper.writeValueAsString(value == null ? Map.of() : value);
		} catch (JsonProcessingException exception) {
			throw new IllegalStateException("Unable to serialize payload to JSON", exception);
		}
	}

	private String normalizeEmployeeId(String employeeId) {
		return employeeId == null || employeeId.isBlank() ? "demo-employee-1" : employeeId;
	}
}
