import { Star } from 'lucide-react';

interface Props {
  rating: number;
  onChange?: (rating: number) => void;
  size?: number | 'sm' | 'md' | 'lg';
}

const SIZE_MAP: Record<string, number> = { sm: 14, md: 16, lg: 20 };

export default function StarRating({ rating, onChange, size = 16 }: Props) {
  const pixelSize = typeof size === 'string' ? SIZE_MAP[size] ?? 16 : size;
  return (
    <div className="flex items-center gap-0.5">
      {[1, 2, 3, 4, 5].map((star) => (
        <button
          key={star}
          type="button"
          onClick={() => onChange?.(star)}
          disabled={!onChange}
          className={`${onChange ? 'cursor-pointer hover:scale-110' : 'cursor-default'} transition-transform`}
        >
          <Star
            size={pixelSize}
            className={star <= rating ? 'fill-yellow-400 text-yellow-400' : 'text-gray-300 dark:text-dark-border'}
          />
        </button>
      ))}
    </div>
  );
}
