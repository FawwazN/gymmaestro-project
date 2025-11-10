import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import httpClient from "../../libs/api";
import { API_URL, E_PROMO } from "../../config/apiKey";

export const fetchPromos = createAsyncThunk(
  "promos/fetchPromos",
  async ({ page = 1, size = 10, sortBy = "id", direction = "asc" } = {}, { rejectWithValue }) => {
    try {
      const response = await httpClient.get(`${API_URL}${E_PROMO}`, {
        params: { page, size, sortBy, direction },
      });
      return {
        data: response.data.data,
        paging: response.data.paging,
      }; 
    } catch (err) {
      console.error(err.response?.data);
      return rejectWithValue(
        err.response?.data?.message || err.message
      );
    }
  }
);

export const createPromo = createAsyncThunk(
  "promo/createPromo",
  async (formData, { rejectWithValue }) => {
    try {
      const response = await httpClient.post(`${API_URL}${E_PROMO}`, formData, {
        headers: {
          "Content-Type": "multipart/form-data",
        },
      });
      return response.data;
    } catch (err) {
      return rejectWithValue(err.response?.data || err.message);
    }
  }
);

export const updatePromo = createAsyncThunk(
  "promo/updatePromo",
  async ({ formData } = {}, { rejectWithValue }) => {
    try {
      const response = await httpClient.put(`${API_URL}${E_PROMO}`, formData, {
        headers: { "Content-Type": "multipart/form-data" },
      });
      return response.data;
    } catch (err) {
      return rejectWithValue(err.response?.data || err.message);
    }
  }
);

export const deletePromo = createAsyncThunk(
  "promos/deletePromo",
  async (id) => {
    await httpClient.delete(`${API_URL}${E_PROMO}/${id}`);
    return id;
  }
);

const promoSlice = createSlice({
  name: "promos",
  initialState: {
    promos: [],
    loading: false,
    error: null,
    paging: {},
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchPromos.pending, (state) => {
        state.loading = true;
      })
      .addCase(fetchPromos.fulfilled, (state, action) => {
        state.loading = false;
        state.promos = action.payload.data;
        state.paging = action.payload.paging;
      })
      .addCase(fetchPromos.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message;
      })
      .addCase(createPromo.fulfilled, (state, action) => {
        state.promos.push(action.payload);
      })
      .addCase(updatePromo.fulfilled, (state, action) => {
        const updated = action.payload;
        const index = state.promos.findIndex((p) => p.id === updated.id);
        if (index !== -1) {
          state.promos[index] = updated;
        }
      })
      .addCase(deletePromo.fulfilled, (state, action) => {
        state.promos = state.promos.filter((u) => u.id !== action.payload);
      });
  },
});

export default promoSlice.reducer;
