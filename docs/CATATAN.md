# Catatan Pengembangan Langit Senja

Salinan di repo dari Claude Doc "Catatan Pengembangan Langit Senja". Diperbarui setiap tahap.
Sesi berikutnya: baca bagian **Berikutnya** dulu.

## Status (20 Des 2026)

| Bagian | Status |
| --- | --- |
| Menu awal (Mulai Baru, Lanjutkan, Muat, Pengaturan, Keluar) | Berfungsi, ada musik tema |
| Mesin cerita (waktu, uang, tanda, 14 hari, 4 akhir, rute Aira, Bima, Dita) | Berfungsi, percabangan per hari, 67 unit test |
| Hidup di kota (bar kebutuhan, energi perjalanan, belanja, poin, tas, jam buka) | Berfungsi, 19 tempat di peta besar yang bisa digeser |
| Serba terkunci di awal (aplikasi, kontak, tempat, pekerjaan terbuka lewat obrolan) | Berfungsi, aplikasi Rute menunjukkan arah cerita |
| Peta Pilihan (semua keputusan per hari, ulangi dari awal hari) | Berfungsi, terbuka penuh setelah akhir pertama |
| 14 ilustrasi kenangan (digambar dalam kode, tiap adegan berbeda) | Berfungsi, bisa diganti gambar asli |
| Layar HP (jam, saran, ikon, dock, cari) | Berfungsi |
| Notifikasi (banner, panel, badge, ketuk membuka aplikasi) | Berfungsi |
| 18 aplikasi | Semua berfungsi (lihat tabel di bawah) |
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
| Kalender | 14 hari sampai purnama (dua baris minggu), acara, cuaca, tunggu 1 jam, tidur ke hari berikutnya |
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
| Belanja | Toko online (antar sesuai jarak), poin yang memotong harga, pesanan, Tas untuk memakai atau memberi hadiah |
| Rute | Arah cerita: jalur Aira menuju purnama dan rute Bima, Dita, lamaran; langkah berikutnya bisa diketuk |
| Bar kebutuhan | Di layar utama: kesehatan, makan, minum, energi, kewarasan. Ketuk untuk penjelasan dan aksi di rumah |

## Akhir cerita

| Akhir | Syarat |
| --- | --- |
| Menyusul | Kirim lamaran ATAU terima rekomendasi Pak Harun (rute Dita) ATAU tawaran Bima + kedekatan dengan Aira 8 atau lebih |
| Janji di Bawah Bulan | Kedekatan 5 atau lebih |
| Perpisahan | Datang ke festival tapi kedekatan rendah |
| Terlambat | Tidur di malam purnama tanpa datang ke festival |

Setiap akhir diikuti epilog singkat untuk Bima, Dita, Pak Harun dan Ibu, tergantung hubunganmu dengan mereka.

## Rute teman

- **Bima (persahabatan):** ikut futsal hari 2, ke Gym Raga hari 3, hibur dia setelah ditolak seleksi hari 8, temani latihan seleksi ulang di Lapangan Kota hari 10 (Bima lolos), datang ke Taman Kota hari 12 sore. Bima menawarkan tempat menumpang di Kota Pelabuhan.
- **Dita (pekerjaan):** dapat nomornya dari Pak Harun hari 1, bantu presentasi hari 2, nonton di Bioskop Lentera hari 5 (Dita menjelaskan cara dapat rekomendasi), selesaikan Laporan mingguan sebelum hari 5, lalu mulai hari 9 Pak Harun mengirim surel rekomendasi ke kantor cabang.

## Peta cabang cerita (14 hari, bulan sabit sampai purnama)

Minggu pertama: mengenal kota lagi. Minggu kedua: hari-hari terakhir Aira. Tiap cabang punya adegan, hadiah dan akibat sendiri, dan pilihan lama muncul lagi di festival dan epilog.

| Hari | Yang terjadi | Pilihan |
| --- | --- | --- |
| 20 Des 2026 | Cerita berlapis dan chat ditulis ulang | Rancangan cerita di docs/CERITA.md: timeline 14 hari, cerita utama per jam, cerita per tokoh (ditambah Yoga dari IT kantor dan Sekar, teman SD di Kota Pelabuhan), dan 18 titik cabang dengan titik kembalinya. Semua chat ditulis ulang mengikuti rancangan itu: hari 1 hanya Aira dan Ibu, Bima dikenalkan Aira di hari 2, Dita dan Pak Harun di hari kerja pertama, bentrok presentasi Dita pindah ke hari 4. Satu obrolan pada satu waktu: orang lain baru menulis setelah pertanyaan dijawab dan 20 menit setelah orang sebelumnya. Dua grup chat dengan nama penulis di tiap pesan: Tim Administrasi dan Anak Tunas Senja. Telepon hanya saat cerita membutuhkannya; di luar itu tidak diangkat dengan alasan sesuai jam dan tokoh, tanpa efek. Kontak yang menunggu teleponmu bertanda ikon telepon menyala, ada lencana di Telepon dan kartu Saran. 150 tes. |
| 20 Des 2026 | Temuan tinjauan tiap jam dan permintaan Rudi | Latar senja kini bernuansa siang di pagi dan siang hari (warna diubah lewat tabel, cepat), hujan di dalam ruangan jadi tetesan di kaca jendela dan musik hujan diberi suara rintik. Akibat buruk berwarna merah, kartu belanja menyebut "Di tas" dan pratinjau bar, hadiah tiga tingkat (suka, biasa, kurang suka) yang membuka baris profil, bubble kiriman hadiah, Tas menyebut "Cocok untuk". Berita Hari 1 bergambar bukit tanpa tokoh, dua kabar kota baru, panel Muat padat, slot kosong bergaris putus-putus, kamera layar penuh, kartu Saran berlabel. Permintaan Rudi: tombol Hadiah dihapus dari chat (beri lewat Tas), telepon memakan waktu dan tidak bisa di-spam (sekali per bagian hari, tidak diangkat setelah 22.00), tombol Foto hanya muncul bila ada foto tempat yang ingin dilihat orang itu dan belum dikirim. 131 tes. |
| 20 Des 2026 | Gambar baru dan pemeriksaan kecil | Potret dan foto chat SpriteCook untuk Ibu, Dita, Pak Harun. 18 latar tempat (Kafe, Pasar Malam, Stasiun, Rumah Sakit, Masjid, Gereja, SD, Taman, Lapangan, Bioskop, Gym, Pantai, Rumah, Kantor, Warung, Minimarket, Toko Bunga, Mal), sehingga semua tempat kini bergambar; satu gambar untuk semua waktu, malam digelapkan; gambar Bing disalin utuh agar tanda asalnya tetap. Memo menampilkan nama sesuai tokohmu, slot simpan menyebut nama tokoh, kencan tidak bisa dimulai mulai 22.00, Peta Pilihan tidak lagi menyebut adegan di hari yang belum dicapai. Uji ketuk lolos sampai hadiah dari Tas. 127 tes. |
| 20 Des 2026 | Daftar perbaikan Rudi | Dikerjakan empat bagian sekaligus lalu digabung. Pengingat acara 1 jam sebelumnya dan pertanyaan "Tetap lanjut?" bila kerja, jalan, tunggu, tidur atau aktivitas akan melewatkan janji (bisa dimatikan di Pengaturan > Lainnya). Chat: pesan pembuka Aira sebelum 18.10, tidak ada pesan yang jamnya melewati jam permainan, pesan orang lain saat chat terbuka tampil sebagai pil kecil di bawah judul, banner bisa diusap ke atas, kolom bawah menjadi keterangan ("Pilih balasan di atas", "Menunggu balasan...", "Belum perlu dibalas"). Peta: tombol Keterangan warna pin, garis rute dari tempatmu sekarang dengan menit, penanda "Kamu di sini". Minum turun 1 tiap 40 menit; kewarasan naik makin pelan di atas 80, memudar ke 70, turun karena hujan, perjalanan jauh dan janji yang dilanggar. Hari 12 membuat lentera bersama Dita, hari 13 sarapan terakhir dengan Aira. Uji ketuk kini belanja di Warung Bu Sri lewat Peta dan memberi hadiah dari Tas. Panel menu dibuat hampir padat, dan profil baru bilang "bisa menyatakan perasaan" saat memang bisa. 126 tes. |
| 20 Des 2026 | Aktivitas di rumah (pertanyaan Rudi) | Aplikasi Rumah: minum, masak dengan bahan masakan (Rp 20.000 dari warung, minimarket, SenjaMart), mi instan, tidur siang 11.00 sampai 16.00 (+25 energi, sekali sehari), mandi dan nonton TV (sekali tiap bagian hari), main konsol, bersihkan kamar; latihan di Gym Raga lewat Peta. Semua memakan jam permainan; membalas chat tidak. Energi diseimbangkan: di luar rumah turun 1 tiap 45 menit, perjalanan 1 tiap 8 menit jalan, latihan -12; hari padat (kerja 3 jam, tiga tempat, gym, pantai) masih sisa energi di atas 30 jam tiga sore. 104 tes. |
| 1 | Bukit Senja: Aira bilang akan pindah dua minggu lagi | "Cari cara supaya tetap dekat" (Rencana di Memo, lowongan awal) atau "Nikmati dua minggu ini" (Pasar Malam hari 2) |
| 2 | Jam 16.00 presentasi Dita atau futsal Bima; Pasar Malam; Dita tanya laut atau hutan | Bantu Dita (rute Dita) atau futsal (rute Bima) |
| 3 | Gym Raga bersama Bima | Ajakan Bima, angkat beban atau lari santai |
| 4 | SD Tunas Senja bersama Aira | Gali kotak kenangan atau duduk di ayunan |
| 5 | Bioskop Lentera bersama Dita; batas laporan mingguan | Tanya cara dapat rekomendasi atau tidak |
| 6 | Akhir pekan: Pantai Senja bersama Aira | "Aku takut kehilangan kamu" (Aira membuka tulisannya di festival) |
| 7 | Hujan: Aira berkemas atau Dita di Kafe Lentera | Surat lama dan alamat Aira, atau info lowongan |
| 8 | Bima ditolak seleksi; Dita ingat jawaban laut/hutan | Hibur Bima (membuka latihan hari 10) |
| 9 | Daftar terakhir Aira; surel rekomendasi | |
| 10 | Seleksi ulang Bima di Lapangan Kota; undangan pamitan | Jaga gawang untuk Bima |
| 11 | Pamitan Aira di Kafe Lentera bersama Bima dan Dita | Bersulang atau cerita lucu masa kecil |
| 12 | Jam 16.00 Stasiun bersama Aira atau Bima di Taman | Tiket peron, atau tawaran tempat tinggal dari Bima |
| 13 | Malam sebelum purnama: telepon Aira | "Setiap hari", "Mungkin aku menyusul", "Kita lihat nanti" |
| 14 | Festival Lentera | Menyusul (kedekatan 8 dan satu jalan), janji (kedekatan 5), atau "Terima kasih" / "Jangan pergi" |

Jalan ke Kota Pelabuhan ada tiga: lamaran (Kafe atau lowongan awal), rekomendasi Pak Harun (rute Dita), atau tempat tinggal dari Bima. Semua cabang, keenam adegan baru dan keempat akhir dites dengan main otomatis 14 hari penuh (AutoPlay, 8 gaya main).

## Berikutnya

Antrean kerja. Yang selesai pindah ke Catatan proses; temuan baru masuk di sini.

1. Hari 12 dan 13 masih tipis; tambah satu momen kecil (mis. Ibu berkunjung, menulis surat untuk Aira).
2. Ekspresi untuk potret asli (senang, sedih, kaget) dan latar pagi asli untuk tempat lain: perlu SpriteCook (belum tersambung di sesi ini, perlu persetujuan kredit Rudi) atau Bing.
3. Tinjau apakah catatan akibat di Peta Pilihan terlalu membocorkan.
4. Tinjau foto Android 15 berikutnya: dialog "Pixel Launcher isn't responding" dari emulator kini ditutup otomatis.

## Catatan proses

| Tanggal | Hal | Catatan |
| --- | --- | --- |
| 20 Des 2026 | "Kerjakan semuanya" (Rudi) | Ikon bawah: ChatApp, Galeri, Telepon. Ajak: sekali sehari per orang meski ditolak, hanya saat orangnya luang (jam kerja Dita, shift Bima, Aira berkemas, janji yang sudah ada), alasannya tampil di tempat tombol. Latar pagi dan siang memakai langit biru yang setara terangnya. Menu mulai memakai lukisan senja. Uji Android 15 (API 35) di CI. Rute menyembunyikan Dita sampai hari kerja pertama. Layar Tokohmu memakai potret lukisan laki-laki dan perempuan (Bing). Taman (sore dan pagi), Lapangan dan Bioskop dilukis ulang tegak tanpa langit tambahan. Bar: kesehatan pulih 3 per malam dan turun pelan saat energi hampir habis atau pikiran penat. Aksesibilitas: status bar dan ikon terbaca TalkBack, kartu pilihan tokoh menandai yang terpilih, teks samar lebih kontras (sekitar 5,5:1). 152 tes. |
| 20 Des 2026 | Tokoh pemain, asmara, profil (ide Rudi) | Dikerjakan tiga bagian sekaligus lalu digabung. Mulai Baru membuka layar "Tokohmu": nama dan laki-laki atau perempuan; untuk pemain perempuan teman masa kecil yang pindah menjadi Arya. Asmara hanya dengan tokoh dewasa lawan jenis yang bukan keluarga atau atasan: ajak jalan, nyatakan perasaan, pacaran, lamaran dengan cincin dari mal, pernikahan di epilog; kedekatan memudar bila orang yang didekati dicuekin 3 hari. Profil tokoh berisi kesukaan, hobi, tidak suka, latar belakang, ulang tahun, terbuka bertahap. 98 tes. |
| 20 Des 2026 | Permintaan tampilan Rudi | Pencarian dan tombol menu pindah ke atas jam, bar kondisi muncul dari tombol menu (titik merah bila ada yang rendah), ikon dirapatkan tanpa celah. Peta menampilkan penanda berjalan ke tujuan (ketuk untuk langsung tiba). Chat: sebelum dibuka hanya satu bubble yang tampil; di dalam chat tempo diatur di Pengaturan > Obrolan (Otomatis, Ketuk tiap pesan, Ketuk sampai pesanku, Ketuk sampai pilihan). |
| 20 Des 2026 | Tas dan hadiah (pertanyaan Rudi) | Ikon Tas di layar utama (muncul setelah punya barang pertama). Hadiah dikirim lewat kurir dari Tas atau tombol Hadiah di chat; muncul sebagai pesan di ChatApp dan tokoh membalas. Hanya kontak yang sudah dikenal yang bisa diberi. |
| 20 Des 2026 | Temuan tinjauan 06.39 | Banner ringkasan pagi memisahkan pesan tokoh ("Pesan dari Bima dan Aira"), hal yang terbuka, dan kabar lain; banner menunggu sampai kartu Akhir Hari atau Sebelumnya ditutup; tokoh di ilustrasi kenangan digambar sebagai siluet dari belakang (rambut, bahu, lengan, kaki, rok untuk Aira) dan bergandengan tangan di Menyusul dan Festival Lentera. |
| 20 Des 2026 | Temuan tinjauan jam-an | Pesanan online bisa dibatalkan selama belum tiba (uang dan poin kembali), beli langsung di toko minta konfirmasi dulu, chat diberi label hari yang benar (Kemarin, Hari 1), cangkir kopi di Kafe Lentera digambar ulang, banyak kabar sekaligus (pagi hari) jadi satu banner "Pagi ini". 69 tes. |
| 20 Des 2026 | Cerita 14 hari | Minggu pertama mengenal kota (gym, SD, bioskop, pantai), minggu kedua hari terakhir Aira (hujan, seleksi ulang Bima, daftar Aira, pamitan di kafe, tiket, telepon, festival). 6 adegan baru, chat, berita, acara Kalender, langkah Rute; festival mengingat momen baru. Ambang kedekatan naik (janji 5, menyusul 8). 67 tes. |
| 20 Des 2026 | Hidup di kota | Dikerjakan empat bagian sekaligus lalu digabung: bar kebutuhan dan energi perjalanan, 21 barang dan 9 toko (dekat, jauh, online) dengan poin, 12 tempat baru dan peta yang bisa digeser dan diperbesar, aplikasi dan kontak terkunci di awal dan terbuka lewat obrolan, aplikasi Rute. |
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
