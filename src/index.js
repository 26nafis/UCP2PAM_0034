const express = require('express');
const { connectDB, db } = require('./models');
const routes = require('./routes/v1');
require('dotenv').config();

const app = express();
app.use(express.json());
app.get('/health', async (req, res) => {
  try {
    await db.sequelize.authenticate();
    
    res.status(200).json({
      status: 'UP',
      message: 'Server and Database are running smoothly',
      timestamp: new Date().toISOString(),
      database: 'Connected'
    });
  } catch (error) {
    res.status(503).json({
      status: 'DOWN',
      message: 'Database connection failed',
      timestamp: new Date().toISOString(),
      error: error.message
    });
  }
});
app.use('/api/v1', routes);

// 404 handler untuk endpoint tidak ditemukan
app.use((req, res) => {
  res.status(404).json({
    success: false,
    message: `Endpoint ${req.method} ${req.originalUrl} tidak ditemukan`
  });
});

// Global error handler (termasuk error JSON parsing)
app.use((err, req, res, next) => {
  if (err instanceof SyntaxError && err.status === 400 && 'body' in err) {
    return res.status(400).json({
      success: false,
      message: 'Format JSON pada request body tidak valid'
    });
  }
  console.error('Unhandled Error:', err);
  res.status(err.statusCode || 500).json({
    success: false,
    message: err.message || 'Terjadi kesalahan pada server'
  });
});

connectDB();

const PORT = process.env.PORT || 3000;
app.listen(PORT, '0.0.0.0', () => {
  console.log(`Server running on http://0.0.0.0:${PORT}`);
});