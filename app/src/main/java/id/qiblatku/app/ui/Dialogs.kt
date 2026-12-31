package id.qiblatku.app.ui

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import id.qiblatku.app.MainActivity
import id.qiblatku.app.R
import id.qiblatku.app.Lang

/**
 * Alert informasi Qiblatku (revisi v2.1.2): semua dialog
 * aplikasi memakai cangkang ini, bukan dialog bawaan
 * Android yang terasa asing. Kepala berikon lingkaran
 * lembut, judul jelas, isi ringkas bahasa awam, tombol
 * besar sama gaya dengan layar lain, terang/gelap
 * mengikuti tema. API Builder-nya sengaja mirip yang
 * lama agar semua pemanggil ikut terdesain ulang.
 */
internal class QiblatDialogBuilder(private val activity: MainActivity) {
    private var title: String? = null
    private var message: String? = null
    private var content: View? = null
    private var positive: Pair<String, DialogInterface.OnClickListener?>? = null
    private var neutral: Pair<String, DialogInterface.OnClickListener?>? = null
    private var negative: Pair<String, DialogInterface.OnClickListener?>? = null
    private var choiceLabels: Array<String>? = null
    private var choiceCurrent: Int = -1
    private var choiceListener: DialogInterface.OnClickListener? = null
    private var itemsListener: DialogInterface.OnClickListener? = null

    fun setTitle(value: CharSequence?): QiblatDialogBuilder =
        apply { title = value?.toString() }

    fun setMessage(value: CharSequence?): QiblatDialogBuilder =
        apply { message = value?.toString() }

    fun setView(view: View?): QiblatDialogBuilder =
        apply { content = view }

    fun setPositiveButton(
        label: CharSequence?,
        listener: DialogInterface.OnClickListener?
    ): QiblatDialogBuilder = apply {
        positive = (label?.toString() ?: "") to listener
    }

    fun setNeutralButton(
        label: CharSequence?,
        listener: DialogInterface.OnClickListener?
    ): QiblatDialogBuilder = apply {
        neutral = (label?.toString() ?: "") to listener
    }

    fun setNegativeButton(
        label: CharSequence?,
        listener: DialogInterface.OnClickListener?
    ): QiblatDialogBuilder = apply {
        negative = (label?.toString() ?: "") to listener
    }

    fun setSingleChoiceItems(
        labels: Array<String>, current: Int,
        listener: DialogInterface.OnClickListener
    ): QiblatDialogBuilder = apply {
        choiceLabels = labels
        choiceCurrent = current
        choiceListener = listener
    }

    fun setItems(
        labels: Array<String>,
        listener: DialogInterface.OnClickListener
    ): QiblatDialogBuilder = apply {
        choiceLabels = labels
        choiceCurrent = -1
        itemsListener = listener
    }

    fun create(): Dialog {
        val dialog = Dialog(activity)
        dialog.setContentView(buildShell(dialog))
        dialog.window?.apply {
            setBackgroundDrawable(
                android.graphics.drawable.ColorDrawable(
                    Color.TRANSPARENT
                )
            )
            val width = minOf(
                activity.resources.displayMetrics.widthPixels - activity.dp(32),
                activity.dp(420)
            )
            setLayout(
                width,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.CENTER)
            setDimAmount(0.45f)
            setSoftInputMode(
                WindowManager.LayoutParams
                    .SOFT_INPUT_ADJUST_RESIZE
            )
        }
        return dialog
    }

    fun show(): Dialog = create().also { it.show() }

    /** Ikon kepala mengikuti isi alert, bahasa awam. */
    private fun headerIcon(): Int {
        val t = (title ?: "").lowercase()
        return when {
            "hapus" in t -> R.drawable.ic_trash
            "lokasi" in t || "koordinat" in t ->
                R.drawable.ic_map_pin
            "baterai" in t -> R.drawable.ic_battery
            "cadangan" in t || "pulihkan" in t ->
                R.drawable.ic_download
            "internet" in t || "wi-fi" in t -> R.drawable.ic_wifi
            "murottal" in t || "kecepatan" in t ->
                R.drawable.ic_headphones
            "ulang" in t -> R.drawable.ic_repeat
            "unduh" in t -> R.drawable.ic_download
            "tema" in t -> R.drawable.ic_sun_medium
            "huruf" in t || "tajwid" in t -> R.drawable.ic_book
            "target" in t -> R.drawable.ic_star
            "catatan" in t -> R.drawable.ic_notes
            "sudut" in t || "ihtiyath" in t ->
                R.drawable.ic_compass
            "bulan" in t || "rakaat" in t -> R.drawable.ic_moon
            "nama" in t -> R.drawable.ic_edit
            "peta" in t -> R.drawable.ic_map_pin
            "cari" in t -> R.drawable.ic_search
            else -> R.drawable.ic_info
        }
    }

    private fun buildShell(dialog: Dialog): View {
        val danger = (title ?: "").contains("Hapus") ||
            (positive?.first ?: "").contains("Hapus")
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = activity.roundedBg(activity.cardColor, 28f)
            setPadding(activity.dp(20), activity.dp(18), activity.dp(20), activity.dp(18))
        }
        // Kepala: ikon lingkaran, judul, tombol tutup.
        val head = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        if (!title.isNullOrBlank()) {
            head.addView(
                activity.iconCircle(
                    headerIcon(), 48, 24,
                    activity.themed(if (danger) "#F7E3E3" else "#EAF4F2"),
                    if (danger) activity.themed("#9B2C2C") else activity.teal
                ),
                LinearLayout.LayoutParams(activity.dp(48), activity.dp(48))
            )
            head.addView(
                View(activity),
                LinearLayout.LayoutParams(activity.dp(12), 1)
            )
            head.addView(
                activity.text(title ?: "", 18f, activity.ink, bold = true)
                    .apply { setLineSpacing(0f, 1.3f) },
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
        } else {
            head.addView(
                View(activity),
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
        }
        val close = FrameLayout(activity).apply {
            background = activity.roundedBg(activity.themed("#F1E4C8"), 14f)
            contentDescription = Lang.tr("Tutup")
            isClickable = true
            isFocusable = true
            setOnClickListener { dialog.dismiss() }
            addView(
                activity.icon(R.drawable.ic_close, 20, activity.muted, null),
                FrameLayout.LayoutParams(
                    activity.dp(20), activity.dp(20), Gravity.CENTER
                )
            )
        }
        head.addView(close, LinearLayout.LayoutParams(activity.dp(44), activity.dp(44)))
        root.addView(head)

        if (!message.isNullOrBlank()) {
            root.addView(activity.spacer(12))
            val body = activity.text(message ?: "", 14.5f, activity.ink).apply {
                setLineSpacing(0f, 1.5f)
            }
            val scroll = ScrollView(activity).apply {
                addView(body)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            root.addView(scroll)
            scroll.post {
                val maxH = activity.dp(340)
                if (scroll.height > maxH) {
                    scroll.layoutParams =
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            maxH
                        )
                }
            }
        }

        content?.let { view ->
            root.addView(activity.spacer(8))
            (view.parent as? ViewGroup)?.removeView(view)
            if (view is ScrollView) {
                view.layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    activity.dp(430)
                )
            } else if (view is EditText) {
                view.background =
                    activity.roundedBg(activity.themed("#F1E4C8"), 14f)
                view.setPadding(activity.dp(14), activity.dp(12), activity.dp(14), activity.dp(12))
                view.layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            root.addView(view)
        }

        choiceLabels?.let { labels ->
            root.addView(activity.spacer(12))
            val list = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
            }
            for ((index, label) in labels.withIndex()) {
                val selected = index == choiceCurrent
                val row = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = activity.roundedBg(
                        if (selected) activity.themed("#DFF3E4")
                        else activity.themed("#EAF4F2"), 16f
                    )
                    setPadding(activity.dp(14), activity.dp(10), activity.dp(14), activity.dp(10))
                    minimumHeight = activity.dp(52)
                    contentDescription = label
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        dialog.dismiss()
                        (choiceListener ?: itemsListener)
                            ?.onClick(dialog, index)
                    }
                }
                row.addView(
                    activity.text(label, 14.5f, activity.ink, bold = selected)
                        .apply { setLineSpacing(0f, 1.35f) },
                    LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    )
                )
                if (selected) {
                    row.addView(
                        activity.icon(
                            R.drawable.ic_check, 22,
                            activity.greenText, "Terpilih"
                        ),
                        LinearLayout.LayoutParams(activity.dp(22), activity.dp(22))
                    )
                }
                list.addView(row)
                if (index < labels.lastIndex) {
                    list.addView(activity.spacer(8))
                }
            }
            val scroll = ScrollView(activity).apply {
                addView(list)
            }
            root.addView(scroll)
            scroll.post {
                val maxH = activity.dp(380)
                if (scroll.height > maxH) {
                    scroll.layoutParams =
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            maxH
                        )
                }
            }
        }

        val buttons = listOfNotNull(
            positive?.let { it to true },
            neutral?.let { it to false },
            negative?.let { it to false }
        )
        if (buttons.isNotEmpty()) {
            root.addView(activity.spacer(16))
            for ((index, entry) in buttons.withIndex()) {
                val (button, isPrimary) = entry
                val (label, listener) = button
                val isDanger = label.contains("Hapus")
                val btn = activity.actionButton(
                    label,
                    when {
                        isDanger -> R.drawable.ic_trash
                        isPrimary -> R.drawable.ic_check
                        else -> R.drawable.ic_close
                    },
                    when {
                        isDanger -> activity.themed("#B3261E")
                        isPrimary -> activity.tealBg
                        else -> activity.themed("#EAF4F2")
                    },
                    if (isPrimary || isDanger) {
                        Color.WHITE
                    } else {
                        activity.teal
                    }
                ) {
                    dialog.dismiss()
                    listener?.onClick(
                        dialog,
                        DialogInterface.BUTTON_POSITIVE
                    )
                }
                root.addView(btn)
                if (index < buttons.lastIndex) {
                    root.addView(activity.spacer(10))
                }
            }
        }
        return root
    }
}
