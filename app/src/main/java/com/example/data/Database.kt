package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// --- Entities ---

@Entity(tableName = "campaigns")
data class Campaign(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleFr: String,
    val titleEn: String,
    val descFr: String,
    val descEn: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val imageResName: String
)

@Entity(tableName = "donations")
data class Donation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val donorName: String,
    val amount: Double,
    val email: String,
    val phone: String,
    val paymentMethod: String,
    val date: Long = System.currentTimeMillis(),
    val campaignId: Int,
    val status: String = "Success"
)

@Entity(tableName = "volunteers")
data class Volunteer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val surname: String,
    val phone: String,
    val email: String,
    val city: String,
    val profession: String,
    val motivation: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "blog_posts")
data class BlogPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleFr: String,
    val titleEn: String,
    val contentFr: String,
    val contentEn: String,
    val categoryFr: String,
    val categoryEn: String,
    val date: String,
    val imageUrl: String,
    val views: Int = 0
)

@Entity(tableName = "contact_messages")
data class ContactMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val subject: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

// --- DAOs ---

@Dao
interface CampaignDao {
    @Query("SELECT * FROM campaigns")
    fun getAllCampaigns(): Flow<List<Campaign>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: Campaign)

    @Update
    suspend fun updateCampaign(campaign: Campaign)

    @Query("UPDATE campaigns SET currentAmount = currentAmount + :amount WHERE id = :campaignId")
    suspend fun addDonationAmount(campaignId: Int, amount: Double)

    @Query("DELETE FROM campaigns WHERE id = :id")
    suspend fun deleteCampaign(id: Int)
}

@Dao
interface DonationDao {
    @Query("SELECT * FROM donations ORDER BY date DESC")
    fun getAllDonations(): Flow<List<Donation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonation(donation: Donation)

    @Query("SELECT SUM(amount) FROM donations")
    fun getTotalDonationsSum(): Flow<Double?>
}

@Dao
interface VolunteerDao {
    @Query("SELECT * FROM volunteers ORDER BY timestamp DESC")
    fun getAllVolunteers(): Flow<List<Volunteer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVolunteer(volunteer: Volunteer)

    @Query("DELETE FROM volunteers WHERE id = :id")
    suspend fun deleteVolunteer(id: Int)
}

@Dao
interface BlogPostDao {
    @Query("SELECT * FROM blog_posts ORDER BY id DESC")
    fun getAllBlogPosts(): Flow<List<BlogPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlogPost(post: BlogPost)

    @Query("UPDATE blog_posts SET views = views + 1 WHERE id = :id")
    suspend fun incrementViews(id: Int)

    @Query("DELETE FROM blog_posts WHERE id = :id")
    suspend fun deleteBlogPost(id: Int)
}

@Dao
interface ContactMessageDao {
    @Query("SELECT * FROM contact_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<ContactMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ContactMessage)

    @Query("DELETE FROM contact_messages WHERE id = :id")
    suspend fun deleteMessage(id: Int)
}

// --- App Database ---

@Database(
    entities = [Campaign::class, Donation::class, Volunteer::class, BlogPost::class, ContactMessage::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun campaignDao(): CampaignDao
    abstract fun donationDao(): DonationDao
    abstract fun volunteerDao(): VolunteerDao
    abstract fun blogPostDao(): BlogPostDao
    abstract fun contactMessageDao(): ContactMessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "asev_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(db: AppDatabase) {
            // Seed Campaigns
            val campaigns = listOf(
                Campaign(
                    titleFr = "Scolarisation des Orphelins",
                    titleEn = "Education for Orphans",
                    descFr = "Offrir des fournitures scolaires, payer les frais de scolarité et assurer un suivi pédagogique pour les orphelins au Cameroun.",
                    descEn = "Provide school supplies, pay tuition fees, and ensure pedagogical follow-up for orphans in Cameroon.",
                    targetAmount = 5000000.0,
                    currentAmount = 1850000.0,
                    imageResName = "img_solidarity"
                ),
                Campaign(
                    titleFr = "Santé et Nutrition d'Urgence",
                    titleEn = "Emergency Health & Nutrition",
                    descFr = "Prise en charge médicale, campagnes de vaccination, et distribution de repas nutritionnels équilibrés aux enfants de rue.",
                    descEn = "Medical care, vaccination campaigns, and distribution of balanced nutritional meals to street children.",
                    targetAmount = 3500000.0,
                    currentAmount = 1200000.0,
                    imageResName = "img_hero_banner"
                ),
                Campaign(
                    titleFr = "Formation Numérique et Professionnelle",
                    titleEn = "Digital & Vocational Training",
                    descFr = "Autonomiser les jeunes vulnérables grâce à l'apprentissage de métiers pratiques et l'initiation aux outils numériques modernes.",
                    descEn = "Empower vulnerable youth through learning practical trades and initiation to modern digital tools.",
                    targetAmount = 6000000.0,
                    currentAmount = 2400000.0,
                    imageResName = "img_solidarity"
                )
            )
            for (c in campaigns) {
                db.campaignDao().insertCampaign(c)
            }

            // Seed Blog Posts
            val blogPosts = listOf(
                BlogPost(
                    titleFr = "ASEV lance la Campagne Scolaire 2026",
                    titleEn = "ASEV Launches the 2026 School Campaign",
                    contentFr = "À l'approche de la rentrée scolaire, l'ASEV se mobilise pour distribuer plus de 500 kits scolaires (cahiers, stylos, cartables) aux orphelins et enfants en situation de grande précarité à Yaoundé, Douala et Bafoussam. Votre aide est essentielle pour redonner le sourire à ces enfants et leur garantir un droit fondamental : l'éducation.",
                    contentEn = "As the new school year approaches, ASEV is mobilizing to distribute more than 500 school kits (notebooks, pens, schoolbags) to orphans and children in highly precarious situations in Yaoundé, Douala, and Bafoussam. Your help is essential to bring smiles back to these children and guarantee their fundamental right: education.",
                    categoryFr = "Éducation",
                    categoryEn = "Education",
                    date = "25 Juin 2026",
                    imageUrl = "img_solidarity",
                    views = 142
                ),
                BlogPost(
                    titleFr = "Sensibilisation contre les violences faites aux enfants",
                    titleEn = "Awareness Campaign Against Violence on Children",
                    contentFr = "ASEV a organisé un atelier communautaire à Yaoundé réunissant parents, leaders religieux et éducateurs pour sensibiliser sur la protection des enfants contre les abus physiques et psychologiques. Plus de 100 familles ont été formées aux méthodes d'éducation bienveillante.",
                    contentEn = "ASEV organized a community workshop in Yaoundé bringing together parents, religious leaders, and educators to raise awareness on child protection against physical and psychological abuse. More than 100 families were trained in benevolent parenting methods.",
                    categoryFr = "Protection",
                    categoryEn = "Protection",
                    date = "18 Juin 2026",
                    imageUrl = "img_hero_banner",
                    views = 89
                ),
                BlogPost(
                    titleFr = "Succès de l'insertion d'un jeune de rue dans la couture",
                    titleEn = "Success Story: Reintegrating a Street Youth in Tailoring",
                    contentFr = "Grâce à notre programme d'insertion socio-professionnelle, Samuel, 17 ans, qui vivait auparavant dans la rue, vient d'obtenir son diplôme de fin d'apprentissage en couture. Il a reçu de l'ASEV sa propre machine à coudre pour démarrer son activité commerciale de manière autonome.",
                    contentEn = "Thanks to our socio-professional reintegration program, Samuel, 17, who previously lived on the streets, has just graduated from his tailoring apprenticeship. He received his own sewing machine from ASEV to start his commercial activity independently.",
                    categoryFr = "Insertion",
                    categoryEn = "Reintegration",
                    date = "10 Juin 2026",
                    imageUrl = "img_solidarity",
                    views = 210
                )
            )
            for (p in blogPosts) {
                db.blogPostDao().insertBlogPost(p)
            }
            
            // Seed a mock message
            db.contactMessageDao().insertMessage(
                ContactMessage(
                    name = "Marc Alene",
                    email = "marc.alene@gmail.com",
                    subject = "Partenariat Scolaire",
                    message = "Bonjour l'équipe ASEV, nous aimerions faire un don de 100 livres pour enfants. Comment pouvons-nous organiser la livraison ?"
                )
            )

            // Seed mock volunteers
            db.volunteerDao().insertVolunteer(
                Volunteer(
                    name = "Marie",
                    surname = "Simo",
                    phone = "+237 677889900",
                    email = "marie.simo@gmail.com",
                    city = "Yaoundé",
                    profession = "Enseignante",
                    motivation = "Je souhaite donner de mon temps pour donner des cours d'appui gratuits aux orphelins le week-end."
                )
            )
        }
    }
}
