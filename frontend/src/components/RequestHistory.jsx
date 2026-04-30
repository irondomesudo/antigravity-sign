import React from 'react';

function RequestHistory({ requests, onTrack }) {
  if (requests.length === 0) {
    return (
      <div className="card">
        <h2 className="card__title">📋 Request History</h2>
        <p className="card__desc">Track all your submitted requests.</p>
        <div className="empty-state">
          <div className="empty-state__icon">📭</div>
          <p className="empty-state__text">
            No requests yet. Submit a request to get started!
          </p>
        </div>
      </div>
    );
  }

  const statusBadgeClass = (s) => {
    switch (s?.toUpperCase()) {
      case 'PROCESSED': return 'status-badge--processed';
      case 'PROCESSING': return 'status-badge--processing';
      case 'VALID': return 'status-badge--valid';
      case 'FAILED': return 'status-badge--failed';
      default: return 'status-badge--unknown';
    }
  };

  return (
    <div className="card">
      <h2 className="card__title">📋 Request History</h2>
      <p className="card__desc">
        {requests.length} request{requests.length !== 1 ? 's' : ''} submitted this session.
      </p>

      <div style={{ overflowX: 'auto' }}>
        <table className="history-table">
          <thead>
            <tr>
              <th>Request ID</th>
              <th>Status</th>
              <th>Submitted</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {requests.map((req) => (
              <tr key={req.id}>
                <td className="mono">{req.id}</td>
                <td>
                  <span className={`status-badge ${statusBadgeClass(req.status)}`}>
                    {req.status}
                  </span>
                </td>
                <td className="mono">
                  {new Date(req.timestamp).toLocaleTimeString()}
                </td>
                <td>
                  <button
                    className="btn btn--small"
                    onClick={() => onTrack(req.id)}
                  >
                    📊 Track
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default RequestHistory;
