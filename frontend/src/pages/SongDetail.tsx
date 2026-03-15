import { useState, useRef, useCallback } from 'react';
import { useParams, Link } from 'react-router-dom';
import {
  MessageSquare,
  FileText,
  Info,
  Heart,
  Clock,
  Eye,
  Trash2,
  Send,
  AlertCircle,
} from 'lucide-react';
import {
  useSong,
  useComments,
  useAddComment,
  useDeleteComment,
  usePreference,
  useUpdatePreference,
} from '../hooks/useSongs';
import VideoPlayer from '../components/video/VideoPlayer';
import PdfViewer from '../components/pdf/PdfViewer';
import Breadcrumbs from '../components/common/Breadcrumbs';
import StarRating from '../components/common/StarRating';
import LoadingSpinner from '../components/common/LoadingSpinner';
import { songApi } from '../lib/api';
import { formatTime } from '../lib/srtParser';

type Tab = 'comments' | 'tablature' | 'info';

export default function SongDetail() {
  const { slug = '' } = useParams<{ slug: string }>();
  const { data: song, isLoading: songLoading } = useSong(slug);
  const { data: preference } = usePreference(slug);
  const updatePreference = useUpdatePreference(slug);

  const [activeTab, setActiveTab] = useState<Tab>('comments');
  const [currentTime, setCurrentTime] = useState(0);
  const seekRef = useRef<((t: number) => void) | null>(null);

  const handleTimeUpdate = useCallback((t: number) => {
    setCurrentTime(t);
  }, []);

  if (songLoading) {
    return (
      <div className="flex justify-center py-16">
        <LoadingSpinner />
      </div>
    );
  }

  if (!song) {
    return (
      <div className="flex flex-col items-center justify-center py-16 gap-4">
        <AlertCircle className="w-12 h-12 text-red-400" />
        <p className="text-gray-600 dark:text-dark-muted">Song not found.</p>
        <Link to="/" className="text-accent hover:underline text-sm">
          Back to library
        </Link>
      </div>
    );
  }

  const displayTitle = preference?.customTitle ?? song.title;

  const tabClass = (tab: Tab) =>
    `px-4 py-2.5 text-sm font-medium border-b-2 transition-colors ${
      activeTab === tab
        ? 'border-accent text-accent'
        : 'border-transparent text-gray-500 dark:text-dark-muted hover:text-gray-700 dark:hover:text-dark-text'
    }`;

  return (
    <div className="space-y-4">
      <Breadcrumbs
        items={[
          { label: 'Library', to: '/' },
          { label: displayTitle },
        ]}
      />

      {/* Video Player */}
      <div className="rounded-xl overflow-hidden bg-black">
        <VideoPlayer
          streamUrl={songApi.getStreamUrl(slug)}
          subtitleUrl={song.hasSrt ? songApi.getSubtitleUrl(slug) : undefined}
          onTimeUpdate={handleTimeUpdate}
        />
      </div>

      {/* Tab Navigation */}
      <div className="border-b border-gray-200 dark:border-dark-border">
        <nav className="flex gap-1">
          <button onClick={() => setActiveTab('comments')} className={tabClass('comments')}>
            <span className="flex items-center gap-1.5">
              <MessageSquare className="w-4 h-4" />
              Comments
            </span>
          </button>
          <button onClick={() => setActiveTab('tablature')} className={tabClass('tablature')}>
            <span className="flex items-center gap-1.5">
              <FileText className="w-4 h-4" />
              Tablature
            </span>
          </button>
          <button onClick={() => setActiveTab('info')} className={tabClass('info')}>
            <span className="flex items-center gap-1.5">
              <Info className="w-4 h-4" />
              Info
            </span>
          </button>
        </nav>
      </div>

      {/* Tab Content */}
      <div className="min-h-[300px]">
        {activeTab === 'comments' && (
          <CommentsTab slug={slug} currentTime={currentTime} seekTo={seekRef.current} />
        )}
        {activeTab === 'tablature' && (
          <TablatureTab slug={slug} hasPdf={song.hasPdf} />
        )}
        {activeTab === 'info' && (
          <InfoTab
            song={song}
            preference={preference ?? null}
            onUpdatePreference={(pref) => updatePreference.mutate(pref)}
          />
        )}
      </div>
    </div>
  );
}

// ── Comments Tab ──────────────────────────────────────────────────────────────

function CommentsTab({
  slug,
  currentTime,
  seekTo,
}: {
  slug: string;
  currentTime: number;
  seekTo: ((t: number) => void) | null;
}) {
  const { data: comments = [] } = useComments(slug);
  const addComment = useAddComment(slug);
  const deleteComment = useDeleteComment(slug);

  const [content, setContent] = useState('');
  const [timestampEnabled, setTimestampEnabled] = useState(false);
  const [customTimestamp, setCustomTimestamp] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!content.trim()) return;

    let timestampSeconds: number | undefined;
    if (timestampEnabled) {
      const parsed = parseFloat(customTimestamp);
      timestampSeconds = isNaN(parsed) ? Math.floor(currentTime) : parsed;
    }

    addComment.mutate(
      { content: content.trim(), timestampSeconds },
      {
        onSuccess: () => {
          setContent('');
          setCustomTimestamp('');
        },
      }
    );
  };

  return (
    <div className="space-y-4">
      {/* Comment list */}
      {comments.length === 0 ? (
        <p className="text-sm text-gray-500 dark:text-dark-muted py-4">
          No comments yet. Add one below.
        </p>
      ) : (
        <ul className="space-y-2">
          {comments.map((comment) => (
            <li
              key={comment.id}
              className="flex items-start gap-3 bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-lg p-3"
            >
              {comment.timestampSeconds != null && (
                <button
                  onClick={() => seekTo?.(comment.timestampSeconds!)}
                  className="flex items-center gap-1 text-xs bg-accent/10 text-accent px-2 py-0.5 rounded-full flex-shrink-0 hover:bg-accent/20 transition-colors mt-0.5"
                >
                  <Clock className="w-3 h-3" />
                  {formatTime(comment.timestampSeconds)}
                </button>
              )}
              <p className="flex-1 text-sm text-gray-800 dark:text-dark-text leading-relaxed">
                {comment.content}
              </p>
              <button
                onClick={() => deleteComment.mutate(comment.id)}
                className="text-gray-400 hover:text-red-500 transition-colors flex-shrink-0 mt-0.5"
              >
                <Trash2 className="w-4 h-4" />
              </button>
            </li>
          ))}
        </ul>
      )}

      {/* Add comment form */}
      <form
        onSubmit={handleSubmit}
        className="bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-lg p-4 space-y-3"
      >
        <textarea
          value={content}
          onChange={(e) => setContent(e.target.value)}
          placeholder="Add a comment…"
          rows={3}
          className="w-full text-sm border border-gray-300 dark:border-dark-border rounded-lg px-3 py-2 bg-white dark:bg-dark-bg text-gray-900 dark:text-dark-text placeholder-gray-400 resize-none focus:outline-none focus:ring-2 focus:ring-accent/50"
        />
        <div className="flex items-center gap-3 flex-wrap">
          <label className="flex items-center gap-2 text-sm text-gray-600 dark:text-dark-muted cursor-pointer">
            <input
              type="checkbox"
              checked={timestampEnabled}
              onChange={(e) => setTimestampEnabled(e.target.checked)}
              className="rounded"
            />
            <Clock className="w-3.5 h-3.5" />
            Timestamp
          </label>
          {timestampEnabled && (
            <input
              type="number"
              step="0.1"
              min="0"
              placeholder={`${Math.floor(currentTime)}s (current)`}
              value={customTimestamp}
              onChange={(e) => setCustomTimestamp(e.target.value)}
              className="w-36 text-sm border border-gray-300 dark:border-dark-border rounded px-2 py-1 bg-white dark:bg-dark-bg text-gray-900 dark:text-dark-text focus:outline-none focus:ring-2 focus:ring-accent/50"
            />
          )}
          <button
            type="submit"
            disabled={!content.trim() || addComment.isPending}
            className="ml-auto flex items-center gap-1.5 px-4 py-2 bg-accent text-white rounded-lg hover:bg-accent/90 disabled:opacity-50 transition-colors text-sm font-medium"
          >
            <Send className="w-3.5 h-3.5" />
            {addComment.isPending ? 'Saving…' : 'Add'}
          </button>
        </div>
      </form>
    </div>
  );
}

// ── Tablature Tab ─────────────────────────────────────────────────────────────

function TablatureTab({ slug, hasPdf }: { slug: string; hasPdf: boolean }) {
  if (!hasPdf) {
    return (
      <div className="flex flex-col items-center justify-center py-16 text-center">
        <FileText className="w-14 h-14 text-gray-300 dark:text-dark-border mb-3" />
        <p className="text-gray-500 dark:text-dark-muted">No tablature available for this song.</p>
      </div>
    );
  }

  return (
    <div className="rounded-xl overflow-hidden border border-gray-200 dark:border-dark-border">
      <PdfViewer pdfUrl={songApi.getTablatureUrl(slug)} slug={slug} />
    </div>
  );
}

// ── Info Tab ──────────────────────────────────────────────────────────────────

import type { Song, UserPreference } from '../types';

function InfoTab({
  song,
  preference,
  onUpdatePreference,
}: {
  song: Song;
  preference: UserPreference | null;
  onUpdatePreference: (pref: Partial<UserPreference>) => void;
}) {
  const [notes, setNotes] = useState(preference?.notes ?? '');
  const [notesDirty, setNotesDirty] = useState(false);

  const handleNotesBlur = () => {
    if (notesDirty) {
      onUpdatePreference({ notes });
      setNotesDirty(false);
    }
  };

  return (
    <div className="grid gap-6 sm:grid-cols-2">
      {/* Metadata */}
      <div className="bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-xl p-4 space-y-3">
        <h3 className="font-semibold text-gray-900 dark:text-dark-text">Song Info</h3>
        <InfoRow label="Title" value={song.title} />
        {song.artist && <InfoRow label="Artist" value={song.artist} />}
        {song.genre && <InfoRow label="Genre" value={song.genre} />}
        <InfoRow
          label="Added"
          value={new Date(song.createdAt).toLocaleDateString()}
        />
        {preference?.lastWatched && (
          <InfoRow
            label="Last Watched"
            value={new Date(preference.lastWatched).toLocaleDateString()}
          />
        )}
        {preference?.watchCount != null && (
          <div className="flex items-center gap-2 text-sm">
            <Eye className="w-4 h-4 text-gray-400" />
            <span className="text-gray-600 dark:text-dark-muted">
              Watched {preference.watchCount} time{preference.watchCount !== 1 ? 's' : ''}
            </span>
          </div>
        )}
      </div>

      {/* Preferences */}
      <div className="bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-xl p-4 space-y-4">
        <h3 className="font-semibold text-gray-900 dark:text-dark-text">Preferences</h3>

        {/* Rating */}
        <div className="space-y-1">
          <label className="text-sm text-gray-500 dark:text-dark-muted">Difficulty Level</label>
          <StarRating
            rating={preference?.level ?? 0}
            onChange={(val) => onUpdatePreference({ level: val })}
          />
        </div>

        {/* Favorite */}
        <div className="flex items-center justify-between">
          <label className="text-sm text-gray-500 dark:text-dark-muted">Favorite</label>
          <button
            onClick={() =>
              onUpdatePreference({ favorite: !(preference?.favorite ?? false) })
            }
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors ${
              preference?.favorite
                ? 'bg-red-50 dark:bg-red-900/20 text-red-500'
                : 'bg-gray-100 dark:bg-dark-border text-gray-600 dark:text-dark-muted hover:bg-red-50 dark:hover:bg-red-900/20 hover:text-red-500'
            }`}
          >
            <Heart
              className={`w-4 h-4 ${preference?.favorite ? 'fill-red-500' : ''}`}
            />
            {preference?.favorite ? 'Favorited' : 'Add to Favorites'}
          </button>
        </div>
      </div>

      {/* Notes */}
      <div className="sm:col-span-2 bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-xl p-4 space-y-2">
        <label className="font-semibold text-gray-900 dark:text-dark-text block">
          Notes
        </label>
        <textarea
          value={notes}
          onChange={(e) => {
            setNotes(e.target.value);
            setNotesDirty(true);
          }}
          onBlur={handleNotesBlur}
          placeholder="Add personal notes about this song…"
          rows={5}
          className="w-full text-sm border border-gray-300 dark:border-dark-border rounded-lg px-3 py-2 bg-white dark:bg-dark-bg text-gray-900 dark:text-dark-text placeholder-gray-400 resize-y focus:outline-none focus:ring-2 focus:ring-accent/50"
        />
        <p className="text-xs text-gray-400">Changes saved automatically on blur.</p>
      </div>
    </div>
  );
}

function InfoRow({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex items-start gap-2 text-sm">
      <span className="w-24 flex-shrink-0 text-gray-500 dark:text-dark-muted">{label}</span>
      <span className="text-gray-900 dark:text-dark-text">{value}</span>
    </div>
  );
}
