import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import httpClient from "../../libs/api";
import {
  API_URL,
  FINANCE_PDF,
  PRESENCES_PDF,
  REPORTS_FINANCE,
  REPORTS_PRESENCES,
  REPORTS_SCHEDULES,
  SCHEDULE_PDF,
} from "../../config/apiKey";

export const fetchReports = createAsyncThunk("report/fetchAll", async () => {
  const [schedules, presences, finances] = await Promise.all([
    httpClient.get(`${API_URL}${REPORTS_SCHEDULES}`),
    httpClient.get(`${API_URL}${REPORTS_PRESENCES}`),
    httpClient.get(`${API_URL}${REPORTS_FINANCE}`),
  ]);
  return {
    schedules: schedules.data,
    presences: presences.data,
    finances: finances.data,
  };
});

export const downloadSchedulePdf = createAsyncThunk(
  "report/downloadSchedulePdf",
  async (_, { rejectWithValue }) => {
    try {
      const response = await httpClient.get(`${API_URL}${SCHEDULE_PDF}`, {
        responseType: "blob",
        headers: {
          accept: "application/pdf",
        },
      });

      const blob = new Blob([response.data], { type: "application/pdf" });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = "schedule-report.pdf";
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      window.URL.revokeObjectURL(url);

      return { success: true };
    } catch (error) {
      return rejectWithValue(
        error.message || "Failed to download schedule PDF"
      );
    }
  }
);

export const downloadPresencePdf = createAsyncThunk(
  "report/downloadPresencePdf",
  async (_, { rejectWithValue }) => {
    try {
      const response = await httpClient.get(`${API_URL}${PRESENCES_PDF}`, {
        responseType: "blob",
        headers: {
          accept: "application/pdf",
        },
      });

      const blob = new Blob([response.data], { type: "application/pdf" });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = "presence-report.pdf";
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      window.URL.revokeObjectURL(url);

      return { success: true };
    } catch (error) {
      return rejectWithValue(
        error.message || "Failed to download presence PDF"
      );
    }
  }
);

export const downloadFinancePdf = createAsyncThunk(
  "report/downloadFinancePdf",
  async (_, { rejectWithValue }) => {
    try {
      const response = await httpClient.get(`${API_URL}${FINANCE_PDF}`, {
        responseType: "blob",
        headers: {
          accept: "application/pdf",
        },
      });

      const blob = new Blob([response.data], { type: "application/pdf" });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = "finance-report.pdf";
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      window.URL.revokeObjectURL(url);

      return { success: true };
    } catch (error) {
      return rejectWithValue(error.message || "Failed to download finance PDF");
    }
  }
);

const reportSlice = createSlice({
  name: "report",
  initialState: {
    schedules: [],
    presences: [],
    finances: [],
    loading: false,
    downloadingPdf: false,
    currentDownloadType: null,
    error: null,
  },
  reducers: {
    clearDownloadStatus: (state) => {
      state.currentDownloadType = null;
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchReports.pending, (state) => {
        state.loading = true;
      })
      .addCase(fetchReports.fulfilled, (state, action) => {
        state.loading = false;
        state.schedules = action.payload.schedules;
        state.presences = action.payload.presences;
        state.finances = action.payload.finances;
      })
      .addCase(fetchReports.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message;
      })

      .addCase(downloadSchedulePdf.pending, (state) => {
        state.downloadingPdf = true;
        state.currentDownloadType = "schedule";
        state.error = null;
      })
      .addCase(downloadSchedulePdf.fulfilled, (state) => {
        state.downloadingPdf = false;
        setTimeout(() => {
          state.currentDownloadType = null;
        }, 3000);
      })
      .addCase(downloadSchedulePdf.rejected, (state, action) => {
        state.downloadingPdf = false;
        state.error = action.payload;
        setTimeout(() => {
          state.currentDownloadType = null;
          state.error = null;
        }, 3000);
      })

      .addCase(downloadPresencePdf.pending, (state) => {
        state.downloadingPdf = true;
        state.currentDownloadType = "presence";
        state.error = null;
      })
      .addCase(downloadPresencePdf.fulfilled, (state) => {
        state.downloadingPdf = false;
        setTimeout(() => {
          state.currentDownloadType = null;
        }, 3000);
      })
      .addCase(downloadPresencePdf.rejected, (state, action) => {
        state.downloadingPdf = false;
        state.error = action.payload;
        setTimeout(() => {
          state.currentDownloadType = null;
          state.error = null;
        }, 3000);
      })

      .addCase(downloadFinancePdf.pending, (state) => {
        state.downloadingPdf = true;
        state.currentDownloadType = "finance";
        state.error = null;
      })
      .addCase(downloadFinancePdf.fulfilled, (state) => {
        state.downloadingPdf = false;
        setTimeout(() => {
          state.currentDownloadType = null;
        }, 3000);
      })
      .addCase(downloadFinancePdf.rejected, (state, action) => {
        state.downloadingPdf = false;
        state.error = action.payload;
        setTimeout(() => {
          state.currentDownloadType = null;
          state.error = null;
        }, 3000);
      });
  },
});

export const { clearDownloadStatus } = reportSlice.actions;
export default reportSlice.reducer;
