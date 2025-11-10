import React from "react";
import { render, screen, fireEvent } from "@testing-library/react";
import { Provider } from "react-redux";
import configureStore from "redux-mock-store";
import PromoTable from "../../../src/pages/promo/PromoTable";
import { fetchPromos, deletePromo } from "../../../src/redux/slices/promoSlice";
import { vi, describe, it, beforeEach, expect } from "vitest";

vi.mock("../../../src/redux/slices/promoSlice", () => ({
    fetchPromos: vi.fn(),
    deletePromo: vi.fn(() => ({ unwrap: vi.fn(() => Promise.resolve()) })),
}));

const mockStore = configureStore([]);

describe("PromoTable Component", () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            promos: {
                promos: [
                    {
                        id: 1,
                        promoCode: "PROMO1",
                        name: "Promo 1",
                        discount: 10,
                        expiredDate: new Date().toISOString(),
                    },
                ],
                loading: false,
                error: null,
                paging: { totalPages: 2 },
            },
        });
        store.dispatch = vi.fn();
    });

    it("renders loading state", () => {
        store = mockStore({
            promos: { promos: [], loading: true, error: null, paging: { totalPages: 1 } },
        });

        render(
            <Provider store={store}>
                <PromoTable setSelectedPromo={vi.fn()} />
            </Provider>
        );

        expect(screen.getByText("Loading...")).toBeInTheDocument();
    });

    it("renders error state", () => {
        store = mockStore({
            promos: { promos: [], loading: false, error: "Error fetching promos", paging: { totalPages: 1 } },
        });

        render(
            <Provider store={store}>
                <PromoTable setSelectedPromo={vi.fn()} />
            </Provider>
        );

        expect(screen.getByText("Error fetching promos")).toBeInTheDocument();
    });

    it("renders promo table with data", () => {
        render(
            <Provider store={store}>
                <PromoTable setSelectedPromo={vi.fn()} />
            </Provider>
        );

        expect(screen.getByText("Promo 1")).toBeInTheDocument();
        expect(screen.getByText("PROMO1")).toBeInTheDocument();
        expect(screen.getByText("10%")).toBeInTheDocument();
    });

    it("dispatches fetchPromos on mount", () => {
        render(
            <Provider store={store}>
                <PromoTable setSelectedPromo={vi.fn()} />
            </Provider>
        );

        expect(store.dispatch).toHaveBeenCalledWith(
            fetchPromos({ page: 1, size: 10, sortBy: "expiredDate", direction: "asc" })
        );
    });

    it("handles delete promo", async () => {
        render(
            <Provider store={store}>
                <PromoTable setSelectedPromo={vi.fn()} />
            </Provider>
        );

        const deleteButton = screen.getByRole("button", { name: /trashicon/i });
        fireEvent.click(deleteButton);

        expect(store.dispatch).toHaveBeenCalledWith(deletePromo(1));
    });

    it("handles page change", () => {
        render(
            <Provider store={store}>
                <PromoTable setSelectedPromo={vi.fn()} />
            </Provider>
        );

        const nextButton = screen.getByText("Next");
        fireEvent.click(nextButton);

        expect(store.dispatch).toHaveBeenCalledWith(
            fetchPromos({ page: 2, size: 10, sortBy: "expiredDate", direction: "asc" })
        );
    });
});