const { body } = require('express-validator');

/**
 * Validasi payload hewan.
 * - tanggal_lahir opsional (boleh null / string kosong)
 * - status dibatasi enum sesuai model Sequelize
 */
const hewanRules = [
  body('nama')
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis')
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .notEmpty().withMessage('Harga wajib diisi')
    .bail()
    .isInt({ min: 1 }).withMessage('Harga harus berupa angka lebih dari 0'),
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isDate().withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual')
];

exports.createHewan = hewanRules;
exports.updateHewan = hewanRules;
