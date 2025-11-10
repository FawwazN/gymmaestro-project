import { render, screen, fireEvent } from "@testing-library/react";
import { Provider } from "react-redux";
import configureStore from "redux-mock-store";
import UserPage from "../../../src/pages/users/UserPage";
import { describe } from "vitest";
import { beforeEach } from "vitest";
import { test } from "vitest";
import { expect } from "vitest";

const mockStore = configureStore([]);

describe("UserPage Component", () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            user: {
                users: [],
            },
        });
    });

    test("renders UserPage with initial state", () => {
        render(
            <Provider store={store}>
                <UserPage />
            </Provider>
        );

        expect(screen.getByText("User Management")).toBeInTheDocument();
        expect(screen.getByRole("button", { name: /add new user/i })).toBeInTheDocument();
    });

    test("opens modal when 'Add new user' button is clicked", () => {
        render(
            <Provider store={store}>
                <UserPage />
            </Provider>
        );

        const addButton = screen.getByRole("button", { name: /add new user/i });
        fireEvent.click(addButton);

        expect(screen.getByText("User Form")).toBeInTheDocument(); 
    });

    test("closes modal when close action is triggered", () => {
        render(
            <Provider store={store}>
                <UserPage />
            </Provider>
        );

        const addButton = screen.getByRole("button", { name: /add new user/i });
        fireEvent.click(addButton);

        const closeButton = screen.getByRole("button", { name: /close/i });
        fireEvent.click(closeButton);

        expect(screen.queryByText("User Form")).not.toBeInTheDocument();
    });
});