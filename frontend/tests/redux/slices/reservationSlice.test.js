import { configureStore } from "@reduxjs/toolkit";
import reservationReducer, {
  fetchReservations,
  fetchReservationsByStatus,
  createReservation,
  toggleReservationStatus,
} from "../../../src/redux/slices/reservationSlice";
import { vi, describe, it, expect, beforeEach } from "vitest";
import httpClient from "../../../src/libs/api";

vi.mock("../../../src/libs/api");

describe("reservationSlice", () => {
  let store;

  beforeEach(() => {
    store = configureStore({
      reducer: {
        reservations: reservationReducer,
      },
    });
  });

  it("should handle fetchReservations.fulfilled", async () => {
    const mockResponse = {
      data: { data: [{ id: 1, name: "Test Reservation" }], paging: {} },
    };
    httpClient.get.mockResolvedValueOnce(mockResponse);

    await store.dispatch(
      fetchReservations({ page: 1, size: 10, sortBy: "name", direction: "asc" })
    );

    const state = store.getState().reservations;
    expect(state.data).toEqual(mockResponse.data.data);
    expect(state.paging).toEqual(mockResponse.data.paging);
    expect(state.loading).toBe(false);
  });

  it("should handle fetchReservations.rejected", async () => {
    httpClient.get.mockRejectedValueOnce(new Error("Fetch failed"));

    await store.dispatch(
      fetchReservations({ page: 1, size: 10, sortBy: "name", direction: "asc" })
    );

    const state = store.getState().reservations;
    expect(state.error).toBe("Fetch failed");
    expect(state.loading).toBe(false);
  });

  it("should handle fetchReservationsByStatus.fulfilled", async () => {
    const mockResponse = { data: { data: [{ id: 2, status: "ACTIVE" }] } };
    httpClient.get.mockResolvedValueOnce(mockResponse);

    await store.dispatch(fetchReservationsByStatus("ACTIVE"));

    const state = store.getState().reservations;
    expect(state.data).toEqual(mockResponse.data.data);
    expect(state.loading).toBe(false);
  });

  it("should handle createReservation.fulfilled", async () => {
    const mockResponse = { data: { id: 3, name: "New Reservation" } };
    httpClient.post.mockResolvedValueOnce(mockResponse);

    await store.dispatch(createReservation({ name: "New Reservation" }));

    const state = store.getState().reservations;
    expect(state.data).toContainEqual(mockResponse.data);
    expect(state.loading).toBe(false);
  });

  it("should handle toggleReservationStatus.fulfilled for BOOKED to ACTIVE", async () => {
    const mockReservation = { id: 4, status: "BOOKED", reservationCode: "123" };
    httpClient.put.mockResolvedValueOnce();

    await store.dispatch(toggleReservationStatus(mockReservation));

    const state = store.getState().reservations;
    const updatedReservation = state.data.find((res) => res.id === 4);
    expect(updatedReservation.status).toBe("ACTIVE");
    expect(state.updatingId).toBe(null);
  });

  it("should handle toggleReservationStatus.fulfilled for ACTIVE to BOOKED", async () => {
    const mockReservation = { id: 5, status: "ACTIVE" };
    httpClient.put.mockResolvedValueOnce();

    await store.dispatch(toggleReservationStatus(mockReservation));

    const state = store.getState().reservations;
    const updatedReservation = state.data.find((res) => res.id === 5);
    expect(updatedReservation.status).toBe("BOOKED");
    expect(state.updatingId).toBe(null);
  });

  it("should handle toggleReservationStatus.rejected", async () => {
    const mockReservation = { id: 6, status: "INVALID" };
    httpClient.put.mockRejectedValueOnce(new Error("Cannot toggle status"));

    await store.dispatch(toggleReservationStatus(mockReservation));

    const state = store.getState().reservations;
    expect(state.updatingId).toBe(null);
    expect(state.error).toBe("Cannot toggle status");
  });
});
