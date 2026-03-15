import { Moon, Sun, Music, FileText, Subtitles, Info } from 'lucide-react';
import { useSongs } from '../hooks/useSongs';
import useThemeStore from '../store/useThemeStore';
import LoadingSpinner from '../components/common/LoadingSpinner';

const APP_VERSION = '1.0.0';

export default function Settings() {
  const { isDark, toggle } = useThemeStore();
  const { data: songs = [], isLoading } = useSongs();

  const totalSongs = songs.length;
  const songsWithPdf = songs.filter((s) => s.hasPdf).length;
  const songsWithSubtitles = songs.filter((s) => s.hasSrt).length;
  const favoriteSongs = songs.filter((s) => s.preference?.favorite).length;

  return (
    <div className="max-w-2xl mx-auto space-y-8">
      <h1 className="text-2xl font-bold text-gray-900 dark:text-dark-text">Settings</h1>

      {/* Appearance */}
      <section className="bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-xl overflow-hidden">
        <div className="px-5 py-4 border-b border-gray-200 dark:border-dark-border">
          <h2 className="font-semibold text-gray-900 dark:text-dark-text">Appearance</h2>
        </div>

        <div className="px-5 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              {isDark ? (
                <Moon className="w-5 h-5 text-indigo-400" />
              ) : (
                <Sun className="w-5 h-5 text-yellow-500" />
              )}
              <div>
                <p className="font-medium text-gray-900 dark:text-dark-text text-sm">
                  {isDark ? 'Dark Mode' : 'Light Mode'}
                </p>
                <p className="text-xs text-gray-500 dark:text-dark-muted">
                  {isDark
                    ? 'Using dark theme for reduced eye strain'
                    : 'Using light theme for bright environments'}
                </p>
              </div>
            </div>

            {/* Toggle switch */}
            <button
              onClick={toggle}
              role="switch"
              aria-checked={isDark}
              className={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors focus:outline-none focus:ring-2 focus:ring-accent/50 ${
                isDark ? 'bg-accent' : 'bg-gray-300'
              }`}
            >
              <span
                className={`inline-block h-4 w-4 transform rounded-full bg-white shadow-sm transition-transform ${
                  isDark ? 'translate-x-6' : 'translate-x-1'
                }`}
              />
            </button>
          </div>

          {/* Theme preview */}
          <div className="mt-4 grid grid-cols-2 gap-3">
            <ThemePreview
              label="Light"
              isActive={!isDark}
              dark={false}
              onClick={isDark ? toggle : undefined}
            />
            <ThemePreview
              label="Dark"
              isActive={isDark}
              dark={true}
              onClick={!isDark ? toggle : undefined}
            />
          </div>
        </div>
      </section>

      {/* Library Stats */}
      <section className="bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-xl overflow-hidden">
        <div className="px-5 py-4 border-b border-gray-200 dark:border-dark-border">
          <h2 className="font-semibold text-gray-900 dark:text-dark-text">Library Stats</h2>
        </div>

        {isLoading ? (
          <div className="flex justify-center py-8">
            <LoadingSpinner />
          </div>
        ) : (
          <div className="px-5 py-4 grid grid-cols-2 sm:grid-cols-4 gap-4">
            <StatCard
              icon={<Music className="w-5 h-5 text-accent" />}
              value={totalSongs}
              label="Total Songs"
            />
            <StatCard
              icon={<FileText className="w-5 h-5 text-blue-500" />}
              value={songsWithPdf}
              label="With PDF"
            />
            <StatCard
              icon={<Subtitles className="w-5 h-5 text-purple-500" />}
              value={songsWithSubtitles}
              label="With Subtitles"
            />
            <StatCard
              icon={
                <span className="text-red-500 text-lg leading-none">&#9829;</span>
              }
              value={favoriteSongs}
              label="Favorites"
            />
          </div>
        )}
      </section>

      {/* App Info */}
      <section className="bg-white dark:bg-dark-card border border-gray-200 dark:border-dark-border rounded-xl overflow-hidden">
        <div className="px-5 py-4 border-b border-gray-200 dark:border-dark-border">
          <h2 className="font-semibold text-gray-900 dark:text-dark-text">About</h2>
        </div>

        <div className="px-5 py-4 space-y-3">
          <InfoRow
            icon={<Info className="w-4 h-4 text-gray-400" />}
            label="Version"
            value={APP_VERSION}
          />
          <InfoRow
            icon={<Music className="w-4 h-4 text-gray-400" />}
            label="App"
            value="Guitar Tutorial Manager"
          />
          <div className="pt-2 text-xs text-gray-400 dark:text-dark-muted">
            <p>Tutorial files are served from the configured tutorial directory on your server.</p>
            <p className="mt-1">
              Use the <span className="font-medium text-gray-600 dark:text-dark-muted">Scan</span>{' '}
              button on the Library page to detect new or removed tutorials.
            </p>
          </div>
        </div>
      </section>
    </div>
  );
}

// ── Theme Preview ─────────────────────────────────────────────────────────────

function ThemePreview({
  label,
  isActive,
  dark,
  onClick,
}: {
  label: string;
  isActive: boolean;
  dark: boolean;
  onClick?: () => void;
}) {
  return (
    <button
      onClick={onClick}
      disabled={isActive}
      className={`rounded-lg overflow-hidden border-2 transition-all ${
        isActive
          ? 'border-accent shadow-md'
          : 'border-gray-200 dark:border-dark-border hover:border-accent/50 cursor-pointer'
      }`}
    >
      {/* Mini preview */}
      <div
        className={`h-16 p-2 ${dark ? 'bg-gray-900' : 'bg-gray-50'}`}
      >
        <div
          className={`h-2 w-3/4 rounded-full mb-1.5 ${dark ? 'bg-gray-700' : 'bg-gray-300'}`}
        />
        <div
          className={`h-1.5 w-1/2 rounded-full mb-1.5 ${dark ? 'bg-gray-700' : 'bg-gray-200'}`}
        />
        <div className="flex gap-1">
          <div className={`h-6 flex-1 rounded ${dark ? 'bg-gray-800' : 'bg-white border border-gray-200'}`} />
          <div className={`h-6 flex-1 rounded ${dark ? 'bg-gray-800' : 'bg-white border border-gray-200'}`} />
        </div>
      </div>

      {/* Label */}
      <div
        className={`px-3 py-1.5 text-xs font-medium text-center ${
          dark
            ? 'bg-gray-800 text-gray-300'
            : 'bg-white text-gray-700'
        }`}
      >
        {label}
        {isActive && (
          <span className="ml-1 text-accent">(current)</span>
        )}
      </div>
    </button>
  );
}

// ── Stat Card ─────────────────────────────────────────────────────────────────

function StatCard({
  icon,
  value,
  label,
}: {
  icon: React.ReactNode;
  value: number;
  label: string;
}) {
  return (
    <div className="flex flex-col items-center gap-1 p-3 bg-gray-50 dark:bg-dark-bg rounded-lg text-center">
      {icon}
      <span className="text-2xl font-bold text-gray-900 dark:text-dark-text leading-none mt-1">
        {value}
      </span>
      <span className="text-xs text-gray-500 dark:text-dark-muted">{label}</span>
    </div>
  );
}

// ── Info Row ──────────────────────────────────────────────────────────────────

function InfoRow({
  icon,
  label,
  value,
}: {
  icon: React.ReactNode;
  label: string;
  value: string;
}) {
  return (
    <div className="flex items-center gap-3 text-sm">
      {icon}
      <span className="w-20 text-gray-500 dark:text-dark-muted">{label}</span>
      <span className="text-gray-900 dark:text-dark-text font-medium">{value}</span>
    </div>
  );
}
