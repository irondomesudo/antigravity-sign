import React, { useState } from 'react';
import { submitValidation } from '../api/client';

function SubmitForm({ onSubmitted }) {
  const [name, setName] = useState('');
  const [transactionType, setTransactionType] = useState('PAYMENT');
  const [amount, setAmount] = useState('');
  const [currency, setCurrency] = useState('USD');
  const [customPayload, setCustomPayload] = useState('');
  const [useCustom, setUseCustom] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    setSuccess(null);

    try {
      let payload;
      if (useCustom) {
        payload = JSON.parse(customPayload);
      } else {
        payload = {
          name,
          transactionType,
          amount: parseFloat(amount),
          currency,
          timestamp: new Date().toISOString(),
        };
      }

      const result = await submitValidation({
        payload,
        serviceTag: 'react-frontend',
      });

      setSuccess(`Request validated! ID: ${result.requestId}`);
      onSubmitted(result);

      // Reset form
      if (!useCustom) {
        setName('');
        setAmount('');
      }
    } catch (err) {
      if (err.status === 409) {
        setError('⚠️ Duplicate request detected. This payload has already been submitted.');
      } else if (err.status === 422) {
        setError('❌ Validation failed. Please check your input.');
      } else {
        setError(`Error: ${err.message}`);
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card">
      <h2 className="card__title">📝 Submit Request</h2>
      <p className="card__desc">
        Submit a payload for validation, ID generation, and XML processing.
      </p>

      {success && <div className="alert alert--success">✅ {success}</div>}
      {error && <div className="alert alert--error">{error}</div>}

      {/* Toggle: Structured vs Custom */}
      <div className="form-group">
        <label className="form-label">Input Mode</label>
        <div style={{ display: 'flex', gap: 8 }}>
          <button
            type="button"
            className={`btn btn--small ${!useCustom ? 'active' : ''}`}
            onClick={() => setUseCustom(false)}
            style={!useCustom ? { borderColor: 'var(--accent-1)', color: 'var(--accent-1)' } : {}}
          >
            Structured
          </button>
          <button
            type="button"
            className={`btn btn--small ${useCustom ? 'active' : ''}`}
            onClick={() => setUseCustom(true)}
            style={useCustom ? { borderColor: 'var(--accent-1)', color: 'var(--accent-1)' } : {}}
          >
            Custom JSON
          </button>
        </div>
      </div>

      <form onSubmit={handleSubmit}>
        {!useCustom ? (
          <>
            <div className="form-group">
              <label className="form-label" htmlFor="name">Name</label>
              <input
                id="name"
                className="form-input"
                type="text"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="John Doe"
                required
              />
            </div>

            <div className="form-row">
              <div className="form-group">
                <label className="form-label" htmlFor="type">Transaction Type</label>
                <select
                  id="type"
                  className="form-select"
                  value={transactionType}
                  onChange={(e) => setTransactionType(e.target.value)}
                >
                  <option value="PAYMENT">Payment</option>
                  <option value="REFUND">Refund</option>
                  <option value="TRANSFER">Transfer</option>
                  <option value="DEPOSIT">Deposit</option>
                </select>
              </div>

              <div className="form-group">
                <label className="form-label" htmlFor="currency">Currency</label>
                <select
                  id="currency"
                  className="form-select"
                  value={currency}
                  onChange={(e) => setCurrency(e.target.value)}
                >
                  <option value="USD">USD</option>
                  <option value="EUR">EUR</option>
                  <option value="GBP">GBP</option>
                  <option value="INR">INR</option>
                </select>
              </div>
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="amount">Amount</label>
              <input
                id="amount"
                className="form-input"
                type="number"
                step="0.01"
                min="0"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                placeholder="1500.00"
                required
              />
            </div>
          </>
        ) : (
          <div className="form-group">
            <label className="form-label" htmlFor="payload">Custom JSON Payload</label>
            <textarea
              id="payload"
              className="form-textarea"
              value={customPayload}
              onChange={(e) => setCustomPayload(e.target.value)}
              placeholder='{"name": "John Doe", "amount": 1500.00}'
              rows={6}
              required
            />
          </div>
        )}

        <button
          type="submit"
          className="btn btn--primary"
          disabled={loading}
        >
          {loading ? (
            <>
              <div className="spinner"></div>
              Processing...
            </>
          ) : (
            '🚀 Submit for Validation'
          )}
        </button>
      </form>
    </div>
  );
}

export default SubmitForm;
