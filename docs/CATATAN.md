# Catatan Pengembangan Langit Senja

Salinan di repo dari Claude Doc "Catatan Pengembangan Langit Senja". Diperbarui setiap tahap.
Sesi berikutnya: baca bagian **Berikutnya** dulu.

## Status (19 Des 2026)

| Bagian | Status |
| --- | --- |
| Menu awal (Mulai Baru, Lanjutkan, Muat, Pengaturan, Keluar) | Berfungsi, ada musik tema |
| Mesin cerita (waktu, uang, tanda, 5 hari, 4 akhir) | Berfungsi, 11 unit test |
| Layar HP (jam, saran, ikon, dock, cari) | Berfungsi |
| Notifikasi (banner, panel, badge, ketuk membuka aplikasi) | Berfungsi |
| 15 aplikasi | Semua berfungsi (lihat tabel di bawah) |
| 4 tema + ukuran ikon/teks + bentuk ikon | Berfungsi |
| Musik dan efek suara (synth dalam kode) | Berfungsi |
| Uji emulator (foto layar asli di docs/screenshots) | Berjalan di setiap push |
| Gambar asli (SpriteCook) | Tempat sudah disiapkan di app/src/main/assets/art/ |

## Arti setiap aplikasi di dalam game

| Aplikasi | Fungsi di cerita |
| --- | --- |
| ChatApp | Pesan dari 5 tokoh, pilih balasan, pilihan mengubah cerita |
| Telepon | Panggilan masuk dari tokoh (angkat atau tolak), menelepon kontak, riwayat |
| Pay | Saldo, kirim uang ke kontak (mis. traktir es krim Aira), riwayat transaksi |
| Kerja | Pekerjaan kantor per hari: mini-game urut angka dan cocokkan dokumen, gaji masuk Pay, memakan waktu |
| Kalender | 5 hari sampai purnama, acara, cuaca, tunggu 1 jam, tidur ke hari berikutnya |
| Surel | Kotak masuk, baca, balas dengan aksi (mis. kirim lamaran), hapus |
| Berita | Kabar kota per hari, ada gambar |
| Cuaca | Cuaca hari ini dan prakiraan; hujan menutup jalan ke bukit |
| Peta | Peta kota, buka/tutup, waktu perjalanan, pergi memicu adegan visual novel |
| Kamera | Memotret tempat sekarang; foto tertentu membuka kenangan |
| Galeri | Foto sendiri dan 12 kenangan cerita |
| Memo | Tulis, ubah, hapus catatan (ikut tersimpan) |
| Jelajah | Peramban dengan situs dalam game, tautan, toko (beli hadiah dengan Pay) |
| Musik | Pemutar lagu game, lagu baru terbuka lewat cerita |
| Pengaturan | Tema, ukuran, bentuk ikon, pengaturan game, simpan, kredit, menu utama |

## Akhir cerita

| Akhir | Syarat |
| --- | --- |
| Menyusul | Kirim lamaran + kedekatan dengan Aira 4 atau lebih |
| Janji di Bawah Bulan | Kedekatan 3 atau lebih |
| Perpisahan | Datang ke festival tapi kedekatan rendah |
| Terlambat | Tidur di malam purnama tanpa datang ke festival |

## Berikutnya

1. Tinjauan sebagai pemain dari foto layar emulator, perbaiki yang kurang (tahap 6).
2. Cek aksesibilitas: kontras teks, ukuran sentuh minimal 48dp, contentDescription.
3. Pasang gambar SpriteCook saat file muncul di /mnt/project-files/game/art/ (salin ke app/src/main/assets/art/ dengan nama di art/Art.kt).
4. Tambah isi cerita setelah hari 5 atau rute tokoh lain (Bima, Dita).
5. Simpan cepat di menu HP, statistik permainan, daftar akhir cerita yang ditemukan.

## Catatan proses

| Tanggal | Hal | Catatan |
| --- | --- | --- |
| 19 Des 2026 | Aksesibilitas | Kontras teks diperiksa dengan rumus WCAG; warna yang kurang dari 4,5:1 (mis. teks hijau Pay di tema Fajar, tombol hijau) kini otomatis digelapkan. Tombol minimal 46dp. Pembaca layar membaca jumlah notifikasi di ikon dan nilai slider/saklar. |
| 19 Des 2026 | Tahap 3-5 | 15 aplikasi, notifikasi, tema, audio. Build lolos. Emulator menemukan crash di wallpaper Neon (indeks negatif di pratinjau kecil), sudah diperbaiki. |
| 19 Des 2026 | Tahap 2 | Mesin cerita murni Kotlin dengan 11 unit test (akhir cerita, simpan/muat, hujan, kerja, uang). |
| 19 Des 2026 | Tahap 1 | Emulator Android 11 di Actions memotret layar, foto disimpan di docs/screenshots. |
| 19 Des 2026 | Plugin | GameGene dan SpriteCook gagal tersambung di sesi pengerjaan; riset lewat web. |
