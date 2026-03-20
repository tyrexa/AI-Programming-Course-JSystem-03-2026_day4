import type { Metadata } from "next";
import { CopilotKit } from "@copilotkit/react-core";
import { Brygada_1918, Libre_Franklin } from "next/font/google";
import "@copilotkit/react-ui/styles.css";
import "./globals.css";

const libreFranklin = Libre_Franklin({
  subsets: ["latin"],
  variable: "--font-body"
});

const brygada1918 = Brygada_1918({
  subsets: ["latin"],
  variable: "--font-display"
});

export const metadata: Metadata = {
  title: "Loan Decision Copilot",
  description: "NBP-style loan decision assistant with guided intake, deterministic scoring, and audit-ready employee actions."
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en">
      <body className={`${libreFranklin.variable} ${brygada1918.variable}`}>
        <CopilotKit runtimeUrl="/api/copilotkit" agent="agent">
          {children}
        </CopilotKit>
      </body>
    </html>
  );
}
