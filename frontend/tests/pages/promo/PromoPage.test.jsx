import { render, screen, fireEvent } from "@testing-library/react";
import { Provider } from "react-redux";
import configureStore from "redux-mock-store";
import PromoPage from "../../../src/pages/promo/PromoPage";
import { describe, it, beforeEach, expect, vi } from "vitest";

const mockStore = configureStore([]);

describe("PromoPage", () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            promo: {
                promos: [],
            },
        });
        store.dispatch = vi.fn();
    });

    it("renders the PromoPage component", () => {
        render(
            <Provider store={store}>
                <PromoPage />
            </Provider>
        );

        expect(screen.getByText("Promo Management")).toBeInTheDocument();
    });

    it("dispatches fetchPromos on mount", () => {
        render(
            <Provider store={store}>
                <PromoPage />
            </Provider>
        );

        expect(store.dispatch).toHaveBeenCalledTimes(1);
    });

    it("opens the modal when the add button is clicked", () => {
        render(
            <Provider store={store}>
                <PromoPage />
            </Provider>
        );

        const addButton = screen.getByLabelText("Add new promo");
        fireEvent.click(addButton);

        expect(screen.getByRole("dialog")).toBeInTheDocument();
    });

    it("closes the modal when the close function is triggered", () => {
        render(
            <Provider store={store}>
                <PromoPage />
            </Provider>
        );

        const addButton = screen.getByLabelText("Add new promo");
        fireEvent.click(addButton);

        const closeButton = screen.getByRole("button", { name: /close/i });
        fireEvent.click(closeButton);

        expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    });
});