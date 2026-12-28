package com.rudi.game.screens

import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import com.rudi.game.data.GameStore
import com.rudi.game.data.SaveSlot
import com.rudi.game.data.SaveStore
import com.rudi.game.ui.CgView
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.OverlayHost
import com.rudi.game.ui.Palette
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.label
import com.rudi.game.ui.roundRect
import com.rudi.game.ui.shake
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The save slot list. In load mode a filled slot is handed to [onLoad];
 * in save mode a slot stores the current progress (asking before overwriting).
 */
object SaveLoadPanel {

    fun open(host: OverlayHost, context: Context, saving: Boolean, onLoad: (SaveSlot) -> Unit = {}) {
        val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val store = SaveStore(context)

        val hint = context.label("Tekan lama sebuah simpanan, atau ketuk ⋯, untuk menghapusnya.", 13f, Palette.TEXT_DIM)
        fun refresh() {
            list.removeAllViews()
            current = if (GameStore.started(context)) GameStore.engine(context).w.let { SaveStore.storyOf(it) to com.rudi.game.story.SaveRules.pathOf(it) } else null
            // Loading: the autosave, then the starts of the last days (newest first), then the player's slots.
            val order = if (saving) (1..SaveStore.SLOT_COUNT).toList()
            else listOfNotNull(SaveStore.BEFORE_LOAD.takeIf { store.get(it) != null }) + listOf(SaveStore.AUTOSAVE) +
                (SaveStore.SLOT_COUNT + 1..SaveStore.SLOT_COUNT + SaveStore.DAY_SLOTS).filter { store.get(it) != null }
                    // This playthrough's mornings first, then those of an earlier one ("permainan sebelumnya").
                    .sortedWith(compareBy<Int> { if (old(store.get(it))) 1 else 0 }.thenByDescending { store.get(it)?.day ?: 0 }) +
                (1..SaveStore.SLOT_COUNT).toList()
            // The newest save gets a "Terbaru" mark, so an old one is not loaded by mistake.
            val newest = order.mapNotNull { store.get(it) }.maxByOrNull { it.time }?.index
            val filled = order.count { store.get(it) != null }
            hint.visibility = if (filled > 0) android.view.View.VISIBLE else android.view.View.GONE
            if (!saving && filled == 0) {
                list.addView(context.label("Belum ada simpanan. Cerita yang kamu mainkan tersimpan otomatis di sini.", 15f, Palette.TEXT_DIM, Fonts.body, Gravity.CENTER).apply { setPadding(context.dp(10), context.dp(30), context.dp(10), context.dp(30)) })
                return
            }
            for (i in order) {
                val slot = store.get(i)
                val row = slotRow(context, i, slot, saving, newest = i == newest)
                row.setOnClickListener {
                    if (saving) {
                        if (slot == null) {
                            row.haptic(); store.put(i, GameStore.engine(context).w); refresh(); host.toast("Tersimpan di Slot $i")
                        } else {
                            row.haptic()
                            host.confirm("Timpa simpanan di Slot $i?", "Timpa") {
                                store.put(i, GameStore.engine(context).w); refresh(); host.toast("Tersimpan di Slot $i")
                            }
                        }
                    } else {
                        if (slot == null) { row.shake(); host.toast("Slot ini masih kosong") }
                        else { row.haptic(); onLoad(slot) }
                    }
                }
                // Hapus: by long press or by the ⋯ button on the row, with whose save and when it is, so the
                // right one goes; then a few seconds to take it back (Urungkan).
                if (slot != null) {
                    val del = {
                        row.haptic()
                        host.confirm("Hapus ${slotName(i, slot).removeSuffix(" (otomatis)")}?\n${slot.label}", "Hapus") {
                            val kept = store.take(i)
                            store.delete(i); refresh()
                            host.confirm("Simpanan dihapus.", "Urungkan", "Oke", safeNo = true) { store.restore(kept); refresh(); host.toast("Simpanan dikembalikan") }
                        }
                    }
                    row.setOnLongClickListener { del(); true }
                    row.addView(context.label("⋯", 22f, Palette.GOLD_SOFT, Fonts.medium, Gravity.CENTER).apply {
                        setPadding(context.dp(10), 0, context.dp(4), 0); isClickable = true
                        contentDescription = "Hapus ${slotName(i, slot).removeSuffix(" (otomatis)")}"
                        setOnClickListener { del() }
                    }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT))
                }
                list.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, context.dp(86)).apply {
                    bottomMargin = context.dp(10)
                })
            }
        }
        refresh()
        val box = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        box.addView(hint, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = context.dp(8) })
        box.addView(list)
        host.push(host.panel(if (saving) "Simpan" else "Muat", box))
    }

    private fun slotRow(c: Context, index: Int, slot: SaveSlot?, saving: Boolean, newest: Boolean = false): LinearLayout {
        val row = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundRect(
                if (slot != null) Palette.CARD else Palette.CARD_EMPTY, c.dpf(14),
                if (slot != null) Palette.GOLD_SOFT else Palette.GOLD_FAINT, c.dp(1),
            )
            setPadding(c.dp(10), c.dp(8), c.dp(12), c.dp(8))
            isClickable = true
            bounceOnPress()
        }
        // An empty slot is a dashed frame (with + when saving), not the gallery's padlock: nothing is locked.
        // A saved game shows where and when it was saved (the place's painting at that hour), with your portrait.
        val thumb = if (slot != null) slotThumb(c, slot) else EmptyThumb(c, saving)
        row.addView(thumb, LinearLayout.LayoutParams(c.dp(96), ViewGroup.LayoutParams.WRAP_CONTENT))
        val texts = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), 0, 0, 0) }
        val name = slotName(index, slot)
        texts.addView(c.label(name + if (newest) "  ·  Terbaru" else "", 16f, Palette.TEXT, Fonts.medium))
        if (SaveStore.isDaySlot(index) && old(slot)) texts.addView(c.label("permainan sebelumnya", 11.5f, Palette.TEXT_DIM, Fonts.medium).apply {
            background = roundRect(0x22FFFFFF, c.dpf(10)); setPadding(c.dp(8), c.dp(2), c.dp(8), c.dp(2))
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(3); bottomMargin = c.dp(2) })
        if (slot != null) {
            texts.addView(c.label(slot.label, 14f, Palette.GOLD))
            texts.addView(c.label(dateFormat.format(Date(slot.time)), 12f, Palette.TEXT_DIM))
        } else {
            texts.addView(c.label(if (saving) "Kosong · ketuk untuk menyimpan di sini" else "Kosong", 14f, Palette.TEXT_FAINT))
        }
        row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        return row
    }

    /** A morning from an earlier playthrough of the story in play (or from another story). */
    private var current: Pair<Int, Int>? = null
    private fun old(slot: SaveSlot?): Boolean {
        val cur = current ?: return false
        return slot != null && (slot.story != cur.first || slot.path != cur.second)
    }

    private fun slotName(index: Int, slot: SaveSlot?): String = when {
        index == SaveStore.AUTOSAVE -> "Simpan otomatis"
        index == SaveStore.BEFORE_LOAD -> "Sebelum memuat atau mengulang (otomatis)"
        SaveStore.isDaySlot(index) -> "Awal hari ${slot?.day ?: ""} (otomatis)"
        else -> "Slot $index"
    }

    private fun slotThumb(c: Context, slot: SaveSlot): android.view.View {
        val w = runCatching { com.rudi.game.story.World.fromJson(slot.data) }.getOrNull()
            ?: return CgView(c, 0, locked = false).apply { ratio = 1.5f }
        val box = android.widget.FrameLayout(c).apply { clipToOutline = true; background = roundRect(0xFF000000.toInt(), c.dpf(8)) }
        box.addView(com.rudi.game.phone.PlaceView(c).apply {
            place = w.location; com.rudi.game.story.Sky.of(w).let { sky -> this.slot = sky.slot; rain = sky.rain }; ratio = 1.5f
        })
        box.addView(com.rudi.game.phone.PlayerAvatar(c, female = w.playerGender == com.rudi.game.story.Persona.FEMALE),
            android.widget.FrameLayout.LayoutParams(c.dp(26), c.dp(26), Gravity.BOTTOM or Gravity.END).apply { setMargins(0, 0, c.dp(4), c.dp(4)) })
        return box
    }

    private val dateFormat = SimpleDateFormat("d MMM yyyy, HH:mm", Locale("id", "ID"))
}

/** The picture of an empty save slot: a dashed frame, with a plus when you can save into it. */
private class EmptyThumb(context: Context, private val plus: Boolean) : android.view.View(context) {
    private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    private val r = android.graphics.RectF()
    override fun onMeasure(wSpec: Int, hSpec: Int) {
        val w = MeasureSpec.getSize(wSpec); setMeasuredDimension(w, (w / 1.5f).toInt())
    }
    override fun onDraw(c: android.graphics.Canvas) {
        val w = width.toFloat(); val h = height.toFloat(); val d = resources.displayMetrics.density
        p.style = android.graphics.Paint.Style.STROKE; p.strokeWidth = 1.5f * d; p.color = Palette.GOLD_FAINT
        p.pathEffect = android.graphics.DashPathEffect(floatArrayOf(6 * d, 5 * d), 0f)
        r.set(p.strokeWidth, p.strokeWidth, w - p.strokeWidth, h - p.strokeWidth); c.drawRoundRect(r, 10 * d, 10 * d, p)
        p.pathEffect = null
        if (plus) {
            p.color = Palette.GOLD_SOFT; p.strokeWidth = 2.5f * d; p.strokeCap = android.graphics.Paint.Cap.ROUND
            val s = h * 0.18f
            c.drawLine(w / 2 - s, h / 2, w / 2 + s, h / 2, p); c.drawLine(w / 2, h / 2 - s, w / 2, h / 2 + s, p)
        }
    }
}
