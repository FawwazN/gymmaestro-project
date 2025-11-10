import { useSelector } from 'react-redux';
import DownloadReports from './DownloadPdfButton';

const ScheduleReport = () => {
    const { schedules } = useSelector((state) => state.reports);

    return (
        <div>
            <div className="flex justify-between items-center mb-2">
                <h2 className="text-xl font-semibold text-white">Schedule Report</h2>
                <div className="ml-auto">
                    <DownloadReports type="schedule" />
                </div>
            </div>
            <table className="w-full table-auto border">
                <thead className="bg-gray-800">
                    <tr>
                        <th className="border px-2 py-1">Member</th>
                        <th className="border px-2 py-1">Trainer</th>
                        <th className="border px-2 py-1">Session</th>
                        <th className="border px-2 py-1">Day</th>
                        <th className="border px-2 py-1">Start</th>
                        <th className="border px-2 py-1">End</th>
                        <th className="border px-2 py-1">Status</th>
                    </tr>
                </thead>
                <tbody>
                    {schedules.map((s) => (
                        <tr key={s.id}>
                            <td className="border px-2 py-1">{s.member_name}</td>
                            <td className="border px-2 py-1">{s.trainer_name}</td>
                            <td className="border px-2 py-1">{s.id_session}</td>
                            <td className="border px-2 py-1">{s.day}</td>
                            <td className="border px-2 py-1">{s.startTime}</td>
                            <td className="border px-2 py-1">{s.endTime}</td>
                            <td className="border px-2 py-1">{s.status}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
};

export default ScheduleReport;
