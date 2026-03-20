"use client";

import React from "react";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { LoanDecisionWorkspace } from "./LoanDecisionWorkspace";

const fetchMock = vi.fn();

describe("LoanDecisionWorkspace", () => {
  beforeEach(() => {
    vi.stubGlobal("fetch", fetchMock);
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
            showLoanForm: true,
            assistantMessage: "I can help start the loan application."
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

    await userEvent.type(screen.getByLabelText(/customer conversation/i), "I need a personal loan");
    await userEvent.click(screen.getByRole("button", { name: /analyse intent/i }));

    expect(await screen.findByRole("heading", { name: /loan application/i })).toBeInTheDocument();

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
            showLoanForm: true,
            assistantMessage: "Let's gather the application details."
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
});
