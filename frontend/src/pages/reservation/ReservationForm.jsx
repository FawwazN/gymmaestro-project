import React, { useEffect, useState } from "react";
import { useForm, Controller } from "react-hook-form";
import { useDispatch, useSelector } from "react-redux";
import { fetchSessions } from "../../redux/slices/sessionSlice";
import { fetchPromos } from "../../redux/slices/promoSlice";
import { fetchUsers } from "../../redux/slices/userSlice";
import { createReservation } from "../../redux/slices/reservationSlice";

export default function ReservationForm() {
    const dispatch = useDispatch();
    const { items: sessions, loading: sessionsLoading } = useSelector((state) => state.sessions);
    const { promos, loading: promosLoading } = useSelector((state) => state.promos);
    const { users } = useSelector((state) => state.users);
    const [cashierId, setCashierId] = useState(null);

    const [overallTotal, setOverallTotal] = useState(0);
    const [paymentTotal, setPaymentTotal] = useState(0);
    const [promoError, setPromoError] = useState("");
    const [selectedUser, setSelectedUser] = useState(null);

    const {
        control,
        register,
        handleSubmit,
        watch,
        setError,
        formState: { errors },
    } = useForm({
        defaultValues: {
            id_sessions: [],
            date: "",
            promoCode: "",
            email: "",
        },
    });

    const selectedSessions = watch("id_sessions");
    const promoCodeInput = watch("promoCode");
    const emailInput = watch("email");

    useEffect(() => {
        try {
            const userData = localStorage.getItem('user');
            if (userData) {
                const user = JSON.parse(userData);
                setCashierId(user.id);
            }
        } catch (error) {
            console.error("Error fetching cashier from localStorage:", error);
        }
    }, []);

    useEffect(() => {
        dispatch(fetchSessions());
        dispatch(fetchPromos());
        dispatch(fetchUsers());
    }, [dispatch]);

    useEffect(() => {
        if (sessions.length && promos.length) {
            calculateTotal();
        }
    }, [selectedSessions, promoCodeInput, promos, sessions]);

    useEffect(() => {
        if (emailInput) {
            const foundUser = users.find((user) => user.email === emailInput);
            if (foundUser) {
                setSelectedUser(foundUser);
            } else {
                setSelectedUser(null);
                setError("email", {
                    type: "manual",
                    message: "User with this email not found",
                });
            }
        }
    }, [emailInput, users, setError]);

    const calculateTotal = () => {
        let totalSessionPrice = selectedSessions.reduce((acc, sessionId) => {
            const session = sessions.find((s) => s.id === parseInt(sessionId));
            return session ? acc + session.price : acc;
        }, 0);

        setOverallTotal(totalSessionPrice);

        const foundPromo = promos.find((promo) => promo.promoCode === promoCodeInput);
        if (foundPromo) {
            const discountedTotal =
                totalSessionPrice * ((100 - foundPromo.discount) / 100);
            setPaymentTotal(Math.ceil(discountedTotal));
            setPromoError("");
        } else if (promoCodeInput === "" || promoCodeInput === null) {
            setPaymentTotal(Math.ceil(totalSessionPrice));
            setPromoError("");
        } else {
            setPaymentTotal(Math.ceil(totalSessionPrice));
            setPromoError("Promo code not found");
        }
    };

    const onSubmit = async (data) => {
        if (!selectedUser) {
            alert("User with this email not found");
            return;
        }

        const promo = promos.find((p) => p.promoCode === data.promoCode);

        if (data.promoCode && !promo) {
            setPromoError("Promo code not found");
            return;
        }

        const payload = {
            id_user: selectedUser.id,
            id_sessions: data.id_sessions.map((id) => parseInt(id)),
            date: data.date,
            id_promo: promo ? promo.id : null,
            id_cashier: cashierId,
            overall_total: overallTotal,
            payment_total: paymentTotal,
            id_online_payment: null,
        };

        try {
            await dispatch(createReservation(payload)).unwrap();
            alert("Reservation created successfully!");
        } catch (err) {
            console.error(err);
            alert("Failed to create reservation");
        }
    };

    const validateDate = (value) => {
        const selectedDate = new Date(value);
        const currentDate = new Date();
        if (selectedDate < currentDate) {
            return "Selected date cannot be in the past";
        }
        return true;
    };

    if (sessionsLoading || promosLoading) {
        return <p>Loading...</p>;
    }

    return (
        <div className="p-6 rounded-lg shadow-md">
            <h2 className="text-2xl font-bold mb-4">Create Reservation</h2>
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
                <div>
                    <label className="block mb-1 font-semibold">Email</label>
                    <input
                        type="email"
                        {...register("email", { required: "Email is required" })}
                        className="border p-2 w-full rounded"
                    />
                    {errors.email && (
                        <p className="text-red-500">{errors.email.message}</p>
                    )}
                </div>

                <div>
                    <label className="block mb-1 font-semibold">Date</label>
                    <input
                        type="date"
                        {...register("date", {
                            required: "Date is required",
                            validate: validateDate,
                        })}
                        className="border p-2 w-full rounded"
                    />
                    {errors.date && (
                        <p className="text-red-500">{errors.date.message}</p>
                    )}
                </div>

                <div>
                    <label className="block mb-1 font-semibold">Select Sessions</label>
                    <Controller
                        control={control}
                        name="id_sessions"
                        render={({ field }) => (
                            <div className="flex flex-wrap gap-4">
                                {sessions.map((session, index) => (
                                    <div
                                        key={session.id}
                                        className={`w-1/3 ${index % 3 === 0 ? 'clear-left' : ''}`}
                                    >
                                        <label className="flex items-center gap-2">
                                            <input
                                                type="checkbox"
                                                value={session.id}
                                                checked={field.value.includes(session.id.toString())}
                                                onChange={(e) => {
                                                    const newValue = e.target.checked
                                                        ? [...field.value, session.id.toString()]
                                                        : field.value.filter((v) => v !== session.id.toString());
                                                    field.onChange(newValue);
                                                }}
                                            />
                                            {session.startTime} - {session.endTime} (Rp {session.price})
                                        </label>
                                    </div>
                                ))}
                            </div>
                        )}
                    />
                </div>

                <div>
                    <label className="block mb-1 font-semibold">Promo Code (Optional)</label>
                    <input
                        type="text"
                        {...register("promoCode")}
                        className="border p-2 w-full rounded"
                    />
                    {promoError && <p className="text-red-500">{promoError}</p>}
                </div>

                <div className="mb-4">
                    <label className="block mb-1 font-semibold">Overall Total</label>
                    <input
                        type="number"
                        value={overallTotal}
                        readOnly
                        className="border p-2 w-full rounded"
                    />
                </div>

                <div className="mb-4">
                    <label className="block mb-1 font-semibold">Payment Total</label>
                    <input
                        type="number"
                        value={paymentTotal}
                        readOnly
                        className="border p-2 w-full rounded"
                    />
                </div>

                <button
                    type="submit"
                    className="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded"
                >
                    Submit Reservation
                </button>
            </form>
        </div>
    );
}
