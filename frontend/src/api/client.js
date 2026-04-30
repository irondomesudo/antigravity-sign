import axios from 'axios';

const API_BASE = '/api/v1';

const client = axios.create({
  baseURL: API_BASE,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000,
});

// Request interceptor — add tracing header
client.interceptors.request.use((config) => {
  config.headers['X-Request-ID'] = `frontend-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
  return config;
});

// Response interceptor — normalize errors
client.interceptors.response.use(
  (response) => response,
  (error) => {
    const message = error.response?.data?.message || error.message || 'Unknown error';
    const status = error.response?.status || 500;
    return Promise.reject({ message, status });
  }
);

/**
 * Submit a validation request.
 */
export async function submitValidation(payload) {
  const response = await client.post('/validate', payload);
  return response.data;
}

/**
 * Check the processing status of a request.
 */
export async function getStatus(requestId) {
  const response = await client.get(`/validate/${requestId}/status`);
  return response.data;
}

/**
 * Generate XML for a validated request.
 */
export async function generateXml(requestId, payload) {
  const response = await client.post('/xml/generate', {
    requestId,
    validatedPayload: payload,
  });
  return response.data;
}

/**
 * Get pre-signed download URL for XML.
 */
export async function getXmlUrl(requestId) {
  const response = await client.get(`/xml/${requestId}`);
  return response.data;
}

export default client;
