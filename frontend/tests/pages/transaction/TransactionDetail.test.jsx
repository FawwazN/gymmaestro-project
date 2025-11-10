import { render, screen } from "@testing-library/react";
import TransactionDetail from "../../../src/pages/transaction/TransactionDetail";
import { describe } from "vitest";
import { it } from "vitest";
import { expect } from "vitest";

describe("TransactionDetail Component", () => {
    it("renders 'Member ID' with the correct value when id_member is provided", () => {
        const transaction = {
            id_member: "12345",
            createdAt: new Date(),
            payment_method: "Credit Card",
            overall_total: 100000,
            payment_total: 100000,
            transactionDetail: [],
        };

        render(<TransactionDetail transaction={transaction} />);

        const memberIdElement = screen.getByText(/Member ID:/i);
        expect(memberIdElement).toHaveTextContent("12345");
    });

    it("renders 'Member ID' as 'N/A' when id_member is not provided", () => {
        const transaction = {
            id_member: null,
            createdAt: new Date(),
            payment_method: "Credit Card",
            overall_total: 100000,
            payment_total: 100000,
            transactionDetail: [],
        };

        render(<TransactionDetail transaction={transaction} />);

        const memberIdElement = screen.getByText(/Member ID:/i);
        expect(memberIdElement).toHaveTextContent("N/A");
    });
});