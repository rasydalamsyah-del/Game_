# Cerita Langit Senja

Dokumen ini adalah rancangan cerita yang ditulis berlapis, atas permintaan Rudi:

1. **Lapis 1:** timeline besar 14 hari.
2. **Lapis 2:** cerita utama yang lurus, tanpa cabang, per hari dan per jam.
3. **Lapis 3:** cerita per tokoh, selaras dengan lapis 2.
4. **Lapis 4:** percabangan, dan ke mana tiap cabang kembali.

Lapis 1 dan 2 disetujui Rudi pada 20 Desember. Lapis 3 dan 4 ditulis sesudahnya, bersama dua grup chat (permintaan Rudi), lalu chat di kode ditulis ulang mengikuti dokumen ini.

## 0. Riset: bagaimana game cerita lewat HP mengatur dialog

| Game | Yang dipelajari |
| --- | --- |
| [Mystic Messenger](https://en.wikipedia.org/wiki/Mystic_Messenger) | Cerita dibagi per hari: prolog hari 1, bagian bersama, lalu jalur satu tokoh. Obrolan grup muncul di jam tertentu, bukan sekaligus. Pilihan balasan menaikkan kedekatan, dan titik "peringatan" memutuskan cerita lanjut atau berakhir buruk. |
| [Florence](https://gamedeveloper.com/audio/designing-i-florence-i-to-convey-the-ineffable-feeling-of-being-in-love) | Satu cerita utama dengan momen besar, diisi momen kecil sehari-hari di antaranya (sarapan, duduk di sofa). Momen biasa itulah yang membuat pemain merasa dekat. |
| [SIMULACRA 2](https://www.gamedeveloper.com/design/deep-dive-turning-phone-ux-into-game-mechanics-in-horror-game-i-simulacra-2-i-) | Tanda di kontak memberi tahu siapa yang bisa diajak bicara sekarang. Tokoh yang memimpin obrolan, balasan pemain pendek. Tiap aplikasi punya peran: chat untuk hubungan pribadi, surel untuk kerja, media sosial untuk kabar kota. |
| [Emily Short, "Conversation as Gameplay"](https://emshort.blog/2019/01/20/conversation-as-gameplay-talk/) | Pergantian topik yang tiba-tiba membingungkan pemain. Topik sebaiknya bersambung. Obrolan ringan diselingi obrolan penting. |
| [Emily is Away](https://www.siliconera.com/emily-away-developer-talks-trials-joys-recreating-2000s-era-internet/) | Satu teman yang diikuti bertahun-tahun, dengan obrolan panjang di tiap babak. Tokoh kedua ditambahkan di sekuel karena pemain ingin berbicara dengan orang lain. |

**Aturan yang dipakai untuk Langit Senja:**

1. **Satu benang utama:** kepindahan Aira setelah purnama. Setiap hari ada satu langkah di benang itu.
2. **Tokoh diperkenalkan bertahap:** hari 1 hanya Aira dan Ibu. Tokoh baru masuk lewat tokoh yang sudah dikenal ("Aira: Bima nanyain kamu, katanya butuh kiper").
3. **Satu orang bicara pada satu waktu:** pesan dari tokoh lain menunggu sampai obrolan yang berjalan selesai, kecuali hal mendesak.
4. **Obrolan panjang dan hidup:** tiap obrolan 6 sampai 12 pesan, 1 sampai 3 titik pilihan, dan ada jeda "sedang mengetik".
5. **Pesan tokoh lain menyambung kejadian hari itu:** Bima mengomentari hujan, Ibu mendengar kabar dari pasar, Dita tahu dari kampus.
6. **Telepon hanya saat cerita membutuhkannya:** ada telepon masuk, dan ada saat tokoh meminta ditelepon. Di luar itu telepon tidak diangkat, dengan alasan yang masuk akal.
7. **Tiap aplikasi punya peran:** ChatApp untuk hubungan pribadi, Surel untuk kerja, Jendela untuk kabar kota dan kehidupan tokoh, Kalender untuk janji.

## 1. Lapis 1: timeline besar 14 hari

**Latar:** Kota Senja, kota kecil di pinggir laut. Kamu (18 tahun) mahasiswa baru di Universitas Senja, sambil kerja paruh waktu di ruang Tata Usaha (TU) fakultas. Semua tokoh yang bisa didekati berumur 18 tahun ke atas; dosen dan staf kampus tidak bisa didekati. Aira (Arya untuk pemain perempuan), teman sejak SD, baru pulang setelah lama di luar kota. Ternyata ia dapat beasiswa pindah kuliah ke Universitas Pelabuhan, dan berangkat tepat setelah Festival Lentera di malam purnama, hari ke-14.

**Pertanyaan besar:** apa yang akan kamu lakukan dengan dua minggu terakhir ini?

| Hari | Bulan | Babak | Langkah benang utama | Kejadian kota dan tokoh lain |
| --- | --- | --- | --- | --- |
| 1 (Sabtu) | sabit | Pertemuan | Aira mengajak ketemu di Bukit Senja. Di sana ia bilang akan pindah setelah purnama. | Ibu menelepon malamnya. |
| 2 (Minggu) | sabit | Kota yang dikenal lagi | Aira mengajak ke pasar malam. Festival Lentera diumumkan. | Aira mengenalkan Bima (futsal sore). |
| 3 (Senin) | sabit | Hari kerja | Aira mengurus surat pindah. | Hari kerja pertama: Dita satu tim, Pak Harun memberi tugas laporan (surel). Bima mengajak ke gym malam. |
| 4 (Selasa) | separuh | Kenangan | Aira mengajak ke SD lama mereka. | Ibu bertemu ibunya Aira di pasar dan menelepon malamnya. |
| 5 (Rabu) | separuh | Tenggat | Aira sibuk berkemas. | Batas laporan Pak Harun. Dita mengajak nonton malam. |
| 6 (Kamis) | separuh | Laut | Aira mengajak ke Pantai Senja dan bercerita tentang ketakutannya pindah. | Bima libur dan main game. |
| 7 (Jumat) | separuh | Hujan | Hujan seharian. Pilihan: membantu Aira berkemas, atau ke kafe karena Dita punya kabar soal program pertukaran mahasiswa di Universitas Pelabuhan. | Ibu menelepon karena hujan. |
| 8 (Sabtu) | cembung | Kabar buruk | Aira mengirim foto kamarnya yang kosong. | Bima ditolak seleksi tim kota dan minta ditelepon. |
| 9 (Minggu) | cembung | Daftar | Aira membuat daftar hal yang ingin dilakukan sebelum pergi dan minta ditelepon malamnya. | Bima ingin ikut seleksi ulang. Pak Harun punya kabar soal rekomendasi. |
| 10 (Senin) | cembung | Seleksi | Aira mengundang ke pamitan kecil besok malam. | Seleksi ulang Bima di Lapangan Kota sore. |
| 11 (Selasa) | cembung | Pamitan | Pamitan Aira di Kafe Lentera jam 19.00. | Bima lolos (bila didukung). Ibu menitip kue. |
| 12 (Rabu) | hampir penuh | Tiket | Aira membeli tiket di stasiun sore. | Dita membuat lentera di taman siang. |
| 13 (Kamis) | hampir penuh | Malam terakhir | Sarapan terakhir di warung pagi. Aira menelepon malamnya. | Kardus terakhir diangkut truk. |
| 14 (Jumat) | purnama | Festival | Festival Lentera di Bukit Senja jam 19.00. Pilihan terakhir. | Semua tokoh hadir. Akhir cerita. |

**Ritme:** minggu pertama tentang mengenal lagi kota dan orang-orangnya (ringan, banyak tempat baru). Minggu kedua tentang melepas (lebih pelan, lebih emosional, keputusan besar).

## 2. Lapis 2: cerita utama yang lurus

Ini satu jalan tanpa cabang: pemain datang ke setiap janji dan menjawab dengan hangat. Titik yang nanti bercabang ditandai **[cabang]** dan dijelaskan di lapis 4.

Keterangan: **Chat** adalah obrolan di ChatApp, **Tel masuk** adalah tokoh menelepon kamu, **Tel keluar** adalah saat tokoh meminta kamu menelepon (kontaknya bertanda ikon telepon menyala dan ada kartu Saran), **Adegan** adalah kejadian di tempat.

### Hari 1, Sabtu (mulai 18.10)

| Jam | Jenis | Isi |
| --- | --- | --- |
| 18.02 sampai 18.08 | Chat Aira (sudah ada saat game mulai) | Aira mengirim foto langit dari bukit. "Langitnya cantik banget sore ini." "Aku pulang, lho. Sudah seminggu." "Kamu masih ingat bangku kita di Bukit Senja?" "Jam 7 ke sana ya? Ada yang mau aku omongin." **[pilihan: "Pasti datang" / "Ada apa?"]** Aira menjawab, lalu janji tercatat di Kalender. |
| 18.10 | Tutorial | HP terbuka. Petunjuk singkat: Kalender, Peta. |
| 19.00 | Adegan Bukit Senja | Aira bercerita lama di luar kota, pekerjaan barunya, lalu: "Aku pindah lagi ke Kota Pelabuhan. Habis Festival Lentera." **[pilihan cara menanggapi]** Kenangan 1 terbuka. |
| 20.30 | Chat Aira | "Makasih ya sudah datang." Aira bercerita sedikit tentang Kota Pelabuhan, lalu menyebut Bima: "Bima masih main futsal tiap Minggu, lho. Dia pasti heboh tahu aku pulang." (Bima disebut, belum muncul.) |
| 21.30 | Tel masuk Ibu | Ibu bertanya sudah makan, mendengar Aira pulang. "Besok Minggu, istirahat ya, Nak." Kontak Ibu dan aplikasi Pay terbuka (uang jajan). |
| 22.00 | Pengingat | Akhir Hari, tidur. |

**Tokoh yang dikenal:** Aira, Ibu.

### Hari 2, Minggu

| Jam | Jenis | Isi |
| --- | --- | --- |
| 08.00 | Chat Aira | "Kamu lihat berita? Festival Lentera jadi diadakan pas purnama." Aira mengajak ke pasar malam nanti. **[pilihan: ikut / belum tahu]** Lalu: "Oh iya, Bima nanyain nomormu. Aku kasih ya." |
| 08.20 | Chat Bima (perkenalan) | "Bro! Ini Bima. Aira bilang kamu pulang juga?" Mereka bercanda soal masa SD. "Sore ini kurang satu kiper di Taman Kota, ikut?" **[pilihan: ikut / tidak]** Janji 16.00 tercatat. |
| 10.00 | Surel | Surel sambutan kampus: besok Senin masuk, ada rekan baru, Dita. Dita belum chat. |
| 16.00 | Adegan Taman Kota | Futsal bersama Bima. Bima menyinggung seleksi tim kota yang sebentar lagi. |
| 18.00 | Chat Bima | "Penyelamatanmu tadi keren!" Bima bercerita soal seleksi tim kota. |
| 19.30 | Adegan Pasar Malam | Bersama Aira. Gantungan kunci bulan. Kenangan pasar. |
| 21.30 | Chat Aira | Aira bercerita sudah mulai menghitung hari. "Dua belas hari lagi, ya." |

**Tokoh yang dikenal:** Aira, Ibu, Bima.

### Hari 3, Senin (hari kerja pertama)

| Jam | Jenis | Isi |
| --- | --- | --- |
| 07.30 | Chat Dita (perkenalan) | "Halo, {nama}! Ini Dita, mulai hari ini kita satu tim." Dita bercerita sedikit tentang kampus dan Pak Harun. |
| 08.00 | Surel Pak Harun | Format laporan mingguan, tenggat hari ke-5. Kontak Pak Harun terbuka. |
| 09.00 sampai 15.00 | Kerja | Tugas di aplikasi Kerja. |
| 12.30 | Chat Aira | Aira mengurus surat pindah di kantor kelurahan dan mengeluh antreannya. Obrolan ringan, saling menghibur. |
| 17.00 | Chat Bima | Bima mengajak ke Gym Raga jam 18.00. **[pilihan]** |
| 18.00 | Adegan Gym Raga | Bersama Bima. |
| 21.00 | Chat Aira | "Besok siang aku mau mampir ke SD kita, Bu Ratna masih mengajar. Ikut?" **[pilihan]** |

**Tokoh yang dikenal:** semua lima.

### Hari 4, Selasa

| Jam | Jenis | Isi |
| --- | --- | --- |
| 08.00 | Chat Dita | Dita bertanya soal presentasi untuk rapat Pak Harun. **[cabang: bantu Dita]** |
| 13.00 | Adegan SD Tunas Senja | Bersama Aira. Ayunan, Bu Ratna. |
| 15.00 | Chat Aira | Aira mengirim foto ayunan dan bercerita tentang Kota Pelabuhan yang tidak ia kenal. |
| 19.30 | Tel masuk Ibu | Ibu bertemu ibunya Aira di pasar: "Ibunya bilang Aira berangkat habis purnama. Kamu sudah tahu?" Ibu menyarankan menemani Aira. |
| 21.00 | Chat Dita | Dita mengajak nonton besok malam. **[pilihan]** |

### Hari 5, Rabu (tenggat)

| Jam | Jenis | Isi |
| --- | --- | --- |
| 08.00 | Chat Pak Harun | Pengingat tenggat laporan sebelum malam. |
| 09.00 sampai 16.00 | Kerja | Laporan mingguan. |
| 12.00 | Chat Aira | Aira berkemas. "Kata Cuaca besok cerah seharian. Ke pantai yuk?" **[pilihan]** |
| 17.00 | Chat Pak Harun | "Laporan sudah saya terima. Rapi, terima kasih." |
| 19.00 | Adegan Bioskop Lentera | Bersama Dita. Film tentang kota pelabuhan. Dita bertanya: laut atau hutan? |
| 22.00 | Chat Dita | "Makasih ya sudah nemenin." |

### Hari 6, Kamis

| Jam | Jenis | Isi |
| --- | --- | --- |
| 09.00 | Chat Bima | Bima libur dan main game. Obrolan santai, dan ia mengajak main game online. |
| 16.00 | Adegan Pantai Senja | Aira bercerita takut pindah sendirian. **[pilihan jujur]** |
| 20.00 | Chat Aira | "Makasih untuk hari ini." Aira mengirim foto matahari terbenam dari pantai. |

### Hari 7, Jumat (hujan)

| Jam | Jenis | Isi |
| --- | --- | --- |
| 07.30 | Chat Aira | "Hujan terus ya." Aira berkemas, kardusnya banyak. **[cabang: bantu Aira / ke kafe]** |
| 09.00 | Chat Dita | "Siang ini aku di Kafe Lentera. Ada info program pertukaran mahasiswa di Universitas Pelabuhan." |
| 12.00 sampai 16.00 | Adegan | Jalur utama: membantu Aira berkemas dan menemukan surat lama. |
| 15.00 | Tel masuk Ibu | Ibu cemas karena hujan. "Jangan lupa makan." |
| 20.00 | Chat Aira | "Kamu masih serius soal cari cara supaya kita tetap dekat?" **[pilihan penting]** |

### Hari 8, Sabtu

| Jam | Jenis | Isi |
| --- | --- | --- |
| 09.00 | Chat Aira | Foto kamar kosong. "Kamarku jadi kosong, aneh rasanya." |
| 14.00 | Chat Bima | "Bro, aku ditolak lagi di seleksi tim kota." Obrolan panjang dan sedih. Bima: "Nanti malam telepon aku ya, aku butuh ngobrol." |
| 20.00 | Tel keluar Bima | Kontak Bima bertanda telepon menyala dan ada kartu Saran. Kamu menghibur Bima. Ada seleksi ulang hari ke-10. **[pilihan: dukung]** |
| 21.30 | Chat Dita | Dita mengingat jawabanmu (laut atau hutan) dan menceritakan temuan kecilnya. |

### Hari 9, Minggu

| Jam | Jenis | Isi |
| --- | --- | --- |
| 10.00 | Chat Aira | Aira membuat daftar hal yang ingin dilakukan sebelum pergi. "Nanti malam telepon aku ya, aku mau bacain daftarnya." |
| 14.00 | Chat Bima | Bima berlatih untuk seleksi ulang besok. |
| 16.00 | Tel masuk Pak Harun | Pak Harun bilang ada program pertukaran di Kota Pelabuhan, dan ia bersedia merekomendasikan. |
| 20.30 | Tel keluar Aira | Aira membacakan daftarnya. Salah satunya: "lihat lentera terbang bareng kamu." |

### Hari 10, Senin

| Jam | Jenis | Isi |
| --- | --- | --- |
| 08.00 | Chat Aira | "Besok malam aku bikin pamitan kecil di Kafe Lentera, jam 7." |
| 09.00 sampai 15.00 | Kerja | Kerja biasa. |
| 16.00 | Adegan Lapangan Kota | Seleksi ulang Bima. |
| 19.00 | Chat Bima | Bima menunggu hasil seleksi. |

### Hari 11, Selasa

| Jam | Jenis | Isi |
| --- | --- | --- |
| 08.00 | Chat Bima | "AKU LOLOS SELEKSI ULANG!" |
| 12.00 | Chat Ibu | Ibu menitip kue untuk Aira. |
| 19.00 | Adegan Kafe Lentera | Pamitan Aira bersama Bima dan Dita. |
| 22.00 | Chat Aira | "Makasih sudah datang. Besok sore aku beli tiket." |

### Hari 12, Rabu

| Jam | Jenis | Isi |
| --- | --- | --- |
| 08.00 | Chat Dita | Sanggar di taman membagikan rangka lentera. Dita mengajak membuat lentera jam 13.00. |
| 13.00 | Adegan Taman Kota | Membuat lentera bersama Dita. Kamu menulis harapan di lentera. |
| 16.00 | Adegan Stasiun | Menemani Aira membeli tiket. Tiket peron. |
| 20.00 | Chat Bima | "Gimana tadi di stasiun? Aira nangis nggak?" |
| 21.00 | Chat Ibu | Ibu sudah membungkus kue nastar untuk Aira. |

### Hari 13, Kamis

| Jam | Jenis | Isi |
| --- | --- | --- |
| 07.00 | Chat Aira | "Dapur rumahku sudah kosong. Sarapan terakhir di warung yuk?" |
| 08.00 | Adegan Warung Bu Sri | Sarapan terakhir. Janji sarapan lagi saat Aira pulang. |
| 12.00 | Chat Aira | Kardus terakhir diangkut truk. |
| 18.00 | Chat Dita | "Besok festival ya. Apa pun yang mau kamu bilang ke Aira, bilang." |
| 21.30 | Tel masuk Aira | Malam terakhir. Aira bercerita soal buku kenangannya. |

### Hari 14, Jumat (purnama)

| Jam | Jenis | Isi |
| --- | --- | --- |
| 08.00 | Chat Aira | "Hari ini purnama." |
| 10.00 | Chat Ibu, Bima, Dita | Ibu titip salam. Bima mengirim kabar soal tempat tinggal di Kota Pelabuhan bila ia mendukung. Dita mengirim kabar rekomendasi Pak Harun. |
| 19.00 | Adegan Festival Lentera | Lentera-lentera mengingat momen dua minggu ini. Pilihan terakhir menentukan akhir cerita. |

### Telepon: aturan baru

- **Masuk:** Ibu (hari 1, 4, 7), Pak Harun (hari 9), Aira (hari 13).
- **Keluar yang diharapkan:** Bima (hari 8 malam), Aira (hari 9 malam). Kontaknya bertanda telepon menyala dan muncul kartu Saran "Telepon Bima".
- **Di luar itu** telepon tidak diangkat, dengan alasan sesuai jam dan tokoh: sedang kerja, di jalan, sedang rapat, atau sudah tidur. Tidak ada efek apa pun.

## 3. Lapis 3: cerita per tokoh

Tiap tokoh punya cerita kecil sendiri yang berjalan di samping benang utama. Ceritanya menyentuh benang utama di titik tertentu, tidak berdiri sendiri.

### Aira (18, teman SD, akan pindah kuliah)

- **Siapa dia:** periang, suka memotret langit, pencatat daftar. Dapat beasiswa di Universitas Pelabuhan dan kerja di perpustakaannya.
- **Yang ia sembunyikan:** takut pindah sendirian ke kota yang tidak ia kenal, dan takut kehilangan kamu.
- **Lengkungnya:** ceria dan sibuk (hari 1 sampai 5) → mengaku takut di pantai (hari 6) → kamar kosong dan surat lama (hari 7 sampai 8) → daftar terakhir dan telepon malam (hari 9) → pamitan dan tiket (hari 11 sampai 12) → malam terakhir (hari 13) → festival (hari 14).
- **Kebiasaan di chat:** banyak pesan pendek beruntun, sering mengirim foto langit, memakai "hehe", tidak pernah memakai huruf besar semua.

### Bima (19, teman SD, kiper futsal)

- **Siapa dia:** ramai, suka bercanda, setia kawan. Mimpinya masuk tim futsal kota.
- **Lengkungnya:** dikenalkan Aira (hari 2) → futsal dan gym (hari 2 sampai 3) → mengajak latihan Selasa (hari 4) → santai main game (hari 6) → ditolak seleksi dan minta ditelepon (hari 8) → latihan untuk seleksi ulang (hari 9 sampai 10) → lolos bila kamu menemani (hari 11) → menawarkan kamar sepupunya di Kota Pelabuhan (hari 12) → hadir di festival.
- **Kebiasaan di chat:** memanggil "bro" atau "sis" (lihat Persona), huruf besar saat senang, banyak tawa "wkwk".

### Dita (20, kakak tingkat, satu tim di ruang TU)

- **Siapa dia:** rapi, jujur, tahu banyak kabar kampus. Membuat lentera setiap tahun.
- **Cerita kecilnya:** waktu masih maba, ia pernah ditawari ikut pertukaran mahasiswa, tapi menunda menjawab sampai kesempatannya lewat. Ia tidak mau kamu mengulang kesalahannya. Ini terungkap pelan: pertanyaan "laut atau hutan" (hari 5), cerita di bioskop (hari 5), kafe saat hujan (hari 7), dan pesan "jangan sampai cuma jadi draf" (hari 13).
- **Lengkungnya:** perkenalan hari kerja pertama (hari 3) → minta bantu presentasi (hari 4) → nonton (hari 5) → info pertukaran (hari 7) → ingat jawabanmu (hari 8) → kabar rekomendasi (hari 9 dan 14) → membuat lentera bersama (hari 12).

### Pak Harun (48, Kepala TU fakultas, staf kampus, tidak bisa didekati)

- **Siapa dia:** tegas, formal, tapi adil. Menulis dengan kalimat lengkap dan tanda baca rapi.
- **Cerita kecilnya:** ia kuliah di Universitas Pelabuhan dua puluh lima tahun lalu, dan istrinya berasal dari sana. Karena itu ia paham kenapa orang ingin pindah ke sana, dan ia hanya merekomendasikan orang yang bisa dipercaya: laporan tepat waktu dan presentasi bagus.
- **Lengkungnya:** sambutan di grup TU (hari 3) → tugas laporan lewat surel (hari 3) → rapat presentasi (hari 5) → tenggat dan pujian (hari 5) → menelepon soal program pertukaran (hari 9) → mengizinkan pulang lebih awal untuk festival (hari 14).
- **Di chat pribadi:** hanya soal kerja, singkat. Urusan lain lewat grup TU.

### Ibu (46)

- **Siapa dia:** tinggal di rumah keluarga di sisi lain kota, kamu tinggal sendiri di kamar kos. Perhatian lewat makanan.
- **Lengkungnya:** menelepon saat tahu Aira pulang (hari 1) → uang jajan dan Belanja (hari 2) → bertemu ibunya Aira di pasar dan menelepon (hari 4) → cemas saat hujan dan menelepon (hari 7) → menitip kue untuk pamitan (hari 11) → membungkus nastar untuk Aira (hari 12) → titip salam di hari festival (hari 14).

### Yoga (22, asisten lab komputer, hanya di grup TU)

- Pencair suasana grup TU. Mengurus printer yang selalu macet dan iuran TU untuk lentera festival. Sering salah ketik, lalu Pak Harun meluruskannya dengan sopan.

### Sekar (18, teman SD, hanya di grup Anak Tunas Senja)

- Sudah tiga tahun tinggal di Kota Pelabuhan. Ia menenangkan Aira: menceritakan kota itu, menawarkan menjemput di stasiun dan menemani hari pertama. Lewat Sekar pemain tahu Kota Pelabuhan bukan tempat yang menakutkan.

### Grup chat

Dua grup, masing-masing satu topik yang bersambung. Di grup juga berlaku satu obrolan pada satu waktu: grup baru menulis setelah obrolan pribadi yang berjalan selesai.

| Hari | Tim Administrasi (Pak Harun, Dita, Yoga) | Anak Tunas Senja (Aira, Bima, Sekar) |
| --- | --- | --- |
| 2 | | 21.00 Bima membuat grup. Sekar menyapa dari Kota Pelabuhan, mereka mengingat Bu Ratna. |
| 3 | 08.10 Dita memasukkanmu. Pak Harun menyambut, Yoga bercanda soal printer. | |
| 4 | 10.00 Pak Harun mengumumkan rapat presentasi besok pagi. | 15.30 Aira mengirim foto ayunan SD, Sekar dan Bima mengenang. |
| 5 | 10.30 Pak Harun memuji presentasi (bila dikerjakan) atau mengingatkan tenggat laporan. | |
| 6 | | 19.00 Bima pamer skor game, Sekar menantang. |
| 7 | 07.45 Pak Harun: hujan, hati-hati di jalan. Yoga mengirim foto banjir kecil di parkiran. | |
| 9 | | 11.00 Sekar menawarkan menjemput Aira di stasiun Kota Pelabuhan. Aira lega. |
| 10 | 09.00 Yoga mengumpulkan iuran lentera TU. | 14.30 Semua menyemangati Bima sebelum seleksi ulang. |
| 11 | | 09.00 Kabar Bima lolos (bila lolos) atau Bima menghibur diri. 21.30 foto pamitan. |
| 13 | | 19.00 Sekar: lusa ia menunggu Aira di peron. Semua mengirim pesan untuk Aira. |
| 14 | 09.00 Pak Harun: ruang TU tutup jam 15.00 untuk festival. | 17.00 "Sampai ketemu di bukit." Sekar minta dikirimi foto lentera. |

## 4. Lapis 4: percabangan

Setiap cabang menulis tanda (flag) di dunia game. Kolom terakhir menyebut ke mana cabang itu kembali.

| No | Hari | Titik cabang | Pilihan | Akibat | Kembali ke |
| --- | --- | --- | --- | --- | --- |
| C1 | 1 | Chat pembuka Aira | "Pasti datang" / "Maaf, sepertinya aku telat" | telat: Aira menagih es krim (hari 3) | Cerita utama hari 1 |
| C2 | 1 | Bukit Senja | "Cari cara tetap dekat" (tekad) / "Nikmati dua minggu" (nikmati) | tekad: rencana di Memo, info pertukaran lebih awal (hari 2), Aira bertanya lagi di hari 7. nikmati: janji pasar malam langsung tercatat | Hari 2; tekad juga membuka jalan akhir Menyusul |
| C3 | 1 | Tidak datang ke bukit | | Aira kecewa, kedekatan turun | Hari 2 |
| C4 | 2 | Ajakan futsal Bima | ikut / tidak | ikut: adegan futsal, bisa bercerita soal Aira ke Bima | Hari 2 malam |
| C5 | 2 | Ajakan pasar malam | ikut / tidak | ikut: gantungan bulan atau gulali, kembali di festival | Hari 3 |
| C6 | 3 | Ajakan gym Bima | ikut / tidak | gym: Bima bercerita soal seleksi | Hari 4 |
| C7 | 4 | **Bentrok jam 16.00:** presentasi Dita atau latihan futsal Bima | bantu Dita / latihan dengan Bima | Dita: tugas Presentasi, syarat rekomendasi. Bima: kedekatan Bima, dukungan di hari 8 lebih kuat. Yang ditinggal kecewa sedikit | Hari 5 |
| C8 | 4 | Ajakan ke SD | ikut / tidak | kotak kenangan atau ayunan, kembali di festival | Hari 4 sore |
| C9 | 4 | Ajakan nonton Dita | ikut / tidak | bioskop: cara mendapat rekomendasi di Memo | Hari 6 |
| C10 | 5 | Laporan mingguan | dikerjakan / terlewat | laporan: syarat rekomendasi, pujian Pak Harun | Hari 6 |
| C11 | 5 | Ajakan pantai | ikut / tidak | pantai: Aira jujur soal takutnya (jujur_pantai), kembali di festival | Hari 7 |
| C12 | 7 | **Hujan:** bantu Aira berkemas atau ke kafe Dita | rumah Aira / kafe | rumah: surat lama, alamat baru Aira. kafe: lowongan Kota Pelabuhan di Surel, lamaran | Hari 8 |
| C13 | 8 | Telepon Bima | menghibur / "coba tahun depan" | menghibur: janji menemani seleksi ulang di hari 10 | Hari 9 |
| C14 | 9 | Telepon Pak Harun | | bila laporan dan presentasi beres: surel rekomendasi | Hari 10 |
| C15 | 10 | Seleksi ulang Bima | datang / tidak | datang: Bima lolos di hari 11 | Hari 11 |
| C16 | 12 | **Sore:** stasiun bersama Aira atau Bima di taman | stasiun / taman | stasiun: tiket peron. taman: Bima menawarkan kamar sepupunya (dukungan_bima) | Hari 13 |
| C17 | 13 | Buku kenangan | kalimat untuk Aira | pesan_buku, kembali di festival | Hari 14 |
| C18 | 14 | Festival | kata terakhir | akhir cerita | **Akhir** |

**Akhir cerita:**

| Akhir | Syarat |
| --- | --- |
| Menyusul | Kedekatan dengan Aira minimal 8, salah satu jalan ke Kota Pelabuhan terbuka (lamaran, rekomendasi Pak Harun, atau kamar sepupu Bima), dan memilih "Aku akan menyusulmu". |
| Janji di Bawah Bulan | Kedekatan minimal 5, memilih janji atau menyusul tanpa jalan yang terbuka. |
| Perpisahan | Kedekatan di bawah 5. |
| Terlambat | Tidak datang ke festival di malam purnama. |

Cabang asmara (khusus dewasa, tanpa konten seksual) berjalan lewat tombol Ajak dan tidak mengubah benang utama, kecuali kalimat di festival dan epilog.
