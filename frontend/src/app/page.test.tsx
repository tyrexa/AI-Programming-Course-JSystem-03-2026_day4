"use client";

import React from "react";
import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import Home from "./page";

vi.mock("../features/loan-decision/LoanDecisionWorkspace", () => ({
  LoanDecisionWorkspace: () => <div data-testid="loan-workspace">workspace</div>
}));

vi.mock("./component/chatApproval", () => ({
  ChatWithApproval: () => <div data-testid="copilot-chat">copilot chat</div>
}));

describe("Home page", () => {
  it("renders the workspace and visible Copilot chat together", () => {
    render(<Home />);

    expect(screen.getByTestId("loan-workspace")).toBeInTheDocument();
    expect(screen.getByTestId("copilot-chat")).toBeInTheDocument();
    expect(screen.getByText(/agent chat/i)).toBeInTheDocument();
  });
});
