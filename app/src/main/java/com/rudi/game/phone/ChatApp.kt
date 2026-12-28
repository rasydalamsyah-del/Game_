package com.rudi.game.phone

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import com.rudi.game.data.GameSettings
import com.rudi.game.story.Beat
import com.rudi.game.story.Contact
import com.rudi.game.story.Content
import com.rudi.game.story.Msg
import com.rudi.game.story.bagItems
import com.rudi.game.story.giftFits
import com.rudi.game.story.giftGiven
import com.rudi.game.story.giveItem
import com.rudi.game.story.dateBlocked
import com.rudi.game.story.datePlaces
import com.rudi.game.story.canConfess
import com.rudi.game.ui.CgView
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.hapticChoice
import com.rudi.game.ui.roundRect
import com.rudi.game.ui.shake
import kotlin.math.sin

/**
 * The messenger. The contact list shows the last message, time and unread
 * count; a conversation shows bubbles, photos and a typing indicator, and the
 * player answers by picking one of the offered replies.
 */
class ChatApp(private val h: PhoneHost) {
    private val c: Context = h.ctx
    private val e get() = h.engine
    private val t get() = Themes.cur.t
    private val list = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
    private var filter = ""

    fun build(): View {
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        val search = EditText(c).apply {
            hint = "Cari kontak"
            setHintTextColor(t.textDim); setTextColor(t.text)
            textSize = 15f * Themes.cur.textScale
            typeface = t.font
            isSingleLine = true
            background = roundRect(t.surface, c.dpf(24))
            setPadding(c.dp(18), c.dp(11), c.dp(18), c.dp(11))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, d: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, d: Int) {}
                override fun afterTextChanged(s: Editable?) { filter = s?.toString()?.trim() ?: ""; refresh(false) }
            })
        }
        body.addView(search, W.lp().apply { setMargins(c.dp(16), c.dp(14), c.dp(16), c.dp(6)) })
        body.addView(W.scroll(c, list), W.lp(h = 0).apply { weight = 1f })
        refresh(true)
        return h.nav.page(Apps.CHAT.name, Apps.CHAT.color, body)
    }

    fun refresh(animate: Boolean) {
        list.removeAllViews()
        // Only people whose number you have: someone new appears once they are introduced in a chat.
        val shown = e.threadsByActivity().filter { com.rudi.game.story.Unlocks.contactOpen(e.w, it.id) && e.beats(it.id).isNotEmpty() && (filter.isEmpty() || com.rudi.game.story.Persona.text(it.name).contains(filter, ignoreCase = true)) }
        if (shown.isEmpty()) list.addView(W.empty(c, "Tidak ada kontak bernama \"$filter\""))
        shown.forEachIndexed { i, ct ->
            val row = contactRow(ct)
            list.addView(row, W.lp(h = c.dp(76)))
            if (animate) {
                row.alpha = 0f; row.translationY = c.dpf(14)
                row.animate().alpha(1f).translationY(0f).setStartDelay(40L * i).setDuration(260).start()
            }
        }
    }

    private fun chatAvatar(ct: Contact, last: Msg? = null): View = c.chatAvatarOf(ct, last)

    private fun contactRow(ct: Contact): View {
        val msgs = e.messages(ct.id)
        val unread = e.unread(ct.id)
        // Before the chat is opened only the next new bubble shows.
        val last = (if (unread > 0) e.firstUnseen(ct.id) else null) ?: msgs.take(e.seen(ct.id)).lastOrNull() ?: msgs.lastOrNull()
        val waiting = e.pendingReply(ct.id) != null
        val row = W.row(c).apply { setPadding(c.dp(16), 0, c.dp(16), 0) }
        W.tappable(row) { open(ct.id) }
        row.addView(chatAvatar(ct, last), LinearLayout.LayoutParams(c.dp(50), c.dp(50)))
        val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), 0, c.dp(8), 0) }
        mid.addView(c.ptext(ct.name, 16f, t.text, bold = true))
        // In a group the preview says who wrote it, as messaging apps do.
        val by = when {
            last == null -> ""
            last.fromMe -> "Kamu: "
            ct.isGroup && last.from.isNotEmpty() -> (Content.contact(last.from)?.name ?: last.from) + ": "
            else -> ""
        }
        val preview = when {
            last == null -> ""
            last.photo >= 0 || last.snap >= 0 -> by + "Foto"
            else -> by + last.text
        }
        mid.addView(c.ptext(if (waiting && unread == 0) "Menunggu balasanmu" else preview, 14f,
            if (unread > 0 || waiting) t.text else t.textDim).apply { maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END })
        row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val right = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.END }
        // The time of the newest message that arrived (the same one the list is sorted by), with its day.
        val newest = msgs.take(maxOf(e.seen(ct.id), 1)).lastOrNull().let { seen -> if (unread > 0) e.firstUnseen(ct.id) ?: seen else seen } ?: msgs.lastOrNull()
        val stamp = (if (unread > 0) msgs.lastOrNull() else newest)?.let { e.whenText(it.day, it.time) } ?: ""
        right.addView(c.ptext(stamp, 12f, if (unread > 0) W.ink(t.accent, t.bg) else t.textDim).apply { maxLines = 1 },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        if (unread > 0) {
            val count = e.unreadCount(ct.id)
            right.addView(c.ptext(if (count > 9) "9+" else count.toString(), 11f, t.onAccent, bold = true, gravity = Gravity.CENTER).apply {
                // The accent darkened until the white number reads at 4.5:1 (Senja's violet alone is 3.8:1).
                background = roundRect(com.rudi.game.ui.Contrast.ensure(t.accent, t.onAccent, 4.5), c.dpf(11)); minWidth = c.dp(22); setPadding(c.dp(6), c.dp(2), c.dp(6), c.dp(2))
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, c.dp(22)).apply { topMargin = c.dp(6) })
        }
        row.addView(right, LinearLayout.LayoutParams(c.dp(64), ViewGroup.LayoutParams.WRAP_CONTENT))
        return row
    }

    /** The conversation on screen right now, if any (its notifications need no banner). */
    var openThread: String? = null
        private set

    /** The open conversation's top bar (name and picture), so a banner can drop in below it. */
    private var openBar: View? = null

    /** Where the open conversation's top bar ends, in [root]'s coordinates; null when no chat is open. */
    fun headerBottom(root: View): Int? {
        val bar = openBar?.takeIf { it.isAttachedToWindow && it.height > 0 } ?: return null
        val a = IntArray(2); bar.getLocationInWindow(a)
        val b = IntArray(2); root.getLocationInWindow(b)
        return a[1] - b[1] + bar.height
    }

    /** Open a conversation by contact id. */
    fun open(id: String) {
        val ct = Content.contact(id) ?: return
        if (!com.rudi.game.story.Unlocks.contactOpen(e.w, id)) return
        openThread = id
        h.changed()
        h.nav.openPage(ChatPage(ct).view) { openThread = null; openBar = null; refresh(false); h.changed() }
    }

    private inner class ChatPage(private val ct: Contact) {
        private val bubbles = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(12), c.dp(8), c.dp(12), c.dp(12)) }
        private val scroll = ScrollView(c).apply { addView(bubbles); isVerticalScrollBarEnabled = false; isFillViewport = true }
        private val bottom = FrameLayout(c)
        val view: View
        private var lastDay = ""
        /** Who wrote the bubble above, in a group (their name shows only when the writer changes). */
        private var lastFrom = ""
        private val queue = ArrayDeque<Msg>()
        /** The person's picture in the top bar; its face follows what they just wrote. */
        private var headFace: Avatar? = null
        private var running = false
        /** What the bottom status bar says right now (null: something else is there), so a repeat doesn't rebuild it. */
        private var status: String? = null
        private val mode get() = GameSettings(c).chatMode

        init {
            val page = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(t.bg); isClickable = true }
            val bar = h.nav.bar(c, Apps.CHAT.color, ct.name, lead = chatAvatar(ct, e.messages(ct.id).take(e.seen(ct.id)).lastOrNull { !it.fromMe }).also { headFace = it as? Avatar }.apply {
                layoutParams = LinearLayout.LayoutParams(c.dp(40), c.dp(40)).apply { marginEnd = c.dp(12) }
            })
            if (ct.isGroup) {
                // A group has no number to call and no profile: tapping the bar says who is in it.
                bar.contentDescription = "Anggota grup ${ct.name}"
                bar.setOnClickListener { h.sfx(Sfx.TAP); h.toast("Anggota: " + com.rudi.game.story.Persona.text(ct.status)) }
            } else {
                bar.addView(W.button(c, "Telepon", filled = false, color = PhoneNav.barTextColor()) { CallFlow(h).outgoing(ct.id) }.apply {
                    textSize = 12f * com.rudi.game.phone.Themes.cur.textScale; setPadding(c.dp(12), c.dp(6), c.dp(12), c.dp(6))
                })
                // Tap the name or picture for the contact's profile, as in a messaging app.
                bar.contentDescription = "Info kontak ${ct.name}"
                bar.setOnClickListener { h.sfx(Sfx.TAP); h.nav.openPage(ProfilePage(h, ct).build()) }
            }
            page.addView(bar)
            openBar = bar
            page.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            page.addView(bottom, W.lp())
            view = page
            val all = e.messages(ct.id)
            val seenN = e.seen(ct.id)
            for (m in all.take(seenN)) addBubble(m, animate = false)
            queue.addAll(all.drop(seenN))
            bubbles.isClickable = true
            bubbles.setOnClickListener { if (queue.isNotEmpty() && !running) onTap() }
            if (queue.isEmpty()) showBottom()
            else {
                // The bubble that already arrived shows at once; the rest follow at the chosen pace.
                if (!queue.first().fromMe) revealNext(animate = false)
                when {
                    queue.isEmpty() -> finishQueue()
                    mode == 0 -> runAuto(stopAtMine = false, firstDelay = 500L)
                    else -> showContinueHint()
                }
            }
            scrollToEnd(false)
        }

        // ---- pacing of new messages on the page (see GameSettings.chatMode)

        private fun revealNext(animate: Boolean = true) {
            val m = queue.removeFirstOrNull() ?: return
            addBubble(m, animate)
            if (!m.fromMe && animate) h.sfx(Sfx.POP)
            e.markSeen(ct.id, e.seen(ct.id) + 1)
            scrollToEnd(true)
        }

        private fun finishQueue() {
            running = false
            e.markRead(ct.id)
            h.changed()
            showBottom()
        }

        /** Play on by itself; with [stopAtMine] it waits before your own message for a tap. */
        private fun runAuto(stopAtMine: Boolean, firstDelay: Long = 0L) {
            running = true
            showStatus(WAITING)
            val next = queue.firstOrNull() ?: return finishQueue()
            if (next.fromMe && stopAtMine) { running = false; showContinueHint(); return }
            if (next.fromMe) { bubbles.postDelayed({ revealNext(); runAuto(stopAtMine) }, firstDelay + 400); return }
            val typing = typingFor(next, GameSettings(c).textSpeed)
            bubbles.postDelayed({
                showTypingDots(typing)
                bubbles.postDelayed({ revealNext(); runAuto(stopAtMine) }, typing)
            }, firstDelay)
        }

        private fun onTap() {
            bottom.removeAllViews(); status = null
            when (mode) {
                1 -> { revealNext(); if (queue.isEmpty()) finishQueue() else showContinueHint() }
                2 -> { if (queue.first().fromMe) revealNext(); runAuto(stopAtMine = true, firstDelay = 300L) }
                else -> runAuto(stopAtMine = false)
            }
        }

        /** While messages wait: a bar that says what a tap does (also anywhere on the chat). */
        private fun showContinueHint() {
            bottom.removeAllViews(); status = null
            val next = queue.firstOrNull() ?: return showBottom()
            val box = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(t.surface)
                setPadding(c.dp(14), c.dp(10), c.dp(14), c.dp(30))
            }
            val writer = if (ct.isGroup && next.from.isNotEmpty()) Content.contact(next.from)?.name ?: ct.name else ct.name
            val text = if (next.fromMe) "Ketuk untuk mengirim: \"${next.text}\"" else "Ada pesan baru dari $writer · Ketuk untuk membaca"
            val b = c.ptext(text, 15f, t.text, bold = true, gravity = Gravity.CENTER).apply {
                background = roundRect((t.accent and 0x00FFFFFF) or 0x22000000, c.dpf(24), t.accent, c.dp(1.5f))
                setPadding(c.dp(16), c.dp(12), c.dp(16), c.dp(12))
                maxLines = 2
                isClickable = true
                bounceOnPress()
                setOnClickListener { haptic(); if (!running) onTap() }
            }
            box.addView(b, W.lp())
            bottom.addView(box)
        }

        private fun dayChip(text: String): View {
            val wrap = FrameLayout(c)
            wrap.addView(c.ptext(text, 12f, t.textDim, gravity = Gravity.CENTER).apply {
                background = roundRect(if (t.dark) 0x18FFFFFF else 0x10000000, c.dpf(12)); setPadding(c.dp(12), c.dp(4), c.dp(12), c.dp(4))
            }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL))
            wrap.setPadding(0, c.dp(6), 0, c.dp(10))
            return wrap
        }

        /** A photo bubble opens the photo large when tapped. */
        private fun tapToView(bubble: View, m: Msg, open: () -> Unit) {
            bubble.isClickable = true
            bubble.contentDescription = (if (m.fromMe) "Fotomu" else "Foto dari " + who(m)) + ". Ketuk untuk melihat"
            bubble.setOnClickListener { bubble.haptic(); h.sfx(Sfx.TAP); open() }
        }

        private fun who(m: Msg): String = Content.contact(m.from)?.name ?: com.rudi.game.story.Content.people.firstOrNull { it.id == m.from }?.name ?: ct.name

        /** One of your own photos, sent in this chat: large, with where and when it was taken. */
        private fun showSnap(ph: com.rudi.game.story.Photo, m: Msg) {
            viewer(PlaceView(c).apply { photo(ph); ratio = 0.72f },
                "${Content.place(ph.location).name} · ${com.rudi.game.story.Tanggal.text(ph.day)} · ${com.rudi.game.story.World.clockText(ph.minutes)}",
                if (m.fromMe) "Fotomu. Aslinya ada di Galeri." else "Dari ${who(m)}")
        }

        /** A photo someone sent you: large, with its title; it is kept in Galeri > Kenangan. */
        private fun showMemory(index: Int, m: Msg) =
            PhotoViewer.memory(h, index, (if (m.fromMe) "Fotomu" else "Dari ${who(m)}") + " · tersimpan di Galeri")

        private fun viewer(picture: View, title: String, note: String) = PhotoViewer.show(h, picture, title, note)

        private fun addBubble(m: Msg, animate: Boolean) {
            if (!m.fromMe && m.text.isNotBlank()) headFace?.mood = com.rudi.game.story.Mood.read(m.text)
            // Group by the day each message arrived; a message whose day isn't known keeps the last label.
            val today = h.engine.w.day
            val day = when {
                m.time == "Kemarin" -> "Kemarin"
                m.day == 0 -> lastDay.ifEmpty { "Hari ini" }
                m.day == today -> "Hari ini"
                m.day == today - 1 -> "Kemarin"
                else -> com.rudi.game.story.Tanggal.text(m.day)
            }
            if (day != lastDay) { bubbles.addView(dayChip(day)); lastDay = day; lastFrom = "" }
            // In a group, the writer's name heads their first bubble in a row, in their colour.
            val writer = if (ct.isGroup && !m.fromMe && m.from.isNotEmpty() && m.from != lastFrom) Content.contact(m.from) else null
            lastFrom = if (m.fromMe) "" else m.from
            val wrap = FrameLayout(c)
            val bubble = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                val r = c.dpf(18); val small = c.dpf(5)
                background = GradientDrawable().apply {
                    setColor(if (m.fromMe) t.bubbleMe else t.bubbleThem)
                    cornerRadii = if (m.fromMe) floatArrayOf(r, r, r, r, small, small, r, r) else floatArrayOf(r, r, r, r, r, r, small, small)
                    if (!t.dark && !m.fromMe) setStroke(c.dp(1), 0x14000000)
                }
                setPadding(c.dp(14), c.dp(9), c.dp(12), c.dp(7))
            }
            val fg = if (m.fromMe) t.bubbleMeText else t.bubbleThemText
            if (writer != null) bubble.addView(c.ptext(writer.name, 12.5f, W.ink(com.rudi.game.story.Persona.colorOf(writer.id, writer.color), t.bubbleThem), bold = true), W.lp().apply { bottomMargin = c.dp(2) })
            val snap = if (m.snap >= 0) e.w.photos.firstOrNull { it.id == m.snap } else null
            if (snap != null) {
                bubble.setPadding(c.dp(6), c.dp(6), c.dp(6), c.dp(7))
                bubble.addView(PlaceView(c).apply { photo(snap); ratio = 1.25f },
                    LinearLayout.LayoutParams(c.dp(200), ViewGroup.LayoutParams.WRAP_CONTENT))
                tapToView(bubble, m) { showSnap(snap, m) }
            } else if (m.snap >= 0) {
                // A photo deleted before this version kept sent copies: say so instead of an empty bubble.
                bubble.addView(c.ptext("Foto ini sudah dihapus", 14.5f, (fg and 0x00FFFFFF) or 0xB3000000.toInt()).apply {
                    setTypeface(typeface, android.graphics.Typeface.ITALIC)
                })
            } else if (m.photo >= 0) {
                bubble.setPadding(c.dp(6), c.dp(6), c.dp(6), c.dp(7))
                bubble.addView(CgView(c, m.photo, locked = false).apply { ratio = 1.25f }, LinearLayout.LayoutParams(c.dp(200), ViewGroup.LayoutParams.WRAP_CONTENT))
                e.newCgs += m.photo
                tapToView(bubble, m) { showMemory(m.photo, m) }
            } else if (m.gift.isNotEmpty()) {
                // A parcel: a box, what was sent, and how.
                val row = W.row(c)
                row.addView(GiftBox(c), LinearLayout.LayoutParams(c.dp(44), c.dp(44)))
                val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(10), 0, c.dp(4), 0) }
                col.addView(c.ptext("Kiriman hadiah", 11.5f, (fg and 0x00FFFFFF) or 0xB3000000.toInt(), bold = true))
                col.addView(c.ptext(m.gift.replaceFirstChar { it.uppercase() }, 15.5f, fg, bold = true))
                col.addView(c.ptext("Diantar kurir", 11.5f, (fg and 0x00FFFFFF) or 0x99000000.toInt()))
                row.addView(col)
                bubble.addView(row)
                bubble.contentDescription = m.text
            } else {
                bubble.addView(c.ptext(m.text, 15.5f, fg).apply { setLineSpacing(0f, 1.15f) })
            }
            bubble.addView(c.ptext(m.time + if (m.fromMe) "  ✓✓" else "", 10.5f, (fg and 0x00FFFFFF) or 0x99000000.toInt(), gravity = Gravity.END),
                W.lp().apply { topMargin = c.dp(2) })
            // 76% of a phone's width, and no more than 440 dp on a tablet, so a message reads as a message.
            val maxW = minOf((c.resources.displayMetrics.widthPixels * 0.76f).toInt(), c.dp(440))
            bubble.measure(View.MeasureSpec.makeMeasureSpec(maxW, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            // In a group, a small face beside the first bubble of each writer's run, and room for it under the rest.
            val face = ct.isGroup && !m.fromMe && m.from.isNotEmpty()
            if (face) {
                if (writer != null) wrap.addView(Avatar(c, writer.name, com.rudi.game.story.Persona.colorOf(writer.id, writer.color)).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO },
                    FrameLayout.LayoutParams(c.dp(28), c.dp(28), Gravity.TOP or Gravity.START))
                // Read out who wrote it first.
                Content.contact(m.from)?.let { who -> bubble.contentDescription = who.name + ": " + (bubble.contentDescription ?: m.text) }
            }
            wrap.addView(bubble, FrameLayout.LayoutParams(minOf(bubble.measuredWidth, maxW), ViewGroup.LayoutParams.WRAP_CONTENT,
                if (m.fromMe) Gravity.END else Gravity.START).apply { if (face) leftMargin = c.dp(34) })
            bubbles.addView(wrap, W.lp().apply { bottomMargin = c.dp(6) })
            if (animate) {
                bubble.alpha = 0f
                bubble.translationX = c.dpf(if (m.fromMe) 30 else -30)
                bubble.scaleX = 0.9f; bubble.scaleY = 0.9f
                bubble.pivotX = if (m.fromMe) bubble.measuredWidth.toFloat() else 0f
                bubble.animate().alpha(1f).translationX(0f).scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(DecelerateInterpolator(2f)).start()
            }
        }

        private fun scrollToEnd(smooth: Boolean) {
            scroll.post { if (smooth) scroll.smoothScrollTo(0, bubbles.height) else scroll.scrollTo(0, bubbles.height) }
        }

        private fun bottomBox() = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(t.surface)
            setPadding(c.dp(14), c.dp(10), c.dp(14), c.dp(30))
        }

        /**
         * Where a messenger has its text field, a bar that says what the chat is waiting for.
         * Replies are picked from options, so it is plain text: no cursor, no keyboard.
         */
        private fun statusBar(text: String): View = c.ptext(text, 13f, t.textDim, gravity = Gravity.CENTER).apply {
            background = roundRect(if (t.dark) 0x14FFFFFF else 0x0C000000, c.dpf(24), if (t.dark) 0x22FFFFFF else 0x18000000, c.dp(1))
            // Beside the Foto/Hadiah buttons it matches their height; alone it stays slim.
            setPadding(c.dp(12), c.dp(9), c.dp(12), c.dp(9))
            if (text == IDLE) minHeight = c.dp(46)
            maxLines = 2
            isFocusable = false
            isClickable = true
            setOnClickListener { shake(); if (text == IDLE) h.toast("Pilihan balasan muncul di sini saat ada yang perlu dijawab") }
        }

        /** The bar alone, while nothing can be sent (e.g. the other person is answering). */
        private fun showStatus(text: String) {
            if (status == text) return
            bottom.removeAllViews()
            status = text
            bottom.addView(bottomBox().apply { addView(statusBar(text), W.lp()) })
        }

        private fun showBottom() {
            bottom.removeAllViews(); status = null
            val box = bottomBox()
            val beat = e.pendingReply(ct.id)
            if (beat != null) {
                beat.replies.forEachIndexed { i, r ->
                    val afford = e.canAfford(r)
                    val label = if (afford) r.text else "${r.text}\nUangmu kurang (${com.rudi.game.data.SaveStore.money(e.replyCost(r))})"
                    val b = c.ptext(label, 15f, if (afford) t.text else t.textDim, bold = true, gravity = Gravity.CENTER).apply {
                        background = roundRect((t.accent and 0x00FFFFFF) or 0x22000000, c.dpf(24), if (afford) t.accent else t.textDim, c.dp(1.5f))
                        setPadding(c.dp(16), c.dp(12), c.dp(16), c.dp(12))
                        isClickable = true
                        bounceOnPress()
                        setOnClickListener { if (afford) { hapticChoice(); pick(beat, i) } else shake() }
                    }
                    box.addView(b, W.lp().apply { bottomMargin = c.dp(8) })
                    b.alpha = 0f; b.translationY = c.dpf(20)
                    b.animate().alpha(1f).translationY(0f).setStartDelay(120L + i * 80L).setDuration(300).start()
                }
                box.addView(statusBar(CHOOSE), W.lp())
            } else {
                // Nothing to answer: a quiet line, and the things you can send across the full width.
                box.addView(c.ptext("Belum ada yang perlu dibalas", 12.5f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { bottomMargin = c.dp(8) })
                val row = W.row(c)
                fun weight(first: Boolean) = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { if (!first) marginStart = c.dp(8) }
                // Send one of your own photos, only when there is one this person has something to say about.
                // (Gifts are given from the bag: Tas, Beri.)
                if (e.sendablePhotos(ct.id).isNotEmpty())
                    row.addView(W.button(c, "Foto") { pickPhoto() }.apply { contentDescription = "Kirim foto dari Galeri" }, weight(row.childCount == 0))
                // Ask someone you can date out to a place (and confess or propose there): see DatePage.
                // Only when they are free now; otherwise the reason shows instead of the button.
                val dateWhy = if (com.rudi.game.story.Romance.available(e.w, ct.id)) e.dateBlocked(ct.id) else null
                if (dateWhy != null) box.addView(c.ptext(dateWhy, 12.5f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { bottomMargin = c.dp(8) })
                if (com.rudi.game.story.Romance.available(e.w, ct.id) && dateWhy == null && (e.datePlaces(ct.id).isNotEmpty() || e.canConfess(ct.id))) row.addView(W.button(c, "Ajak", filled = false, color = 0xFFEC628C.toInt()) {
                    DateSheet(h, ct) { before, next -> playFresh(e.messages(ct.id).drop(before), 0L, next) }.open()
                }.apply { contentDescription = "Ajak ${ct.name} jalan" }, weight(row.childCount == 0))
                if (row.childCount > 0) box.addView(row, W.lp())
            }
            bottom.addView(box)
        }

        private fun pickPhoto() {
            val photos = e.sendablePhotos(ct.id).asReversed()
            if (photos.isEmpty()) { h.toast("Belum ada foto baru yang cocok untuk ${ct.name}"); return }
            val panel = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                background = roundRect(t.surface, c.dpf(22)); setPadding(c.dp(16), c.dp(18), c.dp(16), c.dp(16))
            }
            panel.addView(c.ptext("Kirim foto ke ${ct.name}", 18f, t.text, bold = true))
            panel.addView(c.ptext("Dari Galeri: tempat yang ingin ${ct.name} lihat, yang belum kamu kirim.", 13.5f, t.textDim), W.lp().apply { bottomMargin = c.dp(10) })
            val grid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            var line: LinearLayout? = null
            photos.take(9).forEachIndexed { i, ph ->
                if (i % 3 == 0) { line = W.row(c); grid.addView(line, W.lp().apply { bottomMargin = c.dp(8) }) }
                val cell = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
                cell.addView(PlaceView(c).apply { photo(ph); ratio = 0.8f })
                cell.addView(c.ptext("${com.rudi.game.story.Content.place(ph.location).name} · H${ph.day}", 11.5f, t.textDim, gravity = Gravity.CENTER))
                cell.contentDescription = "Foto ${com.rudi.game.story.Content.place(ph.location).name} hari ${ph.day}"
                W.tappable(cell) { h.overlay.pop(); sendPhoto(ph.id) }
                line!!.addView(cell, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(c.dp(3), 0, c.dp(3), 0) })
            }
            if (photos.size % 3 != 0) repeat(3 - photos.size % 3) { line?.addView(View(c), LinearLayout.LayoutParams(0, 1, 1f)) }
            panel.addView(grid)
            h.overlay.push(panel, fullHeight = false)
        }

        private fun sendPhoto(id: Int) {
            val before = e.messages(ct.id).size
            if (!e.sendPhoto(ct.id, id)) return
            h.sfx(Sfx.POP)
            playFresh(e.messages(ct.id).drop(before), first = 0L)
        }

        /** Shows new messages one by one: yours at once, theirs after a typing indicator. */
        /** How long "typing..." shows before [m]: a short reply comes quickly, a long one takes a while to write. */
        private fun typingFor(m: Msg, speed: Int): Long {
            val base = (2200 - speed * 16).toLong().coerceAtLeast(300)
            val len = minOf(m.text.length, 120)
            return (base * (0.45f + len / 80f)).toLong().coerceIn(250L, 3500L)
        }

        private fun playFresh(fresh: List<Msg>, first: Long, after: () -> Unit = {}) {
            if (fresh.any { !it.fromMe }) showStatus(WAITING) else { bottom.removeAllViews(); status = null }
            val speed = GameSettings(c).textSpeed
            var delay = first
            for (m in fresh) {
                if (m.fromMe) { bubbles.postDelayed({ addBubble(m, true); scrollToEnd(true) }, delay); delay += 400; continue }
                val typing = typingFor(m, speed)
                bubbles.postDelayed({ showTypingDots(typing) }, delay)
                delay += typing
                bubbles.postDelayed({ addBubble(m, animate = true); h.sfx(Sfx.POP); scrollToEnd(true) }, delay)
                delay += 350
            }
            bubbles.postDelayed({ e.markRead(ct.id); h.changed(); showBottom(); after() }, delay + 200)
        }

        private fun pick(beat: Beat, i: Int) {
            val r = beat.replies[i]
            val before = e.messages(ct.id).size
            if (remembers(r.effects) != null) (h as? com.rudi.game.PhoneActivity)?.saveBeforeChoice()
            e.reply(beat, i)
            e.markRead(ct.id)
            h.sfx(Sfx.POP)
            remembers(r.effects)?.let { note -> h.toast(note) }
            addBubble(Msg(true, r.text, e.w.clock), animate = true)
            scrollToEnd(true)
            val speed = GameSettings(c).textSpeed
            var delay = 600L
            // New messages = the answer plus anything delivered because of this reply.
            val fresh = e.messages(ct.id).drop(before + 1)
            if (fresh.any { !it.fromMe }) showStatus(WAITING) else { bottom.removeAllViews(); status = null }
            for (m in fresh) {
                if (m.fromMe) { bubbles.postDelayed({ addBubble(m, true); scrollToEnd(true) }, delay); delay += 300; continue }
                val showAt = delay
                val typing = typingFor(m, speed)
                bubbles.postDelayed({ showTypingDots(typing) }, showAt)
                delay += typing
                bubbles.postDelayed({ addBubble(m, animate = true); h.sfx(Sfx.POP); scrollToEnd(true) }, delay)
                delay += 350
            }
            bubbles.postDelayed({ e.markRead(ct.id); h.changed(); showBottom() }, delay + 200)
        }

        private fun showTypingDots(duration: Long) {
            val wrap = FrameLayout(c)
            wrap.addView(TypingDots(c), FrameLayout.LayoutParams(c.dp(64), c.dp(36), Gravity.START))
            bubbles.addView(wrap, W.lp().apply { bottomMargin = c.dp(6) })
            scrollToEnd(true)
            bubbles.postDelayed({ bubbles.removeView(wrap) }, duration)
        }
    }

    private companion object {
        // The bottom bar's words (see ChatPage.statusBar). The "tap to continue" state has its own
        // pill, "Ada pesan baru dari <name> · Ketuk untuk membaca" (tools/screenshots.sh taps it).
        const val CHOOSE = "Pilih balasan di atas"
        const val WAITING = "Menunggu balasan..."
        const val IDLE = "Belum perlu dibalas"
    }

    /** "Typing…" bubble: three dots bouncing in turn. */
    private class TypingDots(context: Context) : View(context) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private var tt = 0f
        private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 900; repeatCount = ValueAnimator.INFINITE
            addUpdateListener { tt = it.animatedValue as Float; invalidate() }
        }
        init { background = roundRect(Themes.cur.t.bubbleThem, context.dpf(18)) }
        override fun onAttachedToWindow() { super.onAttachedToWindow(); anim.start() }
        override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }
        override fun onDraw(canvas: Canvas) {
            val r = context.dpf(3.5f)
            p.color = (Themes.cur.t.bubbleThemText and 0x00FFFFFF) or 0xCC000000.toInt()
            for (i in 0..2) {
                val phase = ((tt - i * 0.18f) * 2 * Math.PI).toFloat()
                val lift = maxOf(0f, sin(phase)) * context.dpf(4)
                canvas.drawCircle(width / 2f + (i - 1) * context.dpf(11), height / 2f - lift, r, p)
            }
        }
    }
}

/** A small wrapped present: a box with a ribbon and a bow. */
private class GiftBox(context: android.content.Context) : View(context) {
    private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    private val r = android.graphics.RectF()
    override fun onDraw(c: android.graphics.Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        p.color = 0x33FFFFFF; r.set(0f, 0f, w, h); c.drawRoundRect(r, w * 0.22f, w * 0.22f, p)
        p.color = 0xFFE8A33D.toInt(); r.set(w * 0.2f, h * 0.38f, w * 0.8f, h * 0.84f); c.drawRoundRect(r, w * 0.05f, w * 0.05f, p)
        p.color = 0xFFF2B957.toInt(); r.set(w * 0.16f, h * 0.28f, w * 0.84f, h * 0.42f); c.drawRoundRect(r, w * 0.05f, w * 0.05f, p)
        p.color = 0xFFE5484D.toInt()
        c.drawRect(w * 0.45f, h * 0.28f, w * 0.55f, h * 0.84f, p)
        c.drawOval(w * 0.30f, h * 0.14f, w * 0.50f, h * 0.30f, p)
        c.drawOval(w * 0.50f, h * 0.14f, w * 0.70f, h * 0.30f, p)
    }
}

/** A chat's picture: the person's own, or for a group two of its members, overlapping. */
fun android.content.Context.chatAvatarOf(ct: Contact, last: Msg? = null): View =
    if (!ct.isGroup) Avatar(this, ct.name, com.rudi.game.story.Persona.colorOf(ct.id, ct.color)).apply {
        // The face follows their latest message to you: glad, sad or surprised.
        if (last != null && !last.fromMe && last.text.isNotBlank()) mood = com.rudi.game.story.Mood.read(last.text)
    } else GroupAvatar(this, ct)

/** Two members of a group, the first in front at the top left, the second behind at the bottom right. */
class GroupAvatar(ctx: android.content.Context, ct: Contact) : FrameLayout(ctx) {
    init {
        val a = Content.contact(ct.members[0]); val b = Content.contact(ct.members.getOrElse(1) { ct.members[0] })
        val pc = com.rudi.game.story.Persona::colorOf
        addView(Avatar(ctx, b?.name ?: ct.name, b?.let { pc(it.id, it.color) } ?: pc(ct.id, ct.color)), LayoutParams(0, 0, Gravity.BOTTOM or Gravity.END))
        addView(Avatar(ctx, a?.name ?: ct.name, a?.let { pc(it.id, it.color) } ?: pc(ct.id, ct.color)), LayoutParams(0, 0, Gravity.TOP or Gravity.START))
        contentDescription = "Grup " + ct.name
    }
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec); val h = MeasureSpec.getSize(heightMeasureSpec)
        val s = (minOf(w, h) * 0.68f).toInt()
        for (i in 0 until childCount) getChildAt(i).layoutParams.apply { width = s; height = s }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }
}
