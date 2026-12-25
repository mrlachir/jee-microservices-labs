import { ApolloServer } from '@apollo/server';
import { startStandaloneServer } from '@apollo/server/standalone';
import pg from 'pg';

const pool = new pg.Pool({ connectionString: process.env.DATABASE_URL ?? 'postgresql://hotel:hotel@localhost:5545/hotel' });
const definitions = {
  Client: { table: 'client', fields: { nom: 'nom', prenom: 'prenom', telephone: 'telephone', email: 'email', notes: 'notes' } },
  Chambre: { table: 'chambre', fields: { numero: 'numero', type: 'type', prix: 'prix', disponible: 'disponible', notes: 'notes' } },
  Reservation: { table: 'reservation', fields: { clientId: 'client_id', chambreId: 'chambre_id', debut: 'debut', fin: 'fin', notes: 'notes' } }
};
const typeDefs = `
  type Client { id: ID!, nom: String!, prenom: String, telephone: String, email: String!, notes: String }
  type Chambre { id: ID!, numero: String!, type: String!, prix: Float!, disponible: Boolean, notes: String }
  type Reservation { id: ID!, clientId: ID!, chambreId: ID!, debut: String!, fin: String!, notes: String }
  input ClientInput { id: ID, nom: String!, prenom: String, telephone: String, email: String!, notes: String }
  input ChambreInput { id: ID, numero: String!, type: String!, prix: Float!, disponible: Boolean, notes: String }
  input ReservationInput { id: ID, clientId: ID!, chambreId: ID!, debut: String!, fin: String!, notes: String }
  type Query {
    clients: [Client!]!, client(id: ID!): Client
    chambres: [Chambre!]!, chambre(id: ID!): Chambre
    reservations: [Reservation!]!, reservation(id: ID!): Reservation
  }
  type Mutation {
    saveClient(input: ClientInput!): Client!, deleteClient(id: ID!): Boolean!
    saveChambre(input: ChambreInput!): Chambre!, deleteChambre(id: ID!): Boolean!
    saveReservation(input: ReservationInput!): Reservation!, deleteReservation(id: ID!): Boolean!
  }
`;
function validate(type, input) {
  for (const [key, value] of Object.entries(input)) {
    if (typeof value === 'string' && key !== 'notes' && !value.trim()) throw new Error(key + ' is required');
  }
  if (type === 'Client' && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(input.email)) throw new Error('Invalid email');
  if (type === 'Chambre' && (!Number.isFinite(input.prix) || input.prix < 0)) throw new Error('Invalid price');
  if (type === 'Reservation' && (!/^\d{4}-\d{2}-\d{2}$/.test(input.debut) || !/^\d{4}-\d{2}-\d{2}$/.test(input.fin) || !Number.isFinite(Date.parse(input.debut)) || !Number.isFinite(Date.parse(input.fin)) || input.fin <= input.debut)) throw new Error('Invalid date range');
}
const resolvers = { Query: {}, Mutation: {} };
for (const [type, { table, fields }] of Object.entries(definitions)) {
  const names = Object.keys(fields);
  const select = ['id', ...names.map(n => '"' + fields[n] + '" AS "' + n + '"')].join(', ');
  const lower = type.toLowerCase();
  resolvers.Query[lower] = async (_, { id }) => (await pool.query('SELECT ' + select + ' FROM ' + table + ' WHERE id=$1', [id])).rows[0] ?? null;
  resolvers.Query[type === 'Chambre' ? 'chambres' : lower + 's'] = async () => (await pool.query('SELECT ' + select + ' FROM ' + table + ' ORDER BY id')).rows;
  resolvers.Mutation['save' + type] = async (_, { input }) => {
    validate(type, input);
    if (type === 'Reservation') {
      const refs = await pool.query('SELECT EXISTS(SELECT 1 FROM client WHERE id=$1) AS client, EXISTS(SELECT 1 FROM chambre WHERE id=$2) AS chambre', [input.clientId, input.chambreId]);
      if (!refs.rows[0].client || !refs.rows[0].chambre) throw new Error('Client or chambre not found');
    }
    const values = names.map(n => input[n] ?? (n === 'disponible' ? true : null));
    const columns = names.map(n => fields[n]);
    const sql = input.id
      ? 'UPDATE ' + table + ' SET ' + columns.map((c,i) => c + '=$' + (i+1)).join(',') + ' WHERE id=$' + (values.length+1) + ' RETURNING ' + select
      : 'INSERT INTO ' + table + ' (' + columns.join(',') + ') VALUES (' + values.map((_,i) => '$' + (i+1)).join(',') + ') RETURNING ' + select;
    if (input.id) values.push(input.id);
    const result = await pool.query(sql, values);
    if (!result.rows[0]) throw new Error('Resource not found');
    return result.rows[0];
  };
  resolvers.Mutation['delete' + type] = async (_, { id }) => {
    if (type !== 'Reservation') {
      const column = type === 'Client' ? 'client_id' : 'chambre_id';
      const refs = await pool.query('SELECT 1 FROM reservation WHERE ' + column + '=$1 LIMIT 1', [id]);
      if (refs.rowCount) throw new Error('Resource has reservations');
    }
    return (await pool.query('DELETE FROM ' + table + ' WHERE id=$1', [id])).rowCount > 0;
  };
}
const server = new ApolloServer({ typeDefs, resolvers });
const { url } = await startStandaloneServer(server, { listen: { port: Number(process.env.GRAPHQL_PORT ?? 14001), host: '127.0.0.1' } });
console.log('GraphQL: ' + url);
