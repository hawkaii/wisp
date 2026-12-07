package app.wispnotes.note

/**
 * Tags the person types in the share sheet.
 *
 * The rules are the vault's: a tag is one word, the `#` is only how it is written, and the same tag
 * is never stored twice, whatever its case.
 */
object Tags {
    /** `"#jobs"`, `" Jobs "` -> `"jobs"`. Null when there is no word left. */
    fun clean(raw: String): String? = raw.trim().trimStart('#').trim().takeIf { it.isNotEmpty() }

    /** [existing] plus [raw], unless [raw] is blank or already there in another case. */
    fun add(existing: List<String>, raw: String): List<String> {
        val tag = clean(raw) ?: return existing
        return if (existing.any { it.equals(tag, ignoreCase = true) }) existing else existing + tag
    }
}
