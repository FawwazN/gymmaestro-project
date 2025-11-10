import React from "react";
import { render, screen, fireEvent } from "@testing-library/react";
import { Provider } from "react-redux";
import configureStore from "redux-mock-store";
import PromoForm from "../../../src/pages/promo/PromoForm";
import { createPromo, updatePromo } from "../../../src/redux/slices/promoSlice";
import { vi } from "vitest";
import { describe } from "vitest";
import { beforeEach } from "vitest";
import { expect } from "vitest";
import { it } from "vitest";

const mockStore = configureStore([]);
const mockCloseModal = vi.fn();

vi.mock("../../../src/redux/slices/promoSlice", () => ({
    createPromo: vi.fn(),
    updatePromo: vi.fn(),
}));

describe("PromoForm", () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            promos: { loading: false },
        });
        store.dispatch = vi.fn();
    });

    it("renders the form fields correctly", () => {
        render(
            <Provider store={store}>
                <PromoForm closeModal={mockCloseModal} />
            </Provider>
        );

        expect(screen.getByLabelText(/Promo Code/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Name/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Description/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Discount/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Expired Date/i)).toBeInTheDocument();
        expect(screen.getByRole("button", { name: /Create Promo/i })).toBeInTheDocument();
    });

    it("prefills the form fields when existingPromo is provided", () => {
        const existingPromo = {
            promoCode: "PROMO123",
            name: "Test Promo",
            description: "Test Description",
            discount: 10,
            expiredDate: "2023-12-31",
        };

        render(
            <Provider store={store}>
                <PromoForm existingPromo={existingPromo} closeModal={mockCloseModal} />
            </Provider>
        );

        expect(screen.getByDisplayValue(existingPromo.promoCode)).toBeInTheDocument();
        expect(screen.getByDisplayValue(existingPromo.name)).toBeInTheDocument();
        expect(screen.getByDisplayValue(existingPromo.description)).toBeInTheDocument();
        expect(screen.getByDisplayValue(existingPromo.discount.toString())).toBeInTheDocument();
        expect(screen.getByDisplayValue("2023-12-31")).toBeInTheDocument();
    });

    it("dispatches createPromo when submitting a new promo", () => {
        render(
            <Provider store={store}>
                <PromoForm closeModal={mockCloseModal} />
            </Provider>
        );

        fireEvent.change(screen.getByLabelText(/Promo Code/i), { target: { value: "NEWPROMO" } });
        fireEvent.change(screen.getByLabelText(/Name/i), { target: { value: "New Promo" } });
        fireEvent.change(screen.getByLabelText(/Description/i), { target: { value: "New Description" } });
        fireEvent.change(screen.getByLabelText(/Discount/i), { target: { value: "15" } });
        fireEvent.change(screen.getByLabelText(/Expired Date/i), { target: { value: "2023-12-31" } });

        fireEvent.click(screen.getByRole("button", { name: /Create Promo/i }));

        expect(store.dispatch).toHaveBeenCalledWith(createPromo(expect.any(FormData)));
        expect(mockCloseModal).toHaveBeenCalled();
    });

    it("dispatches updatePromo when updating an existing promo", () => {
        const existingPromo = {
            id: 1,
            promoCode: "PROMO123",
            name: "Test Promo",
            description: "Test Description",
            discount: 10,
            expiredDate: "2023-12-31",
        };

        render(
            <Provider store={store}>
                <PromoForm existingPromo={existingPromo} closeModal={mockCloseModal} />
            </Provider>
        );

        fireEvent.change(screen.getByLabelText(/Name/i), { target: { value: "Updated Promo" } });
        fireEvent.click(screen.getByRole("button", { name: /Update Promo/i }));

        expect(store.dispatch).toHaveBeenCalledWith(
            updatePromo({
                id: existingPromo.id,
                formData: expect.any(FormData),
            })
        );
        expect(mockCloseModal).toHaveBeenCalled();
    });

    it("disables the submit button when loading", () => {
        store = mockStore({
            promos: { loading: true },
        });

        render(
            <Provider store={store}>
                <PromoForm closeModal={mockCloseModal} />
            </Provider>
        );

        expect(screen.getByRole("button", { name: /Create Promo/i })).toBeDisabled();
    });
});