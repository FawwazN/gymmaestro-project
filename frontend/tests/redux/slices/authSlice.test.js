import { describe, it, expect, beforeEach, vi } from "vitest";
import { configureStore } from "@reduxjs/toolkit";
import authReducer, {
    loginUser,
    verifyEmail,
    resetPassword,
    setLogout,
    checkTokenValidity,
} from "../../../src/redux/slices/authSlice";
import httpClient from "../../../src/libs/api";

vi.mock("../../../src/libs/api");

describe("authSlice", () => {
    let store;

    beforeEach(() => {
        store = configureStore({ reducer: { auth: authReducer } });
        localStorage.clear();
    });

    describe("reducers", () => {
        it("should handle setLogout", () => {
            store.dispatch(setLogout());
            const state = store.getState().auth;

            expect(state.isLoggedIn).toBe(false);
            expect(state.token).toBeNull();
            expect(state.refreshToken).toBeNull();
            expect(state.user).toBeNull();
            expect(localStorage.getItem("token")).toBeNull();
        });

        it("should handle checkTokenValidity when token is missing", () => {
            store.dispatch(checkTokenValidity());
            const state = store.getState().auth;

            expect(state.isLoggedIn).toBe(false);
            expect(state.token).toBeNull();
        });
    });

    describe("async thunks", () => {
        it("should handle loginUser success", async () => {
            const mockResponse = {
                success: true,
                data: {
                    token: "mockToken",
                    refreshToken: "mockRefreshToken",
                    id: "1",
                    name: "John Doe",
                    email: "john@example.com",
                    role: "user",
                },
            };

            httpClient.post.mockResolvedValueOnce({ data: mockResponse });

            await store.dispatch(
                loginUser({ id: "1", email: "john@example.com", password: "password" })
            );

            const state = store.getState().auth;

            expect(state.isLoggedIn).toBe(true);
            expect(state.token).toBe("mockToken");
            expect(state.user).toEqual({
                id: "1",
                name: "John Doe",
                email: "john@example.com",
                role: "user",
            });
            expect(localStorage.getItem("token")).toBe("mockToken");
        });

        it("should handle loginUser failure", async () => {
            httpClient.post.mockRejectedValueOnce({
                response: { data: { message: "Login failed" } },
            });

            await store.dispatch(
                loginUser({ id: "1", email: "john@example.com", password: "wrongPassword" })
            );

            const state = store.getState().auth;

            expect(state.isLoggedIn).toBe(false);
            expect(state.error).toBe("Login failed");
        });

        it("should handle verifyEmail success", async () => {
            const mockResponse = { success: true };

            httpClient.post.mockResolvedValueOnce({ data: mockResponse });

            await store.dispatch(verifyEmail("john@example.com"));

            const state = store.getState().auth;

            expect(state.error).toBe("");
        });

        it("should handle verifyEmail failure", async () => {
            httpClient.post.mockRejectedValueOnce({
                response: { data: { message: "Email verification failed" } },
            });

            await store.dispatch(verifyEmail("invalid@example.com"));

            const state = store.getState().auth;

            expect(state.error).toBe("Email verification failed");
        });

        it("should handle resetPassword success", async () => {
            const mockResponse = { success: true };

            httpClient.post.mockResolvedValueOnce({ data: mockResponse });

            await store.dispatch(
                resetPassword({
                    email: "john@example.com",
                    newPassword: "newPassword",
                    confirmPassword: "newPassword",
                })
            );

            const state = store.getState().auth;

            expect(state.error).toBe("");
        });

        it("should handle resetPassword failure", async () => {
            httpClient.post.mockRejectedValueOnce({
                response: { data: { message: "Password reset failed" } },
            });

            await store.dispatch(
                resetPassword({
                    email: "john@example.com",
                    newPassword: "newPassword",
                    confirmPassword: "newPassword",
                })
            );

            const state = store.getState().auth;

            expect(state.error).toBe("Password reset failed");
        });
    });
});
