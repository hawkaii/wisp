package app.wispnotes.note

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tags typed in the share sheet: the words, and their way into the note. */
class TagsTest {
    @Test fun cleansWhatIsTyped() {
        assertEquals("jobs", Tags.clean("#jobs"))
        assertEquals("jobs", Tags.clean("  ##jobs  "))
        assertEquals("to-read", Tags.clean(" #to-read "))
        assertEquals(null, Tags.clean("   "))
        assertEquals(null, Tags.clean("#"))
    }

    @Test fun neverAddsTheSameTagTwice() {
        val once = Tags.add(emptyList(), "#jobs")
        assertEquals(listOf("jobs"), once)
        val twice = Tags.add(once, "gift")
        assertEquals(listOf("jobs", "gift"), twice)
        assertEquals(listOf("jobs", "gift"), Tags.add(twice, "Jobs"))
        assertEquals(listOf("jobs", "gift"), Tags.add(twice, "#JOBS"))
        assertEquals(twice, Tags.add(twice, ""))
    }

    private val url = "https://x.com/u/status/1"

    private fun draft(tags: List<String>) =
        NoteDraft(Source.detect(url), url, "A tweet", LocalDate.of(2026, 12, 7), tags = tags)

    @Test fun typedTagsAreWritten() {
        val out = Note.render(draft(listOf("jobs", "kotlin")))
        assertEquals(listOf("tweet", "x", "jobs", "kotlin"), Frontmatter.tags(out))
    }

    @Test fun aTypedTagDoesNotRepeatASourceTag() {
        val out = Note.render(draft(listOf("Tweet", "jobs")))
        assertEquals(listOf("tweet", "x", "jobs"), Frontmatter.tags(out))
    }

    @Test fun typedTagsReachTheTemplate() {
        val template = Template(
            name = "Tweet",
            noteContentFormat = "Tags: {{tags}}",
            properties = listOf(TemplateProperty("tags", "{{tags}}", PropertyType.MULTITEXT)),
        )
        val d = draft(listOf("jobs"))
        val out = Note.render(d, template, Capture.of(d))
        assertEquals(listOf("tweet", "x", "jobs"), Frontmatter.tags(out))
        assertTrue(out.contains("Tags: tweet, x, jobs"))
    }
}
