const { body } = require('express-validator');

exports.createHewan = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .isNumeric().withMessage('Harga harus berupa angka')
    .custom(val => Number(val) > 0).withMessage('Harga harus lebih dari 0'),
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isISO8601().withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
];

exports.updateHewan = [
  body('nama').optional().trim().notEmpty().withMessage('Nama hewan tidak boleh kosong'),
  body('jenis').optional().trim().notEmpty().withMessage('Jenis hewan tidak boleh kosong'),
  body('harga')
    .optional()
    .isNumeric().withMessage('Harga harus berupa angka')
    .custom(val => Number(val) > 0).withMessage('Harga harus lebih dari 0'),
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isISO8601().withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
];