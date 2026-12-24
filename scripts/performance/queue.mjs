// Node 20+, no packages. Time each GET through receipt of the full response body.
import assert from 'node:assert/strict';
import { performance } from 'node:perf_hooks';

const url = 'http://127.0.0.1:8080/api/tickets?status=OPEN';
const headers = { 'X-Actor-Id': 'queue-manager', 'X-Actor-Role': 'IT_MANAGER' };
const times = [];

for (let i = 0; i < 100; i++) {
    const start = performance.now();
    const response = await fetch(url, { headers, signal: AbortSignal.timeout(10000) });
    const body = await response.text();
    times.push(performance.now() - start);
    assert.equal(response.status, 200);
    const page = JSON.parse(body);
    assert.equal(page.length, 50);
    assert.ok(page.every(ticket => ticket.status === 'OPEN'));
    assert.equal(new Set(page.map(ticket => ticket.id)).size, 50);
}

times.sort((a, b) => a - b);
const p95 = times[Math.ceil(0.95 * times.length) - 1];
console.log(`NFR-01 commit=${process.env.GITHUB_SHA ?? 'local'} requests=100 p95=${p95.toFixed(3)} ms target=500 ms`);
if (p95 > 500) {
    console.warn('::warning::NFR-01 exceeded 500 ms at p95');
}
