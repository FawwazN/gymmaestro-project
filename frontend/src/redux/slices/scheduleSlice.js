import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import { API_URL, E_SCHEDULE } from "../../config/apiKey";
import httpClient from "../../libs/api";

export const fetchSchedules = createAsyncThunk(
  "schedules/fetchSchedules",
  async (_, { rejectWithValue }) => {
    try {
      const response = await httpClient.get(
        `${API_URL}${E_SCHEDULE}`
      );
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response.data);
    }
  }
);

export const createSchedule = createAsyncThunk(
  "schedules/createSchedule",
  async (scheduleData, { rejectWithValue }) => {
    try {
      const response = await httpClient.post(
        `${API_URL}${E_SCHEDULE}`,
        scheduleData
      );
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response.data);
    }
  }
);

const scheduleSlice = createSlice({
  name: "schedules",
  initialState: {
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
  },
  reducers: {
    selectSchedule: (state, action) => {
      state.selectedSchedule = action.payload;
    },
    clearSelectedSchedule: (state) => {
      state.selectedSchedule = null;
    },
    setPage: (state, action) => {
      state.pagination.page = action.payload;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchSchedules.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchSchedules.fulfilled, (state, action) => {
        state.loading = false;
        state.items = action.payload.data;
        state.pagination = action.payload.paging;
      })
      .addCase(fetchSchedules.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload || "Failed to fetch schedules";
      })
  },
});

export const { selectSchedule, clearSelectedSchedule, setPage } =
  scheduleSlice.actions;
export default scheduleSlice.reducer;
