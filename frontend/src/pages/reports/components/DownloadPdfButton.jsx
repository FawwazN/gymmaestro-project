import { useDispatch, useSelector } from "react-redux";
import { ArrowDownTrayIcon, CheckCircleIcon, DocumentTextIcon, ExclamationCircleIcon } from '@heroicons/react/24/outline';
import { downloadPresencePdf, downloadSchedulePdf, downloadFinancePdf } from "../../../redux/slices/reportSlice";

const DownloadButton = ({ reportType, label, downloadAction }) => {
    const dispatch = useDispatch();
    const { downloadingPdf, currentDownloadType, error } = useSelector((state) => state.reports);

    const handleDownload = () => {
        dispatch(downloadAction());
    };

    const getButtonStatus = () => {
        if (downloadingPdf && currentDownloadType === reportType) {
            return "loading";
        } else if (!downloadingPdf && currentDownloadType === reportType && !error) {
            return "success";
        } else if (!downloadingPdf && currentDownloadType === reportType && error) {
            return "error";
        }
        return "idle";
    };

    const currentStatus = getButtonStatus();

    return (
        <div className="flex items-center gap-4">
            <button
                onClick={handleDownload}
                disabled={downloadingPdf}
                className={`flex items-center justify-center gap-2 px-4 py-2 rounded font-medium transition-all
                    ${currentStatus === "loading" ? "bg-gray-300 text-gray-600 cursor-not-allowed" :
                        currentStatus === "success" ? "bg-green-500 text-white" :
                            currentStatus === "error" ? "bg-red-500 text-white" :
                                "bg-blue-600 hover:bg-blue-700 text-white"}`}
            >
                {currentStatus === "loading" ? (
                    <>
                        <div className="animate-spin w-5 h-5 border-2 border-white border-t-transparent rounded-full" />
                        <span>Loading...</span>
                    </>
                ) : currentStatus === "success" ? (
                    <>
                        <CheckCircleIcon className="w-5 h-5" />
                        <span>Downloaded</span>
                    </>
                ) : currentStatus === "error" ? (
                    <>
                        <ExclamationCircleIcon className="w-5 h-5" />
                        <span>Error</span>
                    </>
                ) : (
                    <>
                        <ArrowDownTrayIcon className="w-5 h-5" />
                        <span>{label}</span>
                    </>
                )}
            </button>
        </div>
    );
};

export const ScheduleDownload = () => {
    return (
        <DownloadButton
            reportType="schedule"
            label="Schedule Report"
            downloadAction={downloadSchedulePdf}
        />
    );
};

export const PresenceDownload = () => {
    return (
        <DownloadButton
            reportType="presence"
            label="Presence Report"
            downloadAction={downloadPresencePdf}
        />
    );
};

export const FinanceDownload = () => {
    return (
        <DownloadButton
            reportType="finance"
            label="Finance Report"
            downloadAction={downloadFinancePdf}
        />
    );
};

export default function DownloadReports({ type }) {
    return (
        <div className="p-6 max-w-md mx-auto">
            <div className="flex flex-col gap-4">
                {(type === 'schedule' || !type) && <ScheduleDownload />}
                {(type === 'presence' || !type) && <PresenceDownload />}
                {(type === 'finance' || !type) && <FinanceDownload />}
            </div>
        </div>
    );
}