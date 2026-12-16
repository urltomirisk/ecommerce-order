const express = require('express');
const cors = require('cors');
const path = require('path');
const pool = require('./db');

const app = express();
const PORT = 3000;

app.use(cors());
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

const SELECT_FIELDS =
    'id, customer_name AS "customerName", product, total_price::float8 AS "totalPrice"';

function validateOrder(body) {
    const { customerName, product, totalPrice } = body;
    if (typeof customerName !== 'string' || customerName.trim() === '') {
        return 'customerName is required';
    }
    if (typeof product !== 'string' || product.trim() === '') {
        return 'product is required';
    }
    const price = Number(totalPrice);
    if (totalPrice === '' || totalPrice === null || Number.isNaN(price) || price < 0) {
        return 'totalPrice must be a non-negative number';
    }
    return null;
}

app.get('/items', async (req, res) => {
    try {
        const result = await pool.query(`SELECT ${SELECT_FIELDS} FROM orders ORDER BY id`);
        res.json(result.rows);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.get('/items/:id', async (req, res) => {
    try {
        const result = await pool.query(`SELECT ${SELECT_FIELDS} FROM orders WHERE id = $1`, [
            req.params.id
        ]);
        if (result.rows.length === 0) {
            return res.status(404).json({ error: 'Order not found' });
        }
        res.json(result.rows[0]);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.post('/items', async (req, res) => {
    const error = validateOrder(req.body);
    if (error) {
        return res.status(400).json({ error });
    }
    try {
        const { customerName, product, totalPrice } = req.body;
        const result = await pool.query(
            `INSERT INTO orders (customer_name, product, total_price)
       VALUES ($1, $2, $3)
       RETURNING ${SELECT_FIELDS}`,
            [customerName.trim(), product.trim(), Number(totalPrice)]
        );
        res.status(201).json(result.rows[0]);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.put('/items/:id', async (req, res) => {
    const error = validateOrder(req.body);
    if (error) {
        return res.status(400).json({ error });
    }
    try {
        const { customerName, product, totalPrice } = req.body;
        const result = await pool.query(
            `UPDATE orders
       SET customer_name = $1, product = $2, total_price = $3
       WHERE id = $4
       RETURNING ${SELECT_FIELDS}`,
            [customerName.trim(), product.trim(), Number(totalPrice), req.params.id]
        );
        if (result.rows.length === 0) {
            return res.status(404).json({ error: 'Order not found' });
        }
        res.json(result.rows[0]);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.delete('/items/:id', async (req, res) => {
    try {
        const result = await pool.query('DELETE FROM orders WHERE id = $1', [req.params.id]);
        if (result.rowCount === 0) {
            return res.status(404).json({ error: 'Order not found' });
        }
        res.json({ message: 'Order deleted' });
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.listen(PORT, () => {
    console.log(`Server running at http://localhost:${PORT}`);
});