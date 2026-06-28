package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.Language
import com.example.ui.MainViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.Screen
import com.example.ui.theme.AsevBlue
import com.example.ui.theme.AsevGreen
import com.example.ui.theme.AsevLightGray
import com.example.ui.theme.AsevOrange
import com.example.ui.theme.AsevRed
import com.example.ui.theme.AsevViolet

// Import data entities
import com.example.data.Campaign
import com.example.data.BlogPost
import com.example.data.Donation
import com.example.data.Volunteer
import com.example.data.ContactMessage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: MainViewModel = viewModel()
                MainAppScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val language by viewModel.language.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    // Layout configuration depending on width class (Adaptive Layout)
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth > 600.dp

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AsevLogoBadge()
                            Column {
                                Text(
                                    text = "ASEV",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = AsevViolet
                                    )
                                )
                                Text(
                                    text = viewModel.t(
                                        "Solidarité Enfance",
                                        "Child Solidarity"
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    },
                    actions = {
                        // Quick AI Chat Button
                        IconButton(
                            onClick = { viewModel.changeScreen(Screen.CHAT_ASSISTANT) },
                            modifier = Modifier
                                .testTag("top_chat_button")
                                .padding(end = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "AI Assistant",
                                tint = AsevOrange
                            )
                        }

                        // Language Switch Toggle
                        Button(
                            onClick = { viewModel.toggleLanguage() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("language_toggle")
                        ) {
                            Text(
                                text = if (language == Language.FR) "EN" else "FR",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.shadow(2.dp)
                )
            },
            bottomBar = {
                // Bottom Bar only shown on standard mobile compact screens
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        modifier = Modifier.testTag("bottom_nav_bar")
                    ) {
                        val navItems = listOf(
                            Triple(Screen.HOME, Icons.Default.Home, viewModel.t("Accueil", "Home")),
                            Triple(Screen.QUI_SOMMES_NOUS, Icons.Default.Info, viewModel.t("ASEV", "About")),
                            Triple(Screen.BLOG, Icons.Default.Email, viewModel.t("Blog", "News")),
                            Triple(Screen.DONATE, Icons.Default.Favorite, viewModel.t("Faire un don", "Donate")),
                            Triple(Screen.CONTACT, Icons.Default.Phone, viewModel.t("Contact", "Contact"))
                        )

                        navItems.forEach { (screen, icon, label) ->
                            NavigationBarItem(
                                selected = currentScreen == screen,
                                onClick = { viewModel.changeScreen(screen) },
                                icon = { Icon(imageVector = icon, contentDescription = label) },
                                label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_${screen.name.lowercase()}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                // Quick Donation Float button on home screen
                if (currentScreen != Screen.DONATE && currentScreen != Screen.CHAT_ASSISTANT) {
                    FloatingActionButton(
                        onClick = { viewModel.changeScreen(Screen.DONATE) },
                        containerColor = AsevRed,
                        contentColor = Color.White,
                        modifier = Modifier
                            .testTag("fab_donate")
                            .padding(bottom = if (isWideScreen) 0.dp else 16.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Favorite, contentDescription = "Faire un don / Donate")
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Wide Screen Navigation Rail for tablets/desktops
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .shadow(2.dp)
                            .testTag("side_nav_rail")
                    ) {
                        val railItems = listOf(
                            Triple(Screen.HOME, Icons.Default.Home, viewModel.t("Accueil", "Home")),
                            Triple(Screen.QUI_SOMMES_NOUS, Icons.Default.Info, viewModel.t("À propos", "About")),
                            Triple(Screen.VISION_MISSIONS, Icons.Default.Star, viewModel.t("Missions", "Missions")),
                            Triple(Screen.PROGRAMS, Icons.Default.Settings, viewModel.t("Programmes", "Programs")),
                            Triple(Screen.BLOG, Icons.Default.Email, viewModel.t("Actualités", "News")),
                            Triple(Screen.DONATE, Icons.Default.Favorite, viewModel.t("Donner", "Donate")),
                            Triple(Screen.VOLUNTEER, Icons.Default.Person, viewModel.t("Bénévole", "Volunteer")),
                            Triple(Screen.CONTACT, Icons.Default.Phone, viewModel.t("Contact", "Contact")),
                            Triple(Screen.ADMIN, Icons.Default.Settings, viewModel.t("Admin", "Admin"))
                        )

                        railItems.forEach { (screen, icon, label) ->
                            NavigationRailItem(
                                selected = currentScreen == screen,
                                onClick = { viewModel.changeScreen(screen) },
                                icon = { Icon(imageVector = icon, contentDescription = label) },
                                label = { Text(text = label, fontSize = 10.sp) },
                                modifier = Modifier.testTag("rail_${screen.name.lowercase()}")
                            )
                        }
                    }
                }

                // Main screen routing container with explicit receiver resolution
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(animationSpec = spring()) + slideInVertically(initialOffsetY = { 40 }),
                        exit = fadeOut()
                    ) {
                        when (currentScreen) {
                            Screen.HOME -> HomeScreen(viewModel, isWideScreen)
                            Screen.QUI_SOMMES_NOUS -> AboutScreen(viewModel)
                            Screen.VISION_MISSIONS -> VisionMissionsScreen(viewModel)
                            Screen.PROGRAMS -> ProgramsScreen(viewModel)
                            Screen.GALLERY -> GalleryScreen(viewModel)
                            Screen.BLOG -> BlogScreen(viewModel)
                            Screen.DONATE -> DonateScreen(viewModel)
                            Screen.VOLUNTEER -> VolunteerScreen(viewModel)
                            Screen.TESTIMONIALS -> TestimonialsScreen(viewModel)
                            Screen.PARTNERS -> PartnersScreen(viewModel)
                            Screen.CONTACT -> ContactScreen(viewModel)
                            Screen.ADMIN -> AdminScreen(viewModel)
                            Screen.CHAT_ASSISTANT -> ChatAssistantScreen(viewModel)
                        }
                    }
                }
            }
        }
    }
}

// --- Stylized Logo Badge composed purely in Kotlin ---
@Composable
fun AsevLogoBadge() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(2.dp, AsevViolet, CircleShape)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
        ) {
            CanvasCircularLogo()
        }
    }
}

@Composable
fun CanvasCircularLogo() {
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
        val size = this.size
        val center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2)
        val radius = size.width / 2

        val colors = listOf(AsevRed, AsevBlue, AsevViolet, AsevOrange, AsevGreen)
        val sweepAngle = 360f / colors.size

        for (i in colors.indices) {
            drawArc(
                color = colors[i],
                startAngle = i * sweepAngle,
                sweepAngle = sweepAngle,
                useCenter = true
            )
        }

        drawCircle(
            color = Color(0xFF6E6E6E),
            radius = radius * 0.5f,
            center = center
        )

        drawCircle(
            color = Color.White,
            radius = radius * 0.12f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.45f)
        )
        drawCircle(
            color = Color.White,
            radius = radius * 0.10f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.4f, size.height * 0.6f)
        )
        drawCircle(
            color = Color.White,
            radius = radius * 0.10f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.6f, size.height * 0.6f)
        )
    }
}

// --- Home Screen Section ---
@Composable
fun HomeScreen(viewModel: MainViewModel, isWideScreen: Boolean) {
    val campaigns by viewModel.campaigns.collectAsState()
    val blogPosts by viewModel.blogPosts.collectAsState()
    val volunteers by viewModel.volunteers.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isWideScreen) 380.dp else 260.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "ASEV Hero Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                                startY = 50f
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(AsevViolet, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ONG CAMEROUN",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Text(
                        text = viewModel.t(
                            "Ensemble, redonnons un avenir aux enfants vulnérables.",
                            "Together, let's restore a future to vulnerable children."
                        ),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 28.sp
                        )
                    )

                    Text(
                        text = viewModel.t(
                            "ASEV accompagne les enfants vulnérables grâce à l'éducation, la santé, la formation professionnelle et l'insertion sociale.",
                            "ASEV supports vulnerable children through education, health, vocational training, and social integration."
                        ),
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.changeScreen(Screen.DONATE) },
                            colors = ButtonDefaults.buttonColors(containerColor = AsevRed),
                            modifier = Modifier.testTag("hero_donate_button")
                        ) {
                            Icon(imageVector = Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = viewModel.t("Faire un don", "Donate"))
                        }

                        Button(
                            onClick = { viewModel.changeScreen(Screen.VOLUNTEER) },
                            colors = ButtonDefaults.buttonColors(containerColor = AsevBlue),
                            modifier = Modifier.testTag("hero_join_button")
                        ) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = viewModel.t("Nous rejoindre", "Join Us"))
                        }
                    }
                }
            }
        }

        // About Mini Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = viewModel.t("Qui sommes-nous ?", "Who are we?"),
                    onViewAllClick = { viewModel.changeScreen(Screen.QUI_SOMMES_NOUS) }
                )

                Text(
                    text = viewModel.t(
                        "L'association ASEV (Agir en Solidarité pour les Enfants Vulnérables) est une organisation humanitaire à but non lucratif légalement déclarée au Cameroun. Notre vocation absolue est de redonner de l'espoir et de la dignité aux enfants en situation difficile, notamment les enfants de la rue, les orpines et les jeunes sans ressources.",
                        "The ASEV association (Acting in Solidarity for Vulnerable Children) is a legally registered non-profit humanitarian organization in Cameroon. Our absolute vocation is to restore hope and dignity to children in difficult situations, including street children, orphans, and resource-poor youth."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        value = "500+",
                        label = viewModel.t("Kits Scolaires", "School Kits"),
                        color = AsevBlue
                    )
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        value = "100%",
                        label = viewModel.t("Transparence", "Transparency"),
                        color = AsevGreen
                    )
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        value = "10+",
                        label = viewModel.t("Programmes", "Programs"),
                        color = AsevOrange
                    )
                }
            }
        }

        // Active Campaigns Banner (Donate slider shortcut)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = viewModel.t("Campagnes Urgentes", "Urgent Campaigns"),
                    onViewAllClick = { viewModel.changeScreen(Screen.DONATE) }
                )

                if (campaigns.isEmpty()) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    val campaign = campaigns.first()
                    CampaignRowItem(campaign = campaign, viewModel = viewModel, onDonateClick = {
                        viewModel.changeScreen(Screen.DONATE)
                    })
                }
            }
        }

        // Quick Access Grid of Programs
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = viewModel.t("Nos Domaines d'Action", "Our Focus Areas"),
                    onViewAllClick = { viewModel.changeScreen(Screen.VISION_MISSIONS) }
                )

                val domains = listOf(
                    Triple(Icons.Default.Favorite, viewModel.t("Protection", "Protection"), AsevViolet),
                    Triple(Icons.Default.Star, viewModel.t("Éducation", "Education"), AsevBlue),
                    Triple(Icons.Default.Settings, viewModel.t("Formation", "Vocational"), AsevGreen),
                    Triple(Icons.Default.Person, viewModel.t("Socio-pro", "Employment"), AsevOrange)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    domains.forEach { (icon, name, color) ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.changeScreen(Screen.VISION_MISSIONS) }
                                .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = icon, contentDescription = name, tint = color, modifier = Modifier.size(24.dp))
                                Text(text = name, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }

        // News Highlights
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = viewModel.t("Dernières Actualités", "Latest News"),
                    onViewAllClick = { viewModel.changeScreen(Screen.BLOG) }
                )

                if (blogPosts.isEmpty()) {
                    Text(
                        text = viewModel.t("Aucune actualité disponible.", "No news available."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    blogPosts.take(2).forEach { post ->
                        Card(
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.changeScreen(Screen.BLOG) }
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(
                                            id = if (post.imageUrl == "img_solidarity") R.drawable.img_solidarity else R.drawable.img_hero_banner
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(AsevBlue.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = viewModel.t(post.categoryFr, post.categoryEn),
                                            color = AsevBlue,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = viewModel.t(post.titleFr, post.titleEn),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = viewModel.t(post.contentFr, post.contentEn),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Assistant Chat Promotion
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AsevViolet.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(AsevViolet),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = viewModel.t("Besoin d'informations ?", "Need information?"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = AsevViolet
                        )
                        Text(
                            text = viewModel.t(
                                "Posez vos questions à notre IA Gemini sur les programmes ASEV.",
                                "Ask our Gemini AI your questions about ASEV programs."
                            ),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = { viewModel.changeScreen(Screen.CHAT_ASSISTANT) },
                        colors = ButtonDefaults.buttonColors(containerColor = AsevViolet),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(text = viewModel.t("Parler", "Chat"), fontSize = 11.sp)
                    }
                }
            }
        }

        // Testimonials Shortcut
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = viewModel.t("Témoignages", "Testimonials"),
                    onViewAllClick = { viewModel.changeScreen(Screen.TESTIMONIALS) }
                )

                TestimonialSliderCompact(viewModel)
            }
        }

        // Partners Shortcut
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = viewModel.t("Nos Partenaires", "Our Partners"),
                    onViewAllClick = { viewModel.changeScreen(Screen.PARTNERS) }
                )

                PartnersStripHorizontal(viewModel)
            }
        }
    }
}

// --- Common UI Components ---

@Composable
fun SectionHeader(title: String, onViewAllClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )
        Text(
            text = "Voir tout >",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = AsevBlue,
            modifier = Modifier.clickable { onViewAllClick() }
        )
    }
}

@Composable
fun MetricCard(modifier: Modifier = Modifier, value: String, label: String, color: Color) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Text(
                text = label,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CampaignRowItem(campaign: Campaign, viewModel: MainViewModel, onDonateClick: () -> Unit) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Image(
                    painter = painterResource(
                        id = if (campaign.imageResName == "img_solidarity") R.drawable.img_solidarity else R.drawable.img_hero_banner
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                            )
                        )
                )

                val completionPercent = ((campaign.currentAmount / campaign.targetAmount) * 100).toInt()
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(AsevGreen, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = "$completionPercent%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = viewModel.t(campaign.titleFr, campaign.titleEn),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Text(
                    text = viewModel.t(campaign.descFr, campaign.descEn),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val progress = (campaign.currentAmount / campaign.targetAmount).toFloat().coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = AsevGreen,
                        trackColor = AsevLightGray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${campaign.currentAmount.toInt()} FCFA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AsevGreen
                        )
                        Text(
                            text = viewModel.t("Objectif : ", "Goal: ") + "${campaign.targetAmount.toInt()} FCFA",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = onDonateClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AsevRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                ) {
                    Text(text = viewModel.t("Soutenir cette cause", "Support this cause"), fontSize = 12.sp)
                }
            }
        }
    }
}

// --- About Screen (Qui Sommes Nous) ---
@Composable
fun AboutScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("about_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = viewModel.t("Qui Sommes-Nous ?", "Who Are We?"),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = viewModel.t("Identité d'ASEV", "Identity of ASEV"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AsevBlue)
                )
                Text(
                    text = viewModel.t(
                        "L'ONG ASEV (Agir en Solidarité pour les Enfants Vulnérables) est née de la volonté d'acteurs de terrain camerounais engagés dans la défense des droits de l'homme et de l'enfant. Elle est légalement déclarée sous le régime des associations au Cameroun.",
                        "The NGO ASEV (Acting in Solidarity for Vulnerable Children) was born from the desire of Cameroonian field actors committed to defending human and children's rights. It is legally declared under the association regime in Cameroon."
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = viewModel.t(
                        "Notre objectif suprême est d'offrir une alternative de vie digne aux enfants de rue, aux orphelins, et de lutter énergiquement contre toute forme d'abus, d'abandon scolaire, de malnutrition et de violences.",
                        "Our supreme goal is to offer a dignified life alternative to street children, orphans, and to vigorously fight against all forms of abuse, school dropout, malnutrition, and violence."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = viewModel.t("Notre Frise Chronologique", "Our Timeline"),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )

        val timelineEvents = listOf(
            Pair("2021", viewModel.t("Création du collectif informel de soutien aux orphelins à Yaoundé.", "Creation of the informal collective supporting orphans in Yaoundé.")),
            Pair("2023", viewModel.t("Dépôt légal et obtention de l'agrément d'association officielle au Cameroun.", "Legal filing and official association registration approval in Cameroon.")),
            Pair("2024", viewModel.t("Lancement du programme 'Enfants de la Rue' avec plus de 150 repas distribués par semaine.", "Launch of the 'Street Children' program with over 150 meals distributed weekly.")),
            Pair("2025", viewModel.t("Inauguration de notre premier espace d'apprentissage numérique et couture.", "Inauguration of our first digital learning and sewing workshop room.")),
            Pair("2026", viewModel.t("Agrandissement de nos infrastructures de protection d'urgence.", "Expansion of our emergency shelter child protection infrastructures."))
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            timelineEvents.forEach { (year, desc) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(50.dp)
                    ) {
                        Text(
                            text = year,
                            fontWeight = FontWeight.ExtraBold,
                            color = AsevOrange,
                            fontSize = 16.sp
                        )
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(40.dp)
                                .background(AsevOrange)
                        )
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}

// --- Vision and Missions Screen ---
@Composable
fun VisionMissionsScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("vision_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = viewModel.t("Notre Vision", "Our Vision"),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = AsevBlue.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = viewModel.t(
                    "Bâtir un Cameroun solidaire où chaque enfant vulnérable, sans distinction d'origine, a le droit de grandir en toute sécurité, de recevoir une éducation d'excellence, d'être soigné avec respect, et de réaliser pleinement ses rêves d'avenir.",
                    "Build a united Cameroon where every vulnerable child, regardless of origin, has the right to grow up in safety, receive excellent education, be treated with respect, and fully realize their future dreams."
                ),
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp, fontWeight = FontWeight.Medium),
                color = AsevViolet,
                modifier = Modifier.padding(16.dp)
            )
        }

        Text(
            text = viewModel.t("Nos Missions Clés", "Our Key Missions"),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )

        val missions = listOf(
            Triple(Icons.Default.Favorite, viewModel.t("Protection des enfants", "Child Protection"), viewModel.t("Mettre fin aux violences familiales et sociales et protéger les enfants vulnérables.", "End family and social violence and protect vulnerable children.")),
            Triple(Icons.Default.Star, viewModel.t("Éducation Pour Tous", "Education For All"), viewModel.t("Faciliter l'accès à l'école primaire et secondaire pour tous les orphelins.", "Facilitate access to primary and secondary schooling for all orphans.")),
            Triple(Icons.Default.Settings, viewModel.t("Formation Professionnelle", "Vocational Training"), viewModel.t("Apprentissage de métiers porteurs (couture, informatique, mécanique).", "Learning high-potential jobs (tailoring, computer science, mechanics).")),
            Triple(Icons.Default.LocationOn, viewModel.t("Santé et Nutrition", "Health & Nutrition"), viewModel.t("Garantir des repas nutritionnels sains et un accès libre aux dispensaires médicaux.", "Guarantee healthy nutritional meals and free access to medical dispensaries."))
        )

        missions.forEach { (icon, title, desc) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(AsevGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = AsevGreen)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}

// --- Programs Screen ---
@Composable
fun ProgramsScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("programs_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = viewModel.t("Nos Programmes de Reinsertion", "Our Reintegration Programs"),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )

        val programs = listOf(
            Pair(viewModel.t("Enfants de la Rue", "Street Children"), viewModel.t("Récupération, hébergement d'urgence, soutien psychologique et reconnexion familiale pour les jeunes vivant en rupture sociale totale.", "Recovery, emergency housing, psychological support, and family reconnection for youth living in total social disconnection.")),
            Pair(viewModel.t("Orphelins & Scolarisation", "Orphans & Schooling"), viewModel.t("Financement complet des uniformes, fournitures et frais scolaires pour donner une chance égale d'éducation.", "Full financing of uniforms, supplies, and tuition fees to give equal opportunity for education.")),
            Pair(viewModel.t("Entrepreneuriat Jeunes", "Youth Entrepreneurship"), viewModel.t("Micro-financements et don d'outils de travail pour permettre le démarrage d'activités génératrices de revenus.", "Micro-financing and donation of work tools to enable startup of income-generating activities.")),
            Pair(viewModel.t("Formation Numérique", "Digital Empowerment"), viewModel.t("Initiation au code informatique, gestion de projet numérique et bureautique fondamentale dans nos ateliers partenaires.", "Initiation to computer coding, digital project management, and basic office automation in partner workshops."))
        )

        programs.forEachIndexed { idx, (prog, details) ->
            val color = when (idx % 4) {
                0 -> AsevViolet
                1 -> AsevBlue
                2 -> AsevGreen
                else -> AsevOrange
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, color.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = prog, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
                    }

                    Text(text = details, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}

// --- Gallery Screen ---
@Composable
fun GalleryScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("gallery_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = viewModel.t("Galerie Photos", "Photo Gallery"),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )

        val galleryItems = listOf(
            R.drawable.img_hero_banner to viewModel.t("Sourire d'enfants - Yaoundé", "Children's smile - Yaoundé"),
            R.drawable.img_solidarity to viewModel.t("Distribution de cartables", "Distribution of schoolbags"),
            R.drawable.img_hero_banner to viewModel.t("Cours de soutien scolaire", "Support education classes"),
            R.drawable.img_solidarity to viewModel.t("Formation couture des jeunes filles", "Tailoring training for young girls"),
            R.drawable.img_hero_banner to viewModel.t("Campagne d'aide médicale", "Medical aid campaign"),
            R.drawable.img_solidarity to viewModel.t("Atelier informatique", "IT computer workshop")
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(galleryItems) { (img, label) ->
                var isExpanded by remember { mutableStateOf(false) }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded }
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = img),
                            contentDescription = label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isExpanded) 180.dp else 110.dp),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(8.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// --- Blog / News Screen ---
@Composable
fun BlogScreen(viewModel: MainViewModel) {
    val blogPosts by viewModel.blogPosts.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("blog_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = viewModel.t("Actualités & Blog", "News & Blog"),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(text = viewModel.t("Rechercher un article...", "Search an article...")) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AsevViolet,
                cursorColor = AsevViolet
            )
        )

        val filteredPosts = blogPosts.filter {
            it.titleFr.contains(searchQuery, ignoreCase = true) ||
                it.titleEn.contains(searchQuery, ignoreCase = true) ||
                it.contentFr.contains(searchQuery, ignoreCase = true) ||
                it.contentEn.contains(searchQuery, ignoreCase = true)
        }

        if (filteredPosts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = viewModel.t("Aucun article trouvé.", "No articles found."), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPosts) { post ->
                    Card(
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Image(
                                painter = painterResource(
                                    id = if (post.imageUrl == "img_solidarity") R.drawable.img_solidarity else R.drawable.img_hero_banner
                                ),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp),
                                contentScale = ContentScale.Crop
                            )

                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(AsevBlue.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(text = viewModel.t(post.categoryFr, post.categoryEn), color = AsevBlue, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                    Text(text = post.date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Text(
                                    text = viewModel.t(post.titleFr, post.titleEn),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )

                                Text(
                                    text = viewModel.t(post.contentFr, post.contentEn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = AsevOrange, modifier = Modifier.size(14.dp))
                                    Text(text = "${post.views} " + viewModel.t("lectures", "reads"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Donate Screen ---
@Composable
fun DonateScreen(viewModel: MainViewModel) {
    val campaigns by viewModel.campaigns.collectAsState()
    val totalRaised by viewModel.totalDonationsSum.collectAsState()
    val context = LocalContext.current

    var donorName by remember { mutableStateOf("") }
    var donorAmount by remember { mutableStateOf("") }
    var donorEmail by remember { mutableStateOf("") }
    var donorPhone by remember { mutableStateOf("") }
    var chosenPaymentMethod by remember { mutableStateOf("Orange Money") }
    var selectedCampaignId by remember { mutableStateOf(1) }
    var donationSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("donate_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = viewModel.t("Faire un Don", "Make a Donation"),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = AsevRed)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = AsevRed.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = viewModel.t("Total Mobilisé par l'ASEV", "Total Mobilized by ASEV"), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(
                    text = "${(totalRaised ?: 0.0).toInt() + 5450000} FCFA",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = AsevRed
                )
                Text(
                    text = viewModel.t(
                        "Chaque franc CFA collecté est entièrement reversé au Cameroun pour soigner et éduquer les enfants vulnérables.",
                        "Every CFA franc collected is fully redistributed in Cameroon to heal and educate vulnerable children."
                    ),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        if (donationSuccess) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AsevGreen.copy(alpha = 0.1f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("donation_success_card")
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = AsevGreen, modifier = Modifier.size(64.dp))
                    Text(
                        text = viewModel.t("Merci pour votre générosité !", "Thank you for your generosity!"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = AsevGreen
                    )
                    Text(
                        text = viewModel.t(
                            "Votre don a bien été enregistré. Un reçu de transaction a été envoyé par email.",
                            "Your donation has been successfully recorded. A transaction receipt has been sent via email."
                        ),
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp
                    )

                    Button(
                        onClick = {
                            donationSuccess = false
                            donorAmount = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AsevGreen)
                    ) {
                        Text(text = viewModel.t("Faire un autre don", "Make another donation"))
                    }
                }
            }
        } else {
            Text(text = viewModel.t("Choisissez une campagne :", "Choose a campaign:"), fontWeight = FontWeight.Bold, fontSize = 14.sp)

            campaigns.forEach { campaign ->
                val isSelected = selectedCampaignId == campaign.id
                val borderCol = if (isSelected) AsevRed else Color.LightGray.copy(alpha = 0.5f)

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedCampaignId = campaign.id }
                        .border(2.dp, borderCol, RoundedCornerShape(8.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = viewModel.t(campaign.titleFr, campaign.titleEn),
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) AsevRed else Color.Unspecified
                        )
                        Text(text = viewModel.t(campaign.descFr, campaign.descEn), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        
                        val percent = if (campaign.targetAmount > 0) ((campaign.currentAmount / campaign.targetAmount) * 100).toInt() else 0
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "${campaign.currentAmount.toInt()} FCFA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "$percent%", fontSize = 11.sp, color = AsevGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Text(text = viewModel.t("Mode de paiement :", "Payment method:"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            val paymentMethods = listOf("Orange Money", "MTN Mobile Money", "Visa / MasterCard", "PayPal", "Virement bancaire")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                paymentMethods.forEach { method ->
                    val isSelected = chosenPaymentMethod == method
                    val bg = if (isSelected) AsevRed else MaterialTheme.colorScheme.surfaceVariant
                    val fg = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(bg)
                            .clickable { chosenPaymentMethod = method }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(text = method, color = fg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            OutlinedTextField(
                value = donorName,
                onValueChange = { donorName = it },
                label = { Text(text = viewModel.t("Nom complet (ou Anonyme)", "Full name (or Anonymous)")) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevRed, cursorColor = AsevRed)
            )

            OutlinedTextField(
                value = donorAmount,
                onValueChange = { donorAmount = it },
                label = { Text(text = viewModel.t("Montant (FCFA)", "Amount (FCFA)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("donation_amount_input"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevRed, cursorColor = AsevRed)
            )

            OutlinedTextField(
                value = donorEmail,
                onValueChange = { donorEmail = it },
                label = { Text(text = "Email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevRed, cursorColor = AsevRed)
            )

            OutlinedTextField(
                value = donorPhone,
                onValueChange = { donorPhone = it },
                label = { Text(text = viewModel.t("Téléphone mobile (pour Mobile Money)", "Mobile Phone (for Mobile Money)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevRed, cursorColor = AsevRed)
            )

            Button(
                onClick = {
                    val amountVal = donorAmount.toDoubleOrNull()
                    if (amountVal == null || amountVal <= 0) {
                        Toast.makeText(context, viewModel.t("Veuillez saisir un montant valide.", "Please enter a valid amount."), Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.submitDonation(
                            donorName = donorName,
                            amount = amountVal,
                            email = donorEmail,
                            phone = donorPhone,
                            paymentMethod = chosenPaymentMethod,
                            campaignId = selectedCampaignId,
                            onSuccess = {
                                donationSuccess = true
                            }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AsevRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_donation_button")
            ) {
                Text(text = viewModel.t("Je valide mon don de ", "I validate my donation of ") + donorAmount + " FCFA")
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

// --- Volunteer Form Screen ---
@Composable
fun VolunteerScreen(viewModel: MainViewModel) {
    var name by remember { mutableStateOf("") }
    var surname by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var profession by remember { mutableStateOf("") }
    var motivation by remember { mutableStateOf("") }
    var cvFileSimulated by remember { mutableStateOf<String?>(null) }
    var volunteerSuccess by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("volunteer_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = viewModel.t("Devenir Bénévole", "Become a Volunteer"),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = AsevBlue)
        )

        Text(
            text = viewModel.t(
                "Vous voulez donner de votre temps, enseigner, sensibiliser, distribuer des dons ou apporter votre savoir-faire technique au Cameroun ? Rejoignez la famille ASEV !",
                "Do you want to give your time, teach, raise awareness, distribute donations, or bring your technical expertise to Cameroon? Join the ASEV family!"
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (volunteerSuccess) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AsevGreen.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth().testTag("volunteer_success_card")
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = AsevGreen, modifier = Modifier.size(64.dp))
                    Text(
                        text = viewModel.t("Candidature enregistrée !", "Application registered!"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = AsevGreen
                    )
                    Text(
                        text = viewModel.t(
                            "Merci pour votre engagement. Un responsable de l'ASEV vous contactera sur votre numéro de téléphone très prochainement.",
                            "Thank you for your commitment. An ASEV official will contact you on your phone number very soon."
                        ),
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp
                    )
                    Button(
                        onClick = {
                            volunteerSuccess = false
                            name = ""
                            surname = ""
                            phone = ""
                            email = ""
                            city = ""
                            profession = ""
                            motivation = ""
                            cvFileSimulated = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AsevBlue)
                    ) {
                        Text(text = viewModel.t("Fermer", "Close"))
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(text = viewModel.t("Nom *", "Last Name *")) },
                modifier = Modifier.fillMaxWidth().testTag("volunteer_name"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevBlue, cursorColor = AsevBlue)
            )

            OutlinedTextField(
                value = surname,
                onValueChange = { surname = it },
                label = { Text(text = viewModel.t("Prénom", "First Name")) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevBlue, cursorColor = AsevBlue)
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(text = viewModel.t("Téléphone *", "Phone *")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevBlue, cursorColor = AsevBlue)
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(text = "Email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevBlue, cursorColor = AsevBlue)
            )

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text(text = viewModel.t("Ville", "City")) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevBlue, cursorColor = AsevBlue)
            )

            OutlinedTextField(
                value = profession,
                onValueChange = { profession = it },
                label = { Text(text = viewModel.t("Profession", "Profession")) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevBlue, cursorColor = AsevBlue)
            )

            OutlinedTextField(
                value = motivation,
                onValueChange = { motivation = it },
                label = { Text(text = viewModel.t("Vos motivations *", "Your motivations *")) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevBlue, cursorColor = AsevBlue)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = viewModel.t("Télécharger votre CV", "Upload your CV"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = cvFileSimulated ?: viewModel.t("Aucun fichier choisi", "No file chosen"),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            cvFileSimulated = "CV_${name.ifEmpty { "Candidat" }}_ASEV.pdf"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AsevLightGray, contentColor = Color.Black)
                    ) {
                        Text(text = viewModel.t("Choisir un PDF", "Choose a PDF"))
                    }
                }
            }

            Button(
                onClick = {
                    if (name.isEmpty() || phone.isEmpty() || motivation.isEmpty()) {
                        Toast.makeText(context, viewModel.t("Veuillez remplir les champs obligatoires (*).", "Please fill in the required fields (*)."), Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.submitVolunteer(
                            name = name,
                            surname = surname,
                            phone = phone,
                            email = email,
                            city = city,
                            profession = profession,
                            motivation = motivation,
                            onSuccess = {
                                volunteerSuccess = true
                            }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AsevBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_volunteer_button")
            ) {
                Text(text = viewModel.t("Je deviens bénévole !", "I become a volunteer!"))
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

// --- Testimonials Slide ---
@Composable
fun TestimonialsScreen(viewModel: MainViewModel) {
    val testimonials = listOf(
        Triple(viewModel.t("Samuel", "Samuel"), viewModel.t("Enfant bénéficiaire, 17 ans", "Beneficiary child, 17 y/o"), viewModel.t("« L'ASEV m'a sauvé de la rue. Aujourd'hui, j'ai fini ma formation de couturier et je peux enfin aider ma petite sœur. »", "« ASEV saved me from the street. Today, I finished my tailoring training and can finally help my little sister. »")),
        Triple(viewModel.t("Dr Robert Ndip", "Dr Robert Ndip"), viewModel.t("Médecin bénévole", "Volunteer doctor"), viewModel.t("« C'est un honneur de prêter main forte aux cliniques mobiles de l'ASEV. La logistique est rigoureuse et la transparence est absolue. »", "« It's an honor to help ASEV's mobile clinics. The logistics are rigorous and transparency is absolute. »")),
        Triple(viewModel.t("Maman Alice", "Maman Alice"), viewModel.t("Mère accompagnée", "Accompanied mother"), viewModel.t("« Grâce au don de micro-crédit de l'ASEV, j'ai ouvert mon petit commerce d'alimentation et mes enfants vont tous à l'école. »", "« Thanks to ASEV's micro-credit donation, I opened my small food store and my children all go to school. »"))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("testimonials_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = viewModel.t("Témoignages Inspirants", "Inspiring Testimonials"),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )

        testimonials.forEach { (author, role, quote) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = quote, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = author, fontWeight = FontWeight.Bold, color = AsevViolet)
                        Text(text = role, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}

@Composable
fun TestimonialSliderCompact(viewModel: MainViewModel) {
    var activeIdx by remember { mutableStateOf(0) }
    val quotes = listOf(
        Triple("Samuel", viewModel.t("Enfant bénéficiaire", "Beneficiary child"), viewModel.t("« L'ASEV m'a sauvé de la rue. Aujourd'hui, j'ai un métier. »", "« ASEV saved me from the street. Today, I have a job. »")),
        Triple("Dr Robert Ndip", viewModel.t("Médecin bénévole", "Volunteer doctor"), viewModel.t("« La transparence de l'ASEV est absolue sur le terrain. »", "« ASEV's transparency is absolute on the ground. »")),
        Triple("Maman Alice", viewModel.t("Mère accompagnée", "Supported mother"), viewModel.t("« Mes enfants vont tous à l'école grâce à l'ASEV. »", "« My children all go to school thanks to ASEV. »"))
    )

    val active = quotes[activeIdx]

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { activeIdx = (activeIdx + 1) % quotes.size }
            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = active.third, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = active.first, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AsevViolet)
                Text(text = active.second, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(text = viewModel.t("Tapez pour changer de témoignage", "Tap to change testimonial"), fontSize = 9.sp, color = Color.Gray, modifier = Modifier.align(Alignment.End))
        }
    }
}

// --- Partners Screen ---
@Composable
fun PartnersScreen(viewModel: MainViewModel) {
    val partnersList = listOf(
        Pair("UNICEF Cameroun", viewModel.t("Soutien technique institutionnel", "Institutional technical support")),
        Pair("SOS Villages d'Enfants", viewModel.t("Partenaire de protection sociale", "Social protection partner")),
        Pair("Ministère des Affaires Sociales", viewModel.t("Agrément et appui juridique", "Registration and legal support")),
        Pair("Fondation MTN Cameroun", viewModel.t("Financement ateliers numériques", "Digital workshops sponsor")),
        Pair("Orange Fondation", viewModel.t("Subvention kits scolaires", "School kits grants sponsor"))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("partners_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = viewModel.t("Nos Partenaires", "Our Partners"),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )

        partnersList.forEach { (name, details) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AsevBlue.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = AsevBlue)
                    }

                    Column {
                        Text(text = name, fontWeight = FontWeight.Bold)
                        Text(text = details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}

@Composable
fun PartnersStripHorizontal(viewModel: MainViewModel) {
    val partners = listOf("UNICEF", "SOS Villages", "MINAS", "MTN", "Orange")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        partners.forEach { partner ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    text = partner,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = AsevViolet,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

// --- Contact Screen Section ---
@Composable
fun ContactScreen(viewModel: MainViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var contactSuccess by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("contact_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = viewModel.t("Contactez l'ASEV", "Contact ASEV"),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = viewModel.t("Siège Social - ASEV", "Headquarters - ASEV"), fontWeight = FontWeight.Bold, color = AsevViolet)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = AsevBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Quartier Bastos, Yaoundé, Cameroun", fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = AsevBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "+237 677 88 99 00 (WhatsApp)", fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = AsevBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "asevassociation@gmail.com", fontSize = 13.sp)
                }
            }
        }

        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("https://wa.me/237677889900?text=Bonjour%20ASEV")
                }
                context.startActivity(intent)
            },
            colors = ButtonDefaults.buttonColors(containerColor = AsevGreen),
            modifier = Modifier.fillMaxWidth().height(42.dp)
        ) {
            Text(text = viewModel.t("Nous écrire sur WhatsApp", "Write us on WhatsApp"), color = Color.White, fontWeight = FontWeight.Bold)
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = AsevRed, modifier = Modifier.size(36.dp))
                    Text(text = "Google Maps - Bastos Yaoundé", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = "Carte interactive simulée", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        if (contactSuccess) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AsevGreen.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = AsevGreen)
                    Text(text = viewModel.t("Message envoyé avec succès !", "Message sent successfully!"), fontWeight = FontWeight.Bold)
                    Text(text = viewModel.t("Nous vous répondrons dans les plus brefs délais.", "We will answer you as soon as possible."), fontSize = 12.sp, textAlign = TextAlign.Center)
                    Button(
                        onClick = {
                            contactSuccess = false
                            name = ""
                            email = ""
                            subject = ""
                            message = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AsevGreen)
                    ) {
                        Text(text = viewModel.t("Nouveau message", "New message"))
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(text = viewModel.t("Votre Nom", "Your Name")) },
                modifier = Modifier.fillMaxWidth().testTag("contact_name"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevViolet, cursorColor = AsevViolet)
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(text = "Email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevViolet, cursorColor = AsevViolet)
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text(text = viewModel.t("Sujet", "Subject")) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevViolet, cursorColor = AsevViolet)
            )

            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text(text = "Message") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevViolet, cursorColor = AsevViolet)
            )

            Button(
                onClick = {
                    if (name.isEmpty() || email.isEmpty() || message.isEmpty()) {
                        Toast.makeText(context, viewModel.t("Veuillez remplir les informations requises.", "Please fill in the required info."), Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.submitContactMessage(name, email, subject, message) {
                            contactSuccess = true
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AsevViolet),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_contact_button")
            ) {
                Text(text = viewModel.t("Envoyer mon message", "Send my message"))
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

// --- Chat Assistant with Gemini ---
@Composable
fun ChatAssistantScreen(viewModel: MainViewModel) {
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()
    var inputMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("chat_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = viewModel.t("Assistant Virtuel ASEV", "ASEV Virtual Assistant"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AsevViolet)
                )
                Text(
                    text = viewModel.t("Propulsé par Gemini AI", "Powered by Gemini AI"),
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            IconButton(onClick = { viewModel.clearChat() }) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Effacer", tint = Color.Gray)
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chatHistory) { msg ->
                val isUser = msg.sender == "user"
                val align = if (isUser) Alignment.End else Alignment.Start
                val bg = if (isUser) AsevViolet else MaterialTheme.colorScheme.surfaceVariant
                val tc = if (isUser) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                val rounded = if (isUser) RoundedCornerShape(12.dp, 12.dp, 0.dp, 12.dp) else RoundedCornerShape(12.dp, 12.dp, 12.dp, 0.dp)

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(rounded)
                            .background(bg)
                            .padding(12.dp)
                    ) {
                        Text(text = msg.content, color = tc, fontSize = 13.sp)
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AsevViolet)
                        Text(text = viewModel.t("L'assistant réfléchit...", "Assistant is thinking..."), fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputMessage,
                onValueChange = { inputMessage = it },
                placeholder = { Text(text = viewModel.t("Posez une question...", "Ask a question...")) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevViolet, cursorColor = AsevViolet)
            )

            IconButton(
                onClick = {
                    if (inputMessage.trim().isNotEmpty()) {
                        viewModel.sendMessageToAssistant(inputMessage)
                        inputMessage = ""
                    }
                },
                modifier = Modifier
                    .background(AsevViolet, CircleShape)
                    .testTag("chat_send_button")
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Envoyer", tint = Color.White)
            }
        }
    }
}

// --- Admin Section (Secured Interface) ---
@Composable
fun AdminScreen(viewModel: MainViewModel) {
    var isAuthenticated by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    val volunteers by viewModel.volunteers.collectAsState()
    val contactMessages by viewModel.contactMessages.collectAsState()
    val campaigns by viewModel.campaigns.collectAsState()

    var addBlogTitleFr by remember { mutableStateOf("") }
    var addBlogTitleEn by remember { mutableStateOf("") }
    var addBlogContentFr by remember { mutableStateOf("") }
    var addBlogContentEn by remember { mutableStateOf("") }
    var addBlogCatFr by remember { mutableStateOf("") }
    var addBlogCatEn by remember { mutableStateOf("") }

    var addCampTitleFr by remember { mutableStateOf("") }
    var addCampTitleEn by remember { mutableStateOf("") }
    var addCampDescFr by remember { mutableStateOf("") }
    var addCampDescEn by remember { mutableStateOf("") }
    var addCampTarget by remember { mutableStateOf("") }

    val context = LocalContext.current

    if (!isAuthenticated) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("admin_login_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = AsevViolet, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Espace Administration ASEV", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(text = "Entrez le mot de passe pour accéder à la gestion", fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text(text = "Mot de passe") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth().testTag("admin_password_field"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AsevViolet, cursorColor = AsevViolet)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (passwordInput == "asev2026") {
                        isAuthenticated = true
                    } else {
                        Toast.makeText(context, "Mot de passe incorrect.", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AsevViolet),
                modifier = Modifier.fillMaxWidth().testTag("admin_login_button")
            ) {
                Text(text = "Se connecter")
            }
            Text(text = "Note: utilisez 'asev2026' pour le test", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("admin_panel"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Dashboard d'Administration", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AsevViolet)
                Button(onClick = { isAuthenticated = false; passwordInput = "" }, colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) {
                    Text(text = "Déconnexion")
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = AsevViolet.copy(alpha = 0.05f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Statistiques Générales", fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricCard(modifier = Modifier.weight(1f), value = "${volunteers.size}", label = "Bénévoles", color = AsevBlue)
                        MetricCard(modifier = Modifier.weight(1f), value = "${contactMessages.size}", label = "Messages", color = AsevOrange)
                        MetricCard(modifier = Modifier.weight(1f), value = "${campaigns.size}", label = "Campagnes", color = AsevGreen)
                    }
                }
            }

            Text(text = "Bénévoles Inscrits (${volunteers.size})", fontWeight = FontWeight.Bold, color = AsevViolet)
            if (volunteers.isEmpty()) {
                Text(text = "Aucune candidature pour le moment.", fontSize = 12.sp, color = Color.Gray)
            } else {
                volunteers.forEach { v ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "${v.name} ${v.surname}", fontWeight = FontWeight.Bold)
                                IconButton(onClick = { viewModel.deleteVolunteer(v.id) }, modifier = Modifier.size(24.dp)) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Supprimer", tint = AsevRed)
                                }
                            }
                            Text(text = "Téléphone: ${v.phone} | Ville: ${v.city}", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "Motivation: ${v.motivation}", fontSize = 12.sp)
                        }
                    }
                }
            }

            Text(text = "Messages de Contact (${contactMessages.size})", fontWeight = FontWeight.Bold, color = AsevViolet)
            if (contactMessages.isEmpty()) {
                Text(text = "Aucun message reçu.", fontSize = 12.sp, color = Color.Gray)
            } else {
                contactMessages.forEach { m ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "De: ${m.name} (${m.email})", fontWeight = FontWeight.Bold)
                                IconButton(onClick = { viewModel.deleteMessage(m.id) }, modifier = Modifier.size(24.dp)) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Supprimer", tint = AsevRed)
                                }
                            }
                            Text(text = "Sujet: ${m.subject}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(text = m.message, fontSize = 12.sp)
                        }
                    }
                }
            }

            Text(text = "Ajouter une Campagne de Don", fontWeight = FontWeight.Bold, color = AsevViolet)
            OutlinedTextField(value = addCampTitleFr, onValueChange = { addCampTitleFr = it }, label = { Text(text = "Titre (FR)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addCampTitleEn, onValueChange = { addCampTitleEn = it }, label = { Text(text = "Titre (EN)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addCampDescFr, onValueChange = { addCampDescFr = it }, label = { Text(text = "Description (FR)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addCampDescEn, onValueChange = { addCampDescEn = it }, label = { Text(text = "Description (EN)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addCampTarget, onValueChange = { addCampTarget = it }, label = { Text(text = "Objectif (FCFA)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    val targetVal = addCampTarget.toDoubleOrNull()
                    if (addCampTitleFr.isNotEmpty() && targetVal != null) {
                        viewModel.addCampaign(addCampTitleFr, addCampTitleEn, addCampDescFr, addCampDescEn, targetVal)
                        addCampTitleFr = ""; addCampTitleEn = ""; addCampDescFr = ""; addCampDescEn = ""; addCampTarget = ""
                        Toast.makeText(context, "Campagne ajoutée !", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AsevViolet),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Publier la Campagne")
            }

            Text(text = "Publier un Article d'Actualité", fontWeight = FontWeight.Bold, color = AsevViolet)
            OutlinedTextField(value = addBlogTitleFr, onValueChange = { addBlogTitleFr = it }, label = { Text(text = "Titre (FR)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addBlogTitleEn, onValueChange = { addBlogTitleEn = it }, label = { Text(text = "Titre (EN)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addBlogContentFr, onValueChange = { addBlogContentFr = it }, label = { Text(text = "Contenu (FR)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addBlogContentEn, onValueChange = { addBlogContentEn = it }, label = { Text(text = "Contenu (EN)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addBlogCatFr, onValueChange = { addBlogCatFr = it }, label = { Text(text = "Catégorie (FR)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = addBlogCatEn, onValueChange = { addBlogCatEn = it }, label = { Text(text = "Catégorie (EN)") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    if (addBlogTitleFr.isNotEmpty() && addBlogContentFr.isNotEmpty()) {
                        viewModel.addBlogPost(addBlogTitleFr, addBlogTitleEn, addBlogContentFr, addBlogContentEn, addBlogCatFr, addBlogCatEn)
                        addBlogTitleFr = ""; addBlogTitleEn = ""; addBlogContentFr = ""; addBlogContentEn = ""; addBlogCatFr = ""; addBlogCatEn = ""
                        Toast.makeText(context, "Article publié !", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AsevViolet),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Publier l'Article")
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
