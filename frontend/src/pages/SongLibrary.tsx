import { useState, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Search,
  Grid,
  List,
  RefreshCw,
  Heart,
  FileText,
  Subtitles,
  Music,
} from 'lucide-react';
import { useSongs, useScanSongs } from '../hooks/useSongs';
import StarRating from '../components/common/StarRating';
import LoadingSpinner from '../components/common/LoadingSpinner';
import EmptyState from '../components/common/EmptyState';
import type { Song } from '../types';

type SortKey = 'title' | 'artist' | 'createdAt' | 'lastWatched';
type ViewMode = 'grid' | 'list';

export default function SongLibrary() {
  const navigate = useNavigate();
  const { data: songs = [], isLoading } = useSongs();
  const scanMutation = useScanSongs();

  const [search, setSearch] = useState('');
  const [levelFilter, setLevelFilter] = useState<number | null>(null);
  const [favoritesOnly, setFavoritesOnly] = useState(false);
  const [hasPdfFilter, setHasPdfFilter] = useState(false);
  const [hasSubtitlesFilter, setHasSubtitlesFilter] = useState(false);
  const [sortKey, setSortKey] = useState<SortKey>('title');
  const [viewMode, setViewMode] = useState<ViewMode>('grid');

  const filtered = useMemo(() => {
    let result: Song[] = songs;

    if (search.trim()) {
      const q = search.toLowerCase();
      result = result.filter(
        (s) =>
          s.title.toLowerCase().includes(q) ||
          (s.artist ?? '').toLowerCase().includes(q)
      );
    }

    if (levelFilter !== null) {
      result = result.filter((s) => s.preference?.level === levelFilter);
    }

    if (favoritesOnly) {
      result = result.filter((s) => s.preference?.favorite === true);
    }

    if (hasPdfFilter) {
      result = result.filter((s) => s.hasPdf);
    }

    if (hasSubtitlesFilter) {
      result = result.filter((s) => s.hasSrt);
    }

    result = [...result].sort((a, b) => {
      if (sortKey === 'title') return a.title.localeCompare(b.title);
      if (sortKey === 'artist')
        return (a.artist ?? '').localeCompare(b.artist ?? '');
      if (sortKey === 'createdAt')
        return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
      if (sortKey === 'lastWatched') {
        const aTime = a.preference?.lastWatched
          ? new Date(a.preference.lastWatched).getTime()
          : 0;
        const bTime = b.preference?.lastWatched
          ? new Date(b.preference.lastWatched).getTime()
          : 0;
        return bTime - aTime;
      }
      return 0;
    });

    return result;
  }, [songs, search, levelFilter, favoritesOnly, hasPdfFilter, hasSubtitlesFilter, sortKey]);

  const chipBase =
    'px-3 py-1 rounded-full text-sm font-medium cursor-pointer transition-colors border';
  const chipActive =
    'bg-accent text-white border-accent';
  const chipInactive =
    'bg-white dark:bg-dark-card text-gray-600 dark:text-dark-muted border-gray-300 dark:border-dark-border hover:border-accent';

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900 dark:text-dark-text">
          Guitar Library
        </h1>
        <button
          onClick={() => scanMutation.mutate()}
          disabled={scanMutation.isPending}
          className="flex items-center gap-2 px-4 py-2 bg-accent text-white rounded-lg hover:bg-accent/90 disabled:opacity-50 transition-colors text-sm font-medium"
        >
          <RefreshCw
            className={`w-4 h-4 ${scanMutation.isPending ? 'animate-spin' : ''}`}
          />
          {scanMutation.isPending ? 'Scanning…' : 'Scan'}
        </button>
      </div>

      {/* Search */}
      <div className="relative">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
        <input
          type="text"
          placeholder="Search songs or artists…"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="w-full pl-10 pr-4 py-2.5 rounded-lg border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-card text-gray-900 dark:text-dark-text placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-accent/50"
        />
      </div>

      {/* Filters + Sort + View Toggle */}
      <div className="flex flex-wrap items-center gap-2">
        {/* Level chips */}
        <span className="text-sm text-gray-500 dark:text-dark-muted mr-1">Level:</span>
        {[1, 2, 3, 4, 5].map((lvl) => (
          <button
            key={lvl}
            onClick={() => setLevelFilter(levelFilter === lvl ? null : lvl)}
            className={`${chipBase} ${levelFilter === lvl ? chipActive : chipInactive}`}
          >
            {lvl}
          </button>
        ))}

        <div className="w-px h-5 bg-gray-300 dark:bg-dark-border mx-1" />

        {/* Favorites */}
        <button
          onClick={() => setFavoritesOnly(!favoritesOnly)}
          className={`${chipBase} flex items-center gap-1 ${favoritesOnly ? chipActive : chipInactive}`}
        >
          <Heart className="w-3.5 h-3.5" />
          Favorites
        </button>

        {/* Has PDF */}
        <button
          onClick={() => setHasPdfFilter(!hasPdfFilter)}
          className={`${chipBase} flex items-center gap-1 ${hasPdfFilter ? chipActive : chipInactive}`}
        >
          <FileText className="w-3.5 h-3.5" />
          PDF
        </button>

        {/* Has Subtitles */}
        <button
          onClick={() => setHasSubtitlesFilter(!hasSubtitlesFilter)}
          className={`${chipBase} flex items-center gap-1 ${hasSubtitlesFilter ? chipActive : chipInactive}`}
        >
          <Subtitles className="w-3.5 h-3.5" />
          Subtitles
        </button>

        <div className="flex-1" />

        {/* Sort */}
        <select
          value={sortKey}
          onChange={(e) => setSortKey(e.target.value as SortKey)}
          className="text-sm border border-gray-300 dark:border-dark-border rounded-lg px-3 py-2 bg-white dark:bg-dark-card text-gray-700 dark:text-dark-text focus:outline-none focus:ring-2 focus:ring-accent/50"
        >
          <option value="title">Sort: Title</option>
          <option value="artist">Sort: Artist</option>
          <option value="createdAt">Sort: Date Added</option>
          <option value="lastWatched">Sort: Last Watched</option>
        </select>

        {/* View toggle */}
        <div className="flex border border-gray-300 dark:border-dark-border rounded-lg overflow-hidden">
          <button
            onClick={() => setViewMode('grid')}
            className={`p-2 transition-colors ${
              viewMode === 'grid'
                ? 'bg-accent text-white'
                : 'bg-white dark:bg-dark-card text-gray-500 dark:text-dark-muted hover:bg-gray-50 dark:hover:bg-dark-border'
            }`}
          >
            <Grid className="w-4 h-4" />
          </button>
          <button
            onClick={() => setViewMode('list')}
            className={`p-2 transition-colors ${
              viewMode === 'list'
                ? 'bg-accent text-white'
                : 'bg-white dark:bg-dark-card text-gray-500 dark:text-dark-muted hover:bg-gray-50 dark:hover:bg-dark-border'
            }`}
          >
            <List className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Content */}
      {isLoading ? (
        <div className="flex justify-center py-16">
          <LoadingSpinner />
        </div>
      ) : filtered.length === 0 ? (
        <EmptyState
          icon={Music}
          title="No songs found"
          description={
            search || levelFilter || favoritesOnly || hasPdfFilter || hasSubtitlesFilter
              ? 'Try adjusting your filters or search query.'
              : 'Scan your tutorial directory to discover songs.'
          }
          action={
            !search && !levelFilter && !favoritesOnly && !hasPdfFilter && !hasSubtitlesFilter ? (
              <button
                onClick={() => scanMutation.mutate()}
                disabled={scanMutation.isPending}
                className="flex items-center gap-2 px-4 py-2 bg-accent text-white rounded-lg hover:bg-accent/90 disabled:opacity-50 transition-colors text-sm font-medium"
              >
                <RefreshCw className="w-4 h-4" />
                Scan Directory
              </button>
            ) : undefined
          }
        />
      ) : viewMode === 'grid' ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {filtered.map((song) => (
            <SongCard key={song.slug} song={song} onClick={() => navigate(`/songs/${song.slug}`)} />
          ))}
        </div>
      ) : (
        <div className="space-y-2">
          {filtered.map((song) => (
            <SongListRow key={song.slug} song={song} onClick={() => navigate(`/songs/${song.slug}`)} />
          ))}
        </div>
      )}
    </div>
  );
}

function SongCard({ song, onClick }: { song: Song; onClick: () => void }) {
  return (
    <div
      onClick={onClick}
      className="bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-xl p-4 cursor-pointer hover:shadow-md hover:border-accent/50 transition-all group"
    >
      <div className="flex items-start justify-between gap-2 mb-2">
        <div className="flex-1 min-w-0">
          <h3 className="font-semibold text-gray-900 dark:text-dark-text truncate group-hover:text-accent transition-colors">
            {song.preference?.customTitle ?? song.title}
          </h3>
          {song.artist && (
            <p className="text-sm text-gray-500 dark:text-dark-muted truncate">
              {song.artist}
            </p>
          )}
        </div>
        {song.preference?.favorite && (
          <Heart className="w-4 h-4 text-red-500 fill-red-500 flex-shrink-0 mt-0.5" />
        )}
      </div>

      <div className="flex items-center justify-between mt-3">
        <StarRating rating={song.preference?.level ?? 0} size="sm" />
        <div className="flex items-center gap-1.5">
          {song.hasPdf && (
            <span className="flex items-center gap-1 text-xs bg-blue-50 dark:bg-blue-900/20 text-blue-600 dark:text-blue-400 px-2 py-0.5 rounded-full">
              <FileText className="w-3 h-3" />
              PDF
            </span>
          )}
          {song.hasSrt && (
            <span className="flex items-center gap-1 text-xs bg-purple-50 dark:bg-purple-900/20 text-purple-600 dark:text-purple-400 px-2 py-0.5 rounded-full">
              <Subtitles className="w-3 h-3" />
              SRT
            </span>
          )}
        </div>
      </div>
    </div>
  );
}

function SongListRow({ song, onClick }: { song: Song; onClick: () => void }) {
  return (
    <div
      onClick={onClick}
      className="flex items-center gap-4 bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-lg px-4 py-3 cursor-pointer hover:shadow-sm hover:border-accent/50 transition-all group"
    >
      <div className="flex-1 min-w-0">
        <span className="font-medium text-gray-900 dark:text-dark-text group-hover:text-accent transition-colors">
          {song.preference?.customTitle ?? song.title}
        </span>
        {song.artist && (
          <span className="ml-2 text-sm text-gray-500 dark:text-dark-muted">
            {song.artist}
          </span>
        )}
      </div>

      <div className="flex items-center gap-3 flex-shrink-0">
        <StarRating rating={song.preference?.level ?? 0} size="sm" />
        {song.preference?.favorite && (
          <Heart className="w-4 h-4 text-red-500 fill-red-500" />
        )}
        {song.hasPdf && <FileText className="w-4 h-4 text-blue-500" />}
        {song.hasSrt && <Subtitles className="w-4 h-4 text-purple-500" />}
      </div>
    </div>
  );
}
