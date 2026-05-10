package com.claude.android.data.model

import java.time.Instant

data class Message(
    val id: String,
    val role: Role,
    val content: String,
    val timestamp: Instant = Instant.now(),
    val isStreaming: Boolean = false,
)

enum class Role { USER, ASSISTANT }

data class Chat(
    val id: String,
    val title: String,
    val preview: String,
    val timestamp: String,
    val isPinned: Boolean = false,
    val tag: ChatTag = ChatTag.NONE,
)

enum class ChatTag { NONE, WRITING, CODE, RESEARCH, PERSONAL }

data class Project(
    val id: String,
    val name: String,
    val chatCount: Int,
    val fileCount: Int,
    val swatchColor: Long,
    val icon: ProjectIcon,
    val systemPrompt: String = "",
)

enum class ProjectIcon { SPARKLE, BOOK, EDIT, GRID }

data class GithubRelease(
    val tag_name: String,
    val name: String,
    val body: String,
    val assets: List<GithubAsset>,
    val published_at: String,
)

data class GithubAsset(
    val name: String,
    val browser_download_url: String,
    val size: Long,
)

// Sample data
object SampleData {
    val recents = listOf(
        Chat("1", "Refining the onboarding copy", "Three variants ready — which feels right?", "2m"),
        Chat("2", "Q3 roadmap synthesis", "Pulled themes from 14 customer interviews", "1h"),
        Chat("3", "CSS grid vs flex for this layout", "Use grid — here's why with examples", "Yest"),
        Chat("4", "Translation: contract clause 4.2", "Spanish draft + plain-language summary", "Mon"),
    )

    val libraryGroups = listOf(
        "Today" to listOf(
            Chat("1", "Refining the onboarding copy", "Three variants ready", "2m", tag = ChatTag.WRITING),
            Chat("2", "Q3 roadmap synthesis", "14 interviews · themes", "1h", tag = ChatTag.RESEARCH),
        ),
        "This week" to listOf(
            Chat("3", "CSS grid vs flex for this layout", "Code · explanation", "Yest", tag = ChatTag.CODE),
            Chat("4", "Translation: contract clause 4.2", "Spanish + plain summary", "Mon"),
            Chat("5", "Reading list for the design system rewrite", "8 articles, ranked", "Mon", tag = ChatTag.RESEARCH),
        ),
        "Earlier" to listOf(
            Chat("6", "Investor update — March", "Outline + first draft", "Mar 28", tag = ChatTag.WRITING),
            Chat("7", "Refactor: auth middleware", "Plan + risk notes", "Mar 22", tag = ChatTag.CODE),
        ),
    )

    val projects = listOf(
        Project("1", "Studio website rewrite", 12, 3, 0xFFEFD9CD, ProjectIcon.SPARKLE),
        Project("2", "Q3 board prep", 4, 2, 0xFFDCE2D2, ProjectIcon.BOOK),
        Project("3", "Bedtime stories", 8, 0, 0xFFE8DDC9, ProjectIcon.EDIT),
        Project("4", "Auth refactor", 6, 18, 0xFFDDD7CC, ProjectIcon.GRID),
    )

    val chatMessages = listOf(
        Message("1", Role.USER, "I'm drafting a launch announcement for our new pricing. Can you help me strike the right tone — confident but not pushy?"),
        Message("2", Role.ASSISTANT, "Happy to. A confident-but-not-pushy launch tends to share three things in this order:\n\n• What's changing, in one plain sentence.\n• Why it's better for the reader (not for you).\n• What they should do next, with a single clear action.\n\nWant me to draft an opener in your voice? If you paste a recent email or post, I can match the cadence."),
        Message("3", Role.USER, "Yes — match this: \"We shipped collections this morning. Small change, but it should make organizing your work feel a lot less fiddly.\""),
        Message("4", Role.ASSISTANT, "Got it — that's a great voice to anchor on: direct, low-key, reader-first. Here's a draft in the same register:\n\n**New pricing, same idea.**\nWe rebuilt how plans work this week. It's simpler — fewer tiers, clearer limits, and the things you actually use are now in every plan. Take a look when you have a minute."),
    )
}
