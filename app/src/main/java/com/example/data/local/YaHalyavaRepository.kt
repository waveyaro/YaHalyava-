package com.example.data.local

import com.example.data.model.AdPlacementEntity
import com.example.data.model.DealEntity
import kotlinx.coroutines.flow.Flow

class YaHalyavaRepository(
    private val dealDao: DealDao,
    private val adPlacementDao: AdPlacementDao
) {
    val allDeals: Flow<List<DealEntity>> = dealDao.getAllDeals()
    val publishedDeals: Flow<List<DealEntity>> = dealDao.getPublishedDeals()
    val bookmarkedDeals: Flow<List<DealEntity>> = dealDao.getBookmarkedDeals()

    val allAds: Flow<List<AdPlacementEntity>> = adPlacementDao.getAllAds()
    val activeAds: Flow<List<AdPlacementEntity>> = adPlacementDao.getActiveAds()

    fun observeDeal(id: Long): Flow<DealEntity?> = dealDao.observeDealById(id)

    suspend fun ensureSeeded() {
        if (dealDao.getCount() == 0) {
            dealDao.insertAll(SeedDataProvider.initialDeals())
        }
        if (adPlacementDao.getCount() == 0) {
            adPlacementDao.insertAll(SeedDataProvider.initialAds())
        }
    }

    suspend fun saveDeal(deal: DealEntity): Long {
        return if (deal.id == 0L) {
            dealDao.insertDeal(deal)
        } else {
            dealDao.updateDeal(deal)
            deal.id
        }
    }

    suspend fun deleteDeal(id: Long) = dealDao.deleteDealById(id)

    suspend fun toggleBookmark(id: Long, currentBookmarked: Boolean) {
        dealDao.setBookmarked(id, !currentBookmarked)
    }

    suspend fun incrementDealViews(id: Long) = dealDao.incrementViews(id)

    suspend fun saveAd(ad: AdPlacementEntity): Long {
        return if (ad.id == 0L) {
            adPlacementDao.insertAd(ad)
        } else {
            adPlacementDao.updateAd(ad)
            ad.id
        }
    }

    suspend fun deleteAd(id: Long) = adPlacementDao.deleteAdById(id)

    suspend fun incrementAdClicks(id: Long) = adPlacementDao.incrementClicks(id)
}
