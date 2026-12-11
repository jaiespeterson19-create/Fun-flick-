package com.example

import com.example.data.model.CommentItem
import com.example.data.model.UserProfileEntity
import com.example.data.model.VideoItem
import com.example.ui.components.FunFlickFilters
import com.example.ui.components.formatCount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun formatCount_formatsThousandsAndMillions() {
        assertEquals("842", formatCount(842))
        assertEquals("1.5K", formatCount(1500))
        assertEquals("2.4M", formatCount(2_400_000))
    }

    @Test
    fun filters_resolveColorMatricesCleanly() {
        assertNull(FunFlickFilters.colorFilterFor("Vibrant"))
        assertNotNull(FunFlickFilters.colorFilterFor("Tokyo Neon"))
        assertNotNull(FunFlickFilters.colorFilterFor("Cyberpunk"))
        assertNotNull(FunFlickFilters.colorFilterFor("Film Noir"))
        assertNotNull(FunFlickFilters.colorFilterFor("Sunset Gold"))
        assertNotNull(FunFlickFilters.colorFilterFor("Glitch VHS"))
        assertTrue(FunFlickFilters.availableFilters.size == 6)
    }

    @Test
    fun dataModels_preserveDefaults() {
        val profile = UserProfileEntity()
        assertEquals("funflick_creator", profile.handle)
        assertEquals(1f, profile.defaultPlaybackSpeed)

        val comment = CommentItem(
            videoId = "vid_1",
            userHandle = "tester",
            userName = "Tester",
            commentText = "Great edit!",
            replyToHandle = "sarah_travels"
        )
        assertEquals("sarah_travels", comment.replyToHandle)

        val video = VideoItem(
            id = "v1",
            creatorId = "c1",
            creatorName = "Creator",
            creatorHandle = "creator",
            caption = "Test",
            hashtags = "#funflick",
            musicTitle = "Track",
            musicArtist = "Artist",
            likeCount = 10,
            commentCount = 2,
            shareCount = 1,
            bookmarkCount = 0,
            visualType = "dance"
        )
        assertEquals("Vibrant", video.filterName)
        assertEquals(12400L, video.viewCount)
    }
}
