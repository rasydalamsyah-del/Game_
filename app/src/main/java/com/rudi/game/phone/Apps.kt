package com.rudi.game.phone

/** The apps on the in-game phone. Names and icons are original to this game. */
enum class Glyph { CHAT, GALLERY, PAY, MEMO, WORK, CALENDAR, WEATHER, MUSIC, MAP, PHONE, CAMERA, MAIL, NEWS, SETTINGS, WEB, ROUTE, SHOP, BAG, HOME, JENDELA, KULIAH }

data class AppInfo(val id: String, val name: String, val color: Int, val glyph: Glyph, val blurb: String)

object Apps {
    val CHAT = AppInfo("chat", "ChatApp", 0xFF8C6CF0.toInt(), Glyph.CHAT, "")
    val GALLERY = AppInfo("gallery", "Galeri", 0xFFEC628C.toInt(), Glyph.GALLERY, "")
    val PAY = AppInfo("pay", "Pay", 0xFF3CAA78.toInt(), Glyph.PAY, "Dompet digital untuk bayar dan kirim uang di dalam cerita.")
    val MEMO = AppInfo("memo", "Memo", 0xFFF0AA3C.toInt(), Glyph.MEMO, "")
    val WORK = AppInfo("work", "Kerja", 0xFF5A78C8.toInt(), Glyph.WORK, "Kerja paruh waktu di ruang TU kampus muncul di sini.")
    val CALENDAR = AppInfo("calendar", "Kalender", 0xFF468CE6.toInt(), Glyph.CALENDAR, "Janji dan acara penting di dalam cerita.")
    val WEATHER = AppInfo("weather", "Cuaca", 0xFF5AAAE6.toInt(), Glyph.WEATHER, "Cerah berawan, 24°C. Cocok untuk melihat senja.")
    val MUSIC = AppInfo("music", "Musik", 0xFFE65A6E.toInt(), Glyph.MUSIC, "Lagu-lagu game akan bisa diputar di sini.")
    val MAP = AppInfo("map", "Peta", 0xFF3CB4A0.toInt(), Glyph.MAP, "Tempat-tempat di kota akan terbuka seiring cerita.")
    val PHONE = AppInfo("phone", "Telepon", 0xFF46BE6E.toInt(), Glyph.PHONE, "Panggilan suara dari para tokoh.")
    val CAMERA = AppInfo("camera", "Kamera", 0xFF505064.toInt(), Glyph.CAMERA, "Foto yang kamu ambil akan masuk ke Galeri.")
    val MAIL = AppInfo("mail", "Surel", 0xFFDC6450.toInt(), Glyph.MAIL, "Surat elektronik dari kampus dan teman lama.")
    val NEWS = AppInfo("news", "Berita", 0xFFC8783C.toInt(), Glyph.NEWS, "Kabar terbaru dari kota kecil ini.")
    val SETTINGS = AppInfo("settings", "Pengaturan", 0xFF787896.toInt(), Glyph.SETTINGS, "")
    val WEB = AppInfo("web", "Jelajah", 0xFF4696DC.toInt(), Glyph.WEB, "Peramban internet di dalam cerita.")
    val ROUTE = AppInfo("route", "Rute", 0xFFD9824A.toInt(), Glyph.ROUTE, "Ke mana ceritamu mengarah.")
    /** Kuliah: the class schedule, assignments, quizzes, grades, clubs and stats (story/Campus). */
    val KULIAH = AppInfo(com.rudi.game.story.Campus.APP, "Kuliah", 0xFF7A5CC8.toInt(), Glyph.KULIAH, "Jadwal kuliah, tugas, kuis, nilai dan UKM.")
    val HOME = AppInfo("rumah", "Rumah", 0xFF6FA36B.toInt(), Glyph.HOME, "Kegiatan di rumah: tidur siang, masak, nonton TV, bersih-bersih.")
    val BAG = AppInfo("bag", "Tas", 0xFFB5793E.toInt(), Glyph.BAG, "Barang yang kamu punya: pakai, atau kirim jadi hadiah.")
    val BELANJA = AppInfo("belanja", "Belanja", 0xFFF2734B.toInt(), Glyph.SHOP, "Pesan makanan dan barang, diantar ke rumah.")
    /** Jendela: the town's own photo and status feed (story/Social). */
    val JENDELA = AppInfo(com.rudi.game.story.Social.APP, com.rudi.game.story.Social.NAME, 0xFF2B8C9E.toInt(), Glyph.JENDELA, "Foto dan kabar dari teman-temanmu di kota.")

    /**
     * Beside the clock widget (2 x 2). Apps that open later in the story (see
     * story/Unlocks) sit at the end of each row, so the empty slots stay together.
     */
    val besideClock = listOf(CALENDAR, MAP, WEATHER, MUSIC)
    /** The rows of the grid, four slots each (a short row keeps its empty slots). */
    val grid = listOf(listOf(MEMO, WORK, PAY, NEWS), listOf(CAMERA, GALLERY, SETTINGS, MAIL), listOf(ROUTE, BELANJA, BAG))
    /** The dock at the bottom. */
    /** The dock, left to right: Galeri, ChatApp in the middle, Telepon. */
    val dock = listOf(CHAT, GALLERY, PHONE)

    /**
     * The home screen in reading order: the first four sit beside the clock, the rest
     * fill rows of four. Only opened apps are shown, packed with no gaps (see PhoneActivity).
     */
    val home = listOf(CALENDAR, MAP, MEMO, WORK, KULIAH, HOME, CAMERA, WEB, SETTINGS, PAY, NEWS, WEATHER, MUSIC, MAIL, ROUTE, BELANJA, BAG, JENDELA)

    /** Every app, in home-screen order. */
    val all: List<AppInfo> get() = home + dock
}
