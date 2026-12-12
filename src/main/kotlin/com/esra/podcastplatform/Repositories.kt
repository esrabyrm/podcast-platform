package com.esra.podcastcoursework.repository

import com.esra.podcastcoursework.entity.*
import org.springframework.data.jpa.repository.JpaRepository

interface PodcastRepository : JpaRepository<Podcast, Long> {
    fun findByTitleContainingIgnoreCase(title: String): List<Podcast>
}
interface EpisodeRepository : JpaRepository<Episode, Long> {
    fun findByPodcastId(podcastId: Long): List<Episode>
}
interface ListenerRepository : JpaRepository<Listener, Long> {
    fun findByEmail(email: String): Listener?
}
interface SubscriptionRepository : JpaRepository<Subscription, Long>
interface RatingRepository : JpaRepository<Rating, Long>
