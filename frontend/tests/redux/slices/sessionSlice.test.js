import { configureStore } from "@reduxjs/toolkit";
import sessionReducer, {
  fetchSessions,
  createSession,
  updateSession,
  deleteSession,
  selectSession,
  clearSelectedSession,
  setSessionPage,
} from "../../../src/redux/slices/sessionSlice";
import { vi, describe, it, expect, beforeEach } from "vitest";
import httpClient from "../../../src/libs/api";

vi.mock("../../../src/libs/api");

describe("sessionSlice", () => {
  let store;

  beforeEach(() => {
    store = configureStore({
      reducer: {
        sessions: sessionReducer,
      },
    });
  });

  describe("reducers", () => {
    it("should handle selectSession", () => {
      store.dispatch(selectSession({ id: 1, name: "Test Session" }));
      const state = store.getState().sessions;
      expect(state.selectedSession).toEqual({ id: 1, name: "Test Session" });
    });

    it("should handle clearSelectedSession", () => {
      store.dispatch(clearSelectedSession());
      const state = store.getState().sessions;
      expect(state.selectedSession).toBeNull();
    });

    it("should handle setSessionPage", () => {
      store.dispatch(setSessionPage(2));
      const state = store.getState().sessions;
      expect(state.pagination.page).toBe(2);
    });
  });

  describe("async thunks", () => {
    it("should fetch sessions successfully", async () => {
      const mockResponse = {
        data: [{ id: 1, name: "Session 1", startTime: "2023-01-01T10:00:00Z" }],
        paging: { totalPages: 1, totalElement: 1, page: 1, size: 10 },
      };
      httpClient.get.mockResolvedValueOnce({ data: mockResponse });

      await store.dispatch(fetchSessions());
      const state = store.getState().sessions;

      expect(state.items).toEqual(mockResponse.data);
      expect(state.pagination).toEqual(mockResponse.paging);
      expect(state.loading).toBe(false);
      expect(state.error).toBeNull();
    });

    it("should handle fetch sessions failure", async () => {
      httpClient.get.mockRejectedValueOnce({ response: { data: "Error" } });

      await store.dispatch(fetchSessions());
      const state = store.getState().sessions;

      expect(state.loading).toBe(false);
      expect(state.error).toBe("Error");
    });

    it("should create a session successfully", async () => {
      const mockSession = { id: 1, name: "New Session" };
      httpClient.post.mockResolvedValueOnce({ data: { data: mockSession } });

      await store.dispatch(createSession(mockSession));
      const state = store.getState().sessions;

      expect(state.items).toContainEqual(mockSession);
      expect(state.loading).toBe(false);
      expect(state.error).toBeNull();
    });

    it("should handle create session failure", async () => {
      httpClient.post.mockRejectedValueOnce({ response: { data: "Error" } });

      await store.dispatch(createSession({}));
      const state = store.getState().sessions;

      expect(state.loading).toBe(false);
      expect(state.error).toBe("Error");
    });

    it("should update a session successfully", async () => {
      const initialSession = { id: 1, name: "Old Session" };
      const updatedSession = { id: 1, name: "Updated Session" };
      store.dispatch(selectSession(initialSession));
      httpClient.put.mockResolvedValueOnce({ data: { data: updatedSession } });

      await store.dispatch(updateSession({ sessionData: updatedSession }));
      const state = store.getState().sessions;

      expect(state.items).toContainEqual(updatedSession);
      expect(state.loading).toBe(false);
      expect(state.error).toBeNull();
    });

    it("should handle update session failure", async () => {
      httpClient.put.mockRejectedValueOnce({ response: { data: "Error" } });

      await store.dispatch(updateSession({ sessionData: {} }));
      const state = store.getState().sessions;

      expect(state.loading).toBe(false);
      expect(state.error).toBe("Error");
    });

    it("should delete a session successfully", async () => {
      const sessionId = 1;
      store.dispatch(
        selectSession({ id: sessionId, name: "Session to Delete" })
      );
      httpClient.delete.mockResolvedValueOnce();

      await store.dispatch(deleteSession(sessionId));
      const state = store.getState().sessions;

      expect(state.items).not.toContainEqual(
        expect.objectContaining({ id: sessionId })
      );
      expect(state.loading).toBe(false);
      expect(state.error).toBeNull();
    });

    it("should handle delete session failure", async () => {
      httpClient.delete.mockRejectedValueOnce({ response: { data: "Error" } });

      await store.dispatch(deleteSession(1));
      const state = store.getState().sessions;

      expect(state.loading).toBe(false);
      expect(state.error).toBe("Error");
    });
  });
});
