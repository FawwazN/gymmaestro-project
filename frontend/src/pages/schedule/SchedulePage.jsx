import React, { useState, useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { CalendarIcon, ClockIcon, CheckCircleIcon, PlusCircleIcon, PencilIcon, TrashIcon } from '@heroicons/react/24/outline';
import { createSession, fetchSessions, updateSession } from '../../redux/slices/sessionSlice';
import { fetchSchedules } from '../../redux/slices/scheduleSlice';
import { deleteSession } from '../../redux/slices/sessionSlice';
import Modal from '../../shared/components/Modal';

export default function ScheduleGrid() {
    const dispatch = useDispatch();
    const { items: sessions, loading: sessionsLoading } = useSelector(state => state.sessions);
    const { items: schedules, loading: schedulesLoading } = useSelector(state => state.schedules);
    const [selectedCell, setSelectedCell] = useState(null);
    const [showSessionModal, setShowSessionModal] = useState(false);
    const [currentSession, setCurrentSession] = useState(null);
    const [isSubmitting, setIsSubmitting] = useState(false);

    const handleDelete = (id) => {
        if (confirm("Are you sure you want to delete this session?")) {
            dispatch(deleteSession(id));
        }
    };

    const [sessionForm, setSessionForm] = useState({
        id: 0,
        startTime: "06:00",
        endTime: "07:00",
        price: 10000
    });

    const daysOfWeek = ['SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];
    const today = new Date();
    const currentDayIndex = today.getDay();

    const orderedDays = [
        ...daysOfWeek.slice(currentDayIndex),
        ...daysOfWeek.slice(0, currentDayIndex)
    ];

    useEffect(() => {
        dispatch(fetchSessions());
        dispatch(fetchSchedules());
    }, [dispatch]);

    const sortedSessions = [...sessions].filter(session => session.startTime).sort((a, b) => {
        return a.startTime.localeCompare(b.startTime);
    });

    const formatTime = (time) => {
        if (!time) return '';
        return time.substring(0, 5);
    };

    const handleCellClick = (sessionId, day) => {
        setSelectedCell({ sessionId, day });
    };

    const getSchedulesForCell = (sessionId, day) => {
        return schedules.filter(
            schedule => schedule.id_session === sessionId && schedule.day === day
        );
    };

    const handleAddSession = () => {
        setCurrentSession(null);
        setSessionForm({
            id: 0,
            startTime: "06:00",
            endTime: "07:00",
            price: 10000
        });
        setShowSessionModal(true);
    };

    const handleEditSession = (session) => {
        setCurrentSession(session);
        setSessionForm({
            id: session.id,
            startTime: formatTime(session.startTime),
            endTime: formatTime(session.endTime),
            price: session.price || 0
        });
        setShowSessionModal(true);
    };

    const handleFormChange = (e) => {
        const { name, value } = e.target;
        setSessionForm(prev => ({
            ...prev,
            [name]: name === 'price' ? Number(value) : value
        }));
    };

    const handleSubmitSession = async (e) => {
        e.preventDefault();
        setIsSubmitting(true);

        try {
            const formData = new FormData();
            formData.append('id', sessionForm.id);
            formData.append('startTime', sessionForm.startTime);
            formData.append('endTime', sessionForm.endTime);
            formData.append('price', sessionForm.price);

            if (currentSession) {
                await dispatch(updateSession({ sessionData: formData })).unwrap();
            } else {
                await dispatch(createSession(formData)).unwrap();
            }

            setShowSessionModal(false);
        } catch (error) {
            console.error('Error saving session:', error);
            alert('Failed to save session. Please try again.');
        } finally {
            setIsSubmitting(false);
        }
    };

    if (sessionsLoading || schedulesLoading) {
        return <div className="flex justify-center items-center h-64">Loading...</div>;
    }

    const shouldScroll = sortedSessions.length > 4;

    return (
        <div className="p-4 max-w-6xl mx-auto">
            <h2 className="text-2xl font-bold mb-4 flex items-center">
                <CalendarIcon className="w-6 h-6 mr-2" />
                Schedule Grid
                <span className="ml-2 text-sm font-normal text-gray-300">
                    (Today: {daysOfWeek[currentDayIndex]}, {today.toLocaleDateString()})
                </span>
            </h2>
            <div className="overflow-x-auto relative">
                <div className={`${shouldScroll ? 'max-h-96 overflow-y-auto relative' : ''}`}>
                    <table className="min-w-full border border-gray-200">
                        <thead className="sticky top-0 z-30 bg-gray-800">
                            <tr>
                                <th className="px-4 py-2 w-40 sticky left-0 top-0 z-40 bg-gray-800 border border-gray-500 text-white">
                                    Session Time
                                </th>

                                {orderedDays.map((day) => (
                                    <th
                                        key={day}
                                        className="px-4 py-2 border border-gray-500 bg-gray-800 text-white"
                                    >
                                        {day === daysOfWeek[currentDayIndex] ? (
                                            <>
                                                <span className="text-white font-semibold">{day}</span>
                                                <span className="ml-1 text-blue-400 font-normal">(Today)</span>
                                            </>
                                        ) : (
                                            <span className="font-semibold">{day}</span>
                                        )}
                                    </th>
                                ))}
                            </tr>
                        </thead>

                        <tbody>
                            {sortedSessions.map(session => (
                                <tr key={session.id}>
                                    <td
                                        className="px-4 py-2 border border-gray-200 sticky left-0 z-10"
                                    >
                                        <div className="flex items-center justify-between">
                                            <div className="flex items-center">
                                                <ClockIcon className="w-4 h-4 mr-1 text-gray-500" />
                                                <span>{formatTime(session.startTime)} - {formatTime(session.endTime)}</span>
                                            </div>
                                            <div className="flex items-center">
                                                <span className="text-sm text-gray-500 mr-2">
                                                    Rp.{new Intl.NumberFormat('id-ID').format(session.price)},00
                                                </span>
                                                <PencilIcon onClick={() => handleEditSession(session)} className="w-4 h-4 text-gray-400 cursor-pointer" />
                                                <TrashIcon className="w-4 h-4 text-red-400 cursor-pointer" onClick={() => handleDelete(session.id)} />
                                            </div>
                                        </div>
                                    </td>
                                    {orderedDays.map(day => {
                                        const cellSchedules = getSchedulesForCell(session.id, day);
                                        const hasSchedules = cellSchedules.length > 0;

                                        return (
                                            <td
                                                key={`${session.id}-${day}`}
                                                className={`px-4 py-6 border border-gray-200 cursor-pointer relative ${hasSchedules ? 'bg-blue-100' : ''
                                                    }`}
                                                onClick={() => handleCellClick(session.id, day)}
                                            >
                                                {hasSchedules && (
                                                    <div className="absolute top-0 left-0 w-full h-full flex items-center justify-center">
                                                        <CheckCircleIcon className="w-5 h-5 text-blue-500" />
                                                        {cellSchedules.length > 1 && (
                                                            <span className="ml-1 text-xs font-medium text-blue-600">
                                                                {cellSchedules.length}
                                                            </span>
                                                        )}
                                                    </div>
                                                )}
                                            </td>
                                        );
                                    })}
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
                <button
                    className="left-4 flex items-center justify-center text-blue-600 hover:text-blue-800 mt-3 cursor-pointer"
                    onClick={handleAddSession}
                >
                    <PlusCircleIcon className="w-6 h-6 mr-1" />
                    <span>Add Session</span>
                </button>
            </div>

            {selectedCell && (
                <div className="mt-6 p-4 border rounded-lg shadow-sm">
                    <h3 className="text-lg font-semibold mb-2">
                        Schedules for {selectedCell.day} - Session {selectedCell.sessionId}
                    </h3>
                    {getSchedulesForCell(selectedCell.sessionId, selectedCell.day).length > 0 ? (
                        <div className="space-y-2">
                            {getSchedulesForCell(selectedCell.sessionId, selectedCell.day).map(schedule => (
                                <div key={schedule.id} className="p-3 border rounded">
                                    <div className="flex justify-between">
                                        <span>
                                            <span className="font-medium">Member:</span> {schedule.member_name}
                                        </span>
                                        <span>
                                            <span className="font-medium">Trainer:</span> {schedule.trainer_name}
                                        </span>
                                    </div>
                                    <div className="flex justify-between mt-1">
                                        <span>
                                            <span className="font-medium">Time:</span> {formatTime(schedule.startTime)} - {formatTime(schedule.endTime)}
                                        </span>
                                        <span className={`font-medium ${schedule.status === 'Approved' ? 'text-green-600' :
                                            schedule.status === 'Canceled' ? 'text-red-600' : 'text-yellow-600'
                                            }`}>
                                            Status: {schedule.status}
                                        </span>
                                    </div>
                                </div>
                            ))}
                        </div>
                    ) : (
                        <p className="text-gray-500">No schedules for this time slot.</p>
                    )}
                </div>
            )}

            <Modal isOpen={showSessionModal} onClose={() => setShowSessionModal(false)}>
                <div className="w-full max-w-md text-white">
                    <h3 className="text-lg font-bold mb-4">
                        {currentSession ? 'Edit Session' : 'Add New Session'}
                    </h3>

                    <form onSubmit={handleSubmitSession}>
                        <div className="space-y-4">
                            {currentSession ? (
                                <div>
                                    <label className="block text-sm font-medium mb-1">Session ID</label>
                                    <input
                                        type="number"
                                        name="id"
                                        value={sessionForm.id}
                                        onChange={handleFormChange}
                                        className="border border-gray-600 bg-gray-700 p-2 rounded w-full text-white"
                                        disabled={currentSession}
                                    />
                                </div>
                            ) : (
                                <></>
                            )}
                            <div>
                                <label className="block text-sm font-medium mb-1">Start Time</label>
                                <input
                                    type="time"
                                    name="startTime"
                                    value={sessionForm.startTime}
                                    onChange={handleFormChange}
                                    className="border border-gray-600 bg-gray-700 p-2 rounded w-full text-white"
                                />
                            </div>

                            <div>
                                <label className="block text-sm font-medium mb-1">End Time</label>
                                <input
                                    type="time"
                                    name="endTime"
                                    value={sessionForm.endTime}
                                    onChange={handleFormChange}
                                    className="border border-gray-600 bg-gray-700 p-2 rounded w-full text-white"
                                />
                            </div>

                            <div>
                                <label className="block text-sm font-medium mb-1">Price</label>
                                <input
                                    type="number"
                                    name="price"
                                    value={sessionForm.price}
                                    onChange={handleFormChange}
                                    className="border border-gray-600 bg-gray-700 p-2 rounded w-full text-white"
                                />
                            </div>
                        </div>

                        <div className="mt-6 flex justify-end space-x-3">
                            <button
                                type="button"
                                onClick={() => setShowSessionModal(false)}
                                className="px-4 py-2 border border-gray-500 rounded text-gray-300 hover:bg-gray-700"
                            >
                                Cancel
                            </button>
                            <button
                                type="submit"
                                className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
                                disabled={isSubmitting}
                            >
                                {isSubmitting ? 'Saving...' : (currentSession ? 'Update' : 'Create')}
                            </button>
                        </div>
                    </form>
                </div>
            </Modal>
        </div>
    );
}