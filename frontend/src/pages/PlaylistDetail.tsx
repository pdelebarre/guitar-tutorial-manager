import { useState, useMemo } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import {
  GripVertical,
  X,
  Plus,
  Search,
  AlertCircle,
  Music,
} from 'lucide-react';
import {
  usePlaylist,
  useAddPlaylistItem,
  useRemovePlaylistItem,
  useSongs,
} from '../hooks/useSongs';
import Breadcrumbs from '../components/common/Breadcrumbs';
import LoadingSpinner from '../components/common/LoadingSpinner';
import EmptyState from '../components/common/EmptyState';
import type { PlaylistItem } from '../types';

export default function PlaylistDetail() {
  const { id: idParam = '' } = useParams<{ id: string }>();
  const id = parseInt(idParam, 10);
  const navigate = useNavigate();

  const { data: playlist, isLoading } = usePlaylist(id);
  const addItem = useAddPlaylistItem(id);
  const removeItem = useRemovePlaylistItem(id);

  const [showAddModal, setShowAddModal] = useState(false);

  if (isLoading) {
    return (
      <div className="flex justify-center py-16">
        <LoadingSpinner />
      </div>
    );
  }

  if (!playlist) {
    return (
      <div className="flex flex-col items-center justify-center py-16 gap-4">
        <AlertCircle className="w-12 h-12 text-red-400" />
        <p className="text-gray-600 dark:text-dark-muted">Playlist not found.</p>
        <Link to="/playlists" className="text-accent hover:underline text-sm">
          Back to playlists
        </Link>
      </div>
    );
  }

  const sortedItems = [...playlist.items].sort((a, b) => a.position - b.position);

  return (
    <div className="space-y-6">
      <Breadcrumbs
        items={[
          { label: 'Playlists', to: '/playlists' },
          { label: playlist.name },
        ]}
      />

      {/* Header */}
      <div className="flex items-start justify-between gap-4">
        <div className="flex-1 min-w-0">
          <h1 className="text-2xl font-bold text-gray-900 dark:text-dark-text truncate">
            {playlist.name}
          </h1>
          {playlist.description && (
            <p className="mt-1 text-gray-500 dark:text-dark-muted text-sm">
              {playlist.description}
            </p>
          )}
          <p className="mt-1 text-xs text-gray-400 dark:text-dark-muted">
            {playlist.items.length} song{playlist.items.length !== 1 ? 's' : ''}
          </p>
        </div>
        <button
          onClick={() => setShowAddModal(true)}
          className="flex items-center gap-2 px-4 py-2 bg-accent text-white rounded-lg hover:bg-accent/90 transition-colors text-sm font-medium flex-shrink-0"
        >
          <Plus className="w-4 h-4" />
          Add Song
        </button>
      </div>

      {/* Songs list */}
      {sortedItems.length === 0 ? (
        <EmptyState
          icon={Music}
          title="No songs in this playlist"
          description="Add songs from your library to get started."
          action={
            <button
              onClick={() => setShowAddModal(true)}
              className="flex items-center gap-2 px-4 py-2 bg-accent text-white rounded-lg hover:bg-accent/90 transition-colors text-sm font-medium"
            >
              <Plus className="w-4 h-4" />
              Add Song
            </button>
          }
        />
      ) : (
        <div className="space-y-2">
          {sortedItems.map((item, index) => (
            <PlaylistItemRow
              key={item.id}
              item={item}
              position={index + 1}
              onRemove={() => removeItem.mutate(item.id)}
              onNavigate={() => navigate(`/songs/${item.songSlug}`)}
            />
          ))}
        </div>
      )}

      {/* Add Song Modal */}
      {showAddModal && (
        <AddSongModal
          playlistItemSlugs={playlist.items.map((i) => i.songSlug)}
          onAdd={(slug) =>
            addItem.mutate(slug, { onSuccess: () => setShowAddModal(false) })
          }
          onClose={() => setShowAddModal(false)}
          isPending={addItem.isPending}
        />
      )}
    </div>
  );
}

// ── Playlist Item Row ─────────────────────────────────────────────────────────

function PlaylistItemRow({
  item,
  position,
  onRemove,
  onNavigate,
}: {
  item: PlaylistItem;
  position: number;
  onRemove: () => void;
  onNavigate: () => void;
}) {
  return (
    <div className="flex items-center gap-3 bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-lg px-3 py-3 group hover:border-accent/50 transition-colors">
      {/* Drag handle (visual only) */}
      <GripVertical className="w-4 h-4 text-gray-300 dark:text-dark-border flex-shrink-0 cursor-grab" />

      {/* Position number */}
      <span className="w-6 text-center text-sm text-gray-400 dark:text-dark-muted flex-shrink-0">
        {position}
      </span>

      {/* Song info – clickable */}
      <button
        onClick={onNavigate}
        className="flex-1 min-w-0 text-left"
      >
        <span className="font-medium text-gray-900 dark:text-dark-text group-hover:text-accent transition-colors truncate block">
          {item.songTitle}
        </span>
        <span className="text-xs text-gray-400 dark:text-dark-muted">
          {item.songSlug}
        </span>
      </button>

      {/* Remove button */}
      <button
        onClick={(e) => {
          e.stopPropagation();
          onRemove();
        }}
        className="p-1.5 rounded-lg text-gray-400 hover:text-red-500 hover:bg-red-50 dark:hover:bg-red-900/20 transition-colors opacity-0 group-hover:opacity-100"
      >
        <X className="w-4 h-4" />
      </button>
    </div>
  );
}

// ── Add Song Modal ────────────────────────────────────────────────────────────

function AddSongModal({
  playlistItemSlugs,
  onAdd,
  onClose,
  isPending,
}: {
  playlistItemSlugs: string[];
  onAdd: (slug: string) => void;
  onClose: () => void;
  isPending: boolean;
}) {
  const { data: songs = [], isLoading } = useSongs();
  const [search, setSearch] = useState('');

  const available = useMemo(() => {
    const q = search.toLowerCase();
    return songs.filter((s) => {
      const notInPlaylist = !playlistItemSlugs.includes(s.slug);
      const matchesSearch =
        !q ||
        s.title.toLowerCase().includes(q) ||
        (s.artist ?? '').toLowerCase().includes(q);
      return notInPlaylist && matchesSearch;
    });
  }, [songs, playlistItemSlugs, search]);

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50">
      <div className="w-full max-w-lg bg-white dark:bg-dark-card rounded-xl shadow-xl flex flex-col max-h-[80vh]">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-gray-200 dark:border-dark-border">
          <h2 className="text-lg font-semibold text-gray-900 dark:text-dark-text">
            Add Song
          </h2>
          <button
            onClick={onClose}
            className="p-1.5 rounded-lg text-gray-400 hover:text-gray-600 dark:hover:text-dark-text hover:bg-gray-100 dark:hover:bg-dark-border transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Search */}
        <div className="px-6 py-3 border-b border-gray-200 dark:border-dark-border">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
            <input
              type="text"
              placeholder="Search songs…"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              autoFocus
              className="w-full pl-9 pr-4 py-2 text-sm border border-gray-300 dark:border-dark-border rounded-lg bg-white dark:bg-dark-bg text-gray-900 dark:text-dark-text placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-accent/50"
            />
          </div>
        </div>

        {/* Song list */}
        <div className="flex-1 overflow-y-auto px-6 py-3">
          {isLoading ? (
            <div className="flex justify-center py-8">
              <LoadingSpinner />
            </div>
          ) : available.length === 0 ? (
            <p className="text-center text-sm text-gray-500 dark:text-dark-muted py-8">
              {search ? 'No matching songs found.' : 'All songs are already in this playlist.'}
            </p>
          ) : (
            <ul className="space-y-1">
              {available.map((song) => (
                <li key={song.slug}>
                  <button
                    onClick={() => onAdd(song.slug)}
                    disabled={isPending}
                    className="w-full flex items-center gap-3 px-3 py-2.5 rounded-lg text-left hover:bg-accent/5 dark:hover:bg-accent/10 disabled:opacity-50 transition-colors group"
                  >
                    <div className="w-8 h-8 rounded-lg bg-gray-100 dark:bg-dark-border flex items-center justify-center flex-shrink-0">
                      <Music className="w-4 h-4 text-gray-500 dark:text-dark-muted" />
                    </div>
                    <div className="flex-1 min-w-0">
                      <p className="text-sm font-medium text-gray-900 dark:text-dark-text truncate group-hover:text-accent transition-colors">
                        {song.preference?.customTitle ?? song.title}
                      </p>
                      {song.artist && (
                        <p className="text-xs text-gray-500 dark:text-dark-muted truncate">
                          {song.artist}
                        </p>
                      )}
                    </div>
                    <Plus className="w-4 h-4 text-accent opacity-0 group-hover:opacity-100 transition-opacity flex-shrink-0" />
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>

        {/* Footer */}
        <div className="px-6 py-4 border-t border-gray-200 dark:border-dark-border flex justify-end">
          <button
            onClick={onClose}
            className="px-4 py-2 text-sm font-medium text-gray-700 dark:text-dark-text border border-gray-300 dark:border-dark-border rounded-lg hover:bg-gray-50 dark:hover:bg-dark-border transition-colors"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  );
}
