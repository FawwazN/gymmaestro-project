import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { loginUser, checkTokenValidity } from '../../redux/slices/authSlice';
import LoginForm from './LoginForm';
import { Link, useNavigate } from 'react-router-dom';

export default function LoginPage() {
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const { isLoggedIn, error, loading } = useSelector((state) => state.auth);

    useEffect(() => {
        dispatch(checkTokenValidity());
    }, [dispatch]);

    const handleLogin = (email, password) => {
        dispatch(loginUser({ email, password }));
    };

    useEffect(() => {
        if (isLoggedIn) {
            navigate('/dashboard');
        }
    }, [isLoggedIn, navigate]);

    return (
        <div
            className="bg-gray-800 text-gray-900 min-h-screen flex items-center justify-center transition-all duration-300"
        >
            <div
                className="bg-gray-100 p-8 rounded shadow-md w-full max-w-sm"
            >
                <LoginForm onLogin={handleLogin} error={error} loading={loading} />
                <div className="text-center mt-6">
                    <Link to="/" className="text-blue-500 hover:underline">
                        &larr; Back to Homepage
                    </Link>
                </div>
            </div>
        </div>
    );
}