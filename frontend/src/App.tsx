import { Routes, Route } from 'react-router-dom'
import Layout from './components/layout/Layout'
import SongLibrary from './pages/SongLibrary'
import SongDetail from './pages/SongDetail'
import PlaylistManager from './pages/PlaylistManager'
import PlaylistDetail from './pages/PlaylistDetail'
import Settings from './pages/Settings'

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/" element={<SongLibrary />} />
        <Route path="/songs/:slug" element={<SongDetail />} />
        <Route path="/playlists" element={<PlaylistManager />} />
        <Route path="/playlists/:id" element={<PlaylistDetail />} />
        <Route path="/settings" element={<Settings />} />
      </Route>
    </Routes>
  )
}

export default App
