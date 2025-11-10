import React, { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { useDispatch } from "react-redux";
import { createUser, updateUser } from "../../redux/slices/userSlice";
import { EyeIcon, EyeSlashIcon } from "@heroicons/react/24/outline";
import { API_URL, E_USERS, REGISTER_ADMIN, REGISTER_CASHIER, REGISTER_TRAINER, REGISTER_USER } from "../../config/apiKey";

const defaultValues = {
    name: "",
    email: "",
    password: "",
    confirmPassword: "",
    birthDate: "",
    address: "",
    imageUrl: "",
    role: "cashier",
    bio: "",
    capacity: ""
};

const UserForm = ({ selectedUser, setSelectedUser, closeModal }) => {
    const { register, handleSubmit, reset, watch, formState: { errors } } = useForm({ defaultValues });
    const dispatch = useDispatch();

    const [showPassword, setShowPassword] = useState(false);
    const [image, setImage] = useState(null);

    const [includeImage, setIncludeImage] = useState(false);


    useEffect(() => {
        reset(selectedUser || defaultValues);
    }, [selectedUser, reset]);

    const onSubmit = (data) => {
        const formData = new FormData();

        formData.append("name", data.name);
        formData.append("email", data.email);
        formData.append("birthDate", data.birthDate);
        formData.append("address", data.address);

        if (data.role?.id) {
            formData.append("role", data.role.id);
        }

        if (!selectedUser) {
            formData.append("password", data.password);
            formData.append("confirmPassword", data.confirmPassword);

            if (image) {
                formData.append("imageUrl", image);
            }

            const endpointMap = {
                admin: REGISTER_ADMIN,
                cashier: REGISTER_CASHIER,
                trainer: REGISTER_TRAINER,
                user: REGISTER_USER,
            };
            const endpoint = endpointMap[data.role.role] || endpointMap["user"];

            dispatch(createUser({ endpoint, userData: formData }));
        } else {
            formData.append("id", selectedUser.id);

            if (includeImage && image) {
                formData.append("imageUrl", image);
            }

            const endpoint = selectedUser.role === "trainer" ? { API_URL } : { E_USERS };
            dispatch(updateUser({ formData, endpoint }));
        }

        reset(defaultValues);
        setSelectedUser(null);
        closeModal();
    };

    const togglePasswordVisibility = () => setShowPassword(prev => !prev);

    return (
        <form
            onSubmit={handleSubmit(onSubmit)}
            className="max-w-3xl w-full bg-gray-800 p-6 rounded-2xl shadow space-y-5 text-white grid grid-cols-2 gap-6 ml-auto"
        >
            <div>
                <label className="block text-sm font-medium mb-1">Name</label>
                <input
                    {...register("name")}
                    className="w-full px-4 py-2 border bg-gray-700 border-gray-600 text-white rounded-xl focus:ring-2 focus:ring-blue-400"
                />
            </div>

            <div>
                <label className="block text-sm font-medium mb-1">Email</label>
                <input
                    {...register("email")}
                    placeholder="Email"
                    readOnly={!!selectedUser}
                    className={`w-full px-4 py-2 border bg-gray-700 border-gray-600 rounded-xl focus:ring-2 focus:ring-blue-400 ${selectedUser ? "text-gray-400" : "text-white"}`}
                />
            </div>

            {!selectedUser && (
                <>
                    <div>
                        <label className="block text-sm font-medium mb-1">Password</label>
                        <div className="relative">
                            <input
                                {...register("password")}
                                type={showPassword ? "text" : "password"}
                                placeholder="Password"
                                className="w-full px-4 py-2 border bg-gray-700 border-gray-600 text-white rounded-xl focus:ring-2 focus:ring-blue-400"
                            />
                            <button
                                type="button"
                                onClick={togglePasswordVisibility}
                                className="absolute right-3 top-1/2 transform -translate-y-1/2 text-gray-400"
                            >
                                {showPassword ? (
                                    <EyeSlashIcon className="w-5 h-5" />
                                ) : (
                                    <EyeIcon className="w-5 h-5" />
                                )}
                            </button>
                        </div>
                    </div>

                    <div>
                        <label className="block text-sm font-medium mb-1">Confirm Password</label>
                        <input
                            {...register("confirmPassword")}
                            type="password"
                            placeholder="Confirm Password"
                            className="w-full px-4 py-2 border bg-gray-700 border-gray-600 text-white rounded-xl focus:ring-2 focus:ring-blue-400"
                        />
                    </div>

                    <div>
                        <label className="block text-sm font-medium mb-1">Role</label>
                        <select
                            {...register("role")}
                            className="w-full px-4 py-2 border bg-gray-700 border-gray-600 text-white rounded-xl focus:ring-2 focus:ring-blue-400"
                        >
                            <option value="admin">Admin</option>
                            <option value="cashier">Cashier</option>
                            <option value="trainer">Trainer</option>
                            <option value="user">User</option>
                        </select>
                    </div>

                    {watch("role") === "trainer" && (
                        <>
                            <div>
                                <label className="block text-sm font-medium mb-1">Bio</label>
                                <input
                                    {...register("bio")}
                                    placeholder="Trainer Bio"
                                    className="w-full px-4 py-2 border bg-gray-700 border-gray-600 text-white rounded-xl focus:ring-2 focus:ring-blue-400"
                                />
                            </div>
                            <div>
                                <label className="block text-sm font-medium mb-1">Capacity</label>
                                <input
                                    {...register("capacity")}
                                    type="number"
                                    className="w-full px-4 py-2 border bg-gray-700 border-gray-600 text-white rounded-xl focus:ring-2 focus:ring-blue-400"
                                />
                            </div>
                        </>
                    )}
                </>
            )}

            <div>
                <label className="block text-sm font-medium mb-1">Birth Date</label>
                <input
                    {...register("birthDate")}
                    type="date"
                    className="w-full px-4 py-2 border bg-gray-700 border-gray-600 text-white rounded-xl focus:ring-2 focus:ring-blue-400"
                />
            </div>

            <div>
                <label className="block text-sm font-medium mb-1">Address</label>
                <input
                    {...register("address")}
                    className="w-full px-4 py-2 border bg-gray-700 border-gray-600 text-white rounded-xl focus:ring-2 focus:ring-blue-400"
                />
            </div>

            <div>
                <label className="block text-sm font-medium mb-1">Image</label>
                <input
                    type="file"
                    accept="image/*"
                    onChange={(e) => setImage(e.target.files[0])}
                    className="w-full px-4 py-2 border bg-gray-700 border-gray-600 text-white rounded-xl focus:ring-2 focus:ring-blue-400"
                />
            </div>

            {selectedUser && (
                <div className="col-span-2 flex items-center space-x-2">
                    <input
                        type="checkbox"
                        id="includeImage"
                        checked={includeImage}
                        onChange={(e) => setIncludeImage(e.target.checked)}
                        className="w-4 h-4 text-blue-600 bg-gray-100 border-gray-300 rounded"
                    />
                    <label htmlFor="includeImage" className="text-sm text-white">
                        Include image in update
                    </label>
                </div>
            )}

            <button
                type="submit"
                className="col-span-2 py-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-xl transition"
            >
                {selectedUser ? "Update User" : "Create User"}
            </button>
        </form>
    );
};

export default UserForm;
