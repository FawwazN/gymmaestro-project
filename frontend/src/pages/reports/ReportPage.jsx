import { useEffect, useState } from 'react';
import { useDispatch } from 'react-redux';
import { fetchReports } from '../../redux/slices/reportSlice';
import FinanceReport from './components/FinanceReport';
import PresenceReport from './components/PresenceReport';
import ScheduleReport from './components/ScheduleReport';

const ReportPage = () => {
    const dispatch = useDispatch();
    const [activeTab, setActiveTab] = useState("");

    useEffect(() => {
        dispatch(fetchReports());
    }, [dispatch]);

    const renderContent = () => {
        switch (activeTab) {
            case "schedule":
                return <ScheduleReport />;
            case "presence":
                return <PresenceReport />;
            case "finance":
                return <FinanceReport />;
            default:
                return null;
        }
    };

    return (
        <div className="p-4 space-y-6">
            <h1 className="text-2xl font-bold">Report Dashboard</h1>
            <div className="flex space-x-4">
                <button
                    onClick={() => setActiveTab("schedule")}
                    className={`px-4 py-2 rounded cursor-pointer ${activeTab === "schedule" ? "bg-blue-600 text-white" : "bg-gray-200 text-black"}`}
                >
                    Schedule Report
                </button>
                <button
                    onClick={() => setActiveTab("presence")}
                    className={`px-4 py-2 rounded cursor-pointer ${activeTab === "presence" ? "bg-blue-600 text-white" : "bg-gray-200 text-black"}`}
                >
                    Presence Report
                </button>
                <button
                    onClick={() => setActiveTab("finance")}
                    className={`px-4 py-2 rounded cursor-pointer ${activeTab === "finance" ? "bg-blue-600 text-white" : "bg-gray-200 text-black"}`}
                >
                    Finance Report
                </button>
            </div>

            <div>
                {renderContent()}
            </div>
        </div>
    );
};

export default ReportPage;
