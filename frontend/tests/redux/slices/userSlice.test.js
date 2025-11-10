import { configureStore } from "@reduxjs/toolkit";
import userReducer, {
  fetchUsers,
  createUser,
  updateUser,
  deleteUser,
  resetSuccessFlags,
} from "../../../src/redux/slices/userSlice";
import httpClient from "../../../src/libs/api";
import { API_URL, E_USERS } from "../../../src/config/apiKey";
import { vi } from "vitest";
import { describe } from "vitest";
import { beforeEach } from "vitest";
import { it } from "vitest";
import { expect } from "vitest";

vi.mock("../../../src/libs/api");

describe("userSlice", () => {
  let store;

  beforeEach(() => {
    store = configureStore({
      reducer: {
        users: userReducer,
      },
    });
  });

  describe("fetchUsers", () => {
    it("should fetch users and update state on success", async () => {
      const mockResponse = {
        data: {
          data: [{ id: 1, name: "John Doe" }],
          paging: { page: 1, total: 10 },
        },
      };
      httpClient.get.mockResolvedValueOnce(mockResponse);

      await store.dispatch(fetchUsers(1));

      const state = store.getState().users;
      expect(state.users).toEqual(mockResponse.data.data);
      expect(state.paging).toEqual(mockResponse.data.paging);
      expect(state.loading).toBe(false);
    });

    it("should handle errors when fetching users", async () => {
      httpClient.get.mockRejectedValueOnce({
        response: { data: { message: "Error fetching users" } },
      });

      await store.dispatch(fetchUsers(1));

      const state = store.getState().users;
      expect(state.error).toBe("Error fetching users");
      expect(state.loading).toBe(false);
    });
  });

  describe("createUser", () => {
    it("should create a user and update state on success", async () => {
      const mockUser = { id: 2, name: "Jane Doe" };
      httpClient.post.mockResolvedValueOnce({ data: mockUser });

      await store.dispatch(
        createUser({ endpoint: E_USERS, userData: mockUser })
      );

      const state = store.getState().users;
      expect(state.users).toContainEqual(mockUser);
      expect(state.createSuccess).toBe(true);
    });

    it("should handle errors when creating a user", async () => {
      httpClient.post.mockRejectedValueOnce({
        response: { data: "Error creating user" },
      });

      await store.dispatch(
        createUser({ endpoint: E_USERS, userData: { name: "Jane Doe" } })
      );

      const state = store.getState().users;
      expect(state.error).toBe("Error creating user");
    });
  });

  describe("updateUser", () => {
    it("should update a user and update state on success", async () => {
      const mockUser = { id: 1, name: "John Updated" };
      httpClient.put.mockResolvedValueOnce({ data: mockUser });

      store.dispatch({
        type: "users/fetchUsers/fulfilled",
        payload: { users: [{ id: 1, name: "John Doe" }], paging: {} },
      });

      await store.dispatch(updateUser({ formData: mockUser }));

      const state = store.getState().users;
      expect(state.users[0]).toEqual(mockUser);
      expect(state.updateSuccess).toBe(true);
    });

    it("should handle errors when updating a user", async () => {
      httpClient.put.mockRejectedValueOnce({
        response: { data: "Error updating user" },
      });

      await store.dispatch(updateUser({ formData: { id: 1, name: "Error" } }));

      const state = store.getState().users;
      expect(state.error).toBe("Error updating user");
    });
  });

  describe("deleteUser", () => {
    it("should delete a user and update state on success", async () => {
      httpClient.delete.mockResolvedValueOnce();

      store.dispatch({
        type: "users/fetchUsers/fulfilled",
        payload: { users: [{ id: 1, name: "John Doe" }], paging: {} },
      });

      await store.dispatch(deleteUser(1));

      const state = store.getState().users;
      expect(state.users).toHaveLength(0);
      expect(state.deleteSuccess).toBe(true);
    });
  });

  describe("resetSuccessFlags", () => {
    it("should reset success flags", () => {
      store.dispatch({
        type: "users/createUser/fulfilled",
        payload: { id: 1, name: "John Doe" },
      });

      store.dispatch(resetSuccessFlags());

      const state = store.getState().users;
      expect(state.createSuccess).toBe(false);
      expect(state.updateSuccess).toBe(false);
      expect(state.deleteSuccess).toBe(false);
    });
  });
});
