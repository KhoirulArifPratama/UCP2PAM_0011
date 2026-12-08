const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const hewanValidation = require('../../validations/hewan.validation');
const validate = require('../../middlewares/validate.middleware');
const authMiddleware = require('../../middlewares/auth.middleware');

// Authorization: seluruh route katalog wajib menyertakan JWT yang valid.
router.use(authMiddleware);

router.get('/', hewanController.getMany);
router.get('/:id', hewanController.getOne);
router.post('/', hewanValidation.createHewan, validate, hewanController.create);
router.put('/:id', hewanValidation.updateHewan, validate, hewanController.update);
router.delete('/:id', hewanController.remove);

module.exports = router;
