package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val database: AppDatabase) {

    // Campaigns
    val allCampaigns: Flow<List<Campaign>> = database.campaignDao().getAllCampaigns()

    suspend fun insertCampaign(campaign: Campaign) {
        database.campaignDao().insertCampaign(campaign)
    }

    suspend fun updateCampaign(campaign: Campaign) {
        database.campaignDao().updateCampaign(campaign)
    }

    suspend fun addDonationAmount(campaignId: Int, amount: Double) {
        database.campaignDao().addDonationAmount(campaignId, amount)
    }

    suspend fun deleteCampaign(id: Int) {
        database.campaignDao().deleteCampaign(id)
    }

    // Donations
    val allDonations: Flow<List<Donation>> = database.donationDao().getAllDonations()
    val totalDonationsSum: Flow<Double?> = database.donationDao().getTotalDonationsSum()

    suspend fun insertDonation(donation: Donation) {
        // First insert the donation
        database.donationDao().insertDonation(donation)
        // Then update the campaign's current amount
        database.campaignDao().addDonationAmount(donation.campaignId, donation.amount)
    }

    // Volunteers
    val allVolunteers: Flow<List<Volunteer>> = database.volunteerDao().getAllVolunteers()

    suspend fun insertVolunteer(volunteer: Volunteer) {
        database.volunteerDao().insertVolunteer(volunteer)
    }

    suspend fun deleteVolunteer(id: Int) {
        database.volunteerDao().deleteVolunteer(id)
    }

    // Blog Posts
    val allBlogPosts: Flow<List<BlogPost>> = database.blogPostDao().getAllBlogPosts()

    suspend fun insertBlogPost(post: BlogPost) {
        database.blogPostDao().insertBlogPost(post)
    }

    suspend fun incrementViews(id: Int) {
        database.blogPostDao().incrementViews(id)
    }

    suspend fun deleteBlogPost(id: Int) {
        database.blogPostDao().deleteBlogPost(id)
    }

    // Contact Messages
    val allMessages: Flow<List<ContactMessage>> = database.contactMessageDao().getAllMessages()

    suspend fun insertMessage(message: ContactMessage) {
        database.contactMessageDao().insertMessage(message)
    }

    suspend fun deleteMessage(id: Int) {
        database.contactMessageDao().deleteMessage(id)
    }
}
