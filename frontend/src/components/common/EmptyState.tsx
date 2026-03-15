import { LucideIcon } from 'lucide-react';

interface Props {
  icon: LucideIcon;
  title: string;
  description: string;
  action?: React.ReactNode;
}

export default function EmptyState({ icon: Icon, title, description, action }: Props) {
  return (
    <div className="flex flex-col items-center justify-center py-16 text-center">
      <Icon className="w-16 h-16 text-gray-300 dark:text-dark-border mb-4" />
      <h3 className="text-lg font-semibold text-gray-700 dark:text-dark-text mb-2">{title}</h3>
      <p className="text-gray-500 dark:text-dark-muted mb-4 max-w-md">{description}</p>
      {action}
    </div>
  );
}
