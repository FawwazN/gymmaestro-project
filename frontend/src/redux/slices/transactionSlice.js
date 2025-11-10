import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import httpClient from "../../libs/api";
import { API_URL, E_TRANSACTION } from "../../config/apiKey";

export const fetchTransactions = createAsyncThunk(
  "transactions/fetchTransactions",
  async ({ page, size, sortBy, direction }, { rejectWithValue }) => {
    try {
      const response = await httpClient.get(`${API_URL}${E_TRANSACTION}`, {
        params: { page, size, sortBy, direction },
      });
      return {
        data: response.data.data,
        paging: response.data.paging,
      };
    } catch (err) {
      return rejectWithValue(err.response?.data?.message || err.message);
    }
  }
);

const transactionSlice = createSlice({
  name: "transactions",
  initialState: {
    data: [],
    paging: {},
    loading: false,
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchTransactions.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchTransactions.fulfilled, (state, action) => {
        state.loading = false;
        state.data = action.payload.data;
        state.paging = action.payload.paging;
      })
      .addCase(fetchTransactions.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      });
  },
});

export default transactionSlice.reducer;
