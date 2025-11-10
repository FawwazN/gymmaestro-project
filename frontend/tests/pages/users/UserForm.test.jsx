import React from "react";
import { render, screen, fireEvent } from "@testing-library/react";
import { Provider } from "react-redux";
import configureStore from "redux-mock-store";
import { vi } from "vitest";
import UserForm from "../../../src/pages/users/UserForm";
import { describe } from "vitest";
import { beforeEach } from "vitest";
import { it } from "vitest";
import { expect } from "vitest";

const mockStore = configureStore([]);
const mockDispatch = vi.fn();

vi.mock("react-redux", () => ({
    ...vi.importActual("react-redux"),
    useDispatch: () => mockDispatch,
}));

describe("UserForm Component", () => {
    let store;

    beforeEach(() => {
        store = mockStore({});
    });

    it("renders the form with default values", () => {
        render(
            <Provider store={store}>
                <UserForm selectedUser={null} setSelectedUser={vi.fn()} closeModal={vi.fn()} />
            </Provider>
        );

        expect(screen.getByLabelText(/Name/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Email/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Password/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Confirm Password/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Role/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Birth Date/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Address/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Image/i)).toBeInTheDocument();
    });

    it("disables email input when a user is selected", () => {
        const selectedUser = { id: 1, name: "John Doe", email: "john@example.com" };

        render(
            <Provider store={store}>
                <UserForm selectedUser={selectedUser} setSelectedUser={vi.fn()} closeModal={vi.fn()} />
            </Provider>
        );

        const emailInput = screen.getByLabelText(/Email/i);
        expect(emailInput).toHaveAttribute("readOnly");
    });

    it("shows additional fields when role is 'trainer'", () => {
        render(
            <Provider store={store}>
                <UserForm selectedUser={null} setSelectedUser={vi.fn()} closeModal={vi.fn()} />
            </Provider>
        );

        const roleSelect = screen.getByLabelText(/Role/i);
        fireEvent.change(roleSelect, { target: { value: "trainer" } });

        expect(screen.getByLabelText(/Bio/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Capacity/i)).toBeInTheDocument();
    });

    it("calls dispatch with createUser action on form submission for new user", () => {
        render(
            <Provider store={store}>
                <UserForm selectedUser={null} setSelectedUser={vi.fn()} closeModal={vi.fn()} />
            </Provider>
        );

        fireEvent.change(screen.getByLabelText(/Name/i), { target: { value: "John Doe" } });
        fireEvent.change(screen.getByLabelText(/Email/i), { target: { value: "john@example.com" } });
        fireEvent.change(screen.getByLabelText(/Password/i), { target: { value: "password123" } });
        fireEvent.change(screen.getByLabelText(/Confirm Password/i), { target: { value: "password123" } });
        fireEvent.change(screen.getByLabelText(/Birth Date/i), { target: { value: "1990-01-01" } });
        fireEvent.change(screen.getByLabelText(/Address/i), { target: { value: "123 Main St" } });

        fireEvent.click(screen.getByRole("button", { name: /Create User/i }));

        expect(mockDispatch).toHaveBeenCalled();
    });

    it("calls dispatch with updateUser action on form submission for existing user", () => {
        const selectedUser = { id: 1, name: "John Doe", email: "john@example.com", role: "cashier" };

        render(
            <Provider store={store}>
                <UserForm selectedUser={selectedUser} setSelectedUser={vi.fn()} closeModal={vi.fn()} />
            </Provider>
        );

        fireEvent.change(screen.getByLabelText(/Name/i), { target: { value: "John Updated" } });
        fireEvent.click(screen.getByRole("button", { name: /Update User/i }));

        expect(mockDispatch).toHaveBeenCalled();
    });
});