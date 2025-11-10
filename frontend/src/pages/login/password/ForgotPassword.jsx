import { useForm } from "react-hook-form";
import { useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { Link, useNavigate } from "react-router-dom";
import { resetPassword, verifyEmail } from "../../../redux/slices/authSlice";
import { EyeIcon, EyeSlashIcon } from "@heroicons/react/24/outline";

const ForgotPassword = () => {
    const {
        register,
        handleSubmit,
        watch,
        formState: { errors },
    } = useForm();

    const dispatch = useDispatch();
    const navigate = useNavigate();
    const { loading } = useSelector((state) => state.auth);
    const [showPassword, setShowPassword] = useState(false);

    const [emailVerified, setEmailVerified] = useState(false);
    const [email, setEmail] = useState("");
    const [message, setMessage] = useState("");

    const togglePasswordVisibility = () => {
        setShowPassword((prev) => !prev);
    };

    const onVerifyEmail = async (data) => {
        try {
            const result = await dispatch(verifyEmail(data.email)).unwrap();
            if (result.success) {
                setEmail(data.email);
                setEmailVerified(true);
                setMessage("Email verified. You can now reset your password.");
            } else {
                setMessage(result.message || "Email verification failed.");
            }
        } catch (err) {
            setMessage(err);
        }
    };

    const onResetPassword = async (data) => {
        try {
            const result = await dispatch(
                resetPassword({
                    email,
                    newPassword: data.newPassword,
                    confirmPassword: data.confirmPassword,
                })
            ).unwrap();

            if (result.success) {
                alert("Password has been reset successfully!");
                navigate("/login");
            } else {
                setMessage(result.message || "Reset failed.");
            }
        } catch (err) {
            setMessage(err);
        }
    };

    return (
        <div className="flex items-center justify-center min-h-screen bg-gray-800">
            <div className="max-w-md w-full mx-auto p-6 border rounded-md shadow-md bg-gray-100">
                <h2 className="text-2xl font-bold mb-4 text-center text-gray-800">
                    {emailVerified ? "Reset Password" : "Forgot Password"}
                </h2>

                <form onSubmit={handleSubmit(emailVerified ? onResetPassword : onVerifyEmail)}>
                    {!emailVerified && (
                        <div className="mb-4">
                            <label className="block mb-1 text-gray-800">Email</label>
                            <input
                                type="email"
                                {...register("email", { required: "Email is required" })}
                                className="w-full border px-3 py-2 rounded text-gray-800"
                            />
                            {errors.email && (
                                <p className="text-red-500 text-sm mt-1">{errors.email.message}</p>
                            )}
                        </div>
                    )}

                    {emailVerified && (
                        <>
                            <div className="mb-4">
                                <label className="block mb-1 text-gray-800">New Password</label>
                                <div className="relative">
                                    <input
                                        type={showPassword ? 'text' : 'password'}
                                        {...register("newPassword", { required: "New password is required" })}
                                        className="w-full border px-3 py-2 rounded text-gray-800"
                                    />
                                    <button
                                        type="button"
                                        onClick={togglePasswordVisibility}
                                        className="absolute inset-y-0 right-2 flex items-center"
                                        tabIndex={-1}
                                    >
                                        {showPassword ? (
                                            <EyeIcon className="h-5 w-5 text-gray-500" />
                                        ) : (
                                            <EyeSlashIcon className="h-5 w-5 text-gray-500" />
                                        )}
                                    </button>
                                </div>
                                {errors.newPassword && (
                                    <p className="text-red-500 text-sm mt-1">{errors.newPassword.message}</p>
                                )}
                            </div>
                            <div className="mb-4">
                                <label className="block mb-1 text-gray-800">Confirm Password</label>
                                <input
                                    type="password"
                                    {...register("confirmPassword", {
                                        required: "Please confirm your password",
                                        validate: (value) =>
                                            value === watch("newPassword") || "Passwords do not match",
                                    })}
                                    className="w-full border px-3 py-2 rounded text-gray-800"
                                />
                                {errors.confirmPassword && (
                                    <p className="text-red-500 text-sm mt-1">{errors.confirmPassword.message}</p>
                                )}
                            </div>
                        </>
                    )}

                    {message && <p className="text-sm text-red-500 mb-2">{message}</p>}

                    <button
                        type="submit"
                        className="w-full bg-blue-600 text-white py-2 rounded hover:bg-blue-700 transition disabled:bg-gray-400"
                        disabled={loading}
                    >
                        {loading
                            ? "Processing..."
                            : emailVerified
                                ? "Reset Password"
                                : "Verify Email"}
                    </button>
                </form>
                <div className="text-center mt-6">
                    <Link to="/login" className="text-blue-500 hover:underline">
                        &larr; Back to Login Page
                    </Link>
                </div>
            </div>
        </div>
    );
};

export default ForgotPassword;
