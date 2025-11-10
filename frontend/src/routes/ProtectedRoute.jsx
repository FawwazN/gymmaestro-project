import { Navigate } from 'react-router-dom';
import { useSelector, useDispatch } from 'react-redux';
import { useEffect } from 'react';
import { checkTokenValidity } from '../redux/slices/authSlice';

export default function ProtectedRoute({ children, role }) {
    const dispatch = useDispatch();
    const { isLoggedIn, role: userRole } = useSelector((state) => state.auth);

    useEffect(() => {
        dispatch(checkTokenValidity());
    }, [dispatch]);

    if (!isLoggedIn) return <Navigate to="/login" />;

    if (role && userRole !== role) {
        return <Navigate to="/dashboard" />;
    }

    return children;
}