# DebloatMyPhone

แอปพลิเคชัน Android (Kotlin + Jetpack Compose / Material 3) สำหรับตรวจสอบเฟิร์มแวร์, จัดการ Bloatware แฝง, ล้างไฟล์ขยะ, ปรับจูนประสิทธิภาพ และแปลงโค้ดแอปเป็น Native Machine Code (ART AOT) โดยรองรับทั้ง **Shizuku (ไม่ต้อง Root)** และ **Root (`su`)**

---

## ความสามารถหลัก (Features)

1. **ตรวจสอบเฟิร์มแวร์และสุขภาพเครื่อง (Firmware & System Inspector)**
   - แสดงคะแนนสุขภาพเครื่อง (Health Score), RAM, Storage และสถานะแบตเตอรี่/อุณหภูมิ
   - ตรวจสอบ OEM ROM (HyperOS / MIUI / One UI / ColorOS / Vivo / AOSP), Android/API level, Security Patch (พร้อมแจ้งเตือนเมื่อเก่าเกิน 180 วัน), Kernel, SELinux, Bootloader / Verified Boot, Project Treble และ A/B Slot
2. **ตรวจจับและจัดการ Bloatware (7 หมวด + Heuristic Scanner)**
   - ครอบคลุม 7 หมวดหลัก:
     - บริการโฆษณา (เช่น `com.miui.msa.global`)
     - แทร็กเกอร์และ Telemetry (เช่น `com.miui.analytics`)
     - แอปสโตร์ของยี่ห้อ (เช่น `com.xiaomi.mipicks`)
     - แอปเบื้องหลัง / Quick Apps (เช่น `com.miui.hybrid`, `com.miui.hybrid.accessory`)
     - บริการเก็บ Log ข้อผิดพลาด (เช่น `com.miui.bugreport`)
     - บริการเบื้องหลัง Facebook (`com.facebook.services`, `com.facebook.system`, `com.facebook.appmanager`)
     - เกม / สมุดโทรศัพท์ / พาร์ทเนอร์ (เช่น `com.xiaomi.glgm`, `com.miui.yellowpage`, `com.booking`, `com.google.android.videos`, `com.google.android.apps.tachyon`)
   - แบ่งระดับความเสี่ยง (`Safe` / `Caution` / `Danger`) พร้อมคำเตือนภาษาไทย/อังกฤษ
   - รองรับ **Freeze** (`pm disable-user --user 0`), **Uninstall User 0** (`pm uninstall -k --user 0`), **Restore** (`cmd package install-existing` + `pm enable`), ทำแบบกลุ่ม และ **Export/Import โปรไฟล์ JSON**
3. **ล้างไฟล์ขยะ & Tune ประสิทธิภาพ (Cleaner & Performance Tuner)**
   - ล้างแคชทุกแอปผ่าน `pm trim-caches` (Shizuku/Root)
   - สแกนและติ๊กเลือกลบไฟล์ `.log`, `.tmp`, `.thumbnails`, `.apk` ตกค้าง และโฟลเดอร์ว่าง
   - โปรไฟล์ปรับจูน 4 แบบ (`Balanced`, `Performance`, `Battery Saver`, `Default`) + ปรับ Animation Scale + จำกัดการทำงานเบื้องหลัง (`am set-standby-bucket`)
   - โหมดผู้เชี่ยวชาญ `[ROOT]` (ปิดไว้เป็นค่าเริ่มต้น): ปรับ `vm.swappiness` / ดู ZRAM และล้าง `/data/tombstones`, `/data/anr`
4. **แปลงโค้ดเป็น Native Machine Code (ART AOT Compiler)**
   - รัน `cmd package compile -m <mode> -f <pkg>` รองรับโหมด `speed-profile`, `speed`, `everything`
   - เลือกได้ทั้ง User Apps, ทั้งเครื่อง (`-a`), หรือรายแอป พร้อม `bg-dexopt-job`, สถานะ Real-time และปุ่มยกเลิก
5. **รายงานผล Before / After & การตั้งค่า**
   - เปรียบเทียบค่า Baseline ก่อน/หลังปรับแต่ง พร้อมบันทึก Log คำสั่ง
   - ส่งออกรายงานเป็นไฟล์ `.md`, `.txt`, `.json`
   - รองรับ 2 ภาษา (ไทย / English) และธีม Material You (System / Light / Dark)

---

## ความต้องการของระบบ (Requirements)

- **Android 11 (API 30) ขึ้นไป** (Target SDK 35 / Android 15)
- **Shizuku** (สำหรับเครื่องที่ไม่ Root — เปิดใช้งานผ่าน Wireless Debugging หรือ ADB) หรือ **Root (Magisk / KernelSU / APatch)**
- *หมายเหตุสำหรับ Xiaomi MIUI / HyperOS*: หากใช้ Shizuku ให้เปิด **"การแก้ไขข้อบกพร่อง USB (การตั้งค่าความปลอดภัย)"** (*USB debugging (Security settings)*) ใน Developer Options ด้วย

---

## วิธี Build จากซอร์สโค้ด

```bash
# รัน Unit Tests
./gradlew testDebugUnitTest

# Build ไฟล์ Debug APK
./gradlew assembleDebug
```

ไฟล์ APK ที่ได้จะอยู่ที่ `app/build/outputs/apk/debug/app-debug.apk`
