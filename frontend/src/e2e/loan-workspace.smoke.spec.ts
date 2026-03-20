import { expect, test } from "@playwright/test";

test.describe("@smoke loan workspace shell", () => {
  test("loads the loan decision workspace and keeps the form hidden before intent analysis", async ({ page }) => {
    await page.goto("/");

    await expect(page.getByRole("heading", { name: "Loan Decision Copilot" })).toBeVisible();
    await expect(page.getByRole("heading", { name: "Conversation Intake" })).toBeVisible();
    await expect(page.getByRole("heading", { name: "Loan Application" })).toBeVisible();
    await expect(page.getByRole("heading", { name: "Decision Summary" })).toBeVisible();
    await expect(
      page.getByText("The loan form appears only after the conversation is classified as a loan application.")
    ).toBeVisible();
  });
});
