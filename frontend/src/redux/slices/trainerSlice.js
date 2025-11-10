
import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import httpClient from "../../libs/api";
import { E_TRAINER } from "../../config/apiKey";

export const fetchTrainers = createAsyncThunk(
  "trainers/fetchTrainers",
  async () => {
    const response = await httpClient.get(E_TRAINER);
    return response.data;
  }
);

export const createTrainer = createAsyncThunk(
  "trainers/createTrainer",
  async (trainerData) => {
    const response = await httpClient.post(E_TRAINER, trainerData);
    return response.data;
  }
);

export const updateTrainer = createAsyncThunk(
  "trainers/updateTrainer",
  async ({ trainerData }) => {
    const response = await httpClient.put(`${E_TRAINER}`, trainerData);
    return response.data;
  }
);

export const deleteTrainer = createAsyncThunk(
  "trainers/deleteTrainer",
  async (id) => {
    await httpClient.delete(`${E_TRAINER}/${id}`);
    return id;
  }
);

const trainerSlice = createSlice({
  name: "trainers",
  initialState: {
    trainers: [],
    loading: false,
    error: null,
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchTrainers.pending, (state) => {
        state.loading = true;
      })
      .addCase(fetchTrainers.fulfilled, (state, action) => {
        state.loading = false;
        state.trainers = action.payload;
      })
      .addCase(fetchTrainers.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message;
      })
      .addCase(createTrainer.fulfilled, (state, action) => {
        state.trainers.push(action.payload);
      })
      .addCase(updateTrainer.fulfilled, (state, action) => {
        const index = state.trainers.findIndex(
          (s) => s.id === action.payload.id
        );
        if (index !== -1) state.trainers[index] = action.payload;
      })
      .addCase(deleteTrainer.fulfilled, (state, action) => {
        state.trainers = state.trainers.filter((s) => s.id !== action.payload);
      });
  },
});

export default trainerSlice.reducer;
