import React, { useState, useEffect, useRef } from 'react';
import { getStatus } from '../api/client';

const PIPELINE_STAGES = [
  { key: 'validated', label: 'Validated', icon: '✅' },
  { key: 'id_generated', label: 'ID Gen', icon: '🔑' },
  { key: 'xml_generated', label: 'XML Gen', icon: '📄' },
  { key: 'kafka_published', label: 'Kafka', icon: '📨' },
  { key: 'consumed', label: 'Consumed', icon: '📥' },
  { key: 'processed', label: 'Stored', icon: '🗃️' },
];

function StatusTracker({ requestId, onChangeId }) {
  const [inputId, setInputId] = useState(requestId || '');
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [polling, setPolling] = useState(false);
  const intervalRef = useRef(null);

  useEffect(() => {
    if (requestId) {
      setInputId(String(requestId));
      fetchStatus(requestId);
    }
    return () => {
      if (intervalRef.current) clearInterval(intervalRef.current);
    };
  }, [requestId]);

  const fetchStatus = async (id) => {
    if (!id) return;
    setLoading(true);
    setError(null);
    try {
      const result = await getStatus(id);
      setStatus(result);

      // Auto-poll if still processing
      if (result.status !== 'PROCESSED' && result.status !== 'FAILED') {
        startPolling(id);
      } else {
        stopPolling();
      }
    } catch (err) {
      setError(err.message);
      setStatus(null);
    } finally {
      setLoading(false);
    }
  };

  const startPolling = (id) => {
    if (intervalRef.current) clearInterval(intervalRef.current);
    setPolling(true);
    intervalRef.current = setInterval(() => fetchStatus(id), 3000);
  };

  const stopPolling = () => {
    if (intervalRef.current) {
      clearInterval(intervalRef.current);
      intervalRef.current = null;
    }
    setPolling(false);
  };

  const handleSearch = (e) => {
    e.preventDefault();
    if (inputId) {
      onChangeId(inputId);
      fetchStatus(inputId);
    }
  };

  const getStageIndex = (statusText) => {
    switch (statusText?.toUpperCase()) {
      case 'VALID': return 1;
      case 'PROCESSING': return 3;
      case 'PROCESSED': return 6;
      case 'FAILED': return -1;
      default: return 0;
    }
  };

  const statusBadgeClass = (s) => {
    switch (s?.toUpperCase()) {
      case 'PROCESSED': return 'status-badge--processed';
      case 'PROCESSING': return 'status-badge--processing';
      case 'VALID': return 'status-badge--valid';
      case 'FAILED': return 'status-badge--failed';
      default: return 'status-badge--unknown';
    }
  };

  const currentStage = status ? getStageIndex(status.status) : 0;

  return (
    <div className="card">
      <h2 className="card__title">📊 Track Request Status</h2>
      <p className="card__desc">
        Enter a request ID to track its progress through the pipeline.
      </p>

      <form className="status-search" onSubmit={handleSearch}>
        <input
          className="form-input"
          type="text"
          value={inputId}
          onChange={(e) => setInputId(e.target.value)}
          placeholder="Enter Request ID (e.g. 92834729374)"
        />
        <button type="submit" className="btn btn--small" disabled={loading}>
          {loading ? <div className="spinner"></div> : '🔍 Search'}
        </button>
      </form>

      {error && <div className="alert alert--error" style={{ marginTop: 16 }}>❌ {error}</div>}

      {status && (
        <div className="status-tracker" style={{ marginTop: 20 }}>
          {/* Pipeline Visualization */}
          <div className="pipeline-steps">
            {PIPELINE_STAGES.map((stage, i) => (
              <React.Fragment key={stage.key}>
                <div className={`pipeline-step ${i < currentStage ? 'pipeline-step--done' : ''} ${i === currentStage - 1 ? 'pipeline-step--active' : ''}`}>
                  <div className="pipeline-step__dot">
                    {i < currentStage ? '✓' : stage.icon}
                  </div>
                  <span className="pipeline-step__label">{stage.label}</span>
                </div>
                {i < PIPELINE_STAGES.length - 1 && (
                  <div className={`pipeline-connector ${i < currentStage - 1 ? 'pipeline-connector--done' : ''}`}></div>
                )}
              </React.Fragment>
            ))}
          </div>

          {/* Details */}
          <div className="status-result">
            <div className="status-result__row">
              <span className="status-result__label">Request ID</span>
              <span className="status-result__value">{status.requestId}</span>
            </div>
            <div className="status-result__row">
              <span className="status-result__label">Status</span>
              <span className={`status-badge ${statusBadgeClass(status.status)}`}>
                {status.status}
              </span>
            </div>
            {status.updatedAt && (
              <div className="status-result__row">
                <span className="status-result__label">Last Updated</span>
                <span className="status-result__value">
                  {new Date(status.updatedAt).toLocaleString()}
                </span>
              </div>
            )}
            {polling && (
              <div className="alert alert--info" style={{ marginTop: 12 }}>
                🔄 Auto-refreshing every 3 seconds...
              </div>
            )}
          </div>
        </div>
      )}

      {!status && !loading && !error && (
        <div className="empty-state" style={{ marginTop: 20 }}>
          <div className="empty-state__icon">🔍</div>
          <p className="empty-state__text">Enter a request ID to see its status</p>
        </div>
      )}
    </div>
  );
}

export default StatusTracker;
