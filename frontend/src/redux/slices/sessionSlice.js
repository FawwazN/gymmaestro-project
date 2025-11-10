import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import httpClient from '../../libs/api';
import { API_URL, E_SESSION } from '../../config/apiKey';

export const fetchSessions = createAsyncThunk(
  "sessions/fetchSessions",
  async (_, { rejectWithValue }) => {
    try {
      const response = await httpClient.get(`${API_URL}${E_SESSION}`);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response.data);
    }
  }
);

export const createSession = createAsyncThunk(
  "sessions/createSession",
  async (sessionData, { rejectWithValue }) => {
    try {
      const response = await httpClient.post(
        `${API_URL}${E_SESSION}`,
        sessionData,
        {
          headers: {
            "Content-Type": "multipart/form-data"
          }
        }
      );
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response.data);
    }
  }
);

export const updateSession = createAsyncThunk(
  "sessions/updateSession",
  async ({ sessionData }, { rejectWithValue }) => {
    try {
      const response = await httpClient.put(
        `${API_URL}${E_SESSION}`,
        sessionData,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        }
      );
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response.data);
    }
  }
);

export const deleteSession = createAsyncThunk(
  "sessions/deleteSession",
  async (id, { rejectWithValue }) => {
    try {
      await httpClient.delete(`${API_URL}${E_SESSION}/${id}`);
      return id;
    } catch (error) {
      return rejectWithValue(error.response.data);
    }
  }
);

const sessionSlice = createSlice({
  name: "sessions",
  initialState: {
    items: [],
    loading: false,
    error: null,
    selectedSession: null,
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
    selectSession: (state, action) => {
      state.selectedSession = action.payload;
    },
    clearSelectedSession: (state) => {
      state.selectedSession = null;
    },
    setSessionPage: (state, action) => {
      state.pagination.page = action.payload;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchSessions.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchSessions.fulfilled, (state, action) => {
        state.loading = false;
        state.items = action.payload.data.filter(
          (session) => session.startTime !== null
        );
        state.pagination = action.payload.paging;
      })
      .addCase(fetchSessions.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload || "Failed to fetch sessions";
      })

      .addCase(createSession.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(createSession.fulfilled, (state, action) => {
        state.loading = false;
        state.items.push(action.payload.data);
      })
      .addCase(createSession.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload || "Failed to create session";
      })

      .addCase(updateSession.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(updateSession.fulfilled, (state, action) => {
        state.loading = false;
        const updatedSession = action.payload.data;
        const index = state.items.findIndex(
          (item) => item.id === updatedSession.id
        );
        if (index !== -1) {
          state.items[index] = updatedSession;
        }
      })
      .addCase(updateSession.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload || "Failed to update session";
      })

      .addCase(deleteSession.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(deleteSession.fulfilled, (state, action) => {
        state.loading = false;
        state.items = state.items.filter((item) => item.id !== action.payload);
      })
      .addCase(deleteSession.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload || "Failed to delete session";
      });
  },
});

export const { selectSession, clearSelectedSession, setSessionPage } =
  sessionSlice.actions;
export default sessionSlice.reducer;
