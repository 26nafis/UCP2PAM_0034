const { db } = require('../models');
const { Op } = require('sequelize');

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const cleanPayload = {
        nama: payload.nama,
        jenis: payload.jenis,
        tanggal_lahir: payload.tanggal_lahir || null,
        harga: Number(payload.harga),
        status: payload.status || 'tersedia'
      };
      const hewan = await db.Hewan.create(cleanPayload, { transaction: t });

      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll(filters = {}) {
    const where = {};
    const keyword = (filters.search || filters.q || '').trim();

    if (keyword) {
      where[Op.or] = [
        { nama: { [Op.like]: `%${keyword}%` } },
        { jenis: { [Op.like]: `%${keyword}%` } }
      ];
    }

    if (filters.status && ['tersedia', 'terjual'].includes(filters.status)) {
      where.status = filters.status;
    }

    return await db.Hewan.findAll({
      where,
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) {
      const err = new Error('Hewan tidak ditemukan');
      err.statusCode = 404;
      throw err;
    }
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);

      const updateData = {};
      if (payload.nama !== undefined) updateData.nama = payload.nama;
      if (payload.jenis !== undefined) updateData.jenis = payload.jenis;
      if (payload.tanggal_lahir !== undefined) {
        updateData.tanggal_lahir = payload.tanggal_lahir || null;
      }
      if (payload.harga !== undefined) updateData.harga = Number(payload.harga);
      if (payload.status !== undefined) updateData.status = payload.status;

      const updatedHewan = await hewan.update(updateData, { transaction: t });

      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });

      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;