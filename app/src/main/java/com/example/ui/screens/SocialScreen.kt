package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.ClubChallenge
import com.example.data.repository.CommunityPost
import com.example.ui.theme.VoltGreen
import com.example.ui.viewmodel.RunViewModel

@Composable
fun SocialScreen(
    viewModel: RunViewModel,
    modifier: Modifier = Modifier
) {
    val posts by viewModel.communityPosts.collectAsState()
    val challenges by viewModel.challenges.collectAsState()

    var showChallengeTab by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Tab selectors
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (!showChallengeTab) MaterialTheme.colorScheme.surface else Color.Transparent,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { showChallengeTab = false }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "COMMUNITY FEED",
                    color = if (!showChallengeTab) VoltGreen else Color.LightGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (showChallengeTab) MaterialTheme.colorScheme.surface else Color.Transparent,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { showChallengeTab = true }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "CLUB CHALLENGES",
                    color = if (showChallengeTab) VoltGreen else Color.LightGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        if (!showChallengeTab) {
            // Post items LazyColumn
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(posts) { post ->
                    CommunityRunPostCard(
                        post = post,
                        onLikeToggle = { viewModel.toggleLike(post.id) },
                        onSendComment = { text -> viewModel.addComment(post.id, text) }
                    )
                }
            }
        } else {
            // Challenges lists
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(challenges) { challenge ->
                    ClubChallengeRowItem(
                        challenge = challenge,
                        onEnrollToggle = { viewModel.toggleChallenge(challenge.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun CommunityRunPostCard(
    post: CommunityPost,
    onLikeToggle: () -> Unit,
    onSendComment: (String) -> Unit
) {
    var isCommenting by remember { mutableStateOf(false) }
    var commentFieldText by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF2E3544), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Author Title Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val initialChar = post.authorName.firstOrNull()?.toString() ?: "R"
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(VoltGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        initialChar,
                        fontWeight = FontWeight.Black,
                        color = Color.Black,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(post.authorName, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF00E5FF).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(post.authorLevel.uppercase(), fontSize = 8.sp, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(post.timestampText, fontSize = 10.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Run info content
            Text(post.runTitle, fontWeight = FontWeight.Black, color = Color.White, fontSize = 15.sp)

            Spacer(modifier = Modifier.height(8.dp))

            // Metrics Board
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("DISTANCE", fontSize = 9.sp, color = Color.Gray)
                    Text("${post.distanceKm} km", fontSize = 14.sp, fontWeight = FontWeight.Black, color = VoltGreen)
                }
                Column {
                    Text("DURATION", fontSize = 9.sp, color = Color.Gray)
                    Text("${post.timeMinutes} mins", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("AVG PACE", fontSize = 9.sp, color = Color.Gray)
                    Text(post.avgPace, fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Micro route trail mockup (simulating GPS map graphics)
            if (post.pointsMapPreview.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .background(Color(0xFF10131B), RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Draw mini representation
                        val fitTrail = post.pointsMapPreview.map { pair ->
                            Offset(
                                (size.width / 2f) + (pair.first * 30.0).toFloat(),
                                (size.height / 2f) - (pair.second * 10.0).toFloat()
                            )
                        }
                        for (i in 0 until fitTrail.size - 1) {
                            drawLine(color = VoltGreen.copy(alpha = 0.5f), start = fitTrail[i], end = fitTrail[i + 1], strokeWidth = 4f)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Likes/Comments Row Actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Like Button Toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onLikeToggle() }
                ) {
                    Icon(
                        imageVector = if (post.isLikedByMe) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like Run",
                        tint = if (post.isLikedByMe) Color.Red else Color.LightGray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${post.initialLikes}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // Comment Toggle row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isCommenting = !isCommenting }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Leave Comment",
                        tint = Color.LightGray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${post.comments.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // Expanding nested comment nodes lists
            AnimatedVisibility(visible = isCommenting) {
                Column {
                    Divider(color = Color(0xFF2E333D), modifier = Modifier.padding(vertical = 12.dp))

                    post.comments.forEach { comment ->
                        Row(modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(
                                text = "${comment.author}: ",
                                fontWeight = FontWeight.Bold,
                                color = VoltGreen,
                                fontSize = 12.sp
                            )
                            Text(
                                text = comment.text,
                                color = Color.White,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Comment text entry form
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = commentFieldText,
                            onValueChange = { commentFieldText = it },
                            placeholder = { Text("Write a cheer comment...", fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedBorderColor = VoltGreen,
                                unfocusedBorderColor = Color.Gray
                            ),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("post_comment_input_${post.id}")
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                if (commentFieldText.isNotBlank()) {
                                    onSendComment(commentFieldText)
                                    commentFieldText = ""
                                }
                            },
                            modifier = Modifier.testTag("post_comment_submit_${post.id}")
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Send Cheer", tint = VoltGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClubChallengeRowItem(
    challenge: ClubChallenge,
    onEnrollToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF2E3544), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = challenge.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "${challenge.targetValue} • Category: ${challenge.category}",
                        fontSize = 11.sp,
                        color = Color(0xFF00E5FF),
                        fontWeight = FontWeight.Bold
                    )
                }

                // Check Enrollment state
                Button(
                    onClick = { onEnrollToggle() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (challenge.isEnrolled) Color(0xFF2E333D) else VoltGreen
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (challenge.isEnrolled) "Joined" else "Join",
                        color = if (challenge.isEnrolled) Color.White else Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = challenge.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${challenge.daysLeft} days remaining",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold
                )

                if (challenge.isEnrolled) {
                    Text(
                        text = "Progress: ${challenge.progressPercent}% Completed",
                        fontSize = 10.sp,
                        color = VoltGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
