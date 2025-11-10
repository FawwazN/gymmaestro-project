import { useSelector } from 'react-redux';
import DownloadReports from './DownloadPdfButton';


const FinanceReport = () => {
    const { finances } = useSelector((state) => state.reports);

    const formatToRupiah = (amount) => {
        return new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR' }).format(amount);
    };

    return (
        <div>
            <div className="flex justify-between items-center mb-2">
                <h2 className="text-xl font-semibold text-white">Finance Report</h2>
                <div className="ml-auto">
                    <DownloadReports type="finance" />
                </div>
            </div>
            <table className="w-full table-auto border border-white text-white">
                <thead className="bg-gray-800">
                    <tr>
                        <th className="border px-2 py-1">ID</th>
                        <th className="border px-2 py-1">Member</th>
                        <th className="border px-2 py-1">Type</th>
                        <th className="border px-2 py-1">Original</th>
                        <th className="border px-2 py-1">Discount (%)</th>
                        <th className="border px-2 py-1">Final</th>
                        <th className="border px-2 py-1">Payment</th>
                        <th className="border px-2 py-1">Date</th>
                    </tr>
                </thead>
                <tbody>
                    {finances.map((f) => (
                        <tr key={f.transactionId}>
                            <td className="border px-2 py-1">{f.transactionId}</td>
                            <td className="border px-2 py-1">{f.memberName}</td>
                            <td className="border px-2 py-1">{f.transactionType}</td>
                            <td className="border px-2 py-1">{formatToRupiah(f.originalAmount)}</td>
                            <td className="border px-2 py-1">{f.discountAmount || '-'}</td>
                            <td className="border px-2 py-1">{formatToRupiah(f.finalAmount)}</td>
                            <td className="border px-2 py-1">{f.paymentMethod}</td>
                            <td className="border px-2 py-1">{new Date(f.date).toLocaleString()}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
};

export default FinanceReport;
