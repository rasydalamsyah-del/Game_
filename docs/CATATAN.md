# Catatan Pengembangan Langit Senja

Salinan di repo dari Claude Doc "Catatan Pengembangan Langit Senja". Diperbarui setiap tahap.
Sesi berikutnya: baca bagian **Berikutnya** dulu.

## Status (19 Des 2026)

| Bagian | Status |
| --- | --- |
| Menu awal (Mulai Baru, Lanjutkan, Muat, Pengaturan, Keluar) | Berfungsi, ada musik tema |
| Mesin cerita (waktu, uang, tanda, 5 hari, 4 akhir, rute Aira, Bima, Dita) | Berfungsi, percabangan per hari, 25 unit test |
| Peta Pilihan (semua keputusan per hari, ulangi dari awal hari) | Berfungsi, terbuka penuh setelah akhir pertama |
| 12 ilustrasi kenangan (digambar dalam kode, tiap adegan berbeda) | Berfungsi, bisa diganti gambar asli |
| Layar HP (jam, saran, ikon, dock, cari) | Berfungsi |
| Notifikasi (banner, panel, badge, ketuk membuka aplikasi) | Berfungsi |
| 15 aplikasi | Semua berfungsi (lihat tabel di bawah) |
| 4 tema + ukuran ikon/teks + bentuk ikon | Berfungsi |
| Musik dan efek suara (synth dalam kode) | Berfungsi |
| Uji emulator (foto layar asli di docs/screenshots) | Berjalan di setiap push |
| Gambar asli (SpriteCook) | Dipasang: potret Aira dan Bima, foto profil chat, wallpaper Senja, latar Bukit Senja sore dan malam |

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
| Menyusul | Kirim lamaran ATAU terima rekomendasi Pak Harun (rute Dita) + kedekatan dengan Aira 4 atau lebih |
| Janji di Bawah Bulan | Kedekatan 3 atau lebih |
| Perpisahan | Datang ke festival tapi kedekatan rendah |
| Terlambat | Tidur di malam purnama tanpa datang ke festival |

Setiap akhir diikuti epilog singkat untuk Bima, Dita, Pak Harun dan Ibu, tergantung hubunganmu dengan mereka.

## Rute teman

- **Bima (persahabatan):** ikut futsal hari 1, hibur dia hari 3 sore, datang ke Taman Kota hari 4 sore. Bima menawarkan tempat menumpang di Kota Pelabuhan.
- **Dita (pekerjaan):** bantu presentasi hari 2 (tugas Kerja "Presentasi bersama Dita"), selesaikan Laporan mingguan, lalu hari 4 Pak Harun mengirim surel rekomendasi ke kantor cabang Kota Pelabuhan.

## Peta cabang cerita (hari 1 sampai 5)

Setiap hari ada satu pilihan besar. Tiap cabang punya adegan, hadiah dan akibat sendiri, dan pilihan lama muncul lagi di festival dan epilog.

| Hari | Pilihan | Cabang A | Cabang B |
| --- | --- | --- | --- |
| 1 | Di Bukit Senja, setelah Aira bilang akan pindah | "Aku cari cara supaya kita tetap dekat": catatan Rencana di Memo, surel lowongan datang hari 2 | "Ayo nikmati minggu ini": Aira +1, adegan Pasar Malam hari 2 malam (gantungan kunci bulan, kenangan Pasar Malam) |
| 2 | Jam 16.00: Dita minta bantuan presentasi, padahal ada janji futsal | Bantu Dita: tugas Presentasi (gaji), jalan rekomendasi Pak Harun, Bima kecewa (-1, rute Bima tertutup) | Futsal dengan Bima: adegan futsal, Bima cerita, rute Bima terbuka |
| 3 | Siang hujan: Aira berkemas, Dita di Kafe Lentera | Bantu Aira: surat lama, alamat baru Aira di Memo | Ke Kafe: info lowongan, niat melamar |
| 4 | Jam 16.00: Stasiun bersama Aira atau latihan Bima | Stasiun: tiket peron, kenangan Tiket Peron, epilog mengantar di peron | Taman dengan Bima: tawaran tempat tinggal di Kota Pelabuhan |
| 5 | Festival, sebelum lentera terbang | "Aku akan menyusulmu" (perlu kedekatan 4 dan satu jalan: lamaran, rekomendasi, atau tawaran Bima) | "Purnama berikutnya" (janji), atau saat kedekatan rendah: "Terima kasih" / "Jangan pergi" |

Jalan ke Kota Pelabuhan ada tiga: lamaran (Kafe atau lowongan awal), rekomendasi Pak Harun (rute Dita), atau tempat tinggal dari Bima. Semua cabang dan keempat akhir dites dengan main otomatis satu minggu penuh (AutoPlay, 8 gaya main).

## Berikutnya

Antrean kerja. Yang selesai pindah ke Catatan proses; temuan baru masuk di sini.

1. Uji ketuk: kirim foto ke Aira lewat Kamera dan Galeri, buka profil, lalu futsal sore Hari 2.
2. Banner aplikasi lain (mis. Kerja) masih menutupi judul obrolan sebentar; pertimbangkan menunda banner non-chat saat obrolan terbuka.
3. Tinjau foto Android 15 bila ada emulator API 35 di Actions (sekarang API 30).
4. Latar gambar asli untuk Pasar Malam dan Stasiun, dan ekspresi untuk potret asli, bila ada kredit SpriteCook.
5. Petunjuk "???" sudah ada; tinjau apakah catatan akibat di Peta Pilihan terlalu membocorkan.

## Catatan proses

| Tanggal | Hal | Catatan |
| --- | --- | --- |
| 20 Des 2026 | Ide chat Rudi | Satu pertanyaan pada satu waktu (pertanyaan orang lain ditahan sampai dijawab), deadline Pak Harun otomatis ke Memo, profil tokoh dari judul obrolan, pertanyaan Dita laut atau hutan dengan kelanjutan dan epilog, kirim foto dari Galeri dan tokoh menanggapi tempatnya. 25 tes. |
| 20 Des 2026 | Uji ketuk dan tinjauan rutin | Emulator memainkan game seperti pemain dari menu sampai pagi Hari 2 (game versi debug menulis daftar tombolnya sendiri karena dump UI Android tidak pernah selesai saat ada animasi). Ringkasan Akhir Hari, Simpan di adegan, kepekatan kotak teks, Saran saat ada percabangan, pilihan lama kembali di chat, foto profil wajah untuk Dita, Pak Harun, Ibu. Aman dari cutout dan bilah navigasi Android 15. |
| 20 Des 2026 | Percabangan cerita | Satu pilihan besar per hari dengan adegan dan hadiah sendiri, pilihan akhir di festival, Pasar Malam, kenangan Pasar Malam dan Tiket Peron, catatan akibat setelah memilih. Gambar SpriteCook untuk potret, foto profil, wallpaper Senja dan latar bukit. Potret digelapkan saat diam (tidak tembus pandang), 4 ekspresi wajah, kartu akhir dengan petunjuk, Kalender bisa diketuk, Tunggu sampai acara, penanda di Peta, pratinjau Kerja, kartu Sebelumnya di Langit Senja, musik per tempat. 22 tes lolos. |
| 19 Des 2026 | Rute dan Peta Pilihan | Rute Bima dan Dita, epilog di layar akhir, 12 ilustrasi kenangan berbeda, Peta Pilihan dengan pilihan yang pernah ditemukan dan tombol ulangi dari awal hari. 5 temuan tinjauan pemain diperbaiki (panah ketuk, nama pembicara, badge chat, simpan cepat, panduan pertama). |
| 19 Des 2026 | Adegan VN | Tombol Log (riwayat dialog), Auto (jeda dari Pengaturan), Lewati (berhenti di teks baru jika diatur), panah ketuk-untuk-lanjut, dan tanda "Aira akan mengingat ini" setelah pilihan penting, sesuai tinjauan pemain dari jalan otomatis. |
| 19 Des 2026 | Konten | Adegan Stasiun hari ke-4 (menemani Aira beli tiket) dan halaman Pencapaian di Pengaturan HP (akhir cerita dan kenangan yang ditemukan). |
| 19 Des 2026 | Aksesibilitas | Kontras teks diperiksa dengan rumus WCAG; warna yang kurang dari 4,5:1 (mis. teks hijau Pay di tema Fajar, tombol hijau) kini otomatis digelapkan. Tombol minimal 46dp. Pembaca layar membaca jumlah notifikasi di ikon dan nilai slider/saklar. |
| 19 Des 2026 | Tahap 3-5 | 15 aplikasi, notifikasi, tema, audio. Build lolos. Emulator menemukan crash di wallpaper Neon (indeks negatif di pratinjau kecil), sudah diperbaiki. |
| 19 Des 2026 | Tahap 2 | Mesin cerita murni Kotlin dengan 11 unit test (akhir cerita, simpan/muat, hujan, kerja, uang). |
| 19 Des 2026 | Tahap 1 | Emulator Android 11 di Actions memotret layar, foto disimpan di docs/screenshots. |
| 19 Des 2026 | Plugin | GameGene dan SpriteCook gagal tersambung di sesi pengerjaan; riset lewat web. |
