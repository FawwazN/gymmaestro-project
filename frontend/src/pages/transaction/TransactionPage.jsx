import React, { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import Modal from "../../shared/components/Modal";
import { fetchTransactions } from "../../redux/slices/transactionSlice";

const TransactionPage = () => {
    const dispatch = useDispatch();
    const { data: transactions, loading, error, paging } = useSelector((state) => state.transactions);

    const [selectedTransaction, setSelectedTransaction] = useState(null);
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [currentPage, setCurrentPage] = useState(1);
    const [pageSize] = useState(8);

    useEffect(() => {
        dispatch(fetchTransactions({ page: currentPage, size: pageSize, sortBy: "id", direction: "asc" }));
    }, [dispatch, currentPage, pageSize]);

    const openModal = (transaction) => {
        setSelectedTransaction(transaction);
        setIsModalOpen(true);
    };

    const closeModal = () => {
        setSelectedTransaction(null);
        setIsModalOpen(false);
    };

    const handlePageChange = (newPage) => {
        if (newPage >= 1 && newPage <= paging.totalPages) {
            setCurrentPage(newPage);
        }
    };

    return (
        <div className="p-6">
            <h2 className="text-2xl font-bold mb-4">Transactions</h2>

            {loading && <p>Loading...</p>}
            {error && <p className="text-red-500">{error}</p>}

            <table className="w-full border-collapse">
                <thead>
                    <tr className="bg-gray-800 text-left">
                        <th className="px-4 py-3 text-white">Transaction ID</th>
                        <th className="px-4 py-3 text-white">Created At</th>
                        <th className="px-4 py-3 text-white">Payment Method</th>
                        <th className="px-4 py-3 text-white">Total</th>
                        <th className="px-4 py-3 text-white">Status</th>
                        <th className="px-4 py-3 text-white">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {transactions.map((transaction, index) => (
                        <tr key={index} className="border-b border-gray-700 hover:bg-gray-800">
                            <td className="px-4 py-3 text-gray-300">{transaction.id}</td>
                            <td className="px-4 py-3 text-gray-300">{new Date(transaction.createdAt).toLocaleString()}</td>
                            <td className="px-4 py-3 text-gray-300">{transaction.payment_method}</td>
                            <td className="px-4 py-3 text-gray-300">Rp {transaction.payment_total.toLocaleString()}</td>
                            <td className="px-4 py-3 text-gray-300">{transaction.paymentStatus || "N/A"}</td>
                            <td className="px-4 py-3">
                                <button
                                    onClick={() => openModal(transaction)}
                                    className="p-2 bg-blue-500 hover:bg-blue-700 text-white rounded"
                                >
                                    View Details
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
                    className="px-4 py-2 bg-gray-300 text-black rounded cursor-pointer hover:bg-gray-400 disabled:bg-gray-600"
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
                    className="px-4 py-2 bg-gray-300 text-black rounded cursor-pointer hover:bg-gray-400 disabled:bg-gray-600"
                >
                    Next
                </button>
            </div>

            <Modal isOpen={isModalOpen} onClose={closeModal}>
                {selectedTransaction && (
                    <div>
                        <h3 className="text-xl font-bold mb-2">Transaction Details</h3>
                        <p><strong>ID:</strong> {selectedTransaction.id}</p>
                        <p><strong>Created At:</strong> {new Date(selectedTransaction.createdAt).toLocaleString()}</p>
                        <p><strong>Payment Method:</strong> {selectedTransaction.payment_method}</p>
                        <p><strong>Overall Total:</strong> Rp {selectedTransaction.overall_total.toLocaleString()}</p>
                        <p><strong>Payment Total:</strong> Rp {selectedTransaction.payment_total.toLocaleString()}</p>
                        <p><strong>Status:</strong> {selectedTransaction.paymentStatus || "N/A"}</p>

                        {selectedTransaction.transactionDetail.length > 0 && (
                            <div className="mt-4">
                                <p className="font-semibold mb-1">Transaction Details:</p>
                                <ul className="list-disc list-inside">
                                    {selectedTransaction.transactionDetail.map((detail) => (
                                        <li key={detail.id}>
                                            Session ID: {detail.id_session}, Subtotal: Rp {detail.sub_total.toLocaleString()}
                                        </li>
                                    ))}
                                </ul>
                            </div>
                        )}
                    </div>
                )}
            </Modal>
        </div>
    );
};

export default TransactionPage;
