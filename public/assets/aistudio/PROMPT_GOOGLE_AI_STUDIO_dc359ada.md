# GOOGLE AI STUDIO — BUILD SPECIFICATION
# Xiao Generate HMAC

Bertindak sebagai Senior Android Java Engineer, Android UI/Material 3 Designer, dan Application Security Engineer.

Bangun aplikasi Android native bernama **Xiao Generate HMAC**. Aplikasi ini adalah alat administrator terpisah untuk menghasilkan HMAC-SHA256 yang kompatibel dengan protokol autentikasi administrator Xiao Ai Cloudflare Worker.

PENTING: Jadikan `LAYOUT_PREVIEW.html` dalam paket ini sebagai referensi susunan visual layar. Implementasikan ulang secara native Android, bukan WebView.

## A. Identitas dan teknologi

- App name / label: `Xiao Generate HMAC`
- Package name: `com.xiaoai.generatehmac`
- Android Native, bahasa Java saja.
- JDK 21 untuk menjalankan toolchain build.
- Android Gradle Plugin dan Gradle harus dipilih dalam versi yang saling kompatibel.
- Java source/target compatibility gunakan versi yang didukung AGP modern (utamakan Java 17 atau 21 setelah diverifikasi). Jangan memaksakan Java 4/5.
- UI: Material Design 3 menggunakan komponen Android Views/XML dan Material Components yang kompatibel.
- DILARANG Kotlin, Jetpack Compose, Flutter, React Native, WebView.
- Minimize dependency dan ukuran APK.

## B. Tujuan dan alur utama

Pengguna adalah administrator yang memiliki otorisasi untuk mengakses sistem Xiao Ai.

Alur penggunaan:
1. Administrator memperoleh kredensial admin melalui prosedur resmi sistem Cloudflare/Xiao Ai.
2. Administrator memasukkan `ADMIN_HMAC_SECRET` pada kolom pertama.
3. Administrator menyalin data challenge dari APK Xiao Ai dengan format persis:
   `challenge_hex=...`
   `nonce=...`
4. Administrator menempelkan dua baris tersebut ke kolom kedua.
5. Aplikasi melakukan parsing otomatis dan mengisi nilai challenge dan nonce.
6. Administrator menekan `GENERATE SIGNATURE`.
7. Aplikasi menghitung signature secara lokal.
8. Administrator menekan `COPY SIGNATURE` untuk menyalin hanya hasil signature.

Jangan menganggap secret dapat diambil secara aman dari APK klien. Jangan membuat fitur untuk mengekstrak secret dari aplikasi pengguna. Jika sistem saat ini mengirim secret permanen ke aplikasi klien, tandai sebagai risiko kritis dan rekomendasikan perubahan arsitektur: secret hanya boleh dipegang administrator/server, tidak ditanam atau didistribusikan dalam APK. Aplikasi generator tidak boleh mengirim secret ke jaringan.

## C. Susunan layar — ikuti referensi visual

Satu layar utama yang dapat di-scroll pada layar kecil, dengan urutan:

1. Top app bar:
   - Judul `Xiao Generate HMAC`
   - Subjudul kecil `ADMIN SIGNATURE TOOL`
   - Ikon keamanan sederhana.

2. Card pertama — `ADMIN HMAC SECRET`
   - Label: `ADMIN_HMAC_SECRET`
   - Input satu baris, default tersembunyi.
   - Tombol ikon show/hide.
   - Helper text: `Masukkan secret admin yang sah. Tidak dikirim ke server.`
   - Jangan menampilkan secret pada log, analytics, crash report, clipboard, atau riwayat.
   - Jangan menyimpan secret secara permanen secara default.

3. Card kedua — `CHALLENGE DATA`
   - Label: `PASTE DATA FROM XIAO AI`
   - Text area multiline.
   - Placeholder:
     `challenge_hex=...`
     `nonce=...`
   - Tombol `PASTE & PARSE`.
   - Parsing otomatis juga boleh berjalan saat teks ditempel/diubah.
   - Tampilkan status parsing dan alasan kesalahan.
   - Setelah parse berhasil, tampilkan ringkasan challenge dan nonce dalam field read-only atau ringkasan yang jelas. Sediakan tombol salin terpisah hanya jika memang berguna; jangan mengubah nilai tanpa pemberitahuan.

4. Ringkasan validasi:
   - `CHALLENGE: VALID` atau alasan gagal.
   - `NONCE: VALID` atau alasan gagal.
   - `FORMAT: READY` hanya jika semua input valid.
   - Jangan menampilkan status `SERVER VERIFIED` karena aplikasi tidak memverifikasi server kecuali ada endpoint resmi dan protokol yang telah diberikan.

5. Tombol utama:
   - `GENERATE SIGNATURE`
   - Nonaktif sampai secret, challenge, dan nonce valid.

6. Card hasil:
   - Judul `HMAC-SHA256 SIGNATURE`
   - Hasil 64 karakter hex lowercase.
   - Tombol `COPY SIGNATURE`.
   - Setelah copy, tampilkan konfirmasi singkat.
   - Jangan menambahkan prefix, label, tanda kutip, atau newline ke nilai yang disalin.

7. Tombol sekunder:
   - `CLEAR ALL`
   - Hapus secret, challenge, nonce, dan hasil signature dari state layar.

8. Footer:
   - `Local generation • HMAC-SHA256`
   - `Xiao Ai Admin Utility`

## D. Format input dan parsing

Input paste yang harus diterima:
`challenge_hex=token_challange`
`nonce=token_nonce`

Catatan: `token_challange` dan `token_nonce` di atas hanya placeholder contoh, bukan nilai literal yang valid.

Aturan parser:
- Terima dua baris key=value.
- Nama key case-insensitive.
- Abaikan spasi di awal/akhir baris dan sekitar key/value.
- Terima urutan baris berbeda.
- Tolak key yang tidak dikenal jika berpotensi membuat input ambigu.
- Tolak key duplikat.
- Tolak challenge atau nonce yang hilang/kosong.
- Tolak nilai non-hex.
- Challenge harus tepat 128 karakter hex.
- Nonce harus tepat 24 karakter hex.
- Normalisasi nilai hex menjadi lowercase sebelum dipakai.
- Jangan pernah menebak atau mengisi nilai yang hilang.
- Tampilkan pesan kesalahan yang spesifik dan mudah dipahami.

## E. Algoritma — jangan ubah protokol

Gunakan HMAC-SHA256 dengan pesan UTF-8 persis:

`CHALLENGE_HEX:NONCE`

Rumus:
`HMAC-SHA256(ADMIN_HMAC_SECRET, CHALLENGE_HEX + ":" + NONCE)`

Implementasi Java menggunakan:
- `javax.crypto.Mac`
- `javax.crypto.spec.SecretKeySpec`
- `HmacSHA256`
- UTF-8 untuk secret dan pesan
- output lowercase hexadecimal, tepat 64 karakter.

Kompatibilitas yang diharapkan setara dengan:
`printf '%s' "${CHALLENGE}:${NONCE}" | openssl dgst -sha256 -hmac "$SECRET"`

Jangan menambahkan newline pada pesan yang ditandatangani. Jangan mengubah urutan challenge dan nonce, delimiter `:`, encoding, atau normalisasi selain yang secara eksplisit ditentukan di atas.

PENTING: Konfirmasi dengan kode Worker aktual sebelum menyatakan kompatibilitas penuh. Jangan mengasumsikan format backend hanya dari prompt ini.

## F. Keamanan

- HMAC dihitung sepenuhnya lokal; tidak ada network permission kecuali benar-benar diperlukan dan disetujui.
- Jangan mengirim `ADMIN_HMAC_SECRET`, challenge, nonce, atau signature ke telemetry/analytics.
- Jangan menulis data sensitif ke Logcat.
- Secret tidak disimpan permanen secara default.
- Bersihkan field secret ketika pengguna menekan `CLEAR ALL`, ketika aplikasi ditutup, dan saat lifecycle yang aman.
- Minimalkan waktu secret berada di memori; pahami bahwa Java String tidak dapat dijamin terhapus secara forensik.
- Jangan mengklaim Android Keystore otomatis melindungi secret yang sedang diketik. Jika fitur penyimpanan secret opsional dibuat, gunakan Android Keystore untuk mengenkripsi kunci penyimpanan dan minta persetujuan eksplisit.
- Jangan menyalin secret ke clipboard.
- Pertimbangkan `FLAG_SECURE` pada layar yang memuat secret; jelaskan dampaknya pada screenshot.
- Nonaktifkan backup data aplikasi yang dapat membawa secret.
- Jangan menyimpan signature dalam riwayat secara default.
- Jangan membuat tombol untuk mengirim signature otomatis ke endpoint yang belum diverifikasi.
- Jangan membuat endpoint, header, response, atau alur challenge baru yang tidak diberikan.

## G. Pengujian wajib

Buat unit test Java untuk:
1. Test vector HMAC-SHA256 yang diketahui.
2. Membandingkan output Java dengan OpenSSL untuk input uji yang sama.
3. Challenge 127 karakter ditolak.
4. Challenge 129 karakter ditolak.
5. Nonce 23 karakter ditolak.
6. Nonce 25 karakter ditolak.
7. Karakter non-hex ditolak.
8. Baris hilang ditolak.
9. Key duplikat ditolak.
10. Urutan baris terbalik tetap berhasil.
11. Spasi di sekitar key/value ditangani sesuai aturan.
12. Output tepat 64 karakter lowercase hex.
13. Secret tidak muncul dalam log atau clipboard.

Gunakan secret dan data dummy khusus pengujian. Jangan pernah meminta atau memasukkan secret produksi ke Google AI Studio, prompt, screenshot, source control, atau test fixture.

## H. Struktur proyek yang diharapkan

Contoh struktur:
- `app/src/main/java/com/xiaoai/generatehmac/MainActivity.java`
- `app/src/main/java/com/xiaoai/generatehmac/HmacGenerator.java`
- `app/src/main/java/com/xiaoai/generatehmac/ChallengeParser.java`
- `app/src/main/java/com/xiaoai/generatehmac/InputValidator.java`
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/values/themes.xml`
- Unit tests untuk parser dan generator.

Pisahkan UI, parser, validasi, dan algoritma. Hindari satu MainActivity yang terlalu besar.

## I. Hasil yang harus diberikan

1. Proyek Android Studio lengkap dan dapat dibangun.
2. Semua file source lengkap, bukan pseudocode.
3. Gradle wrapper dan konfigurasi yang kompatibel dengan JDK 21.
4. UI native Material 3 sesuai layout preview.
5. Unit test dan hasil pengujiannya.
6. Instruksi build APK langkah demi langkah.
7. Laporan asumsi dan hal yang masih perlu dicocokkan dengan Worker.
8. Daftar permission Android beserta alasan. Jika tidak perlu internet, jangan meminta INTERNET permission.

## J. Batas perubahan

- Jangan mengubah Cloudflare Worker.
- Jangan mengubah D1 Database.
- Jangan mengubah sistem voucher atau Device ID.
- Jangan mengarang kontrak API backend.
- Jangan mengklaim server telah memverifikasi signature hanya karena HMAC berhasil dihitung secara lokal.
- Jika detail protokol Worker belum tersedia, tandai sebagai `NEEDS BACKEND VERIFICATION` dan jangan menebak.

Prioritas tertinggi: kompatibilitas byte-for-byte dengan HMAC Worker, keamanan secret administrator, UI Material 3, dan build Android Java yang stabil.
