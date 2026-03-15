import { Outlet, NavLink } from 'react-router-dom';
import { Music, ListMusic, Settings, Menu, X } from 'lucide-react';
import { useState } from 'react';
import useThemeStore from '../../store/useThemeStore';
import { Sun, Moon } from 'lucide-react';

// Desktop: fixed sidebar (w-64) with nav links
// Mobile: bottom navigation bar (fixed bottom, h-16)
// Content area with padding, scrollable
// Top bar on mobile with hamburger menu and theme toggle
// NavLink active state: bg-accent text-white

const navItems = [
  { to: '/', icon: Music, label: 'Library' },
  { to: '/playlists', icon: ListMusic, label: 'Playlists' },
  { to: '/settings', icon: Settings, label: 'Settings' },
];

export default function Layout() {
  const { isDark, toggle } = useThemeStore();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  return (
    <div className="flex h-screen bg-white dark:bg-dark-bg">
      {/* Desktop Sidebar */}
      <aside className="hidden md:flex md:w-64 flex-col bg-gray-50 dark:bg-dark-card border-r border-gray-200 dark:border-dark-border">
        <div className="p-6">
          <h1 className="text-xl font-bold text-accent flex items-center gap-2">
            <Music className="w-6 h-6" />
            Guitar Tutorials
          </h1>
        </div>
        <nav className="flex-1 px-4 space-y-1">
          {navItems.map(({ to, icon: Icon, label }) => (
            <NavLink
              key={to}
              to={to}
              end={to === '/'}
              className={({ isActive }) =>
                `flex items-center gap-3 px-4 py-3 rounded-lg transition-colors ${
                  isActive
                    ? 'bg-accent text-white'
                    : 'text-gray-600 dark:text-dark-muted hover:bg-gray-100 dark:hover:bg-dark-border'
                }`
              }
            >
              <Icon className="w-5 h-5" />
              {label}
            </NavLink>
          ))}
        </nav>
        <div className="p-4 border-t border-gray-200 dark:border-dark-border">
          <button
            onClick={toggle}
            className="flex items-center gap-2 px-4 py-2 w-full rounded-lg text-gray-600 dark:text-dark-muted hover:bg-gray-100 dark:hover:bg-dark-border transition-colors"
          >
            {isDark ? <Sun className="w-5 h-5" /> : <Moon className="w-5 h-5" />}
            {isDark ? 'Light Mode' : 'Dark Mode'}
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex-1 flex flex-col overflow-hidden">
        {/* Mobile Top Bar */}
        <header className="md:hidden flex items-center justify-between px-4 h-14 bg-white dark:bg-dark-card border-b border-gray-200 dark:border-dark-border">
          <h1 className="text-lg font-bold text-accent flex items-center gap-2">
            <Music className="w-5 h-5" />
            Guitar Tutorials
          </h1>
          <button onClick={toggle} className="p-2 text-gray-600 dark:text-dark-muted">
            {isDark ? <Sun className="w-5 h-5" /> : <Moon className="w-5 h-5" />}
          </button>
        </header>

        {/* Content */}
        <main className="flex-1 overflow-y-auto p-4 md:p-8 pb-20 md:pb-8">
          <Outlet />
        </main>

        {/* Mobile Bottom Nav */}
        <nav className="md:hidden fixed bottom-0 left-0 right-0 h-16 bg-white dark:bg-dark-card border-t border-gray-200 dark:border-dark-border flex items-center justify-around">
          {navItems.map(({ to, icon: Icon, label }) => (
            <NavLink
              key={to}
              to={to}
              end={to === '/'}
              className={({ isActive }) =>
                `flex flex-col items-center gap-1 px-3 py-2 text-xs transition-colors ${
                  isActive ? 'text-accent' : 'text-gray-500 dark:text-dark-muted'
                }`
              }
            >
              <Icon className="w-5 h-5" />
              {label}
            </NavLink>
          ))}
        </nav>
      </div>
    </div>
  );
}
