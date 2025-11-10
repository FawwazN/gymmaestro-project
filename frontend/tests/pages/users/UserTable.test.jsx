import { render, screen, fireEvent } from "@testing-library/react";
import { Provider } from "react-redux";
import configureStore from "redux-mock-store";
import UserTable from "../../../src/pages/users/UserTable";
import { describe, it, beforeEach, vi, expect } from "vitest";

const mockStore = configureStore([]);

describe("UserTable Component", () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            users: {
                users: [
                    {
                        id: 1,
                        name: "John Doe",
                        email: "john.doe@example.com",
                        birthDate: "1990-01-01",
                        address: "123 Main St",
                        role: { role: "Admin" },
                    },
                ],
                paging: { totalPages: 2 },
                loading: false,
                createSuccess: false,
                updateSuccess: false,
                deleteSuccess: false,
            },
        });
        store.dispatch = vi.fn();
    });

    it("renders the table with user data", () => {
        render(
            <Provider store={store}>
                <UserTable setSelectedUser={vi.fn()} />
            </Provider>
        );

        expect(screen.getByText("John Doe")).toBeInTheDocument();
        expect(screen.getByText("john.doe@example.com")).toBeInTheDocument();
        expect(screen.getByText("1990-01-01")).toBeInTheDocument();
        expect(screen.getByText("123 Main St")).toBeInTheDocument();
        expect(screen.getByText("Admin")).toBeInTheDocument();
    });

    it("calls setSelectedUser when edit button is clicked", () => {
        const setSelectedUser = vi.fn();

        render(
            <Provider store={store}>
                <UserTable setSelectedUser={setSelectedUser} />
            </Provider>
        );

        const editButton = screen.getByRole("button", { name: /edit/i });
        fireEvent.click(editButton);

        expect(setSelectedUser).toHaveBeenCalledWith(
            expect.objectContaining({ id: 1 })
        );
    });

    it("dispatches deleteUser when delete button is clicked", () => {
        vi.spyOn(window, "confirm").mockReturnValue(true);

        render(
            <Provider store={store}>
                <UserTable setSelectedUser={vi.fn()} />
            </Provider>
        );

        const deleteButton = screen.getByRole("button", { name: /delete/i });
        fireEvent.click(deleteButton);

        expect(store.dispatch).toHaveBeenCalledWith(
            expect.objectContaining({ type: "users/deleteUser", payload: 1 })
        );
    });

    it("renders loading state when loading is true", () => {
        store = mockStore({
            users: {
                users: [],
                paging: null,
                loading: true,
                createSuccess: false,
                updateSuccess: false,
                deleteSuccess: false,
            },
        });

        render(
            <Provider store={store}>
                <UserTable setSelectedUser={vi.fn()} />
            </Provider>
        );

        expect(screen.getByText("Loading...")).toBeInTheDocument();
    });

    it("renders pagination buttons correctly", () => {
        render(
            <Provider store={store}>
                <UserTable setSelectedUser={vi.fn()} />
            </Provider>
        );

        const pageButtons = screen.getAllByRole("button", { name: /\d+/ });
        expect(pageButtons).toHaveLength(2);
        expect(pageButtons[0]).toHaveTextContent("1");
        expect(pageButtons[1]).toHaveTextContent("2");
    });

    it("changes page when a pagination button is clicked", () => {
        render(
            <Provider store={store}>
                <UserTable setSelectedUser={vi.fn()} />
            </Provider>
        );

        const secondPageButton = screen.getByText("2");
        fireEvent.click(secondPageButton);

        expect(store.dispatch).toHaveBeenCalledWith(
            expect.objectContaining({ type: "users/fetchUsers", payload: 2 })
        );
    });
});