const { Pool } = require('pg');

const pool = new Pool({
  host: 'localhost',
  port: 54321,
  user: 'postgres',
  password: '54321',
  database: 'ecommerce_db'
});

module.exports = pool;