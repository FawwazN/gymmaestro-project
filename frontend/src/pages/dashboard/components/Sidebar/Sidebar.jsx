import { NavLink } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { sidebarMenus } from './config/sidebarMenus';

const Sidebar = () => {
    const { role } = useSelector((state) => state.auth);
    const menus = sidebarMenus[role] || [];

    return (
        <aside className="w-64 bg-gray-800 text-white p-4 min-h-screen">
            <h2 className="text-xl font-semibold mb-6">Backoffice</h2>
            <ul className="space-y-2">
                {menus.map(({ name, path, icon: Icon }) => (
                    <li key={path}>
                        <NavLink
                            to={path}
                            className={({ isActive }) =>
                                `flex items-center space-x-3 px-3 py-2 rounded-md transition-all duration-200 hover:bg-gray-700 ${isActive ? 'bg-gray-700' : ''
                                }`
                            }
                        >
                            {Icon && <Icon className="h-5 w-5" />}
                            <span>{name}</span>
                        </NavLink>
                    </li>
                ))}
            </ul>
        </aside>
    );
};

export default Sidebar;
