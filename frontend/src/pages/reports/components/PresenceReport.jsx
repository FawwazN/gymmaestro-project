import { useSelector } from 'react-redux';
import DownloadReports from './DownloadPdfButton';

const PresenceReport = () => {
    const { presences } = useSelector((state) => state.reports);

    return (
        <div>
            <div className="flex justify-between items-center mb-2">
                <h2 className="text-xl font-semibold text-white">Presence Report</h2>
                <div className="ml-auto">
                    <DownloadReports type="presence" />
                </div>
            </div>
            <table className="w-full table-auto border">
                <thead className="bg-gray-800">
                    <tr>
                        <th className="border px-2 py-1">Member</th>
                        <th className="border px-2 py-1">Date</th>
                    </tr>
                </thead>
                <tbody>
                    {presences.map((p, i) => (
                        <tr key={i}>
                            <td className="border px-2 py-1">{p.name}</td>
                            <td className="border px-2 py-1">{new Date(p.presenceDate).toLocaleString()}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
};

export default PresenceReport;
