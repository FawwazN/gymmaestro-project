import { configureStore } from "@reduxjs/toolkit";
import reportReducer, {fetchReports,
    downloadSchedulePdf,
    downloadPresencePdf,
    downloadFinancePdf,
    clearDownloadStatus,
    } from "../../../src/redux/slices/reportSlice";
import { vi, describe, it, expect, beforeEach } from "vitest";
import httpClient from "../../../src/libs/api";

vi.mock("../../../src/libs/api");

describe("reportSlice", () => {
let store;

beforeEach(() => {
    store = configureStore({
        reducer: {
            report: reportReducer,
        },
    });
});

it("should handle initial state", () => {
    const state = store.getState().report;
    expect(state).toEqual({
        schedules: [],
        presences: [],
        finances: [],
        loading: false,
        downloadingPdf: false,
        currentDownloadType: null,
        error: null,
    });
});

describe("fetchReports", () => {
    it("should handle fetchReports.pending", () => {
        store.dispatch(fetchReports.pending());
        const state = store.getState().report;
        expect(state.loading).toBe(true);
    });

    it("should handle fetchReports.fulfilled", async () => {
        const mockData = {
            schedules: [{ id: 1 }],
            presences: [{ id: 2 }],
            finances: [{ id: 3 }],
        };
        httpClient.get.mockResolvedValueOnce({ data: mockData.schedules });
        httpClient.get.mockResolvedValueOnce({ data: mockData.presences });
        httpClient.get.mockResolvedValueOnce({ data: mockData.finances });

        await store.dispatch(fetchReports());
        const state = store.getState().report;
        expect(state.loading).toBe(false);
        expect(state.schedules).toEqual(mockData.schedules);
        expect(state.presences).toEqual(mockData.presences);
        expect(state.finances).toEqual(mockData.finances);
    });

    it("should handle fetchReports.rejected", async () => {
        const errorMessage = "Failed to fetch reports";
        httpClient.get.mockRejectedValueOnce(new Error(errorMessage));

        await store.dispatch(fetchReports());
        const state = store.getState().report;
        expect(state.loading).toBe(false);
        expect(state.error).toBe(errorMessage);
    });
});

describe("downloadSchedulePdf", () => {
    it("should handle downloadSchedulePdf.pending", () => {
        store.dispatch(downloadSchedulePdf.pending());
        const state = store.getState().report;
        expect(state.downloadingPdf).toBe(true);
        expect(state.currentDownloadType).toBe("schedule");
    });

    it("should handle downloadSchedulePdf.fulfilled", () => {
        store.dispatch(downloadSchedulePdf.fulfilled());
        const state = store.getState().report;
        expect(state.downloadingPdf).toBe(false);
    });

    it("should handle downloadSchedulePdf.rejected", () => {
        const errorMessage = "Failed to download schedule PDF";
        store.dispatch(downloadSchedulePdf.rejected({ payload: errorMessage }));
        const state = store.getState().report;
        expect(state.downloadingPdf).toBe(false);
        expect(state.error).toBe(errorMessage);
    });
});

describe("downloadPresencePdf", () => {
    it("should handle downloadPresencePdf.pending", () => {
        store.dispatch(downloadPresencePdf.pending());
        const state = store.getState().report;
        expect(state.downloadingPdf).toBe(true);
        expect(state.currentDownloadType).toBe("presence");
    });

    it("should handle downloadPresencePdf.fulfilled", () => {
        store.dispatch(downloadPresencePdf.fulfilled());
        const state = store.getState().report;
        expect(state.downloadingPdf).toBe(false);
    });

    it("should handle downloadPresencePdf.rejected", () => {
        const errorMessage = "Failed to download presence PDF";
        store.dispatch(downloadPresencePdf.rejected({ payload: errorMessage }));
        const state = store.getState().report;
        expect(state.downloadingPdf).toBe(false);
        expect(state.error).toBe(errorMessage);
    });
});

describe("downloadFinancePdf", () => {
    it("should handle downloadFinancePdf.pending", () => {
        store.dispatch(downloadFinancePdf.pending());
        const state = store.getState().report;
        expect(state.downloadingPdf).toBe(true);
        expect(state.currentDownloadType).toBe("finance");
    });

    it("should handle downloadFinancePdf.fulfilled", () => {
        store.dispatch(downloadFinancePdf.fulfilled());
        const state = store.getState().report;
        expect(state.downloadingPdf).toBe(false);
    });

    it("should handle downloadFinancePdf.rejected", () => {
        const errorMessage = "Failed to download finance PDF";
        store.dispatch(downloadFinancePdf.rejected({ payload: errorMessage }));
        const state = store.getState().report;
        expect(state.downloadingPdf).toBe(false);
        expect(state.error).toBe(errorMessage);
    });
});

describe("clearDownloadStatus", () => {
    it("should handle clearDownloadStatus", () => {
        store.dispatch(clearDownloadStatus());
        const state = store.getState().report;
        expect(state.currentDownloadType).toBe(null);
        expect(state.error).toBe(null);
    });
});
});