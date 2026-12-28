# Xiao Generate HMAC — Prompt Package

Isi ZIP:
- `PROMPT_GOOGLE_AI_STUDIO.md`: prompt lengkap untuk ditempel ke Google AI Studio.
- `LAYOUT_PREVIEW.html`: referensi visual susunan kolom dan layar aplikasi.

Cara pakai:
1. Ekstrak ZIP.
2. Buka `LAYOUT_PREVIEW.html` untuk melihat susunan UI.
3. Upload kedua file ke Google AI Studio atau tempel isi prompt Markdown.
4. Jangan pernah memasukkan ADMIN_HMAC_SECRET produksi ke Google AI Studio.

Catatan keamanan:
Jika ADMIN_HMAC_SECRET adalah shared secret permanen yang sama dengan Worker, memasukkannya ke APK klien berisiko karena APK dapat dianalisis. Prompt meminta secret hanya dimasukkan sementara oleh administrator, tidak disimpan permanen, dan tidak dikirim melalui jaringan. Untuk keamanan lebih kuat, pertimbangkan desain challenge-response berbasis kunci publik atau kredensial admin sementara.
