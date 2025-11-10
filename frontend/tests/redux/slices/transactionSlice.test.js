import { configureStore } from "@reduxjs/toolkit";
import transactionReducer, { fetchTransactions } from "../../../src/redux/slices/transactionSlice";
import { vi } from "vitest";
import httpClient from "../../../src/libs/api";
import { describe } from "vitest";
import { beforeEach } from "vitest";
import { it } from "vitest";
import { expect } from "vitest";

vi.mock("../../../src/libs/api");

describe("transactionSlice", () => {
    let store;

    beforeEach(() => {
        store = configureStore({
            reducer: {
                transactions: transactionReducer,
            },
        });
    });

    it("should handle fetchTransactions.pending", () => {
        store.dispatch(fetchTransactions.pending());
        const state = store.getState().transactions;
        expect(state.loading).toBe(true);
        expect(state.error).toBe(null);
    });

    it("should handle fetchTransactions.fulfilled", () => {
        const mockData = {
            data: [{ id: 1, name: "Transaction 1" }],
            paging: { page: 1, size: 10 },
        };
        store.dispatch(fetchTransactions.fulfilled(mockData));
        const state = store.getState().transactions;
        expect(state.loading).toBe(false);
        expect(state.data).toEqual(mockData.data);
        expect(state.paging).toEqual(mockData.paging);
    });

    it("should handle fetchTransactions.rejected", () => {
        const mockError = "Error fetching transactions";
        store.dispatch(fetchTransactions.rejected(mockError));
        const state = store.getState().transactions;
        expect(state.loading).toBe(false);
        expect(state.error).toBe(mockError);
    });

    it("should fetch transactions successfully", async () => {
        const mockResponse = {
            data: {
                data: [{ id: 1, name: "Transaction 1" }],
                paging: { page: 1, size: 10 },
            },
        };
        httpClient.get.mockResolvedValueOnce(mockResponse);

        await store.dispatch(
            fetchTransactions({ page: 1, size: 10, sortBy: "name", direction: "asc" })
        );

        const state = store.getState().transactions;
        expect(state.data).toEqual(mockResponse.data.data);
        expect(state.paging).toEqual(mockResponse.data.paging);
        expect(state.error).toBe(null);
    });

    it("should handle fetch transactions failure", async () => {
        const mockError = "Network Error";
        httpClient.get.mockRejectedValueOnce({ message: mockError });

        await store.dispatch(
            fetchTransactions({ page: 1, size: 10, sortBy: "name", direction: "asc" })
        );

        const state = store.getState().transactions;
        expect(state.data).toEqual([]);
        expect(state.paging).toEqual({});
        expect(state.error).toBe(mockError);
    });
});