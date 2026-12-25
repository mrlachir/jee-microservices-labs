import grpc from '@grpc/grpc-js';
import loader from '@grpc/proto-loader';
import * as soap from 'soap';
import { fileURLToPath } from 'node:url';
import { performance } from 'node:perf_hooks';

const count = Number(process.argv.find(a => a.startsWith('--requests='))?.split('=')[1] ?? 1000);
if (!Number.isSafeInteger(count) || count < 1 || count > 100000) throw new Error('Use --requests=1..100000');
const proto = fileURLToPath(new URL('../src/main/proto/hotel.proto', import.meta.url));
const definition = loader.loadSync(proto, { longs: String, defaults: true, keepCase: false });
const service = grpc.loadPackageDefinition(definition).hotel;
const rpc = new service.HotelService('127.0.0.1:19090', grpc.credentials.createInsecure(), { 'grpc.max_send_message_length': 2 * 1024 * 1024 });
const ws = await soap.createClientAsync('http://127.0.0.1:18082/services/hotel?wsdl');
async function http(url, body, method = 'POST') {
  const r = await fetch(url, { method, headers: { 'content-type': 'application/json' }, body: body === undefined ? undefined : JSON.stringify(body), signal: AbortSignal.timeout(30000) });
  if (!r.ok) throw new Error('HTTP ' + r.status);
  return r.status === 204 ? null : r.json();
}
const call = (method, value) => new Promise((resolve, reject) => {
  rpc[method](value, { deadline: Date.now() + 30000 }, (err, result) => err ? reject(err) : resolve(result));
});
const protocols = {
  REST: async input => {
    const created = await http('http://127.0.0.1:18082/api/clients', input);
    await http('http://127.0.0.1:18082/api/clients/' + created.id, undefined, 'DELETE');
  },
  SOAP: async input => {
    const [result] = await ws.saveClientAsync({ arg1: input });
    if (!result['return']?.id) throw new Error('SOAP missing id: ' + JSON.stringify(result));
    await ws.deleteClientAsync({ arg0: result['return'].id });
  },
  gRPC: async input => {
    const created = await call('saveClient', input);
    await call('deleteClient', { id: created.id });
  },
  GraphQL: async input => {
    const url = 'http://127.0.0.1:14001/';
    const save = await http(url, { query: 'mutation($v:ClientInput!){saveClient(input:$v){id}}', variables: { v: input } });
    if (save.errors) throw new Error(save.errors[0].message);
    const del = await http(url, { query: 'mutation($id:ID!){deleteClient(id:$id)}', variables: { id: save.data.saveClient.id } });
    if (del.errors) throw new Error(del.errors[0].message);
  }
};
console.log('protocol,concurrency,kb,attempts,success,failures,seconds,pairs_per_second,p50_ms,p95_ms');
try {
  for (const concurrency of [10, 100, 500, 1000]) for (const kb of [1, 10, 100]) {
    for (const [name, operation] of Object.entries(protocols)) {
      let next = 0, failures = 0;
      const times = [];
      const start = performance.now();
      await Promise.all(Array.from({ length: Math.min(concurrency, count) }, async () => {
        while (true) {
          const i = next++;
          if (i >= count) return;
          const t = performance.now();
          try {
            await operation({ nom: 'Benchmark', email: 'bench-' + name + '-' + Date.now() + '-' + i + '@example.test', notes: 'x'.repeat(kb * 1024) });
            times.push(performance.now() - t);
          } catch (e) {
            failures++;
            if (failures === 1) console.error(name + ': ' + e.message);
          }
        }
      }));
      const seconds = (performance.now() - start) / 1000;
      times.sort((a,b) => a-b);
      const percentile = p => times.length ? times[Math.min(times.length - 1, Math.floor(times.length * p))].toFixed(2) : '';
      console.log([name, concurrency, kb, count, times.length, failures, seconds.toFixed(3), (times.length / seconds).toFixed(2), percentile(.5), percentile(.95)].join(','));
    }
  }
} finally { rpc.close(); }

