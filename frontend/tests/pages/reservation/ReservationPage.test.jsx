import { render, screen, fireEvent } from "@testing-library/react";
import { Provider } from "react-redux";
import configureStore from "redux-mock-store";
import ReservationPage from "../../../src/pages/reservation/ReservationPage";
import { describe } from "vitest";
import { beforeEach } from "vitest";
import { test } from "vitest";
import { expect } from "vitest";

const mockStore = configureStore([]);

describe("ReservationPage", () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            reservations: {
                data: [],
                paging: { totalPages: 1 },
                loading: false,
                updatingId: null,
                error: null,
            },
        });
    });

    test("should render the ReservationPage component", () => {
        render(
            <Provider store={store}>
                <ReservationPage />
            </Provider>
        );

        expect(screen.getByText("Reservation Table")).toBeInTheDocument();
    });

    test("should initialize page state to 1", () => {
        render(
            <Provider store={store}>
                <ReservationPage />
            </Provider>
        );

        const previousButton = screen.getByText("Previous");
        expect(previousButton).toBeDisabled();
    });

    test("should change page state when Next button is clicked", () => {
        store = mockStore({
            reservations: {
                data: [],
                paging: { totalPages: 2 },
                loading: false,
                updatingId: null,
                error: null,
            },
        });

        render(
            <Provider store={store}>
                <ReservationPage />
            </Provider>
        );

        const nextButton = screen.getByText("Next");
        fireEvent.click(nextButton);

        expect(nextButton).not.toBeDisabled();
    });

    test("should disable Next button on the last page", () => {
        store = mockStore({
            reservations: {
                data: [],
                paging: { totalPages: 1 },
                loading: false,
                updatingId: null,
                error: null,
            },
        });

        render(
            <Provider store={store}>
                <ReservationPage />
            </Provider>
        );

        const nextButton = screen.getByText("Next");
        expect(nextButton).toBeDisabled();
    });
});