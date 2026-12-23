package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AbigramDao {
  // Posts
  @Query("SELECT * FROM posts ORDER BY createdAt DESC")
  fun observePosts(): Flow<List<PostEntity>>

  @Query("SELECT COUNT(*) FROM posts")
  suspend fun countPosts(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPost(post: PostEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPosts(posts: List<PostEntity>)

  @Query("DELETE FROM posts WHERE id = :postId")
  suspend fun deletePost(postId: String)

  @Query("UPDATE posts SET liked = :liked, likes = :likes WHERE id = :postId")
  suspend fun updatePostLike(postId: String, liked: Boolean, likes: Int)

  @Query("UPDATE posts SET saved = :saved WHERE id = :postId")
  suspend fun updatePostSaved(postId: String, saved: Boolean)

  @Query("DELETE FROM posts")
  suspend fun clearPosts()

  // Shorts
  @Query("SELECT * FROM shorts ORDER BY createdAt ASC")
  fun observeShorts(): Flow<List<ShortEntity>>

  @Query("SELECT COUNT(*) FROM shorts")
  suspend fun countShorts(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertShort(shortItem: ShortEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertShorts(shorts: List<ShortEntity>)

  @Query("DELETE FROM shorts WHERE id = :shortId")
  suspend fun deleteShort(shortId: String)

  @Query("UPDATE shorts SET views = views + 1 WHERE id = :shortId")
  suspend fun incrementShortViews(shortId: String)

  @Query("UPDATE shorts SET liked = :liked, likes = :likes WHERE id = :shortId")
  suspend fun updateShortLike(shortId: String, liked: Boolean, likes: Int)

  @Query("UPDATE shorts SET saved = :saved WHERE id = :shortId")
  suspend fun updateShortSaved(shortId: String, saved: Boolean)

  @Query("UPDATE shorts SET favorited = :favorited WHERE id = :shortId")
  suspend fun updateShortFavorite(shortId: String, favorited: Boolean)

  @Query("DELETE FROM shorts")
  suspend fun clearShorts()

  // Stories
  @Query("SELECT * FROM stories ORDER BY createdAt DESC")
  fun observeStories(): Flow<List<StoryEntity>>

  @Query("SELECT COUNT(*) FROM stories")
  suspend fun countStories(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStory(story: StoryEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStories(stories: List<StoryEntity>)

  @Query("UPDATE stories SET views = views + 1, seen = 1 WHERE id = :storyId")
  suspend fun markStoryViewed(storyId: String)

  @Query("UPDATE stories SET liked = :liked, likes = :likes WHERE id = :storyId")
  suspend fun updateStoryLike(storyId: String, liked: Boolean, likes: Int)

  @Query("DELETE FROM stories WHERE id = :storyId")
  suspend fun deleteStory(storyId: String)

  @Query("DELETE FROM stories")
  suspend fun clearStories()

  // Comments
  @Query("SELECT * FROM comments ORDER BY createdAt ASC")
  fun observeComments(): Flow<List<CommentEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertComment(comment: CommentEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertComments(comments: List<CommentEntity>)

  @Query("DELETE FROM comments WHERE id = :commentId")
  suspend fun deleteComment(commentId: String)

  @Query("DELETE FROM comments WHERE targetId = :targetId")
  suspend fun deleteCommentsForTarget(targetId: String)

  @Query("DELETE FROM comments")
  suspend fun clearComments()

  // Threads (Following / Followers)
  @Query("SELECT * FROM threads")
  fun observeThreads(): Flow<List<ThreadEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertThreads(threads: List<ThreadEntity>)

  @Query("UPDATE threads SET following = :following, followersCount = :followersCount WHERE username = :username")
  suspend fun updateThreadFollowing(username: String, following: Boolean, followersCount: Int)

  @Query("DELETE FROM threads")
  suspend fun clearThreads()

  // Messages
  @Query("SELECT * FROM messages ORDER BY createdAt ASC")
  fun observeMessages(): Flow<List<MessageEntity>>

  @Query("SELECT COUNT(*) FROM messages WHERE threadUsername = :threadUsername")
  suspend fun countMessagesInThread(threadUsername: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMessage(message: MessageEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMessages(messages: List<MessageEntity>)

  @Query("DELETE FROM messages")
  suspend fun clearMessages()
}
