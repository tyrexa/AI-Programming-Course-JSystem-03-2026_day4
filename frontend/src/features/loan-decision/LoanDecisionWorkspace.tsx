"use client";

import { useCopilotChat } from "@copilotkit/react-core";
import { MessageRole, TextMessage } from "@copilotkit/runtime-client-gql";
import React, { FormEvent, useMemo, useState } from "react";

type IdentifierType = "PESEL" | "VAT_ID";
type RecommendationStatus = "Approve" | "Reject" | "Needs Verification";
type EmployeeAction = "ACCEPT_RECOMMENDATION" | "REJECT_RECOMMENDATION" | "OVERRIDE_RECOMMENDATION";

type IntentResponse = {
  sessionId: string;
  intentLabel: string;
  intentConfidence: number;
  showLoanForm: boolean;
};

type PrefillResponse = {
  customerId: string;
  fullName: string;
  identifierType: IdentifierType;
  identifierValue: string;
  customerType: string;
  employmentStatus?: string | null;
  employmentMonths?: number | null;
  monthlyIncomeNet?: number | null;
  monthlyExpenses?: number | null;
  existingLiabilitiesTotal?: number | null;
  hasIncomeVerification?: boolean | null;
  creditHistoryLengthMonths?: number | null;
  latePayments12m?: number | null;
  delinquencyFlag?: boolean | null;
};

type RecommendationResponse = {
  applicationId: string;
  status: RecommendationStatus;
  score: number;
  topFactors: string[];
  explanation: string;
  nextSteps: string | string[];
};

type SubmitResponse = {
  valid: boolean;
  validationErrors: Array<{ field: string; message: string }>;
  recommendation: RecommendationResponse | null;
};

type FormState = {
  identifierType: IdentifierType;
  identifierValue: string;
  loanType: string;
  requestedAmount: string;
  requestedTermMonths: string;
  declaredPurpose: string;
  fullName: string;
  employmentStatus: string;
  employmentMonths: string;
  monthlyIncomeNet: string;
  monthlyExpenses: string;
  existingLiabilitiesTotal: string;
  hasIncomeVerification: boolean;
  creditHistoryLengthMonths: string;
};

const initialFormState: FormState = {
  identifierType: "PESEL",
  identifierValue: "",
  loanType: "PERSONAL_LOAN",
  requestedAmount: "",
  requestedTermMonths: "24",
  declaredPurpose: "Personal expenses",
  fullName: "",
  employmentStatus: "",
  employmentMonths: "",
  monthlyIncomeNet: "",
  monthlyExpenses: "",
  existingLiabilitiesTotal: "",
  hasIncomeVerification: true,
  creditHistoryLengthMonths: ""
};

const backendBaseUrl = process.env.NEXT_PUBLIC_BACKEND_BASE_URL ?? "http://127.0.0.1:8080";

function isUserMessage(message: unknown): boolean {
  return (
    typeof message === "object" &&
    message !== null &&
    "role" in message &&
    (message as { role?: unknown }).role === "user"
  );
}

function getMessageContent(message: unknown): string {
  if (typeof message !== "object" || message === null || !("content" in message)) {
    return "";
  }

  const rawContent = (message as { content?: unknown }).content;

  if (typeof rawContent === "string") {
    return rawContent;
  }

  if (
    typeof rawContent === "object" &&
    rawContent !== null &&
    "text" in rawContent &&
    typeof (rawContent as { text?: unknown }).text === "string"
  ) {
    return (rawContent as { text: string }).text;
  }

  return "";
}

export function LoanDecisionWorkspace() {
  const [conversationInput, setConversationInput] = useState("");
  const [sessionId, setSessionId] = useState<string | null>(null);
  const [showLoanForm, setShowLoanForm] = useState(false);
  const [formState, setFormState] = useState<FormState>(initialFormState);
  const [prefilledFields, setPrefilledFields] = useState<string[]>([]);
  const [validationErrors, setValidationErrors] = useState<Record<string, string>>({});
  const [recommendation, setRecommendation] = useState<RecommendationResponse | null>(null);
  const [employeeAction, setEmployeeAction] = useState<EmployeeAction>("OVERRIDE_RECOMMENDATION");
  const [overrideReason, setOverrideReason] = useState("");
  const [employeeActionMessage, setEmployeeActionMessage] = useState("");
  const [loading, setLoading] = useState<null | "intent" | "prefill" | "submit" | "action">(null);
  const {
    visibleMessages = [],
    appendMessage,
    isLoading: isCopilotLoading = false
  } = useCopilotChat();

  const scoreTone = useMemo(() => {
    if (!recommendation) return "neutral";
    if (recommendation.status === "Approve") return "approve";
    if (recommendation.status === "Reject") return "reject";
    return "verify";
  }, [recommendation]);

  async function analyseIntent() {
    if (!conversationInput.trim()) return;

    setLoading("intent");
    setValidationErrors({});
    setEmployeeActionMessage("");
    setRecommendation(null);
    void appendMessage(
      new TextMessage({
        role: MessageRole.User,
        content: conversationInput
      })
    );

    const response = await fetch(`${backendBaseUrl}/api/loan/intents`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        message: conversationInput,
        employeeId: "demo-employee-1",
        sessionId
      })
    });

    const payload = (await response.json()) as IntentResponse;
    setSessionId(payload.sessionId);
    setShowLoanForm(payload.showLoanForm);
    setConversationInput("");
    setLoading(null);
  }

  async function loadCustomerData() {
    setLoading("prefill");
    setValidationErrors({});

    const response = await fetch(`${backendBaseUrl}/api/loan/prefill`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        sessionId,
        employeeId: "demo-employee-1",
        identifierType: formState.identifierType,
        identifierValue: formState.identifierValue
      })
    });

    const payload = (await response.json()) as PrefillResponse;
    setFormState((current) => ({
      ...current,
      identifierType: payload.identifierType,
      identifierValue: payload.identifierValue,
      fullName: payload.fullName ?? current.fullName,
      employmentStatus: payload.employmentStatus ?? current.employmentStatus,
      employmentMonths: payload.employmentMonths?.toString() ?? current.employmentMonths,
      monthlyIncomeNet: payload.monthlyIncomeNet?.toString() ?? current.monthlyIncomeNet,
      monthlyExpenses: payload.monthlyExpenses?.toString() ?? current.monthlyExpenses,
      existingLiabilitiesTotal: payload.existingLiabilitiesTotal?.toString() ?? current.existingLiabilitiesTotal,
      hasIncomeVerification: payload.hasIncomeVerification ?? current.hasIncomeVerification,
      creditHistoryLengthMonths: payload.creditHistoryLengthMonths?.toString() ?? current.creditHistoryLengthMonths
    }));
    setPrefilledFields([
      "fullName",
      "employmentStatus",
      "employmentMonths",
      "monthlyIncomeNet",
      "monthlyExpenses",
      "existingLiabilitiesTotal",
      "creditHistoryLengthMonths"
    ]);
    setLoading(null);
  }

  async function submitApplication(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setLoading("submit");
    setValidationErrors({});
    setEmployeeActionMessage("");

    const response = await fetch(`${backendBaseUrl}/api/loan/applications`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        sessionId,
        employeeId: "demo-employee-1",
        identifierType: formState.identifierType,
        identifierValue: formState.identifierValue,
        loanType: formState.loanType,
        requestedAmount: Number(formState.requestedAmount),
        requestedTermMonths: Number(formState.requestedTermMonths),
        declaredPurpose: formState.declaredPurpose,
        fullName: formState.fullName,
        employmentStatus: formState.employmentStatus,
        employmentMonths: formState.employmentMonths ? Number(formState.employmentMonths) : null,
        monthlyIncomeNet: formState.monthlyIncomeNet ? Number(formState.monthlyIncomeNet) : null,
        monthlyExpenses: formState.monthlyExpenses ? Number(formState.monthlyExpenses) : null,
        existingLiabilitiesTotal: formState.existingLiabilitiesTotal ? Number(formState.existingLiabilitiesTotal) : null,
        hasIncomeVerification: formState.hasIncomeVerification,
        creditHistoryLengthMonths: formState.creditHistoryLengthMonths ? Number(formState.creditHistoryLengthMonths) : null
      })
    });

    const payload = (await response.json()) as SubmitResponse | RecommendationResponse;
    if ("valid" in payload) {
      if (!payload.valid) {
        setValidationErrors(
          Object.fromEntries(payload.validationErrors.map((error) => [error.field, error.message]))
        );
        setLoading(null);
        return;
      }

      setRecommendation(payload.recommendation);
    } else {
      setRecommendation(payload);
    }

    setLoading(null);
  }

  async function saveEmployeeAction() {
    if (employeeAction === "OVERRIDE_RECOMMENDATION" && !overrideReason.trim()) {
      setEmployeeActionMessage("Override reason is required.");
      return;
    }
    if (!recommendation) return;

    setLoading("action");
    setEmployeeActionMessage("");

    await fetch(`${backendBaseUrl}/api/loan/applications/${recommendation.applicationId}/actions`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        action: employeeAction,
        employeeId: "demo-employee-1",
        overrideReason,
        note: employeeAction === "OVERRIDE_RECOMMENDATION" ? overrideReason : ""
      })
    });

    setEmployeeActionMessage("Employee action saved.");
    setLoading(null);
  }

  function updateFormState<Key extends keyof FormState>(key: Key, value: FormState[Key]) {
    setFormState((current) => ({ ...current, [key]: value }));
  }

  function inputClass(field: keyof FormState) {
    return prefilledFields.includes(field) ? "field-control field-prefilled" : "field-control";
  }

  const chatMessages = visibleMessages
    .map((message) => {
      const role = isUserMessage(message) ? "employee" : "assistant";
      const content = getMessageContent(message);

      return {
        id: String(message?.id ?? `${role}-${content}`),
        role,
        content
      };
    })
    .filter((message) => message.content.trim().length > 0);

  return (
    <main className="workspace-shell">
      <header className="workspace-header">
        <div>
          <p className="kicker">Narodowy Bank Polski</p>
          <h1>Loan Decision Copilot</h1>
          <p className="workspace-summary">
            Guided in-chat intake for preliminary loan decisions with deterministic scoring, prefill, and audit-ready employee actions.
          </p>
        </div>
        <div className="workspace-badge-group">
          <span className="header-badge">Session {sessionId ?? "new"}</span>
          <span className="header-badge">Employee demo-employee-1</span>
        </div>
      </header>

      <section className="workspace-grid">
        <section className="panel panel-chat">
          <div className="panel-heading">
            <h2>Conversation Intake</h2>
            <p>Detect intent before opening the application form.</p>
          </div>

          <div className="chat-log" data-testid="chat-log">
            {chatMessages.length === 0 ? (
              <article className="chat-bubble chat-bubble-assistant">
                <span className="chat-role">Assistant</span>
                <p>Describe the customer conversation. I will detect whether this is a loan application and open the intake flow when needed.</p>
              </article>
            ) : null}

            {chatMessages.map((message) => (
              <article key={message.id} className={`chat-bubble chat-bubble-${message.role}`}>
                <span className="chat-role">{message.role === "assistant" ? "Assistant" : "Employee"}</span>
                <p>{message.content}</p>
              </article>
            ))}

            {isCopilotLoading ? (
              <p className="chat-streaming-status">Agent is streaming a response...</p>
            ) : null}
          </div>

          <label className="field">
            <span>Customer conversation</span>
            <textarea
              className="field-control field-textarea"
              value={conversationInput}
              onChange={(event) => setConversationInput(event.target.value)}
              placeholder="Example: The customer wants a personal loan for home renovation."
            />
          </label>

          <button
            type="button"
            className="button button-primary"
            onClick={analyseIntent}
            disabled={loading === "intent"}
          >
            Analyse intent
          </button>
        </section>

        <section className="panel panel-form">
          <div className="panel-heading">
            <h2>Loan Application</h2>
            <p>Required fields are marked before submission. Prefilled values remain editable.</p>
          </div>

          {showLoanForm ? (
            <form onSubmit={submitApplication} className="form-grid">
              <label className="field">
                <span>Identifier type</span>
                <select
                  className="field-control"
                  value={formState.identifierType}
                  onChange={(event) => updateFormState("identifierType", event.target.value as IdentifierType)}
                >
                  <option value="PESEL">PESEL</option>
                  <option value="VAT_ID">VAT ID</option>
                </select>
              </label>

              <label className="field">
                <span>Identifier value *</span>
                <input
                  className={inputClass("identifierValue")}
                  value={formState.identifierValue}
                  onChange={(event) => updateFormState("identifierValue", event.target.value)}
                />
                {validationErrors.identifierValue ? <small className="field-error">{validationErrors.identifierValue}</small> : null}
              </label>

              <button type="button" className="button button-secondary button-inline" onClick={loadCustomerData} disabled={loading === "prefill"}>
                Load customer data
              </button>

              <label className="field">
                <span>Loan type *</span>
                <select
                  className="field-control"
                  value={formState.loanType}
                  onChange={(event) => updateFormState("loanType", event.target.value)}
                >
                  <option value="PERSONAL_LOAN">Personal loan</option>
                  <option value="CAR_LOAN">Car loan</option>
                  <option value="CASH_LOAN">Cash loan</option>
                </select>
              </label>

              <label className="field">
                <span>Requested amount *</span>
                <input
                  className="field-control"
                  value={formState.requestedAmount}
                  onChange={(event) => updateFormState("requestedAmount", event.target.value)}
                />
                {validationErrors.requestedAmount ? <small className="field-error">{validationErrors.requestedAmount}</small> : null}
              </label>

              <label className="field">
                <span>Requested term *</span>
                <input
                  className="field-control"
                  value={formState.requestedTermMonths}
                  onChange={(event) => updateFormState("requestedTermMonths", event.target.value)}
                />
                {validationErrors.requestedTermMonths ? <small className="field-error">{validationErrors.requestedTermMonths}</small> : null}
              </label>

              <label className="field field-wide">
                <span>Declared purpose *</span>
                <input
                  className="field-control"
                  value={formState.declaredPurpose}
                  onChange={(event) => updateFormState("declaredPurpose", event.target.value)}
                />
                {validationErrors.declaredPurpose ? <small className="field-error">{validationErrors.declaredPurpose}</small> : null}
              </label>

              <label className="field">
                <span>Customer name</span>
                <input
                  className={inputClass("fullName")}
                  value={formState.fullName}
                  onChange={(event) => updateFormState("fullName", event.target.value)}
                />
              </label>

              <label className="field">
                <span>Employment status</span>
                <input
                  className={inputClass("employmentStatus")}
                  value={formState.employmentStatus}
                  onChange={(event) => updateFormState("employmentStatus", event.target.value)}
                />
              </label>

              <label className="field">
                <span>Employment months</span>
                <input
                  className={inputClass("employmentMonths")}
                  value={formState.employmentMonths}
                  onChange={(event) => updateFormState("employmentMonths", event.target.value)}
                />
              </label>

              <label className="field">
                <span>Monthly net income</span>
                <input
                  className={inputClass("monthlyIncomeNet")}
                  value={formState.monthlyIncomeNet}
                  onChange={(event) => updateFormState("monthlyIncomeNet", event.target.value)}
                />
              </label>

              <label className="field">
                <span>Monthly expenses</span>
                <input
                  className={inputClass("monthlyExpenses")}
                  value={formState.monthlyExpenses}
                  onChange={(event) => updateFormState("monthlyExpenses", event.target.value)}
                />
              </label>

              <label className="field">
                <span>Existing liabilities</span>
                <input
                  className={inputClass("existingLiabilitiesTotal")}
                  value={formState.existingLiabilitiesTotal}
                  onChange={(event) => updateFormState("existingLiabilitiesTotal", event.target.value)}
                />
              </label>

              <label className="field">
                <span>Credit history months</span>
                <input
                  className={inputClass("creditHistoryLengthMonths")}
                  value={formState.creditHistoryLengthMonths}
                  onChange={(event) => updateFormState("creditHistoryLengthMonths", event.target.value)}
                />
              </label>

              <label className="checkbox-field">
                <input
                  type="checkbox"
                  checked={formState.hasIncomeVerification}
                  onChange={(event) => updateFormState("hasIncomeVerification", event.target.checked)}
                />
                <span>Income verification available</span>
              </label>

              <button type="submit" className="button button-primary field-wide" disabled={loading === "submit"}>
                Submit application
              </button>
            </form>
          ) : (
            <div className="empty-state">
              <p>The loan form appears only after the conversation is classified as a loan application.</p>
            </div>
          )}
        </section>

        <section className="panel panel-decision">
          <div className="panel-heading">
            <h2>Decision Summary</h2>
            <p>Recommendation, explanation, next steps, and final employee action.</p>
          </div>

          {recommendation ? (
            <>
              <div className={`recommendation-card recommendation-${scoreTone}`} data-testid="recommendation-card">
                <div className="recommendation-header">
                  <span className="status-label">{recommendation.status}</span>
                  <strong>{recommendation.score}/100</strong>
                </div>
                <div className="score-gauge" aria-label="Score gauge">
                  <span style={{ width: `${Math.max(12, Math.min(recommendation.score, 100))}%` }} />
                </div>
                <p className="recommendation-copy">{recommendation.explanation}</p>
                <ul className="factor-list">
                  {recommendation.topFactors.map((factor) => (
                    <li key={factor}>{factor}</li>
                  ))}
                </ul>
                <p className="next-steps">
                  {Array.isArray(recommendation.nextSteps)
                    ? recommendation.nextSteps.join(" ")
                    : recommendation.nextSteps}
                </p>
              </div>

              <fieldset className="action-box">
                <legend>Final employee action</legend>
                <label>
                  <input
                    type="radio"
                    name="employee-action"
                    checked={employeeAction === "ACCEPT_RECOMMENDATION"}
                    onChange={() => setEmployeeAction("ACCEPT_RECOMMENDATION")}
                  />
                  <span>Accept recommendation</span>
                </label>
                <label>
                  <input
                    type="radio"
                    name="employee-action"
                    checked={employeeAction === "REJECT_RECOMMENDATION"}
                    onChange={() => setEmployeeAction("REJECT_RECOMMENDATION")}
                  />
                  <span>Reject recommendation</span>
                </label>
                <label>
                  <input
                    type="radio"
                    name="employee-action"
                    checked={employeeAction === "OVERRIDE_RECOMMENDATION"}
                    onChange={() => setEmployeeAction("OVERRIDE_RECOMMENDATION")}
                  />
                  <span>Override recommendation</span>
                </label>

                <label className="field">
                  <span>Override reason</span>
                  <textarea
                    className="field-control field-textarea"
                    value={overrideReason}
                    onChange={(event) => setOverrideReason(event.target.value)}
                  />
                </label>

                {employeeActionMessage ? <p className="field-error">{employeeActionMessage}</p> : null}

                <button type="button" className="button button-gold" onClick={saveEmployeeAction} disabled={loading === "action"}>
                  Save employee action
                </button>
              </fieldset>
            </>
          ) : (
            <div className="empty-state">
              <p>No recommendation yet. Submit a valid application to see the preliminary decision.</p>
            </div>
          )}
        </section>
      </section>
    </main>
  );
}
