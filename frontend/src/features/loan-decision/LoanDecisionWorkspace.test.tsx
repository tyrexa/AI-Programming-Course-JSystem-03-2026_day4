"use client";

import React from "react";
import { MessageRole, TextMessage } from "@copilotkit/runtime-client-gql";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { LoanDecisionWorkspace } from "./LoanDecisionWorkspace";

const fetchMock = vi.fn();
const appendMessageMock = vi.fn();
const runChatCompletionMock = vi.fn();
const mockUseCopilotChat = vi.fn();

vi.mock("@copilotkit/react-core", () => ({
  useCopilotChat: () => mockUseCopilotChat()
}));

describe("LoanDecisionWorkspace", () => {
  beforeEach(() => {
    vi.stubGlobal("fetch", fetchMock);
    appendMessageMock.mockReset();
    runChatCompletionMock.mockReset();
    mockUseCopilotChat.mockReturnValue({
      visibleMessages: [
        {
          id: "message-1",
          role: "assistant",
          content: "Streamed Copilot greeting"
        }
      ],
      appendMessage: appendMessageMock,
      isLoading: false,
      runChatCompletion: runChatCompletionMock
    });
  });

  afterEach(() => {
    vi.unstubAllGlobals();
    fetchMock.mockReset();
  });

  it("reveals the form after detected loan intent and shows prefilled values", async () => {
    fetchMock
      .mockResolvedValueOnce(
        new Response(
          JSON.stringify({
            sessionId: "session-1",
            intentLabel: "LOAN_APPLICATION",
            intentConfidence: 0.94,
            showLoanForm: true
          })
        )
      )
      .mockResolvedValueOnce(
        new Response(
          JSON.stringify({
            customerId: "cust-1",
            fullName: "Jan Kowalski",
            identifierType: "PESEL",
            identifierValue: "90010112345",
            employmentStatus: "EMPLOYED",
            monthlyIncomeNet: 9200,
            existingLiabilitiesTotal: 500
          })
        )
      );

    render(<LoanDecisionWorkspace />);
    expect(screen.getByText("Streamed Copilot greeting")).toBeInTheDocument();

    await userEvent.type(screen.getByLabelText(/customer conversation/i), "I need a personal loan");
    await userEvent.click(screen.getByRole("button", { name: /analyse intent/i }));

    expect(await screen.findByRole("heading", { name: /loan application/i })).toBeInTheDocument();
    expect(appendMessageMock).toHaveBeenCalledTimes(1);
    const appendedMessage = appendMessageMock.mock.calls[0]?.[0] as TextMessage;
    expect(appendedMessage.role).toBe(MessageRole.User);
    expect(appendedMessage.content).toBe("I need a personal loan");

    await userEvent.selectOptions(screen.getByLabelText(/identifier type/i), "PESEL");
    await userEvent.type(screen.getByLabelText(/identifier value/i), "90010112345");
    await userEvent.click(screen.getByRole("button", { name: /load customer data/i }));

    expect(await screen.findByDisplayValue("Jan Kowalski")).toBeInTheDocument();
    expect(screen.getByDisplayValue("9200")).toBeInTheDocument();
  });

  it("submits the application, renders recommendation details, and enforces override reason", async () => {
    fetchMock
      .mockResolvedValueOnce(
        new Response(
          JSON.stringify({
            sessionId: "session-2",
            intentLabel: "LOAN_APPLICATION",
            intentConfidence: 0.91,
            showLoanForm: true
          })
        )
      )
      .mockResolvedValueOnce(
        new Response(
          JSON.stringify({
            applicationId: "app-1",
            status: "Needs Verification",
            score: 61,
            topFactors: ["Income verification missing", "Short employment history"],
            explanation: "The customer profile is promising, but documentation is incomplete.",
            nextSteps: ["Collect latest income statement", "Confirm employment duration"]
          })
        )
      )
      .mockResolvedValueOnce(new Response(JSON.stringify({ ok: true })));

    render(<LoanDecisionWorkspace />);

    await userEvent.type(screen.getByLabelText(/customer conversation/i), "Customer wants financing for a car");
    await userEvent.click(screen.getByRole("button", { name: /analyse intent/i }));

    await userEvent.selectOptions(screen.getByLabelText(/loan type/i), "CAR_LOAN");
    await userEvent.type(screen.getByLabelText(/requested amount/i), "25000");
    await userEvent.type(screen.getByLabelText(/requested term/i), "48");
    await userEvent.type(screen.getByLabelText(/customer name/i), "Anna Nowak");
    await userEvent.type(screen.getByLabelText(/monthly net income/i), "7000");
    await userEvent.type(screen.getByLabelText(/monthly expenses/i), "2600");
    await userEvent.type(screen.getByLabelText(/existing liabilities/i), "900");

    await userEvent.click(screen.getByRole("button", { name: /submit application/i }));

    expect(await screen.findByText(/needs verification/i)).toBeInTheDocument();
    expect(screen.getByText(/income verification missing/i)).toBeInTheDocument();

    await userEvent.click(screen.getByRole("button", { name: /save employee action/i }));

    expect(screen.getByText(/override reason is required/i)).toBeInTheDocument();

    await userEvent.type(screen.getByLabelText(/override reason/i), "Manager requested manual review.");
    await userEvent.click(screen.getByRole("radio", { name: /override recommendation/i }));
    await userEvent.click(screen.getByRole("button", { name: /save employee action/i }));

    await waitFor(() => {
      expect(fetchMock).toHaveBeenCalledTimes(3);
    });
  }, 15000);

  it("renders streamed copilot loading state in the workspace panel", () => {
    mockUseCopilotChat.mockReturnValue({
      visibleMessages: [],
      appendMessage: appendMessageMock,
      isLoading: true,
      runChatCompletion: runChatCompletionMock
    });

    render(<LoanDecisionWorkspace />);

    expect(screen.getByText(/agent is streaming a response/i)).toBeInTheDocument();
  });
});
