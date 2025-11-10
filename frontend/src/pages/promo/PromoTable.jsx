import React, { useEffect, useState } from "react";
import { useSelector, useDispatch } from "react-redux";
import { PencilIcon, TrashIcon } from "@heroicons/react/24/outline";
import { fetchPromos, deletePromo } from "../../redux/slices/promoSlice";

const PromoTable = ({ setSelectedPromo }) => {
    const dispatch = useDispatch();
    const { promos, loading, error, paging } = useSelector((state) => state.promos);

    const [currentPage, setCurrentPage] = useState(1);
    const [pageSize] = useState(10);

    useEffect(() => {
        dispatch(fetchPromos({ page: currentPage, size: pageSize, sortBy: "expiredDate", direction: "asc" }));
    }, [dispatch, currentPage, pageSize]);

    const handlePageChange = (newPage) => {
        if (newPage >= 1 && newPage <= paging.totalPages) {
            setCurrentPage(newPage);
        }
    };

    const handleDelete = (promoId) => {
        dispatch(deletePromo(promoId))
            .unwrap()
            .then(() => {
                dispatch(fetchPromos({ page: currentPage, size: pageSize, sortBy: "expiredDate", direction: "asc" }));
            })
            .catch((error) => {
                console.error("Delete failed", error);
            });
    };

    return (
        <div className="p-6">

            {loading && <p>Loading...</p>}
            {error && <p className="text-red-500">{error}</p>}

            <table className="w-full border-collapse">
                <thead>
                    <tr className="bg-gray-800 text-left">
                        <th className="px-4 py-3 text-white">#</th>
                        <th className="px-4 py-3 text-white">Code</th>
                        <th className="px-4 py-3 text-white">Name</th>
                        <th className="px-4 py-3 text-white">Discount</th>
                        <th className="px-4 py-3 text-white">Expired</th>
                        <th className="px-4 py-3 text-white">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {promos?.map((promo, i) => (
                        <tr key={promo.id} className="border-b border-gray-700 hover:bg-gray-800">
                            <td className="px-4 py-3 text-gray-300">{(currentPage - 1) * pageSize + i + 1}</td>
                            <td className="px-4 py-3 text-gray-300">{promo.promoCode}</td>
                            <td className="px-4 py-3 text-gray-300">{promo.name}</td>
                            <td className="px-4 py-3 text-gray-300">{promo.discount}%</td>
                            <td className="px-4 py-3 text-gray-300">{new Date(promo.expiredDate).toLocaleString()}</td>
                            <td className="px-4 py-3 flex space-x-4">
                                <button
                                    onClick={() => setSelectedPromo(promo)}
                                    className="text-blue-400 hover:text-blue-300 cursor-pointer"
                                >
                                    <PencilIcon className="w-5 h-5" />
                                </button>
                                <button
                                    onClick={() => handleDelete(promo.id)}
                                    className="text-red-400 hover:text-red-300 cursor-pointer"
                                >
                                    <TrashIcon className="w-5 h-5" />
                                </button>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>

            <div className="mt-4 flex justify-between items-center">
                <button
                    onClick={() => handlePageChange(currentPage - 1)}
                    disabled={currentPage === 1}
                    className="px-4 py-2 bg-gray-300 text-black rounded hover:bg-gray-400 disabled:bg-gray-600"
                >
                    Previous
                </button>

                <div className="flex space-x-2">
                    {Array.from({ length: paging.totalPages }, (_, index) => (
                        <button
                            key={index + 1}
                            onClick={() => handlePageChange(index + 1)}
                            className={`px-4 py-2 rounded ${currentPage === index + 1
                                    ? "bg-blue-500 text-white"
                                    : "bg-gray-300 text-black hover:bg-gray-400 cursor-pointer"
                                }`}
                        >
                            {index + 1}
                        </button>
                    ))}
                </div>

                <button
                    onClick={() => handlePageChange(currentPage + 1)}
                    disabled={currentPage === paging.totalPages}
                    className="px-4 py-2 bg-gray-300 text-black rounded hover:bg-gray-400 disabled:bg-gray-600"
                >
                    Next
                </button>
            </div>
        </div>
    );
};

export default PromoTable;


