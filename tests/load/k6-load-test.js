// ============================================================
// XML Pipeline — k6 Load Test
// ============================================================
// Stages: ramp-up → sustain → ramp-down
// Thresholds: p95 < 200ms, error rate < 1%
// ============================================================

import http from 'k6/http';
import { check, sleep, group } from 'k6';
import { Counter, Rate, Trend } from 'k6/metrics';

// ---- Custom Metrics ----
const validationDuration = new Trend('validation_duration', true);
const validationErrors = new Counter('validation_errors');
const duplicateRate = new Rate('duplicate_rate');

// ---- Configuration ----
const API_URL = __ENV.API_URL || 'http://localhost:8081';

export const options = {
    stages: [
        { duration: '30s', target: 50 },    // Ramp up to 50 VUs
        { duration: '30s', target: 200 },   // Ramp up to 200 VUs
        { duration: '1m',  target: 500 },   // Sustain 500 VUs
        { duration: '30s', target: 200 },   // Ramp down
        { duration: '30s', target: 0 },     // Cool down
    ],

    thresholds: {
        http_req_duration: ['p95<200', 'p99<500'],    // p95 under 200ms, p99 under 500ms
        http_req_failed: ['rate<0.01'],                // Less than 1% errors
        validation_duration: ['p95<150'],              // Custom: validation p95 under 150ms
        validation_errors: ['count<100'],              // Max 100 errors total
    },

    // Output
    summaryTrendStats: ['avg', 'min', 'med', 'max', 'p(90)', 'p(95)', 'p(99)'],
};

// ---- Helper: Generate unique payload ----
function generatePayload() {
    const timestamp = Date.now();
    const random = Math.random().toString(36).substring(2, 15);
    return {
        inputHash: `${timestamp}-${random}`,
        payload: {
            name: `User-${random}`,
            transactionType: ['PAYMENT', 'REFUND', 'TRANSFER'][Math.floor(Math.random() * 3)],
            amount: Math.round(Math.random() * 10000 * 100) / 100,
            currency: ['USD', 'EUR', 'GBP', 'INR'][Math.floor(Math.random() * 4)],
            timestamp: new Date().toISOString(),
        },
        serviceTag: 'k6-load-test',
    };
}

// ---- Main Test Scenario ----
export default function () {
    group('Validation Flow', () => {
        // Step 1: Submit validation request
        const payload = generatePayload();
        const validateRes = http.post(
            `${API_URL}/api/v1/validate`,
            JSON.stringify(payload),
            {
                headers: {
                    'Content-Type': 'application/json',
                    'X-Request-ID': `k6-${Date.now()}-${__VU}-${__ITER}`,
                },
                tags: { name: 'POST /validate' },
            }
        );

        // Record custom metric
        validationDuration.add(validateRes.timings.duration);

        const validateOk = check(validateRes, {
            'validate: status is 200': (r) => r.status === 200,
            'validate: has requestId': (r) => {
                try { return JSON.parse(r.body).requestId !== undefined; }
                catch { return false; }
            },
            'validate: response time < 200ms': (r) => r.timings.duration < 200,
        });

        if (!validateOk) {
            validationErrors.add(1);
            if (validateRes.status === 409) {
                duplicateRate.add(true);
            } else {
                duplicateRate.add(false);
            }
            return;
        }

        duplicateRate.add(false);

        // Step 2: Check status
        const body = JSON.parse(validateRes.body);
        const requestId = body.requestId;

        sleep(0.5); // Brief pause before status check

        const statusRes = http.get(
            `${API_URL}/api/v1/validate/${requestId}/status`,
            { tags: { name: 'GET /validate/{id}/status' } }
        );

        check(statusRes, {
            'status: status is 200': (r) => r.status === 200,
            'status: has status field': (r) => {
                try { return JSON.parse(r.body).status !== undefined; }
                catch { return false; }
            },
        });
    });

    sleep(Math.random() * 0.5); // Random think time
}

// ---- Teardown Summary ----
export function handleSummary(data) {
    const summary = {
        timestamp: new Date().toISOString(),
        metrics: {
            http_req_duration_avg: data.metrics.http_req_duration?.values?.avg,
            http_req_duration_p95: data.metrics.http_req_duration?.values['p(95)'],
            http_req_duration_p99: data.metrics.http_req_duration?.values['p(99)'],
            http_req_failed_rate: data.metrics.http_req_failed?.values?.rate,
            total_requests: data.metrics.http_reqs?.values?.count,
            validation_errors: data.metrics.validation_errors?.values?.count,
        },
    };

    return {
        stdout: JSON.stringify(summary, null, 2) + '\n',
        'k6-summary.json': JSON.stringify(data, null, 2),
    };
}
