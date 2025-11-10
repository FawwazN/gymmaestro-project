import React from "react";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { Provider } from "react-redux";
import configureStore from "redux-mock-store";
import ReservationForm from "../../../src/pages/reservation/ReservationForm";
import { fetchSessions, fetchPromos, fetchUsers, createReservation } from "../../redux/slices";
import { describe, it, beforeEach, expect, vi } from "vitest";

const mockStore = configureStore([]);

describe("ReservationForm", () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            sessions: { items: [{ id: 1, price: 100, startTime: "10:00", endTime: "11:00" }], loading: false },
            promos: { promos: [{ promoCode: "DISCOUNT10", discount: 10 }], loading: false },
            users: { users: [{ id: 1, email: "test@example.com" }] },
        });

        store.dispatch = vi.fn();
    });

    it("renders the form correctly", () => {
        render(
            <Provider store={store}>
                <ReservationForm />
            </Provider>
        );

        expect(screen.getByText("Create Reservation")).toBeInTheDocument();
        expect(screen.getByLabelText("Email")).toBeInTheDocument();
        expect(screen.getByLabelText("Date")).toBeInTheDocument();
        expect(screen.getByLabelText("Select Sessions")).toBeInTheDocument();
        expect(screen.getByLabelText("Promo Code (Optional)")).toBeInTheDocument();
    });

    it("dispatches fetch actions on mount", () => {
        render(
            <Provider store={store}>
                <ReservationForm />
            </Provider>
        );

        expect(store.dispatch).toHaveBeenCalledWith(fetchSessions());
        expect(store.dispatch).toHaveBeenCalledWith(fetchPromos());
        expect(store.dispatch).toHaveBeenCalledWith(fetchUsers());
    });

    it("validates email and shows error if user is not found", async () => {
        render(
            <Provider store={store}>
                <ReservationForm />
            </Provider>
        );

        const emailInput = screen.getByLabelText("Email");
        fireEvent.change(emailInput, { target: { value: "notfound@example.com" } });

        await waitFor(() => {
            expect(screen.getByText("User with this email not found")).toBeInTheDocument();
        });
    });

    it("calculates total and applies promo code correctly", async () => {
        render(
            <Provider store={store}>
                <ReservationForm />
            </Provider>
        );

        const sessionCheckbox = screen.getByLabelText("10:00 - 11:00 (Rp 100)");
        fireEvent.click(sessionCheckbox);

        const promoInput = screen.getByLabelText("Promo Code (Optional)");
        fireEvent.change(promoInput, { target: { value: "DISCOUNT10" } });

        await waitFor(() => {
            expect(screen.getByDisplayValue("100")).toBeInTheDocument(); 
            expect(screen.getByDisplayValue("90")).toBeInTheDocument(); 
        });
    });

    it("submits the form with valid data", async () => {
        render(
            <Provider store={store}>
                <ReservationForm />
            </Provider>
        );

        const emailInput = screen.getByLabelText("Email");
        fireEvent.change(emailInput, { target: { value: "test@example.com" } });

        const dateInput = screen.getByLabelText("Date");
        fireEvent.change(dateInput, { target: { value: "2023-12-31" } });

        const sessionCheckbox = screen.getByLabelText("10:00 - 11:00 (Rp 100)");
        fireEvent.click(sessionCheckbox);

        const submitButton = screen.getByText("Submit Reservation");
        fireEvent.click(submitButton);

        await waitFor(() => {
            expect(store.dispatch).toHaveBeenCalledWith(
                createReservation({
                    id_user: 1,
                    id_sessions: [1],
                    date: "2023-12-31",
                    id_promo: null,
                    id_cashier: null,
                    overall_total: 100,
                    payment_total: 100,
                    id_online_payment: null,
                })
            );
        });
    });
});