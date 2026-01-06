import React from 'react';
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import PropertyList from './components/PropertyList';
import CityList from './components/CityList';
import AgentList from './components/AgentList';
import AmenityList from './components/AmenityList';
import './App.css';

function App() {
  return (
    <Router>
      <div className="App">
        <header className="App-header">
          <h1>Real Estate Platform</h1>
          <nav>
            <Link to="/properties">Properties</Link>
            <Link to="/cities">Cities</Link>
            <Link to="/agents">Agents</Link>
            <Link to="/amenities">Amenities</Link>
          </nav>
        </header>
        <main>
          <Routes>
            <Route path="/properties" element={<PropertyList />} />
            <Route path="/cities" element={<CityList />} />
            <Route path="/agents" element={<AgentList />} />
            <Route path="/amenities" element={<AmenityList />} />
            <Route path="/" element={<PropertyList />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;