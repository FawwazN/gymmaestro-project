import { configureStore } from "@reduxjs/toolkit";
import promoReducer, {
  fetchPromos,
  createPromo,
  updatePromo,
  deletePromo,
} from "../../../src/redux/slices/promoSlice";
import { vi, describe, it, expect } from "vitest";
import httpClient from "../../../src/libs/api";

vi.mock("../../../src/libs/api");

describe("promoSlice", () => {
  const initialState = {
    promos: [],
    loading: false,
    error: null,
    paging: {},
  };

  const store = configureStore({
    reducer: {
      promos: promoReducer,
    },
  });

  it("should handle fetchPromos.pending", () => {
    store.dispatch(fetchPromos.pending());
    const state = store.getState().promos;
    expect(state.loading).toBe(true);
  });

  it("should handle fetchPromos.fulfilled", async () => {
    const mockData = {
      data: [{ id: 1, name: "Promo 1" }],
      paging: { page: 1, size: 10 },
    };
    httpClient.get.mockResolvedValueOnce({
      data: { data: mockData.data, paging: mockData.paging },
    });

    await store.dispatch(fetchPromos());
    const state = store.getState().promos;
    expect(state.loading).toBe(false);
    expect(state.promos).toEqual(mockData.data);
    expect(state.paging).toEqual(mockData.paging);
  });

  it("should handle fetchPromos.rejected", async () => {
    const errorMessage = "Failed to fetch promos";
    httpClient.get.mockRejectedValueOnce({ message: errorMessage });

    await store.dispatch(fetchPromos());
    const state = store.getState().promos;
    expect(state.loading).toBe(false);
    expect(state.error).toBe(errorMessage);
  });

  it("should handle createPromo.fulfilled", async () => {
    const newPromo = { id: 2, name: "Promo 2" };
    httpClient.post.mockResolvedValueOnce({ data: newPromo });

    await store.dispatch(createPromo(newPromo));
    const state = store.getState().promos;
    expect(state.promos).toContainEqual(newPromo);
  });

  it("should handle updatePromo.fulfilled", async () => {
    const updatedPromo = { id: 1, name: "Updated Promo" };
    httpClient.put.mockResolvedValueOnce({ data: updatedPromo });

    await store.dispatch(updatePromo({ formData: updatedPromo }));
    const state = store.getState().promos;
    expect(state.promos.find((p) => p.id === updatedPromo.id)).toEqual(
      updatedPromo
    );
  });

  it("should handle deletePromo.fulfilled", async () => {
    const promoId = 1;
    httpClient.delete.mockResolvedValueOnce();

    await store.dispatch(deletePromo(promoId));
    const state = store.getState().promos;
    expect(state.promos.find((p) => p.id === promoId)).toBeUndefined();
  });
});
