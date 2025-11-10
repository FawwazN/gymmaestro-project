import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import httpClient from "../../libs/api";
import {
  API_URL,
  LOGIN_PATH,
  RESET_PASSWORD,
  VERIFY_EMAIL,
} from "../../config/apiKey";

export const loginUser = createAsyncThunk(
  "auth/loginUser",
  async (credentials, { rejectWithValue }) => {
    try {
      const response = await httpClient.post(`${API_URL}${LOGIN_PATH}`, {
        id: credentials.id,
        email: credentials.email,
        password: credentials.password,
      });
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || "Login failed");
    }
  }
);

export const verifyEmail = createAsyncThunk(
  "auth/verifyEmail",
  async (email, { rejectWithValue }) => {
    try {
      const formData = new FormData();
      formData.append("email", email);

      const response = await httpClient.post(
        `${API_URL}${VERIFY_EMAIL}`,
        formData,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        }
      );
      return response.data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data?.message || "Email verification failed"
      );
    }
  }
);

export const resetPassword = createAsyncThunk(
  "auth/resetPassword",
  async ({ email, newPassword, confirmPassword }, { rejectWithValue }) => {
    try {
      const formData = new FormData();
      formData.append("email", email);
      formData.append("newPassword", newPassword);
      formData.append("confirmPassword", confirmPassword);

      const response = await httpClient.post(
        `${API_URL}${RESET_PASSWORD}`,
        formData,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        }
      );
      return response.data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data?.message || "Password reset failed"
      );
    }
  }
);

const initialState = {
  isLoggedIn: false,
  user: null,
  role: "",
  token: null,
  refreshToken: null,
  error: "",
  loading: false,
};

const loadAuthState = () => {
  try {
    const token = localStorage.getItem("token");
    const refreshToken = localStorage.getItem("refreshToken");
    const user = JSON.parse(localStorage.getItem("user"));

    if (token && user) {
      return {
        isLoggedIn: true,
        token,
        refreshToken,
        user,
        role: user.role,
      };
    }
  } catch (e) {
    console.log(e);
  }

  return {};
};

const authSlice = createSlice({
  name: "auth",
  initialState: {
    ...initialState,
    ...loadAuthState(),
  },
  reducers: {
    setLogout: (state) => {
      state.isLoggedIn = false;
      state.role = "";
      state.token = null;
      state.refreshToken = null;
      state.user = null;
      state.error = "";

      localStorage.removeItem("token");
      localStorage.removeItem("refreshToken");
      localStorage.removeItem("user");
    },
    checkTokenValidity: (state) => {
      const token = localStorage.getItem("token");
      if (!token) {
        state.isLoggedIn = false;
        state.role = "";
        state.token = null;
        state.refreshToken = null;
        state.user = null;
      }
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(loginUser.pending, (state) => {
        state.loading = true;
        state.error = "";
      })
      .addCase(loginUser.fulfilled, (state, action) => {
        state.loading = false;

        if (action.payload.success) {
          const { token, refreshToken, id, name, email, role } =
            action.payload.data;

          state.isLoggedIn = true;
          state.token = token;
          state.refreshToken = refreshToken;
          state.user = { id, name, email, role };
          state.role = role;
          state.error = "";

          localStorage.setItem("token", token);
          localStorage.setItem("refreshToken", refreshToken);
          localStorage.setItem("user", JSON.stringify({ id, name, email, role }));
        } else {
          state.error = action.payload.message || "Login failed";
        }
      })
      .addCase(loginUser.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload || "An error occurred during login";
      });
    builder
      .addCase(verifyEmail.pending, (state) => {
        state.loading = true;
        state.error = "";
      })
      .addCase(verifyEmail.fulfilled, (state, action) => {
        state.loading = false;
        if (!action.payload.success) {
          state.error = action.payload.message || "Email not found";
        }
      })
      .addCase(verifyEmail.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload || "Email verification failed";
      });

    builder
      .addCase(resetPassword.pending, (state) => {
        state.loading = true;
        state.error = "";
      })
      .addCase(resetPassword.fulfilled, (state, action) => {
        state.loading = false;
        if (!action.payload.success) {
          state.error = action.payload.message || "Password reset failed";
        }
      })
      .addCase(resetPassword.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload || "Password reset failed";
      });
  },
});

export const { setLogout, checkTokenValidity } = authSlice.actions;
export default authSlice.reducer;
