import { configureStore } from "@reduxjs/toolkit";
import authReducer from "./slices/authSlice";
import userReducer from "./slices/userSlice"
import sessionReducer from "./slices/sessionSlice"
import promoReducer from "./slices/promoSlice"
import trainerReducer from "./slices/trainerSlice"
import memberReducer from "./slices/memberSlice"
import scheduleReducer from "./slices/scheduleSlice"
import reportReducer from "./slices/reportSlice"
import transactionReducer from "./slices/transactionSlice"
import reservationReducer from "./slices/reservationSlice"

const store = configureStore({
  reducer: {
    auth: authReducer,
    users: userReducer,
    sessions: sessionReducer,
    promos: promoReducer,
    trainers: trainerReducer,
    members: memberReducer,
    schedules: scheduleReducer,
    reports: reportReducer,
    transactions: transactionReducer,
    reservations: reservationReducer
  },
});

export default store;
