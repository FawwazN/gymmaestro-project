import React, { useState, useEffect } from "react";
import { useSelector, useDispatch } from "react-redux";
import { deleteUser, fetchUsers } from "../../redux/slices/userSlice";
import { PencilIcon, TrashIcon } from "@heroicons/react/24/outline";

const UserTable = ({ setSelectedUser }) => {
    const { users, paging, loading } = useSelector((state) => state.users);
    const { createSuccess, updateSuccess, deleteSuccess } = useSelector((state) => state.users);
    const dispatch = useDispatch();
    const [currentPage, setCurrentPage] = useState(1);

    useEffect(() => {
        dispatch(fetchUsers({ page: currentPage, name: nameFilter }));
    }, [dispatch, currentPage]);


    useEffect(() => {
        if (createSuccess || updateSuccess || deleteSuccess) {
            dispatch(fetchUsers({ page: currentPage, name: nameFilter }));
        }
    }, [createSuccess, updateSuccess, deleteSuccess, dispatch, currentPage]);


    const handleDelete = (id) => {
        if (window.confirm("Are you sure you want to delete this user?")) {
            dispatch(deleteUser(id));
        }
    };

    const handlePageClick = (page) => {
        setCurrentPage(page);
        dispatch(fetchUsers({ page, name: nameFilter }));
    };

    const [nameFilter, setNameFilter] = useState("");

    const handleFilterChange = (e) => {
        setNameFilter(e.target.value);
    };

    const handleFilterSubmit = (e) => {
        e.preventDefault();
        dispatch(fetchUsers({ page: 1, name: nameFilter }));
        setCurrentPage(1);
    };


    return (
        <div className="w-full">
            <form onSubmit={handleFilterSubmit} className="mb-4 flex space-x-2">
                <input
                    type="text"
                    placeholder="Filter by name..."
                    value={nameFilter}
                    onChange={handleFilterChange}
                    className="px-4 py-2 rounded bg-gray-700 text-white placeholder-gray-400"
                />
                <button
                    type="submit"
                    className="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded"
                >
                    Search
                </button>
            </form>

            <table className="w-full border-collapse">
                <thead>
                    <tr className="bg-gray-800 text-left">
                        <th className="px-4 py-3 text-white">#</th>
                        <th className="px-4 py-3 text-white">Name</th>
                        <th className="px-4 py-3 text-white">Email</th>
                        <th className="px-4 py-3 text-white">Birth Date</th>
                        <th className="px-4 py-3 text-white">Address</th>
                        <th className="px-4 py-3 text-white">Role</th>
                        <th className="px-4 py-3 text-white">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {loading ? (
                        <tr>
                            <td colSpan="7" className="text-center py-6 text-gray-300">
                                Loading...
                            </td>
                        </tr>
                    ) : users?.length === 0 ? (
                        <tr>
                            <td colSpan="7" className="text-center py-6 text-gray-400">
                                No Data
                            </td>
                        </tr>
                    ) : (
                        users.map((user, index) => (
                            <tr key={user.id} className="border-b border-gray-700 hover:bg-gray-800">
                                <td className="px-4 py-3 text-gray-300">{index + 1}</td>
                                <td className="px-4 py-3 text-gray-300">{user.name}</td>
                                <td className="px-4 py-3 text-gray-300">{user.email}</td>
                                <td className="px-4 py-3 text-gray-300">{user.birthDate}</td>
                                <td className="px-4 py-3 text-gray-300">{user.address || "-"}</td>
                                <td className="px-4 py-3 text-gray-300">{user.role?.role}</td>
                                <td className="px-4 py-3 flex space-x-2">
                                    <button
                                        onClick={() => setSelectedUser(user)}
                                        className="p-2 bg-blue-500 hover:bg-blue-700 text-white rounded"
                                    >
                                        <PencilIcon className="h-4 w-4" />
                                    </button>
                                    <button
                                        onClick={() => handleDelete(user.id)}
                                        className="p-2 bg-red-500 hover:bg-red-700 text-white rounded"
                                    >
                                        <TrashIcon className="h-4 w-4" />
                                    </button>
                                </td>
                            </tr>
                        ))
                    )}
                </tbody>
            </table>

            <div className="flex justify-center items-center mt-4 space-x-2">
                {paging && Array.from({ length: paging.totalPages }, (_, i) => {
                    const pageNum = i + 1;
                    const isActive = currentPage === pageNum;

                    return (
                        <button
                            key={i}
                            onClick={() => handlePageClick(pageNum)}
                            className={`px-4 py-2 rounded mx-1 transition-all duration-200
                            ${isActive
                                    ? "bg-blue-600 text-white font-bold shadow-md"
                                    : "bg-gray-700 text-gray-300 hover:bg-gray-600 cursor-pointer"
                                }`}
                        >
                            {pageNum}
                        </button>
                    );
                })}
            </div>
        </div>
    );
};

export default UserTable;
