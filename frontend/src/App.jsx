import React, { useState } from 'react';
import SubmitForm from './components/SubmitForm';
import StatusTracker from './components/StatusTracker';
import RequestHistory from './components/RequestHistory';

function App() {
  const [activeTab, setActiveTab] = useState('submit');
  const [requests, setRequests] = useState([]);
  const [trackingId, setTrackingId] = useState(null);

  const handleRequestSubmitted = (result) => {
    const newRequest = {
      id: result.requestId,
      hash: result.hash,
      status: result.status,
      timestamp: new Date().toISOString(),
    };
    setRequests(prev => [newRequest, ...prev]);
    setTrackingId(result.requestId);
    setActiveTab('status');
  };

  const handleTrackRequest = (id) => {
    setTrackingId(id);
    setActiveTab('status');
  };

  return (
    <div className="app">
      {/* Ambient Background */}
      <div className="app-bg">
        <div className="app-bg__orb app-bg__orb--1"></div>
        <div className="app-bg__orb app-bg__orb--2"></div>
      </div>

      {/* Header */}
      <header className="app-header">
        <div className="app-header__logo">
          <span className="app-header__icon">◆</span>
          <h1 className="app-header__title">XML Pipeline</h1>
        </div>
        <p className="app-header__subtitle">
          Distributed request validation and XML processing
        </p>
      </header>

      {/* Navigation Tabs */}
      <nav className="app-nav">
        <button
          className={`app-nav__tab ${activeTab === 'submit' ? 'active' : ''}`}
          onClick={() => setActiveTab('submit')}
        >
          📝 Submit Request
        </button>
        <button
          className={`app-nav__tab ${activeTab === 'status' ? 'active' : ''}`}
          onClick={() => setActiveTab('status')}
        >
          📊 Track Status
        </button>
        <button
          className={`app-nav__tab ${activeTab === 'history' ? 'active' : ''}`}
          onClick={() => setActiveTab('history')}
        >
          📋 Request History
          {requests.length > 0 && (
            <span className="app-nav__badge">{requests.length}</span>
          )}
        </button>
      </nav>

      {/* Content */}
      <main className="app-content">
        {activeTab === 'submit' && (
          <SubmitForm onSubmitted={handleRequestSubmitted} />
        )}
        {activeTab === 'status' && (
          <StatusTracker requestId={trackingId} onChangeId={setTrackingId} />
        )}
        {activeTab === 'history' && (
          <RequestHistory
            requests={requests}
            onTrack={handleTrackRequest}
          />
        )}
      </main>

      {/* Footer */}
      <footer className="app-footer">
        <span>◆ XML Pipeline v1.0.0</span>
        <span>Spring Boot · Kafka · Redis · MySQL</span>
      </footer>
    </div>
  );
}

export default App;
