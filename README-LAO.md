# ແອັບຈັດການອໍເດີ & ສະຕັອກ — ຮ້ານນ້ຳດື່ມເພັດສະຫວັນ (Android APK)

## ວິທີສ້າງໄຟລ໌ `.apk` ຟຣີຜ່ານ GitHub Actions (ບໍ່ຕ້ອງລົງໂປຣແກຣມໃນຄອມ)

1. ແຕກໄຟລ໌ ZIP ນີ້ອອກມາ.
2. ເຂົ້າເວັບ [github.com](https://github.com) ແລ້ວສ້າງ Repository ໃໝ່ (ຕັ້ງຊື່ເຊັ່ນ `phetsavanh-water-app`).
3. ອັບໂຫຼດໄຟລ໌ ແລະ ໂຟນເດີທັງໝົດໃນນີ້ (ລວມທັງໂຟນເດີ `.github`) ຂຶ້ນໄປໃນ Repository.
4. ກົດແຖບ **Actions** ດ້ານເທິງ -> ເລືອກ **Build Phetsavanh Water APK** -> ລໍຖ້າປະມານ 1-2 ນາທີ ຈົນຂຶ້ນເຄື່ອງໝາຍຖືກສີຂຽວ.
5. ກົດເຂົ້າໄປໃນຮອບ Build ນັ້ນ ແລ້ວເລື່ອນລົງລຸ່ມສຸດທີ່ຫົວຂໍ້ **Artifacts** -> ກົດດາວໂຫຼດ **PhetsavanhWater-APK** (ຈະໄດ້ໄຟລ໌ `PhetsavanhWater-v1.0.apk`).

## ວິທີຕິດຕັ້ງລົງ OPPO Reno 15 (ColorOS)

1. ສົ່ງໄຟລ໌ `PhetsavanhWater-v1.0.apk` ເຂົ້າໂທລະສັບ OPPO Reno 15 (ຜ່ານ WhatsApp, Google Drive ຫຼື ສາຍ USB).
2. ກົດເປີດໄຟລ໌ `.apk` ໃນແອັບ **My Files (ໄຟລ໌ຂອງຂ້ອຍ)**.
3. ຖ້າລະບົບຖາມສິດ ໃຫ້ກົດ **Settings (ຕັ້ງຄ່າ)** -> ເປີດ **Allow from this source (ອະນຸຍາດຈາກແຫຼ່ງນີ້)** -> ກັບມາກົດ **Install (ຕິດຕັ້ງ)**.
4. ຕິດຕັ້ງສຳເລັດແລ້ວ ເປີດໃຊ້ງານໄດ້ທັນທີ!

## ວິທີເຊື່ອມຕໍ່ Google Sheets (ທາງເລືອກ)

1. ເປີດໄຟລ໌ Google Sheets ຂອງຮ້ານ -> ກົດ **Extensions > Apps Script**.
2. ກັອບປີ້ໂຄ້ດຈາກໄຟລ໌ `google-apps-script/Code.gs` ໄປວາງແລ້ວກົດ Save.
3. ກົດ **Deploy > New deployment > Web app** (Execute as: `Me`, Who has access: `Anyone`).
4. ກັອບປີ້ URL ທີ່ໄດ້ໄປວາງໃນໜ້າ **ຕັ້ງຄ່າ & Sync** ພາຍໃນແອັບ.
