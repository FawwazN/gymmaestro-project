import React, { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { fetchReservations, fetchReservationsByStatus, toggleReservationStatus } from "../../redux/slices/reservationSlice";

const ReservationPage = () => {
    const dispatch = useDispatch();
    const { data: reservations, paging, loading, updatingId, error } = useSelector(state => state.reservations);

    const [page, setPage] = useState(1);
    const pageSize = 7;
    const [statusFilter, setStatusFilter] = useState("");

    const fetchReservationsByStatuse = (status) => {
        dispatch(fetchReservationsByStatus(status));
    };

    useEffect(() => {
        if (statusFilter) {
            fetchReservationsByStatuse(statusFilter);
        } else {
            dispatch(fetchReservations({ page, size: pageSize, sortBy: "createdAt", direction: "desc" }));
        }
    }, [dispatch, page, statusFilter]);

    const handleToggle = (reservation) => {
        if (reservation.status !== "DONE") {
            dispatch(toggleReservationStatus(reservation));
        }
    };

    const handlePageChange = (newPage) => {
        if (newPage >= 1 && newPage <= paging.totalPages) {
            setPage(newPage);
        }
    };

    const renderPageNumbers = () => {
        const totalPages = paging.totalPages || 1;
        let pages = [];
        for (let i = 1; i <= totalPages; i++) {
            pages.push(
                <button
                    key={i}
                    onClick={() => handlePageChange(i)}
                    className={`px-3 py-1 rounded ${i === page ? 'bg-blue-500 text-white' : 'bg-gray-500 text-white hover:bg-blue-600 cursor-pointer'}`}
                >
                    {i}
                </button>
            );
        }
        return pages;
    };

    return (
        <div className="p-4">
            <h2 className="text-xl font-bold mb-4">Reservation Table</h2>
            {error && <p className="text-red-500">{error}</p>}

            <div className="mb-4">
                <label htmlFor="status" className="mr-2">Filter by Status:</label>
                <select
                    id="status"
                    value={statusFilter}
                    onChange={(e) => setStatusFilter(e.target.value)}
                    className="px-4 py-2 border rounded bg-gray-700 focus:bg-gray-800 text-white"
                >
                    <option value="">All</option>
                    <option value="ACTIVE">Active</option>
                    <option value="BOOKED">Booked</option>
                    <option value="DONE">Done</option>
                </select>

            </div>

            <table className="min-w-full border border-gray-200">
                <thead>
                    <tr>
                        <th className="p-2 border">Reservation Code</th>
                        <th className="p-2 border">User Name</th>
                        <th className="p-2 border">Date</th>
                        <th className="p-2 border">Status</th>
                        <th className="p-2 border">Action</th>
                    </tr>
                </thead>
                <tbody>
                    {loading ? (
                        <tr><td colSpan={5} className="text-center p-4">Loading...</td></tr>
                    ) : (
                        reservations.map(res => (
                            <tr key={res.id}>
                                <td className="p-2 border">{res.reservationCode ?? `#${res.id}`}</td>
                                <td className="p-2 border">{res.userName}</td>
                                <td className="p-2 border">{res.date}</td>
                                <td className="p-2 border">
                                    <span className={`px-2 py-1 rounded text-white text-sm ${res.status === 'ACTIVE' ? 'bg-green-500' :
                                        res.status === 'DONE' ? 'bg-gray-500' :
                                            'bg-yellow-600'
                                        }`}>
                                        {res.status}
                                    </span>
                                </td>
                                <td className="p-2 border">
                                    <button
                                        onClick={() => handleToggle(res)}
                                        disabled={res.status === 'DONE' || updatingId === res.id}
                                        className={`px-3 py-1 rounded text-white ${res.status === 'DONE' ? 'bg-gray-400 cursor-not-allowed' :
                                            updatingId === res.id ? 'bg-blue-300 cursor-wait' :
                                                'bg-blue-500 hover:bg-blue-600'
                                            }`}
                                    >
                                        {res.status === 'DONE'
                                            ? 'Completed'
                                            : updatingId === res.id
                                                ? 'Loading...'
                                                : 'Change Status'}
                                    </button>
                                </td>
                            </tr>
                        ))
                    )}
                </tbody>
            </table>

            <br />
            <div className="flex justify-between items-center">
                <button
                    onClick={() => handlePageChange(page - 1)}
                    disabled={page === 1}
                    className="px-3 py-1 bg-gray-500 text-white rounded disabled:opacity-50"
                >
                    Previous
                </button>
                <div className="flex space-x-2">
                    {renderPageNumbers()}
                </div>
                <button
                    onClick={() => handlePageChange(page + 1)}
                    disabled={page === paging.totalPages}
                    className="px-3 py-1 bg-gray-500 text-white rounded disabled:opacity-50"
                >
                    Next
                </button>
            </div>
            <br />
            <h3 className='font-bold'>NOTE:</h3>
            <div className='mt-2 mb-2 flex items-center'>
                <span className='px-2 py-1 rounded text-white text-sm bg-green-500'>ACTIVE</span>
                <p className='ml-2'>User using gym facilities.</p>
            </div>
            <div className='mt-2 mb-2 flex items-center'>
                <span className='px-2 py-1 rounded text-white text-sm bg-yellow-600'>BOOKED</span>
                <p className='ml-2'>User booked a certain date to use gym facilities.</p>
            </div>
            <div className='mt-2 mb-2 flex items-center'>
                <span className='px-2 py-1 rounded text-white text-sm bg-gray-500'>DONE</span>
                <p className='ml-2'>Reservation marked as done or passed reservation date.</p>
            </div>
        </div>
    );
};

export default ReservationPage;
