import React from 'react';
import { Link } from 'react-router-dom';
import logo from '../../assets/gymmaestro.png';

const Homepage = () => {
    const gradientBackground = `linear-gradient(to right, ${"#282c2d"}, ${"#ff9500"}, ${"#eabe09"})`;

    return (
        <div
            className="h-screen flex items-center justify-center text-white"
            style={{ background: gradientBackground }}
        >
            <div className="text-center max-w-lg">
                <div>
                    <img src={logo} alt="logo" />
                </div>
                <p className="text-lg mb-8">Your journey to a healthier, stronger you starts here.</p>
                <div className="space-x-4">
                    <Link
                        to="/login"
                        className="px-6 py-3 bg-yellow-500 text-gray-800 rounded-lg text-xl hover:bg-yellow-400 transition"
                    >
                        Login
                    </Link>
                    <Link
                        to="/qr-code"
                        className="px-6 py-3 bg-transparent border-2 border-white text-white rounded-lg text-xl hover:bg-white hover:text-gray-800 transition"
                    >
                        QR Code Presence
                    </Link>
                </div>
            </div>
        </div>
    );
};

export default Homepage;
