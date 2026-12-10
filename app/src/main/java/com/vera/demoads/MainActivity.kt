package com.vera.demoads

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.vera.demoads.ui.theme.DemoAdsTheme
import kotlinx.coroutines.launch

private const val TAG = "MainActivity"
private const val NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"

data class FeedPost(
    val id: Int,
    val authorName: String,
    val authorTag: String,
    val timeAgo: String,
    val title: String,
    val summary: String,
    val category: String,
    val initialLikes: Int,
    val commentsCount: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        MobileAds.initialize(this) { status ->
            Log.d(TAG, "SDK AdMob inicializado correctamente: $status")
        }

        setContent {
            DemoAdsTheme {
                MainAppScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val nativeAds = remember { mutableStateListOf<NativeAd>() }
    var isLoadingAds by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf("Todos") }
    var selectedNavTab by remember { mutableIntStateOf(0) }

    // Estados interactivos para me gustas y guardados
    val likedPostIds = remember { mutableStateListOf<Int>() }
    val savedPostIds = remember { mutableStateListOf<Int>() }

    // Función para cargar/recargar anuncios nativos
    fun loadNativeAds() {
        isLoadingAds = true
        nativeAds.forEach { it.destroy() }
        nativeAds.clear()

        val adLoader = AdLoader.Builder(context, NATIVE_AD_UNIT_ID)
            .forNativeAd { ad ->
                Log.d(TAG, "Anuncio nativo cargado exitosamente")
                nativeAds.add(ad)
                isLoadingAds = false
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(TAG, "Error cargando anuncio: ${error.message}")
                    isLoadingAds = false
                }
            })
            .withNativeAdOptions(NativeAdOptions.Builder().build())
            .build()

        adLoader.loadAds(AdRequest.Builder().build(), 2)
    }

    LaunchedEffect(Unit) {
        loadNativeAds()
    }

    DisposableEffect(Unit) {
        onDispose {
            nativeAds.forEach { it.destroy() }
        }
    }

    val samplePosts = remember {
        listOf(
            FeedPost(
                id = 1,
                authorName = "Android Dev News",
                authorTag = "@androiddev",
                timeAgo = "Hace 10 min",
                title = "Novedades de Jetpack Compose 2026: Renderizado Ultrarrápido",
                summary = "Descubre las últimas mejoras de rendimiento y las APIs experimentales para compilación nativa en Android Studio.",
                category = "Desarrollo",
                initialLikes = 142,
                commentsCount = 28
            ),
            FeedPost(
                id = 2,
                authorName = "Cloud & AI Today",
                authorTag = "@cloud_ai",
                timeAgo = "Hace 45 min",
                title = "Integración de Inteligencia Artificial en Apps Móviles",
                summary = "Guía paso a paso para conectar modelos en la nube directamente con aplicaciones escritas en Kotlin y Compose.",
                category = "IA & Cloud",
                initialLikes = 389,
                commentsCount = 74
            ),
            FeedPost(
                id = 3,
                authorName = "CyberTech World",
                authorTag = "@cybertech",
                timeAgo = "Hace 2 horas",
                title = "Buenas prácticas de Seguridad en Servicios en la Nube",
                summary = "Asegura la autenticación y las peticiones API en tus proyectos móviles de forma nativa.",
                category = "Seguridad",
                initialLikes = 215,
                commentsCount = 19
            ),
            FeedPost(
                id = 4,
                authorName = "UX/UI Design Blog",
                authorTag = "@uidesign",
                timeAgo = "Hace 4 horas",
                title = "Cómo integrar Anuncios Nativos sin arruinar la experiencia de usuario",
                summary = "Los anuncios nativos se adaptan al diseño visual de la app, aumentando las conversiones sin molestar al usuario.",
                category = "Diseño",
                initialLikes = 512,
                commentsCount = 93
            )
        )
    }

    // Filtrar publicaciones por categoría
    val filteredPosts = remember(selectedCategory, samplePosts) {
        if (selectedCategory == "Todos") samplePosts
        else samplePosts.filter { it.category == selectedCategory }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "TP",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "TechPulse",
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            )
                            Text(
                                text = "Noticias & Servicios en la Nube",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch { snackbarHostState.showSnackbar("Búsqueda iniciada") }
                    }) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar")
                    }
                    IconButton(onClick = {
                        scope.launch { snackbarHostState.showSnackbar("No tienes notificaciones pendientes") }
                    }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notificaciones")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    loadNativeAds()
                    scope.launch { snackbarHostState.showSnackbar("Anuncios nativos recargados") }
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Recargar anuncios")
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedNavTab == 0,
                    onClick = { selectedNavTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio") }
                )
                NavigationBarItem(
                    selected = selectedNavTab == 1,
                    onClick = { selectedNavTab = 1 },
                    icon = { Icon(Icons.Default.Explore, contentDescription = "Explorar") },
                    label = { Text("Explorar") }
                )
                NavigationBarItem(
                    selected = selectedNavTab == 2,
                    onClick = { selectedNavTab = 2 },
                    icon = {
                        Icon(
                            if (savedPostIds.isNotEmpty()) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Guardados"
                        )
                    },
                    label = { Text("Guardados (${savedPostIds.size})") }
                )
                NavigationBarItem(
                    selected = selectedNavTab == 3,
                    onClick = { selectedNavTab = 3 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF1F5F9))
        ) {
            // Filtros / Categorías
            val categories = listOf("Todos", "Desarrollo", "IA & Cloud", "Seguridad", "Diseño")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            // Feed dinámico
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPosts) { post ->
                    val isLiked = likedPostIds.contains(post.id)
                    val isSaved = savedPostIds.contains(post.id)

                    ArticleCard(
                        post = post,
                        isLiked = isLiked,
                        isSaved = isSaved,
                        onLikeClick = {
                            if (isLiked) likedPostIds.remove(post.id)
                            else likedPostIds.add(post.id)
                        },
                        onSaveClick = {
                            if (isSaved) savedPostIds.remove(post.id)
                            else savedPostIds.add(post.id)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (isSaved) "Artículo quitado de guardados" else "Artículo guardado"
                                )
                            }
                        }
                    )

                    // Intercalar Anuncio Nativo AdMob después de la primera y tercera publicación
                    if (post.id == 1 || post.id == 3) {
                        val adIndex = if (post.id == 1) 0 else 1
                        NativeAdFeedCard(
                            ad = nativeAds.getOrNull(adIndex),
                            isLoading = isLoadingAds,
                            adPosition = adIndex + 1
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun ArticleCard(
    post: FeedPost,
    isLiked: Boolean,
    isSaved: Boolean,
    onLikeClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = post.authorName.take(1),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = post.authorName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        text = "${post.authorTag} • ${post.timeAgo}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = post.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = post.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = post.summary,
                fontSize = 14.sp,
                color = Color(0xFF475569),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Botón Me Gusta Interactivo
                    IconButton(onClick = onLikeClick, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = if (isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Me gusta",
                            tint = if (isLiked) Color.Red else Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${post.initialLikes + if (isLiked) 1 else 0}",
                        fontSize = 12.sp,
                        color = if (isLiked) Color.Red else Color.Gray,
                        fontWeight = if (isLiked) FontWeight.Bold else FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Compartir",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${post.commentsCount}", fontSize = 12.sp, color = Color.Gray)
                }

                // Botón Guardar Interactivo
                IconButton(onClick = onSaveClick, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Guardar",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun NativeAdFeedCard(ad: NativeAd?, isLoading: Boolean, adPosition: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Cargando Anuncio Nativo AdMob #$adPosition...",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }

                ad != null -> {
                    NativeAdViewComponent(nativeAd = ad)
                }

                else -> {
                    Text(
                        text = "Anuncio Nativo #$adPosition no disponible",
                        modifier = Modifier.padding(16.dp),
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun NativeAdViewComponent(nativeAd: NativeAd) {
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { context ->
            val inflater = LayoutInflater.from(context)
            val adView = inflater.inflate(R.layout.native_ad_layout, null) as NativeAdView
            populateNativeAdView(nativeAd, adView)
            adView
        },
        update = { adView ->
            populateNativeAdView(nativeAd, adView)
        }
    )
}

private fun populateNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
    adView.headlineView = adView.findViewById(R.id.ad_headline)
    adView.bodyView = adView.findViewById(R.id.ad_body)
    adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
    adView.iconView = adView.findViewById(R.id.ad_app_icon)
    adView.mediaView = adView.findViewById(R.id.ad_media)

    // Titular
    (adView.headlineView as? TextView)?.text = nativeAd.headline

    // Cuerpo
    if (nativeAd.body == null) {
        adView.bodyView?.visibility = View.GONE
    } else {
        adView.bodyView?.visibility = View.VISIBLE
        (adView.bodyView as? TextView)?.text = nativeAd.body
    }

    // Call to Action
    if (nativeAd.callToAction == null) {
        adView.callToActionView?.visibility = View.GONE
    } else {
        adView.callToActionView?.visibility = View.VISIBLE
        (adView.callToActionView as? Button)?.text = nativeAd.callToAction
    }

    // Icono
    if (nativeAd.icon == null) {
        adView.iconView?.visibility = View.GONE
    } else {
        adView.iconView?.visibility = View.VISIBLE
        (adView.iconView as? ImageView)?.setImageDrawable(nativeAd.icon?.drawable)
    }

    // MediaView
    nativeAd.mediaContent?.let { mediaContent ->
        adView.mediaView?.mediaContent = mediaContent
    }

    // Registrar NativeAd
    adView.setNativeAd(nativeAd)
}
