/**
 * Handler 404: dipanggil ketika tidak ada route yang cocok.
 */
const notFoundHandler = (req, res) => {
  res.status(404).json({
    success: false,
    message: `Route ${req.method} ${req.originalUrl} tidak ditemukan`
  });
};

/**
 * Global error handler: menangkap error yang tidak tertangani di controller
 * (termasuk body JSON yang tidak valid) dan mengembalikan format konsisten.
 */
const errorHandler = (err, req, res, next) => {
  // Body JSON rusak dari express.json()
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({
      success: false,
      message: 'Body request bukan JSON yang valid'
    });
  }

  console.error('[ERROR]', err);

  const statusCode = err.statusCode || 500;
  res.status(statusCode).json({
    success: false,
    message: statusCode === 500
      ? 'Terjadi kesalahan pada server'
      : err.message
  });
};

module.exports = { notFoundHandler, errorHandler };
