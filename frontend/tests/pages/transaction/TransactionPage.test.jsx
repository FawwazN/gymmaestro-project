import React from "react";
import { render, screen, fireEvent } from "@testing-library/react";
import { Provider } from "react-redux";
import configureStore from "redux-mock-store";
import TransactionPage from "../../../src/pages/transaction/TransactionPage";
import Modal from "../../../src/shared/components/Modal";
import { describe } from "vitest";
import { beforeEach } from "vitest";
import { it } from "vitest";
import { expect } from "vitest";

const mockStore = configureStore([]);

describe("TransactionPage", () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            transactions: {
                data: [
                    {
                        id: 1,
                        createdAt: "2023-01-01T12:00:00Z",
                        payment_method: "Credit Card",
                        payment_total: 100000,
                        paymentStatus: "Completed",
                        transactionDetail: [
                            { id: 1, id_session: "S1", sub_total: 50000 },
                            { id: 2, id_session: "S2", sub_total: 50000 },
                        ],
                    },
                ],
                loading: false,
                error: null,
                paging: { totalPages: 1 },
            },
        });
    });

    it("renders the transaction table", () => {
        render(
            <Provider store={store}>
                <TransactionPage />
            </Provider>
        );

        expect(screen.getByText("Transactions")).toBeInTheDocument();
        expect(screen.getByText("Transaction ID")).toBeInTheDocument();
        expect(screen.getByText("Created At")).toBeInTheDocument();
        expect(screen.getByText("Payment Method")).toBeInTheDocument();
        expect(screen.getByText("Total")).toBeInTheDocument();
        expect(screen.getByText("Status")).toBeInTheDocument();
    });

    it("displays transactions in the table", () => {
        render(
            <Provider store={store}>
                <TransactionPage />
            </Provider>
        );

        expect(screen.getByText("1")).toBeInTheDocument();
        expect(screen.getByText("1/1/2023, 12:00:00 PM")).toBeInTheDocument();
        expect(screen.getByText("Credit Card")).toBeInTheDocument();
        expect(screen.getByText("Rp 100,000")).toBeInTheDocument();
        expect(screen.getByText("Completed")).toBeInTheDocument();
    });

    it("opens the modal with transaction details when 'View Details' is clicked", () => {
        render(
            <Provider store={store}>
                <TransactionPage />
            </Provider>
        );

        const viewDetailsButton = screen.getByText("View Details");
        fireEvent.click(viewDetailsButton);

        expect(screen.getByText("Transaction Details")).toBeInTheDocument();
        expect(screen.getByText("ID: 1")).toBeInTheDocument();
        expect(screen.getByText("Session ID: S1, Subtotal: Rp 50,000")).toBeInTheDocument();
        expect(screen.getByText("Session ID: S2, Subtotal: Rp 50,000")).toBeInTheDocument();
    });

    it("closes the modal when the close button is clicked", () => {
        render(
            <Provider store={store}>
                <TransactionPage />
            </Provider>
        );

        const viewDetailsButton = screen.getByText("View Details");
        fireEvent.click(viewDetailsButton);

        const closeButton = screen.getByText("Close");
        fireEvent.click(closeButton);

        expect(screen.queryByText("Transaction Details")).not.toBeInTheDocument();
    });

    it("displays a loading message when loading is true", () => {
        store = mockStore({
            transactions: {
                data: [],
                loading: true,
                error: null,
                paging: { totalPages: 1 },
            },
        });

        render(
            <Provider store={store}>
                <TransactionPage />
            </Provider>
        );

        expect(screen.getByText("Loading...")).toBeInTheDocument();
    });

    it("displays an error message when there is an error", () => {
        store = mockStore({
            transactions: {
                data: [],
                loading: false,
                error: "Failed to fetch transactions",
                paging: { totalPages: 1 },
            },
        });

        render(
            <Provider store={store}>
                <TransactionPage />
            </Provider>
        );

        expect(screen.getByText("Failed to fetch transactions")).toBeInTheDocument();
    });
});