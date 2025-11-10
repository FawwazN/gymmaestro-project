import { useLocation } from 'react-router-dom';

export default function DynamicPlaceholder() {
  const location = useLocation();
  const pathSegments = location.pathname.split('/').filter(Boolean);
  const currentPage = pathSegments[pathSegments.length - 1] || 'dashboard';

  const pageTitle = currentPage
    .split('-')
    .map((word) => word[0].toUpperCase() + word.slice(1))
    .join(' ');

  return (
    <div className="text-center mt-20">
      <h1 className="text-3xl font-bold">📄 You are on: {pageTitle}</h1>
    </div>
  );
}
