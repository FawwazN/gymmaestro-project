import { configureStore } from "@reduxjs/toolkit";
import memberReducer, {
  fetchMembers,
  createMember,
  updateMember,
  deleteMember,
} from "../../../src/redux/slices/memberSlice";
import { vi, describe, it, expect } from "vitest";
import httpClient from "../../../src/libs/api";
import { E_MEMBER } from "../../../src/config/apiKey";

vi.mock("../../../src/libs/api");

describe("memberSlice", () => {
  const initialState = {
    members: [],
    loading: false,
    error: null,
  };

  const store = configureStore({
    reducer: {
      members: memberReducer,
    },
  });

  it("should handle fetchMembers.fulfilled", async () => {
    const mockMembers = [{ id: 1, name: "John Doe" }];
    httpClient.get.mockResolvedValueOnce({ data: mockMembers });

    await store.dispatch(fetchMembers());
    const state = store.getState().members;

    expect(state.members).toEqual(mockMembers);
    expect(state.loading).toBe(false);
    expect(state.error).toBe(null);
  });

  it("should handle createMember.fulfilled", async () => {
    const newMember = { id: 2, name: "Jane Doe" };
    httpClient.post.mockResolvedValueOnce({ data: newMember });

    await store.dispatch(createMember(newMember));
    const state = store.getState().members;

    expect(state.members).toContainEqual(newMember);
  });

  it("should handle updateMember.fulfilled", async () => {
    const updatedMember = { id: 1, name: "John Smith" };
    httpClient.put.mockResolvedValueOnce({ data: updatedMember });

    await store.dispatch(updateMember({ id: 1, memberData: updatedMember }));
    const state = store.getState().members;

    expect(state.members.find((m) => m.id === 1)).toEqual(updatedMember);
  });

  it("should handle deleteMember.fulfilled", async () => {
    const memberId = 1;
    httpClient.delete.mockResolvedValueOnce();

    await store.dispatch(deleteMember(memberId));
    const state = store.getState().members;

    expect(state.members.find((m) => m.id === memberId)).toBeUndefined();
  });

  it("should handle fetchMembers.rejected", async () => {
    const errorMessage = "Failed to fetch members";
    httpClient.get.mockRejectedValueOnce(new Error(errorMessage));

    await store.dispatch(fetchMembers());
    const state = store.getState().members;

    expect(state.error).toBe(errorMessage);
    expect(state.loading).toBe(false);
  });
});
