import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import httpClient from "../../libs/api";
import { API_URL, E_USERS } from "../../config/apiKey";

export const fetchUsers = createAsyncThunk(
  "users/fetchUsers",
  async (
    { page = 1, name = "", sortBy = "name", direction = "asc" } = {},
    { rejectWithValue }
  ) => {
    try {
      const response = await httpClient.get(
        `${API_URL}${E_USERS}?page=${page}&size=10&sortBy=${sortBy}&direction=${direction}&name=${name}`
      );
      const { data, paging } = response.data;
      return { users: data, paging };
    } catch (err) {
      return rejectWithValue(
        err.response?.data?.message || "Failed to fetch users"
      );
    }
  }
);

export const createUser = createAsyncThunk(
  "users/createUser",
  async ({ endpoint, userData }, { rejectWithValue, getState }) => {
    try {
      const state = getState();
      const token = state.auth.token;
      const response = await httpClient.post(
        `${API_URL}${endpoint}`,
        userData,
        {
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "multipart/form-data",
          },
        }
      );
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

export const updateUser = createAsyncThunk(
  "users/updateUser",
  async ({ formData }, { rejectWithValue }) => {
    try {
      const response = await httpClient.put(`${API_URL}${E_USERS}`, formData, {
        headers: { "Content-Type": "multipart/form-data" },
      });
      return response.data;
    } catch (err) {
      return rejectWithValue(err.response?.data || err.message);
    }
  }
);

export const deleteUser = createAsyncThunk("users/deleteUser", async (id) => {
  await httpClient.delete(`${API_URL}${E_USERS}/${id}`);
  alert(`User ${id} successfully deleted.`);
  return id;
});

const userSlice = createSlice({
  name: "users",
  initialState: {
    users: [],
    paging: {},
    loading: false,
    error: null,
    createSuccess: false,
    updateSuccess: false,
    deleteSuccess: false,
  },
  reducers: {
    resetSuccessFlags: (state) => {
      state.createSuccess = false;
      state.updateSuccess = false;
      state.deleteSuccess = false;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchUsers.pending, (state) => {
        state.loading = true;
      })
      .addCase(fetchUsers.fulfilled, (state, action) => {
        state.loading = false;
        state.users = action.payload.users;
        state.paging = action.payload.paging;
      })
      .addCase(fetchUsers.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message;
      })
      .addCase(createUser.fulfilled, (state, action) => {
        state.users.push(action.payload);
        state.createSuccess = true;
      })
      .addCase(updateUser.fulfilled, (state, action) => {
        const index = state.users.findIndex((u) => u.id === action.payload.id);
        if (index !== -1) state.users[index] = action.payload;
        state.updateSuccess = true;
      })
      .addCase(deleteUser.fulfilled, (state, action) => {
        state.users = state.users.filter((u) => u.id !== action.payload);
        state.deleteSuccess = true;
      });
  },
});

export default userSlice.reducer;
