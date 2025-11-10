import { configureStore } from "@reduxjs/toolkit";
import scheduleReducer, {
  fetchSchedules,
  createSchedule,
  selectSchedule,
  clearSelectedSchedule,
  setPage,
} from "../../../src/redux/slices/scheduleSlice";
import { vi, describe, it, expect } from "vitest";
import httpClient from "../../../src/libs/api";

vi.mock("../../../src/libs/api");

describe("scheduleSlice", () => {
  const initialState = {
    items: [],
    loading: false,
    error: null,
    selectedSchedule: null,
    pagination: {
      totalPages: 0,
      totalElement: 0,
      page: 1,
      size: 10,
      hasNext: false,
      hasPrevious: false,
    },
  };

  it("should handle initial state", () => {
    const store = configureStore({ reducer: { schedules: scheduleReducer } });
    expect(store.getState().schedules).toEqual(initialState);
  });

  it("should handle selectSchedule", () => {
    const store = configureStore({ reducer: { schedules: scheduleReducer } });
    store.dispatch(selectSchedule({ id: 1, name: "Test Schedule" }));
    expect(store.getState().schedules.selectedSchedule).toEqual({
      id: 1,
      name: "Test Schedule",
    });
  });

  it("should handle clearSelectedSchedule", () => {
    const store = configureStore({ reducer: { schedules: scheduleReducer } });
    store.dispatch(selectSchedule({ id: 1, name: "Test Schedule" }));
    store.dispatch(clearSelectedSchedule());
    expect(store.getState().schedules.selectedSchedule).toBeNull();
  });

  it("should handle setPage", () => {
    const store = configureStore({ reducer: { schedules: scheduleReducer } });
    store.dispatch(setPage(2));
    expect(store.getState().schedules.pagination.page).toBe(2);
  });

  describe("fetchSchedules async thunk", () => {
    it("should handle fulfilled state", async () => {
      const mockData = {
        data: [{ id: 1, name: "Schedule 1" }],
        paging: { totalPages: 1, totalElement: 1, page: 1, size: 10 },
      };
      httpClient.get.mockResolvedValueOnce({ data: mockData });

      const store = configureStore({ reducer: { schedules: scheduleReducer } });
      await store.dispatch(fetchSchedules());

      const state = store.getState().schedules;
      expect(state.loading).toBe(false);
      expect(state.items).toEqual(mockData.data);
      expect(state.pagination).toEqual(mockData.paging);
    });

    it("should handle rejected state", async () => {
      httpClient.get.mockRejectedValueOnce({
        response: { data: "Error fetching schedules" },
      });

      const store = configureStore({ reducer: { schedules: scheduleReducer } });
      await store.dispatch(fetchSchedules());

      const state = store.getState().schedules;
      expect(state.loading).toBe(false);
      expect(state.error).toBe("Error fetching schedules");
    });
  });

  describe("createSchedule async thunk", () => {
    it("should handle fulfilled state", async () => {
      const mockSchedule = { id: 1, name: "New Schedule" };
      httpClient.post.mockResolvedValueOnce({ data: mockSchedule });

      const store = configureStore({ reducer: { schedules: scheduleReducer } });
      await store.dispatch(createSchedule(mockSchedule));

      const state = store.getState().schedules;
      expect(state.loading).toBe(false);
      expect(state.error).toBeNull();
    });

    it("should handle rejected state", async () => {
      httpClient.post.mockRejectedValueOnce({
        response: { data: "Error creating schedule" },
      });

      const store = configureStore({ reducer: { schedules: scheduleReducer } });
      await store.dispatch(createSchedule({ name: "Invalid Schedule" }));

      const state = store.getState().schedules;
      expect(state.loading).toBe(false);
      expect(state.error).toBe("Error creating schedule");
    });
  });
});
