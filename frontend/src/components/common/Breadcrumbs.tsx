import { Link } from 'react-router-dom';
import { ChevronRight } from 'lucide-react';

interface BreadcrumbItem {
  label: string;
  to?: string;
}

interface Props {
  items: BreadcrumbItem[];
}

export default function Breadcrumbs({ items }: Props) {
  return (
    <nav className="flex items-center gap-2 text-sm text-gray-500 dark:text-dark-muted mb-4">
      {items.map((item, i) => (
        <span key={i} className="flex items-center gap-2">
          {i > 0 && <ChevronRight className="w-4 h-4" />}
          {item.to ? (
            <Link to={item.to} className="hover:text-accent transition-colors">
              {item.label}
            </Link>
          ) : (
            <span className="text-gray-900 dark:text-dark-text">{item.label}</span>
          )}
        </span>
      ))}
    </nav>
  );
}
