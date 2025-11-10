import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import httpClient from "../../libs/api";
import { API_URL, E_RESERVATIONS } from "../../config/apiKey";

export const fetchReservations = createAsyncThunk(
  "reservations/fetchReservations",
  async ({ page, size, sortBy, direction }, { rejectWithValue }) => {
    try {
      const response = await httpClient.get(`${API_URL}${E_RESERVATIONS}`, {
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

export const fetchReservationsByStatus = createAsyncThunk(
  "reservations/fetchReservationsByStatus",
  async (status, { rejectWithValue }) => {
    try {
      const response = await httpClient.get(
        `${API_URL}${E_RESERVATIONS}/status/${status}`
      );
      return {
        data: response.data.data,
      };
    } catch (err) {
      return rejectWithValue(err.response?.data?.message || err.message);
    }
  }
);

export const createReservation = createAsyncThunk(
  "reservations/create",
  async (reservationData, { rejectWithValue }) => {
    try {
      const response = await httpClient.post(
        `${API_URL}${E_RESERVATIONS}`,
        reservationData
      );
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response.data);
    }
  }
);

export const toggleReservationStatus = createAsyncThunk(
  "reservations/toggleStatus",
  async (reservation, { rejectWithValue }) => {
    try {
      if (reservation.status === "BOOKED") {
        await httpClient.put(
          `${API_URL}${E_RESERVATIONS}/confirm/${
            reservation.reservationCode ?? reservation.id
          }`
        );
        return { id: reservation.id, newStatus: "ACTIVE" };
      } else if (reservation.status === "ACTIVE") {
        await httpClient.put(
          `${API_URL}${E_RESERVATIONS}/revert-booked/${reservation.id}`
        );
        return { id: reservation.id, newStatus: "BOOKED" };
      } else {
        return rejectWithValue("Cannot toggle status");
      }
    } catch (error) {
      return rejectWithValue(error.message);
    }
  }
);

const reservationSlice = createSlice({
  name: "reservations",
  initialState: {
    data: [],
    paging: {},
    loading: false,
    error: null,
    updatingId: null,
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchReservations.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchReservations.fulfilled, (state, action) => {
        state.loading = false;
        state.data = action.payload.data;
        state.paging = action.payload.paging;
      })
      .addCase(fetchReservations.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message;
      })

      .addCase(fetchReservationsByStatus.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchReservationsByStatus.fulfilled, (state, action) => {
        state.loading = false;
        state.data = action.payload.data;
      })
      .addCase(fetchReservationsByStatus.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message;
      })

      .addCase(toggleReservationStatus.pending, (state, action) => {
        state.updatingId = action.meta.arg.id;
      })
      .addCase(toggleReservationStatus.fulfilled, (state, action) => {
        const { id, newStatus } = action.payload;
        const index = state.data.findIndex((res) => res.id === id);
        if (index !== -1) {
          state.data[index].status = newStatus;
        }
        state.updatingId = null;
      })
      .addCase(toggleReservationStatus.rejected, (state) => {
        state.updatingId = null;
      })

      .addCase(createReservation.pending, (state) => {
        state.loading = true;
      })
      .addCase(createReservation.fulfilled, (state, action) => {
        state.loading = false;
        state.data.push(action.payload);
      })
      .addCase(createReservation.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      });
  },
});

export default reservationSlice.reducer;
