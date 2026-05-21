package com.example.data.repository

import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CommunityPost(
    val id: String,
    val authorName: String,
    val authorLevel: String,
    val runTitle: String,
    val distanceKm: Double,
    val timeMinutes: Int,
    val avgPace: String,
    val timestampText: String,
    val initialLikes: Int,
    val isLikedByMe: Boolean = false,
    val comments: List<Comment> = emptyList(),
    val pointsMapPreview: List<Pair<Double, Double>> = emptyList() // small trail visual helper
)

data class Comment(
    val author: String,
    val text: String,
    val timeAgo: String
)

data class ClubChallenge(
    val id: String,
    val title: String,
    val description: String,
    val targetValue: String,
    val progressPercent: Int,
    val daysLeft: Int,
    val isEnrolled: Boolean = false,
    val category: String // "Distance", "Speed", "Streak"
)

object UserRepository {
    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _communityPosts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts.asStateFlow()

    private val _challenges = MutableStateFlow<List<ClubChallenge>>(emptyList())
    val challenges: StateFlow<List<ClubChallenge>> = _challenges.asStateFlow()

    init {
        // Initialize default premium mock social feed
        _communityPosts.value = listOf(
            CommunityPost(
                id = "post_1",
                authorName = "Sofia Martinez",
                authorLevel = "Marathoner",
                runTitle = "Gears up for Boston 🦄",
                distanceKm = 18.2,
                timeMinutes = 92,
                avgPace = "5:03 min/km",
                timestampText = "2 hrs ago",
                initialLikes = 32,
                comments = listOf(
                    Comment("David K.", "Incredible pace Sofia! Keep crushin it! 🚀", "1 hr ago"),
                    Comment("Jessica L.", "Wow, looking super strong!", "30 mins ago")
                ),
                pointsMapPreview = listOf(Pair(0.0, 0.0), Pair(1.0, 2.0), Pair(3.0, 1.5), Pair(4.0, 3.5))
            ),
            CommunityPost(
                id = "post_2",
                authorName = "David Chen",
                authorLevel = "Trail Enthusiast",
                runTitle = "Rainy recovery sprint 🌧️",
                distanceKm = 5.4,
                timeMinutes = 26,
                avgPace = "4:48 min/km",
                timestampText = "5 hrs ago",
                initialLikes = 14,
                comments = emptyList(),
                pointsMapPreview = listOf(Pair(0.0, 0.0), Pair(-1.0, 1.0), Pair(-2.0, 3.0), Pair(0.0, 4.0))
            ),
            CommunityPost(
                id = "post_3",
                authorName = "Sarah Jenkins",
                authorLevel = "Sprinter",
                runTitle = "Personal Record on 5K! 🔥",
                distanceKm = 5.0,
                timeMinutes = 19,
                avgPace = "3:48 min/km",
                timestampText = "Yesterday",
                initialLikes = 58,
                comments = listOf(
                    Comment("Sofia Martinez", "Sub 20 mins! Outstanding milestone, Sarah! 🎉", "Yesterday"),
                    Comment("Trainer Bob", "All that interval work is paying off!", "Yesterday")
                )
            )
        )

        // Initialize dynamic fitness challenges
        _challenges.value = listOf(
            ClubChallenge(
                id = "ch_1",
                title = "May Half Marathon Kickoff",
                description = "Complete a single, continuous run of 21.1 KM (13.1 miles) anytime this month.",
                targetValue = "21.1 km",
                progressPercent = 0,
                daysLeft = 10,
                isEnrolled = true,
                category = "Distance"
            ),
            ClubChallenge(
                id = "ch_2",
                title = "Consistency Legend",
                description = "Log at least 3 runs of 5 KM or more for 4 consecutive weeks.",
                targetValue = "12 Runs",
                progressPercent = 58,
                daysLeft = 15,
                isEnrolled = true,
                category = "Streak"
            ),
            ClubChallenge(
                id = "ch_3",
                title = "The 100K Century Club",
                description = "Accumulate 100 kilometers of tracked runs. Only items logged on GPS qualify.",
                targetValue = "100 km",
                progressPercent = 42,
                daysLeft = 24,
                isEnrolled = false,
                category = "Distance"
            )
        )
    }

    // --- Actions ---

    fun loginUser(name: String, isGuest: Boolean) {
        _userProfile.update {
            it.copy(
                name = name,
                fitnessLevel = if (isGuest) "Guest Challenger" else "Elite Runner"
            )
        }
    }

    fun logout() {
        _userProfile.update { UserProfile() }
    }

    fun updateWeeklyGoal(newGoal: Double) {
        _userProfile.update { it.copy(weeklyGoalKm = newGoal) }
    }

    fun addRunToTotal(meters: Double) {
        val km = meters / 1000.0
        _userProfile.update {
            it.copy(
                totalKmRun = it.totalKmRun + km,
                levelPoints = it.levelPoints + (km * 10).toInt()
            )
        }
    }

    fun toggleLikePost(postId: String) {
        _communityPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) {
                    val nextLiked = !post.isLikedByMe
                    val nextLikes = if (nextLiked) post.initialLikes + 1 else post.initialLikes
                    post.copy(isLikedByMe = nextLiked, initialLikes = nextLikes)
                } else {
                    post
                }
            }
        }
    }

    fun addComment(postId: String, text: String, author: String = "You") {
        if (text.isBlank()) return
        _communityPosts.update { posts ->
            posts.map { post ->
                if (post.id == postId) {
                    val newComment = Comment(author = author, text = text, timeAgo = "Just now")
                    post.copy(comments = post.comments + newComment)
                } else {
                    post
                }
            }
        }
    }

    fun toggleChallengeEnrollment(challengeId: String) {
        _challenges.update { list ->
            list.map { challenge ->
                if (challenge.id == challengeId) {
                    challenge.copy(isEnrolled = !challenge.isEnrolled)
                } else {
                    challenge
                }
            }
        }
    }
}
