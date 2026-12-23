package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
  @PrimaryKey val id: String,
  val authorUsername: String,
  val authorName: String,
  val initials: String,
  val timeLabel: String,
  val imageKey: String?,
  val imagePath: String?,
  val quoteTheme: String?,
  val altText: String,
  val caption: String,
  val likes: Int,
  val liked: Boolean,
  val saved: Boolean,
  val createdAt: Long,
  val canDelete: Boolean,
)

@Entity(tableName = "shorts")
data class ShortEntity(
  @PrimaryKey val id: String,
  val authorUsername: String,
  val authorName: String,
  val initials: String,
  val badge: String,
  val durationLabel: String,
  val durationSec: Int,
  val imageKey: String?,
  val imagePath: String?,
  val quoteTheme: String?,
  val altText: String,
  val caption: String,
  val views: Int,
  val likes: Int,
  val liked: Boolean,
  val saved: Boolean,
  val favorited: Boolean,
  val createdAt: Long,
)

@Entity(tableName = "stories")
data class StoryEntity(
  @PrimaryKey val id: String,
  val authorUsername: String,
  val authorName: String,
  val initials: String,
  val title: String,
  val caption: String,
  val imageKey: String?,
  val imagePath: String?,
  val quoteTheme: String?,
  val mediaType: String,
  val durationSec: Int,
  val views: Int,
  val liked: Boolean,
  val likes: Int,
  val createdAt: Long,
  val sourceId: String?,
  val seen: Boolean,
)

@Entity(tableName = "comments")
data class CommentEntity(
  @PrimaryKey val id: String,
  val targetId: String,
  val targetType: String,
  val authorUsername: String,
  val text: String,
  val timeLabel: String,
  val createdAt: Long,
)

@Entity(tableName = "threads")
data class ThreadEntity(
  @PrimaryKey val username: String,
  val name: String,
  val role: String,
  val initials: String,
  val following: Boolean,
  val followsYou: Boolean,
  val followersCount: Int,
)

@Entity(tableName = "messages")
data class MessageEntity(
  @PrimaryKey val id: String,
  val threadUsername: String,
  val senderUsername: String,
  val text: String,
  val timeLabel: String,
  val createdAt: Long,
)
