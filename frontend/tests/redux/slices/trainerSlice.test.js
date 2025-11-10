import { configureStore } from "@reduxjs/toolkit";
import trainerReducer, {
  fetchTrainers,
  createTrainer,
  updateTrainer,
  deleteTrainer,
} from "../../../src/redux/slices/trainerSlice";
import { vi, describe, it, expect, beforeEach } from "vitest";
import httpClient from "../../../src/libs/api";
import { E_TRAINER } from "../../../src/config/apiKey";

vi.mock("../../../src/libs/api");

describe("trainerSlice", () => {
  let store;

  beforeEach(() => {
    store = configureStore({
      reducer: {
        trainers: trainerReducer,
      },
    });
  });

  it("should handle fetchTrainers.fulfilled", async () => {
    const mockData = [{ id: 1, name: "Trainer 1" }];
    httpClient.get.mockResolvedValueOnce({ data: mockData });

    await store.dispatch(fetchTrainers());

    const state = store.getState().trainers;
    expect(state.trainers).toEqual(mockData);
    expect(state.loading).toBe(false);
    expect(state.error).toBeNull();
  });

  it("should handle createTrainer.fulfilled", async () => {
    const newTrainer = { id: 2, name: "Trainer 2" };
    httpClient.post.mockResolvedValueOnce({ data: newTrainer });

    await store.dispatch(createTrainer(newTrainer));

    const state = store.getState().trainers;
    expect(state.trainers).toContainEqual(newTrainer);
  });

  it("should handle updateTrainer.fulfilled", async () => {
    const updatedTrainer = { id: 1, name: "Updated Trainer" };
    httpClient.put.mockResolvedValueOnce({ data: updatedTrainer });

    store.dispatch({
      type: "trainers/fetchTrainers/fulfilled",
      payload: [{ id: 1, name: "Trainer 1" }],
    });

    await store.dispatch(updateTrainer({ trainerData: updatedTrainer }));

    const state = store.getState().trainers;
    expect(state.trainers[0]).toEqual(updatedTrainer);
  });

  it("should handle deleteTrainer.fulfilled", async () => {
    const trainerId = 1;
    httpClient.delete.mockResolvedValueOnce();

    store.dispatch({
      type: "trainers/fetchTrainers/fulfilled",
      payload: [{ id: trainerId, name: "Trainer 1" }],
    });

    await store.dispatch(deleteTrainer(trainerId));

    const state = store.getState().trainers;
    expect(state.trainers).toHaveLength(0);
  });

  it("should handle fetchTrainers.rejected", async () => {
    const errorMessage = "Failed to fetch trainers";
    httpClient.get.mockRejectedValueOnce(new Error(errorMessage));

    await store.dispatch(fetchTrainers());

    const state = store.getState().trainers;
    expect(state.loading).toBe(false);
    expect(state.error).toBe(errorMessage);
  });
});
