package com.example.data

const val CLIPBOARD_RECENT_EXPIRY_MILLIS = 30L * 60L * 1000L
const val MAX_RECENT_CLIPBOARD_ITEMS = 80

data class ClipboardEntry(
    val id: String,
    val text: String,
    val createdAtMillis: Long,
    val isPinned: Boolean,
)

object ClipboardHistoryCodec {

    private fun escape(value: String): String {
        val sb = StringBuilder(value.length)
        value.forEach { ch ->
            when (ch) {
                '\\' -> sb.append("\\\\")
                '|' -> sb.append("\\p")
                ';' -> sb.append("\\s")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun unescape(value: String): String {
        val sb = StringBuilder(value.length)
        var i = 0
        while (i < value.length) {
            val ch = value[i]
            if (ch == '\\' && i + 1 < value.length) {
                when (value[i + 1]) {
                    '\\' -> sb.append('\\')
                    'p' -> sb.append('|')
                    's' -> sb.append(';')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    else -> sb.append(value[i + 1])
                }
                i += 2
            } else {
                sb.append(ch)
                i += 1
            }
        }
        return sb.toString()
    }

    fun encode(entries: List<ClipboardEntry>): String {
        if (entries.isEmpty()) return ""
        return entries.joinToString(separator = ";") { entry ->
            listOf(
                escape(entry.id),
                if (entry.isPinned) "1" else "0",
                entry.createdAtMillis.toString(),
                escape(entry.text),
            ).joinToString(separator = "|")
        }
    }

    fun decode(raw: String?): List<ClipboardEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";").mapNotNull { record ->
            if (record.isBlank()) return@mapNotNull null
            val parts = record.split("|", limit = 4)
            if (parts.size != 4) return@mapNotNull null
            val id = unescape(parts[0]).takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val isPinned = parts[1] == "1"
            val createdAt = parts[2].toLongOrNull() ?: 0L
            val text = unescape(parts[3])
            if (text.isBlank()) return@mapNotNull null
            ClipboardEntry(
                id = id,
                text = text,
                createdAtMillis = createdAt,
                isPinned = isPinned,
            )
        }
    }
}

object ClipboardHistoryHelper {

    fun defaultEntriesFromSnippets(
        snippets: List<String>,
        nowMillis: Long = 0L,
    ): List<ClipboardEntry> {
        return snippets
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .mapIndexed { idx, snippet ->
                ClipboardEntry(
                    id = "seed_${idx}_${snippet.hashCode()}",
                    text = snippet,
                    createdAtMillis = nowMillis,
                    isPinned = true,
                )
            }
    }

    fun pruneExpired(
        entries: List<ClipboardEntry>,
        nowMillis: Long,
        expiryMillis: Long = CLIPBOARD_RECENT_EXPIRY_MILLIS,
    ): List<ClipboardEntry> {
        return entries.filter { entry ->
            entry.isPinned || (nowMillis - entry.createdAtMillis) < expiryMillis
        }
    }

    fun addCopiedText(
        entries: List<ClipboardEntry>,
        text: String,
        nowMillis: Long,
        maxRecentItems: Int = MAX_RECENT_CLIPBOARD_ITEMS,
    ): List<ClipboardEntry> {
        val cleaned = text.trim()
        val activeEntries = pruneExpired(entries, nowMillis)
        if (cleaned.isEmpty()) return activeEntries

        val existingPinned = activeEntries.firstOrNull { it.isPinned && it.text == cleaned }
        if (existingPinned != null) {
            val remaining = activeEntries.filterNot { it.id == existingPinned.id }
            val pinnedHead = existingPinned.copy(createdAtMillis = nowMillis)
            val recentList = remaining.filterNot { it.isPinned }
            val pinnedList = remaining.filter { it.isPinned }
            return recentList + listOf(pinnedHead) + pinnedList
        }

        val withoutDuplicateRecent = activeEntries.filterNot { !it.isPinned && it.text == cleaned }
        val newEntry = ClipboardEntry(
            id = "clip_${nowMillis}_${cleaned.hashCode()}",
            text = cleaned,
            createdAtMillis = nowMillis,
            isPinned = false,
        )

        val recentItems = (listOf(newEntry) + withoutDuplicateRecent.filterNot { it.isPinned })
            .take(maxRecentItems)
        val pinnedItems = withoutDuplicateRecent.filter { it.isPinned }
        return recentItems + pinnedItems
    }

    fun togglePin(
        entries: List<ClipboardEntry>,
        entryId: String,
        nowMillis: Long,
    ): List<ClipboardEntry> {
        val pruned = pruneExpired(entries, nowMillis)
        val target = pruned.firstOrNull { it.id == entryId } ?: return pruned
        val updatedEntry = target.copy(
            isPinned = !target.isPinned,
            createdAtMillis = nowMillis,
        )
        val others = pruned.filterNot { it.id == entryId }
        val recent = others.filterNot { it.isPinned }
        val pinned = others.filter { it.isPinned }
        return if (updatedEntry.isPinned) {
            recent + listOf(updatedEntry) + pinned
        } else {
            listOf(updatedEntry) + recent + pinned
        }
    }

    fun addPinnedText(
        entries: List<ClipboardEntry>,
        text: String,
        nowMillis: Long,
    ): List<ClipboardEntry> {
        val cleaned = text.trim()
        val pruned = pruneExpired(entries, nowMillis)
        if (cleaned.isEmpty()) return pruned
        val withoutSame = pruned.filterNot { it.text == cleaned }
        val pinnedEntry = ClipboardEntry(
            id = "pin_${nowMillis}_${cleaned.hashCode()}",
            text = cleaned,
            createdAtMillis = nowMillis,
            isPinned = true,
        )
        val recent = withoutSame.filterNot { it.isPinned }
        val pinned = withoutSame.filter { it.isPinned }
        return recent + listOf(pinnedEntry) + pinned
    }

    fun removeEntry(entries: List<ClipboardEntry>, entryId: String): List<ClipboardEntry> {
        return entries.filterNot { it.id == entryId }
    }

    fun removeByText(entries: List<ClipboardEntry>, text: String): List<ClipboardEntry> {
        return entries.filterNot { it.text == text }
    }

    fun clearRecent(entries: List<ClipboardEntry>): List<ClipboardEntry> {
        return entries.filter { it.isPinned }
    }
}
