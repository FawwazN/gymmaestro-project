
import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import httpClient from "../../libs/api";
import { E_MEMBER } from "../../config/apiKey";

export const fetchMembers = createAsyncThunk(
  "members/fetchMembers",
  async () => {
    const response = await httpClient.get(E_MEMBER);
    return response.data;
  }
);

export const createMember = createAsyncThunk(
  "members/createMember",
  async (memberData) => {
    const response = await httpClient.post(E_MEMBER, memberData);
    return response.data;
  }
);

export const updateMember = createAsyncThunk(
  "members/updateMember",
  async ({ id, memberData }) => {
    const response = await httpClient.put(`${E_MEMBER}/${id}`, memberData);
    return response.data;
  }
);

export const deleteMember = createAsyncThunk(
  "members/deleteMember",
  async (id) => {
    await httpClient.delete(`${E_MEMBER}/${id}`);
    return id;
  }
);

const memberSlice = createSlice({
  name: "members",
  initialState: {
    members: [],
    loading: false,
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchMembers.pending, (state) => {
        state.loading = true;
      })
      .addCase(fetchMembers.fulfilled, (state, action) => {
        state.loading = false;
        state.members = action.payload;
      })
      .addCase(fetchMembers.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message;
      })
      .addCase(createMember.fulfilled, (state, action) => {
        state.members.push(action.payload);
      })
      .addCase(updateMember.fulfilled, (state, action) => {
        const index = state.members.findIndex(
          (s) => s.id === action.payload.id
        );
        if (index !== -1) state.members[index] = action.payload;
      })
      .addCase(deleteMember.fulfilled, (state, action) => {
        state.members = state.members.filter((s) => s.id !== action.payload);
      });
  },
});

export default memberSlice.reducer;
