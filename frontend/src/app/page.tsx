import React from "react";
import { LoanDecisionWorkspace } from "../features/loan-decision/LoanDecisionWorkspace";
import { ChatWithApproval } from "./component/chatApproval";

export default function Home() {
  return (
    <div className="home-layout">
      <div className="home-main">
        <LoanDecisionWorkspace />
      </div>

      <aside className="home-chat-panel" aria-label="Agent chat panel">
        <div className="home-chat-header">
          <p className="kicker home-chat-kicker">CopilotKit</p>
          <h2>Agent Chat</h2>
          <p>Odpowiedzi agenta wracają tutaj przez kanał CopilotKit/AG-UI.</p>
        </div>

        <div className="home-chat-body">
          <ChatWithApproval />
        </div>
      </aside>
    </div>
  );
}
