package com.divarsmartsearch.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.divarsmartsearch.app.data.local.entity.ListingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ListingDao {

    @Query(
        "SELECT * FROM listings WHERE isVisible = 1 " +
            "AND (:savedSearchId IS NULL OR savedSearchId = :savedSearchId) " +
            "ORDER BY publishedAt DESC, firstSeenAt DESC"
    )
    fun observeVisible(savedSearchId: Long?): Flow<List<ListingEntity>>

    @Query(
        """
        SELECT listings.* FROM listings
        INNER JOIN listing_interactions ON listing_interactions.listingId = listings.id
        WHERE listing_interactions.status = :status
        GROUP BY listings.id
        ORDER BY listings.firstSeenAt DESC
        """
    )
    fun observeByInteractionStatus(status: String): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE savedSearchId = :savedSearchId")
    suspend fun getAllForSearch(savedSearchId: Long): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE savedSearchId = :savedSearchId AND divarToken = :token LIMIT 1")
    suspend fun findByToken(savedSearchId: Long, token: String): ListingEntity?

    @Query("SELECT * FROM listings WHERE id = :id")
    suspend fun getById(id: Long): ListingEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: ListingEntity): Long

    @Update
    suspend fun update(entity: ListingEntity)

    // --- Owner/agent-repetition, duplicate-detection & price-comparison support ---

    /** Every listing (any search) whose contact field or in-text numbers include [phone]. */
    @Query(
        """
        SELECT * FROM listings
        WHERE contactPhone = :phone
           OR (detectedPhoneNumbers IS NOT NULL AND detectedPhoneNumbers LIKE '%' || :phone || '%')
        ORDER BY firstSeenAt DESC
        """
    )
    suspend fun getListingsForPhone(phone: String): List<ListingEntity>

    /** Distinct listing count for [phone], excluding [excludeId] itself. */
    @Query(
        """
        SELECT COUNT(DISTINCT id) FROM listings
        WHERE id != :excludeId
          AND (contactPhone = :phone
               OR (detectedPhoneNumbers IS NOT NULL AND detectedPhoneNumbers LIKE '%' || :phone || '%'))
        """
    )
    suspend fun countListingsForPhone(phone: String, excludeId: Long): Int

    @Query(
        "SELECT AVG(pricePerMeter) FROM listings " +
            "WHERE pricePerMeter IS NOT NULL AND id != :excludeId AND neighborhood = :neighborhood"
    )
    suspend fun averagePricePerMeterForNeighborhood(neighborhood: String, excludeId: Long): Double?

    @Query(
        "SELECT AVG(pricePerMeter) FROM listings " +
            "WHERE pricePerMeter IS NOT NULL AND id != :excludeId AND city = :city"
    )
    suspend fun averagePricePerMeterForCity(city: String, excludeId: Long): Double?

    /**
     * Recent candidates to compare against for duplicate/republish
     * detection. Bounded to a reasonable window since this is a personal,
     * single-device database — a full table scan of a few hundred rows is
     * cheap and simpler than a complex fuzzy-match SQL query.
     */
    @Query(
        "SELECT * FROM listings WHERE id != :excludeId AND (:city IS NULL OR city = :city) " +
            "ORDER BY firstSeenAt DESC LIMIT 300"
    )
    suspend fun getRecentCandidatesForDuplicateCheck(city: String?, excludeId: Long): List<ListingEntity>
}
