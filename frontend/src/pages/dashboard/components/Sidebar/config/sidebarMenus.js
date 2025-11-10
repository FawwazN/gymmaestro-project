import {
    HomeIcon,
    UserGroupIcon,
    ChartBarIcon,
    CurrencyDollarIcon,
    CalendarIcon,
    TagIcon,
    BookmarkIcon,
    BookOpenIcon
  } from '@heroicons/react/24/outline';
  
  export const sidebarMenus = {
    ADMIN: [
      { name: 'Dashboard', path: '/dashboard', icon: HomeIcon },
      { name: 'User Management', path: '/dashboard/user', icon: UserGroupIcon },
      { name: 'Member Schedule', path: '/dashboard/schedule', icon: CalendarIcon },
      { name: 'Reservation', path: '/dashboard/reservation', icon: BookmarkIcon },
      { name: 'Create Reservation', path: '/dashboard/create-reservation', icon: BookOpenIcon },
      { name: 'Promo', path: '/dashboard/promo', icon: TagIcon },
      { name: 'Transactions', path: '/dashboard/transactions', icon: CurrencyDollarIcon },
      { name: 'Reports', path: '/dashboard/reports', icon: ChartBarIcon },
    ],
    CASHIER: [
      { name: 'Dashboard', path: '/dashboard', icon: HomeIcon },
      { name: 'Member Schedule', path: '/dashboard/schedule', icon: CalendarIcon },
      { name: 'Reservation', path: '/dashboard/reservation', icon: BookmarkIcon },
      { name: 'Create Reservation', path: '/dashboard/create-reservation', icon: BookOpenIcon },
      { name: 'Transactions', path: '/dashboard/transactions', icon: CurrencyDollarIcon },
      { name: 'Reports', path: '/dashboard/reports', icon: ChartBarIcon },
    ],
  };
  