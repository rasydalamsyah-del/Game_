package com.rudi.game.screens

import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import com.rudi.game.data.GameState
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

        fun refresh() {
            list.removeAllViews()
            val first = if (saving) 1 else SaveStore.AUTOSAVE
            for (i in first..SaveStore.SLOT_COUNT) {
                val slot = store.get(i)
                val row = slotRow(context, i, slot)
                row.setOnClickListener {
                    if (saving) {
                        if (slot == null) {
                            row.haptic(); store.put(i, GameState(context)); refresh(); host.toast("Tersimpan di Slot $i")
                        } else {
                            row.haptic()
                            host.confirm("Timpa simpanan di Slot $i?", "Timpa") {
                                store.put(i, GameState(context)); refresh(); host.toast("Tersimpan di Slot $i")
                            }
                        }
                    } else {
                        if (slot == null) { row.shake(); host.toast("Slot ini masih kosong") }
                        else { row.haptic(); onLoad(slot) }
                    }
                }
                list.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, context.dp(86)).apply {
                    bottomMargin = context.dp(10)
                })
            }
        }
        refresh()
        host.push(host.panel(if (saving) "Simpan" else "Muat", list))
    }

    private fun slotRow(c: Context, index: Int, slot: SaveSlot?): LinearLayout {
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
        val thumb = CgView(c, 0, locked = slot == null).apply { ratio = 1.5f }
        row.addView(thumb, LinearLayout.LayoutParams(c.dp(96), ViewGroup.LayoutParams.WRAP_CONTENT))
        val texts = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), 0, 0, 0) }
        val name = if (index == SaveStore.AUTOSAVE) "Simpan otomatis" else "Slot $index"
        texts.addView(c.label(name, 16f, Palette.TEXT, Fonts.medium))
        if (slot != null) {
            texts.addView(c.label("Hari 1 · ${slot.replies} balasan dipilih", 14f, Palette.GOLD))
            texts.addView(c.label(dateFormat.format(Date(slot.time)), 12f, Palette.TEXT_DIM))
        } else {
            texts.addView(c.label("Kosong", 14f, Palette.TEXT_FAINT))
        }
        row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        return row
    }

    private val dateFormat = SimpleDateFormat("d MMM yyyy, HH:mm", Locale("id", "ID"))
}
