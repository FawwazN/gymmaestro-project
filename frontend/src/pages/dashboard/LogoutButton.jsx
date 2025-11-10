import { useDispatch } from 'react-redux';
import { setLogout } from '../../redux/slices/authSlice';
import { useNavigate } from 'react-router-dom';
import { ArrowRightOnRectangleIcon } from '@heroicons/react/24/outline';

const LogoutButton = () => {
    const dispatch = useDispatch();
    const navigate = useNavigate();

    const handleLogout = () => {
        dispatch(setLogout());
        navigate('/', { replace: true });
    };

    return (
        <button
            onClick={handleLogout}
            className="flex items-center px-4 py-2 text-sm bg-gray-100 text-red-600 hover:bg-red-200 rounded-md cursor-pointer"
        >
            <ArrowRightOnRectangleIcon className="h-5 w-5 mr-2" />
            Logout
        </button>
    );
}
export default LogoutButton;