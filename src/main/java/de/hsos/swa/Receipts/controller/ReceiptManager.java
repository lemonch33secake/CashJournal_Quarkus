package de.hsos.swa.Receipts.controller;

import java.util.List;

import de.hsos.swa.Receipts.entity.Receipt;

/**
 * @author Zülal Bilgin
 */

public interface ReceiptManager {

    List<Receipt> getAll();

    Receipt getById(Long id);

    Receipt createByPhotoPath(Receipt receipt);

    Receipt createByInput(Receipt receipt);

    Receipt update(Receipt receipt);

    void remove(Receipt receipt);

}
