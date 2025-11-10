import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { Provider } from "react-redux";
import { BrowserRouter } from "react-router-dom";
import configureStore from "redux-mock-store";
import { describe, it, beforeEach, expect, vi } from 'vitest';
import ForgotPassword from "../../../../src/pages/login/password/ForgotPassword";
import { verifyEmail, resetPassword } from "../../../../src/redux/slices/authSlice";

vi.mock("../../../../src/redux/slices/authSlice", () => ({
    verifyEmail: vi.fn(),
    resetPassword: vi.fn(),
}));

const mockStore = configureStore([]);

describe("ForgotPassword Component", () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            auth: { loading: false },
        });
        store.dispatch = vi.fn();
    });

    it("renders the Forgot Password form", () => {
        render(
            <Provider store={store}>
                <BrowserRouter>
                    <ForgotPassword />
                </BrowserRouter>
            </Provider>
        );

        expect(screen.getByText(/Forgot Password/i)).toBeDefined();
        expect(screen.getByLabelText(/Email/i)).toBeDefined();
        expect(screen.getByRole("button", { name: /Verify Email/i })).toBeDefined();
    });

    it("shows error message when email is not provided", async () => {
        render(
            <Provider store={store}>
                <BrowserRouter>
                    <ForgotPassword />
                </BrowserRouter>
            </Provider>
        );

        fireEvent.click(screen.getByRole("button", { name: /Verify Email/i }));

        await waitFor(() => {
            expect(screen.getByText(/Email is required/i)).toBeDefined();
        });
    });

    it("dispatches verifyEmail action on valid email submission", async () => {
        verifyEmail.mockResolvedValue({ success: true });

        render(
            <Provider store={store}>
                <BrowserRouter>
                    <ForgotPassword />
                </BrowserRouter>
            </Provider>
        );

        fireEvent.change(screen.getByLabelText(/Email/i), { target: { value: "test@example.com" } });
        fireEvent.click(screen.getByRole("button", { name: /Verify Email/i }));

        await waitFor(() => {
            expect(store.dispatch).toHaveBeenCalledWith(verifyEmail("test@example.com"));
        });
    });

    it("renders Reset Password form after email verification", async () => {
        verifyEmail.mockResolvedValue({ success: true });

        render(
            <Provider store={store}>
                <BrowserRouter>
                    <ForgotPassword />
                </BrowserRouter>
            </Provider>
        );

        fireEvent.change(screen.getByLabelText(/Email/i), { target: { value: "test@example.com" } });
        fireEvent.click(screen.getByRole("button", { name: /Verify Email/i }));

        await waitFor(() => {
            expect(screen.getByText(/Reset Password/i)).toBeDefined();
            expect(screen.getByLabelText(/New Password/i)).toBeDefined();
            expect(screen.getByLabelText(/Confirm Password/i)).toBeDefined();
        });
    });

    it("shows error when passwords do not match", async () => {
        verifyEmail.mockResolvedValue({ success: true });

        render(
            <Provider store={store}>
                <BrowserRouter>
                    <ForgotPassword />
                </BrowserRouter>
            </Provider>
        );

        fireEvent.change(screen.getByLabelText(/Email/i), { target: { value: "test@example.com" } });
        fireEvent.click(screen.getByRole("button", { name: /Verify Email/i }));

        await waitFor(() => {
            fireEvent.change(screen.getByLabelText(/New Password/i), { target: { value: "password123" } });
            fireEvent.change(screen.getByLabelText(/Confirm Password/i), { target: { value: "password456" } });
            fireEvent.click(screen.getByRole("button", { name: /Reset Password/i }));
        });

        await waitFor(() => {
            expect(screen.getByText(/Passwords do not match/i)).toBeDefined();
        });
    });

    it("dispatches resetPassword action on valid password submission", async () => {
        verifyEmail.mockResolvedValue({ success: true });
        resetPassword.mockResolvedValue({ success: true });

        render(
            <Provider store={store}>
                <BrowserRouter>
                    <ForgotPassword />
                </BrowserRouter>
            </Provider>
        );

        fireEvent.change(screen.getByLabelText(/Email/i), { target: { value: "test@example.com" } });
        fireEvent.click(screen.getByRole("button", { name: /Verify Email/i }));

        await waitFor(() => {
            fireEvent.change(screen.getByLabelText(/New Password/i), { target: { value: "password123" } });
            fireEvent.change(screen.getByLabelText(/Confirm Password/i), { target: { value: "password123" } });
            fireEvent.click(screen.getByRole("button", { name: /Reset Password/i }));
        });

        await waitFor(() => {
            expect(store.dispatch).toHaveBeenCalledWith(
                resetPassword({
                    email: "test@example.com",
                    newPassword: "password123",
                    confirmPassword: "password123",
                })
            );
        });
    });
});