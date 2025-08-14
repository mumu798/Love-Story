import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { Toaster } from 'sonner';
import Login from './pages/Login';
import Register from './pages/Register';
import Dashboard from './pages/Dashboard';
import Anniversaries from './pages/Anniversaries';
import Diary from './pages/Diary';
import Photos from './pages/Photos';
import Todos from './pages/Todos';
import Interactions from './pages/Interactions';
import Settings from './pages/Settings';

function App() {
  return (
    <Router>
      <div className="App">
        <Routes>
          <Route path="/" element={<Login />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/anniversaries" element={<Anniversaries />} />
          <Route path="/diary" element={<Diary />} />
          <Route path="/photos" element={<Photos />} />
          <Route path="/todos" element={<Todos />} />
          <Route path="/interactions" element={<Interactions />} />
          <Route path="/settings" element={<Settings />} />
        </Routes>
        <Toaster position="top-right" richColors />
      </div>
    </Router>
  );
}

export default App;
