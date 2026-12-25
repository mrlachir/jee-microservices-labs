import { performance } from 'node:perf_hooks';

const n = Number(process.argv.find(a => a.startsWith('--requests='))?.split('=')[1] ?? 100);
const concurrency = Number(process.argv.find(a => a.startsWith('--users='))?.split('=')[1] ?? 10);
if (!Number.isSafeInteger(n) || n < 1 || n > 100000 || !Number.isSafeInteger(concurrency) || concurrency < 1 || concurrency > 1000)
  throw new Error('Use --requests=1..100000 and --users=1..1000');
console.log('strategy,requests,success,failures,seconds,requests_per_second,p50_ms,p95_ms');
for (const strategy of ['rest', 'feign', 'webclient']) {
  let next = 0, failures = 0;
  const times = [], start = performance.now();
  await Promise.all(Array.from({ length: Math.min(n, concurrency) }, async () => {
    while (true) {
      const i = next++;
      if (i >= n) break;
      const t = performance.now();
      try {
        const r = await fetch('http://127.0.0.1:18081/api/clients/' + (i % 3 + 1) + '/car/' + strategy, { signal: AbortSignal.timeout(6000) });
        if (!r.ok) throw new Error('HTTP ' + r.status);
        await r.json();
        times.push(performance.now() - t);
      } catch (e) {
        if (++failures === 1) console.error(strategy + ': ' + e.message);
      }
    }
  }));
  const seconds = (performance.now() - start) / 1000;
  times.sort((a,b) => a-b);
  const percentile = p => times.length ? times[Math.min(times.length-1,Math.floor(times.length*p))].toFixed(2) : '';
  console.log([strategy,n,times.length,failures,seconds.toFixed(3),(times.length/seconds).toFixed(2),percentile(.5),percentile(.95)].join(','));
}
