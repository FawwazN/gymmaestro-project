import React from 'react';
import { QRCodeCanvas } from 'qrcode.react';
import { Link } from 'react-router';

const QRCodePage = () => {
    const qrData = JSON.stringify({ presence: true });
    const gradientBackground = `linear-gradient(to right, ${"#282c2d"}, ${"#ff9500"}, ${"#eabe09"})`;

    return (
        <div 
            className="flex flex-col items-center justify-center min-h-screen"
            style={{ background: gradientBackground }}
        >
            <div className="bg-white rounded-lg p-6 shadow-md text-center">
                <h2 className="text-2xl font-semibold mb-4 text-gray-800">Scan to Mark Presence</h2>
                <QRCodeCanvas value={qrData} size={256} className="mx-auto mb-4" />
                <p className="text-sm text-gray-600 mb-4">Presence QR Active</p>
                <Link to="/" className="text-blue-500 hover:underline">
                    &larr; Back to Homepage
                </Link>
            </div>
        </div>
    );
}

export default QRCodePage;
