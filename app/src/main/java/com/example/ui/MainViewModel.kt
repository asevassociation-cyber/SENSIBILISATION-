package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.BlogPost
import com.example.data.Campaign
import com.example.data.ContactMessage
import com.example.data.Donation
import com.example.data.GeminiClient
import com.example.data.Volunteer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Screen {
    HOME,
    QUI_SOMMES_NOUS,
    VISION_MISSIONS,
    PROGRAMS,
    GALLERY,
    BLOG,
    DONATE,
    VOLUNTEER,
    TESTIMONIALS,
    PARTNERS,
    CONTACT,
    ADMIN,
    CHAT_ASSISTANT
}

enum class Language {
    FR,
    EN
}

data class ChatMessage(
    val sender: String, // "user" or "assistant"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = AppRepository(database)

    // UI Navigation State
    val currentScreen = MutableStateFlow(Screen.HOME)
    val language = MutableStateFlow(Language.FR)

    // Data Flows from Room DB
    val campaigns: StateFlow<List<Campaign>> = repository.allCampaigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val donations: StateFlow<List<Donation>> = repository.allDonations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val volunteers: StateFlow<List<Volunteer>> = repository.allVolunteers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blogPosts: StateFlow<List<BlogPost>> = repository.allBlogPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contactMessages: StateFlow<List<ContactMessage>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalDonationsSum: StateFlow<Double?> = repository.totalDonationsSum
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Chat Assistant State
    val chatHistory = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = "assistant",
                content = "Bonjour ! Je suis l'assistant virtuel de l'ASEV. Comment puis-je vous aider aujourd'hui à en savoir plus sur notre mission au Cameroun, à faire un don, ou à devenir bénévole ?"
            )
        )
    )
    val isChatLoading = MutableStateFlow(false)

    // --- Actions ---

    fun changeScreen(screen: Screen) {
        currentScreen.value = screen
    }

    fun toggleLanguage() {
        language.value = if (language.value == Language.FR) Language.EN else Language.FR
    }

    // Submit Donation
    fun submitDonation(
        donorName: String,
        amount: Double,
        email: String,
        phone: String,
        paymentMethod: String,
        campaignId: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val donation = Donation(
                donorName = donorName.ifEmpty { "Anonyme" },
                amount = amount,
                email = email,
                phone = phone,
                paymentMethod = paymentMethod,
                campaignId = campaignId
            )
            repository.insertDonation(donation)
            onSuccess()
        }
    }

    // Register Volunteer
    fun submitVolunteer(
        name: String,
        surname: String,
        phone: String,
        email: String,
        city: String,
        profession: String,
        motivation: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val volunteer = Volunteer(
                name = name,
                surname = surname,
                phone = phone,
                email = email,
                city = city,
                profession = profession,
                motivation = motivation
            )
            repository.insertVolunteer(volunteer)
            onSuccess()
        }
    }

    // Send Contact Message
    fun submitContactMessage(
        name: String,
        email: String,
        subject: String,
        message: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val contact = ContactMessage(
                name = name,
                email = email,
                subject = subject,
                message = message
            )
            repository.insertMessage(contact)
            onSuccess()
        }
    }

    // Admin Add Campaign
    fun addCampaign(titleFr: String, titleEn: String, descFr: String, descEn: String, target: Double) {
        viewModelScope.launch {
            val campaign = Campaign(
                titleFr = titleFr,
                titleEn = titleEn,
                descFr = descFr,
                descEn = descEn,
                targetAmount = target,
                currentAmount = 0.0,
                imageResName = "img_solidarity"
            )
            repository.insertCampaign(campaign)
        }
    }

    // Admin Add Blog Post
    fun addBlogPost(titleFr: String, titleEn: String, contentFr: String, contentEn: String, catFr: String, catEn: String) {
        viewModelScope.launch {
            val post = BlogPost(
                titleFr = titleFr,
                titleEn = titleEn,
                contentFr = contentFr,
                contentEn = contentEn,
                categoryFr = catFr,
                categoryEn = catEn,
                date = "Aujourd'hui",
                imageUrl = "img_solidarity",
                views = 0
            )
            repository.insertBlogPost(post)
        }
    }

    // Delete volunteer
    fun deleteVolunteer(id: Int) {
        viewModelScope.launch {
            repository.deleteVolunteer(id)
        }
    }

    // Delete message
    fun deleteMessage(id: Int) {
        viewModelScope.launch {
            repository.deleteMessage(id)
        }
    }

    // Delete blog post
    fun deleteBlogPost(id: Int) {
        viewModelScope.launch {
            repository.deleteBlogPost(id)
        }
    }

    // Delete campaign
    fun deleteCampaign(id: Int) {
        viewModelScope.launch {
            repository.deleteCampaign(id)
        }
    }

    // Chat with Gemini
    fun sendMessageToAssistant(prompt: String) {
        if (prompt.trim().isEmpty()) return

        val userMsg = ChatMessage(sender = "user", content = prompt)
        chatHistory.value = chatHistory.value + userMsg
        isChatLoading.value = true

        viewModelScope.launch {
            val systemPrompt = """
                You are the dedicated virtual assistant for ASEV (Agir en Solidarité pour les Enfants Vulnérables), a Cameroonian humanitarian NGO.
                Your purpose is to welcome visitors, explain ASEV's mission (supporting street children, orphans, vulnerable youth through education, health, vocational training, social protection, and socio-economic integration), and invite them to become volunteers, make donations, or partner.
                
                Keep your answers warm, encouraging, and highly professional. Respond in the language of the user's prompt (French or English). 
                If the user asks about donations, mention that the app supports Orange Money, MTN Mobile Money, Visa, MasterCard, PayPal, and bank transfers.
                If the user wants to join, encourage them to fill out the Volunteer form in the 'Devenir bénévole' section of the app.
                Be polite, empathetic, and full of hope for Cameroonian children.
            """.trimIndent()

            val assistantResponseText = GeminiClient.getAssistantResponse(prompt, systemPrompt)
            val assistantMsg = ChatMessage(sender = "assistant", content = assistantResponseText)
            chatHistory.value = chatHistory.value + assistantMsg
            isChatLoading.value = false
        }
    }

    // Clear chat
    fun clearChat() {
        chatHistory.value = listOf(
            ChatMessage(
                sender = "assistant",
                content = if (language.value == Language.FR) {
                    "Bonjour ! Je suis l'assistant virtuel de l'ASEV. Comment puis-je vous aider aujourd'hui à en savoir plus sur notre mission au Cameroun, à faire un don, ou à devenir bénévole ?"
                } else {
                    "Hello! I am the ASEV virtual assistant. How can I help you today to learn more about our mission in Cameroon, make a donation, or volunteer?"
                }
            )
        )
    }

    // --- Translations Helper ---
    fun t(fr: String, en: String): String {
        return if (language.value == Language.FR) fr else en
    }
}
