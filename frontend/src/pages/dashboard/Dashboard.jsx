import { useSelector } from 'react-redux';
import LogoutButton from './LogoutButton';

const Dashboard = () => {
    const { role } = useSelector((state) => state.auth);

    const roleMessages = {
        ADMIN: 'Welcome, Admin!',
        CASHIER: 'Welcome, Cashier!',
    };

    return (
        <div className="min-h-screen flex flex-col items-center justify-center">
            <div className="p-8 w-full max-w-md text-center">
                <h1 className="text-3xl font-extrabold text-white mb-4">
                    {roleMessages[role] || 'Welcome to the Dashboard!'}
                </h1>
                <p className="text-gray-200 mb-6">
                    Manage your tasks efficiently and stay productive.
                </p>
                <div className="flex justify-center">
                    <LogoutButton />
                </div>
            </div>
        </div>
    );
};

export default Dashboard;
