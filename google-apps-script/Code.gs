/**
 * Google Apps Script ສຳລັບເຊື່ອມຕໍ່ແອັບ ຮ້ານນ້ຳດື່ມເພັດສະຫວັນ ກັບ Google Sheets
 * ວິທີຕິດຕັ້ງ:
 * 1. ເປີດ Google Sheets ຂອງຮ້ານ -> Extensions -> Apps Script
 * 2. ວາງໂຄ້ດນີ້ແລ້ວກົດ Save
 * 3. ກົດ Deploy -> New deployment -> Web app
 *    - Execute as: Me
 *    - Who has access: Anyone
 * 4. ກັອບປີ້ Web App URL ໄປວາງໃນໜ້າ "ຕັ້ງຄ່າ & Sync" ຂອງແອັບ
 */

function getOrCreateSheet(ss, name, headers) {
  var sheet = ss.getSheetByName(name);
  if (!sheet) {
    sheet = ss.insertSheet(name);
    sheet.appendRow(headers);
    sheet.getRange(1, 1, 1, headers.length).setFontWeight('bold');
  }
  return sheet;
}

function doGet(e) {
  try {
    var ss = SpreadsheetApp.getActiveSpreadsheet();
    var prodSheet = getOrCreateSheet(ss, 'App_Products', ['ID', 'Name', 'Size', 'PackQty', 'Price', 'Stock', 'Note']);
    var orderSheet = getOrCreateSheet(ss, 'App_Orders', ['ID', 'Date', 'Customer', 'Phone', 'Address', 'ItemsJSON', 'Subtotal', 'DeliveryFee', 'Discount', 'Total', 'PayStatus', 'DelivStatus']);

    var prodRows = prodSheet.getDataRange().getValues();
    var products = [];
    for (var i = 1; i < prodRows.length; i++) {
      if (!prodRows[i][0]) continue;
      products.push({
        id: String(prodRows[i][0]),
        name: String(prodRows[i][1]),
        size: String(prodRows[i][2]),
        pack: String(prodRows[i][3]),
        price: Number(prodRows[i][4]) || 0,
        stock: Number(prodRows[i][5]) || 0,
        note: String(prodRows[i][6] || '')
      });
    }

    var orderRows = orderSheet.getDataRange().getValues();
    var orders = [];
    for (var j = 1; j < orderRows.length; j++) {
      if (!orderRows[j][0]) continue;
      var items = [];
      try { items = JSON.parse(orderRows[j][5]); } catch (err) {}
      orders.push({
        id: String(orderRows[j][0]),
        date: String(orderRows[j][1]),
        customer: String(orderRows[j][2]),
        phone: String(orderRows[j][3]),
        address: String(orderRows[j][4]),
        items: items,
        subtotal: Number(orderRows[j][6]) || 0,
        deliveryFee: Number(orderRows[j][7]) || 0,
        discount: Number(orderRows[j][8]) || 0,
        total: Number(orderRows[j][9]) || 0,
        payStatus: String(orderRows[j][10] || 'paid'),
        delivStatus: String(orderRows[j][11] || 'pending')
      });
    }

    return ContentService
      .createTextOutput(JSON.stringify({ status: 'ok', products: products, orders: orders }))
      .setMimeType(ContentService.MimeType.JSON);
  } catch (err) {
    return ContentService
      .createTextOutput(JSON.stringify({ status: 'error', message: err.toString() }))
      .setMimeType(ContentService.MimeType.JSON);
  }
}

function doPost(e) {
  try {
    var payload = JSON.parse(e.postData.contents);
    var ss = SpreadsheetApp.getActiveSpreadsheet();

    if (payload.products && Array.isArray(payload.products)) {
      var prodSheet = getOrCreateSheet(ss, 'App_Products', ['ID', 'Name', 'Size', 'PackQty', 'Price', 'Stock', 'Note']);
      if (prodSheet.getLastRow() > 1) {
        prodSheet.getRange(2, 1, prodSheet.getLastRow() - 1, 7).clearContent();
      }
      var pRows = payload.products.map(function(p) {
        return [p.id, p.name, p.size, p.pack, p.price, p.stock, p.note || ''];
      });
      if (pRows.length > 0) {
        prodSheet.getRange(2, 1, pRows.length, 7).setValues(pRows);
      }
    }

    if (payload.orders && Array.isArray(payload.orders)) {
      var orderSheet = getOrCreateSheet(ss, 'App_Orders', ['ID', 'Date', 'Customer', 'Phone', 'Address', 'ItemsJSON', 'Subtotal', 'DeliveryFee', 'Discount', 'Total', 'PayStatus', 'DelivStatus']);
      if (orderSheet.getLastRow() > 1) {
        orderSheet.getRange(2, 1, orderSheet.getLastRow() - 1, 12).clearContent();
      }
      var oRows = payload.orders.map(function(o) {
        return [
          o.id, o.date, o.customer, o.phone, o.address,
          JSON.stringify(o.items || []),
          o.subtotal, o.deliveryFee, o.discount, o.total,
          o.payStatus, o.delivStatus
        ];
      });
      if (oRows.length > 0) {
        orderSheet.getRange(2, 1, oRows.length, 12).setValues(oRows);
      }
    }

    return ContentService
      .createTextOutput(JSON.stringify({ status: 'ok', syncedAt: new Date().toISOString() }))
      .setMimeType(ContentService.MimeType.JSON);
  } catch (err) {
    return ContentService
      .createTextOutput(JSON.stringify({ status: 'error', message: err.toString() }))
      .setMimeType(ContentService.MimeType.JSON);
  }
}
