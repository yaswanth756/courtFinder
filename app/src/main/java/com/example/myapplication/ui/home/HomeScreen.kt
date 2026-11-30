package com.example.myapplication.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.myapplication.data.BookingConfirmation
import com.example.myapplication.data.Court
import com.example.myapplication.data.DeviceLocation
import com.example.myapplication.data.User
import com.example.myapplication.ui.components.CourtHeroBanner
import com.example.myapplication.ui.components.FreeCourtMap
import com.example.myapplication.ui.components.SportAmber
import com.example.myapplication.ui.components.SportBackground
import com.example.myapplication.ui.components.SportBorder
import com.example.myapplication.ui.components.SportCard
import com.example.myapplication.ui.components.SportDark
import com.example.myapplication.ui.components.SportMuted
import com.example.myapplication.ui.components.SportPrimaryGreen
import com.example.myapplication.ui.components.SportSoftGreen
import com.example.myapplication.ui.components.getSportEmoji
import com.example.myapplication.ui.theme.ErrorRed

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun HomeScreen(
    user: User?,
    searchQuery: String,
    searchResults: List<Court>,
    isSearching: Boolean,
    searchErrorMessage: String?,
    selectedCourtForBooking: Court?,
    selectedTimeSlot: String?,
    isBookingInProgress: Boolean,
    bookingSuccessConfirmation: BookingConfirmation?,
    bookingErrorMessage: String?,
    onlyFavoritesFilter: Boolean,
    minRatingFilter: Double,
    alertToastMessage: String?,
    currentLocation: DeviceLocation?,
    locationAddress: String?,
    isFindingLocation: Boolean,
    locationErrorMessage: String?,
    isDeletingAccount: Boolean,
    accountDeletionError: String?,
    onSearchQueryChanged: (String) -> Unit,
    onPerformSearch: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleAlert: (String) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleMinRatingFilter: () -> Unit,
    onDismissAlertToast: () -> Unit,
    onFindCurrentLocation: () -> Unit,
    onOpenBookingDialog: (Court) -> Unit,
    onSelectTimeSlot: (String) -> Unit,
    onConfirmBooking: () -> Unit,
    onDismissBookingDialog: () -> Unit,
    onDismissBookingConfirmation: () -> Unit,
    onDeleteAccount: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var isMapModalVisible by remember { mutableStateOf(false) }
    var isMoreMenuOpen by remember { mutableStateOf(false) }
    var isConfirmDeleteOpen by remember { mutableStateOf(false) }
    var selectedSportCategory by remember { mutableStateOf("All") }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            onFindCurrentLocation()
        }
    }

    val sportCategories = listOf("All", "Tennis", "Badminton", "Basketball", "Pickleball", "Padel")

    // Filter courts by sport tab and active filters
    val displayedCourts = remember(searchResults, selectedSportCategory, onlyFavoritesFilter, minRatingFilter) {
        searchResults.filter { court ->
            val matchesSport = selectedSportCategory == "All" || court.sportType.equals(selectedSportCategory, ignoreCase = true)
            val matchesFav = !onlyFavoritesFilter || court.isFavorite
            val matchesRating = minRatingFilter == 0.0 || court.rating >= minRatingFilter
            matchesSport && matchesFav && matchesRating
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SportBackground)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // 1. Top Header Bar (Matching Reference Image 2 & 4)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = SportSoftGreen,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = user?.name?.firstOrNull()?.uppercase() ?: "P",
                                    color = SportPrimaryGreen,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Hi, ${user?.name?.substringBefore(" ") ?: "Player"} 👋",
                                color = SportDark,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Find your perfect court today",
                                color = SportMuted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Location Pill / Actions
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, SportBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                                    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                                    if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
                                        onFindCurrentLocation()
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                        )
                                    }
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = SportPrimaryGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isFindingLocation) "Locating..." else (locationAddress ?: "San Francisco"),
                                    color = SportDark,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 120.dp)
                                )
                            }
                        }

                        IconButton(onClick = { isMoreMenuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = SportDark)
                        }

                        DropdownMenu(
                            expanded = isMoreMenuOpen,
                            onDismissRequest = { isMoreMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Privacy Policy", color = SportDark) },
                                onClick = { isMoreMenuOpen = false; onOpenPrivacyPolicy() }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Account", color = ErrorRed) },
                                onClick = { isMoreMenuOpen = false; isConfirmDeleteOpen = true }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Log Out", color = SportDark) },
                                onClick = { isMoreMenuOpen = false; onLogout() }
                            )
                        }
                    }
                }
            }

            // 2. Hero Promotional Card (Reference Image 2: Tennix Banner)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF14532D),
                                        Color(0xFF15803D),
                                        Color(0xFF22C55E)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.72f)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "FIND YOUR PERFECT GAME",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Let's Play Sports Today!",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 26.sp
                            )
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { isMapModalVisible = true }
                            ) {
                                Text(
                                    text = "Explore On Map →",
                                    color = SportPrimaryGreen,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }

                        // 3D Ball Accent in top right
                        Text(
                            text = "🎾",
                            fontSize = 62.sp,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 6.dp)
                        )
                    }
                }
            }

            // 3. Sport Category Filter Bar (Reference Images 2, 3, 4)
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(sportCategories) { category ->
                        val isSelected = selectedSportCategory == category
                        val emoji = if (category == "All") "🏆" else getSportEmoji(category)

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) SportPrimaryGreen else Color.White,
                            border = BorderStroke(1.dp, if (isSelected) SportPrimaryGreen else SportBorder),
                            shadowElevation = if (isSelected) 2.dp else 0.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedSportCategory = category }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text(text = emoji, fontSize = 14.sp)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = category,
                                    color = if (isSelected) Color.White else SportDark,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // 4. Search Bar & Quick Action Chips
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChanged,
                        placeholder = { Text("Search courts, clubs, venues...", color = SportMuted, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SportMuted) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { onSearchQueryChanged("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = SportMuted)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = SportPrimaryGreen,
                            unfocusedBorderColor = SportBorder,
                            focusedTextColor = SportDark,
                            unfocusedTextColor = SportDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    // Quick filter chips: Favorites, 4.8+, Free Map
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (onlyFavoritesFilter) SportSoftGreen else Color.White,
                            border = BorderStroke(1.dp, if (onlyFavoritesFilter) SportPrimaryGreen else SportBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onToggleFavoritesFilter() }
                        ) {
                            Text(
                                text = "❤️ Favorites",
                                color = if (onlyFavoritesFilter) SportPrimaryGreen else SportDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        val isRatingFilterActive = minRatingFilter > 0.0
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isRatingFilterActive) SportSoftGreen else Color.White,
                            border = BorderStroke(1.dp, if (isRatingFilterActive) SportPrimaryGreen else SportBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onToggleMinRatingFilter() }
                        ) {
                            Text(
                                text = "⭐ 4.8+ Rated",
                                color = if (isRatingFilterActive) SportPrimaryGreen else SportDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SportSoftGreen,
                            border = BorderStroke(1.dp, SportPrimaryGreen),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { isMapModalVisible = true }
                        ) {
                            Text(
                                text = "🗺️ Free Map",
                                color = SportPrimaryGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Section Header: "Popular Near You"
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Popular Near You",
                        color = SportDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${displayedCourts.size} venues available",
                        color = SportMuted,
                        fontSize = 12.sp
                    )
                }
            }

            // 5. Venue Cards List (Reference Image 2, 3, 4)
            if (isSearching) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SportPrimaryGreen)
                    }
                }
            } else if (displayedCourts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SportBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🔍", fontSize = 36.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("No courts found", color = SportDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(
                                "Try switching the sport category or clearing active filters.",
                                color = SportMuted,
                                fontSize = 12.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            } else {
                items(displayedCourts, key = { it.id }) { court ->
                    CleanCourtCard(
                        court = court,
                        onOpenBooking = { onOpenBookingDialog(court) },
                        onToggleFavorite = { onToggleFavorite(court.id) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Floating Bottom Map Bar (Quick Switch to Free Map)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SportDark,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .clickable { isMapModalVisible = true }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp)
            ) {
                Text("🗺️", fontSize = 16.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "View on Free Map",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Free OpenStreetMap Interactive Modal
    if (isMapModalVisible) {
        Dialog(
            onDismissRequest = { isMapModalVisible = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                FreeCourtMap(
                    courts = searchResults,
                    currentLocation = currentLocation,
                    onSelectCourt = { court ->
                        isMapModalVisible = false
                        onOpenBookingDialog(court)
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Close Button Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text("🗺️ Free OpenStreetMap", fontWeight = FontWeight.Bold, color = SportDark, fontSize = 13.sp)
                        }
                    }

                    IconButton(
                        onClick = { isMapModalVisible = false },
                        modifier = Modifier
                            .background(Color.White, CircleShape)
                            .size(38.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = SportDark)
                    }
                }
            }
        }
    }

    // Court Details & Booking BottomSheet (Matching Reference Image 2 & 4)
    if (selectedCourtForBooking != null) {
        val court = selectedCourtForBooking
        ModalBottomSheet(
            onDismissRequest = onDismissBookingDialog,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                // Venue Hero Banner
                CourtHeroBanner(
                    courtId = court.id,
                    sportType = court.sportType,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = court.name,
                            color = SportDark,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = SportMuted, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${court.location} · ${court.distanceKm} km",
                                color = SportMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SportAmber.copy(alpha = 0.15f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = SportAmber, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(text = "${court.rating}", color = SportDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Venue Key Highlights
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HighlightPill(text = "🎾 4 Courts")
                    HighlightPill(text = "🕒 6 AM - 11 PM")
                    HighlightPill(text = "🚗 Free Parking")
                }

                Spacer(Modifier.height(14.dp))

                // Date Picker (Horizontal Day Selector matching Image 2)
                Text("Select Date", color = SportDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val days = listOf("Today 30 Mon", "Tomorrow 1 Tue", "2 Wed", "3 Thu", "4 Fri", "5 Sat", "6 Sun")
                    items(days) { dayLabel ->
                        val isSelected = dayLabel.startsWith("Today")
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) SportPrimaryGreen else Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, if (isSelected) SportPrimaryGreen else SportBorder),
                            modifier = Modifier.clip(RoundedCornerShape(14.dp))
                        ) {
                            Text(
                                text = dayLabel,
                                color = if (isSelected) Color.White else SportDark,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Time Slots Grid
                Text("Select Time Slot", color = SportDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(court.availableTimeSlots) { slot ->
                        val isSelected = selectedTimeSlot == slot
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) SportPrimaryGreen else Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, if (isSelected) SportPrimaryGreen else SportBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectTimeSlot(slot) }
                        ) {
                            Text(
                                text = slot,
                                color = if (isSelected) Color.White else SportDark,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                if (bookingErrorMessage != null) {
                    Text(
                        text = bookingErrorMessage,
                        color = ErrorRed,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = SportBorder)
                Spacer(Modifier.height(14.dp))

                // Sticky Bottom Action Bar with Total Price (Reference Image 2 & 4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Price", color = SportMuted, fontSize = 11.sp)
                        Text(
                            text = court.pricePerHour,
                            color = SportDark,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onConfirmBooking,
                        enabled = !selectedTimeSlot.isNullOrBlank() && !isBookingInProgress,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SportPrimaryGreen,
                            contentColor = Color.White,
                            disabledContainerColor = SportPrimaryGreen.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .height(50.dp)
                            .widthIn(min = 180.dp)
                    ) {
                        if (isBookingInProgress) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Confirm Booking →", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Booking Success Confirmation Dialog
    if (bookingSuccessConfirmation != null) {
        val conf = bookingSuccessConfirmation
        Dialog(onDismissRequest = onDismissBookingConfirmation) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SportSoftGreen,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SportPrimaryGreen,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Booking Confirmed! 🎉", color = SportDark, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Your slot is locked and ready.", color = SportMuted, fontSize = 13.sp)

                    Spacer(Modifier.height(18.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, SportBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("VENUE", color = SportMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(conf.courtName, color = SportDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("TIME & DATE", color = SportMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("${conf.timeSlot} · ${conf.date}", color = SportDark, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            Text("BOOKING ID", color = SportMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(conf.bookingId, color = SportPrimaryGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onDismissBookingConfirmation,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SportPrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Done", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }

    // Account Deletion Confirmation
    if (isConfirmDeleteOpen) {
        AlertDialog(
            onDismissRequest = { isConfirmDeleteOpen = false },
            title = { Text("Delete Account", color = SportDark, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure? This will permanently delete your account and bookings. This cannot be undone.", color = SportMuted) },
            confirmButton = {
                Button(
                    onClick = { isConfirmDeleteOpen = false; onDeleteAccount() },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Delete Permanently", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { isConfirmDeleteOpen = false }) {
                    Text("Cancel", color = SportDark)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

/**
 * Clean, high-end Court Card matching Reference Image 2 & 3
 */
@Composable
private fun CleanCourtCard(
    court: Court,
    onOpenBooking: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SportCard),
        border = BorderStroke(1.dp, SportBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onOpenBooking() }
    ) {
        Column {
            // Venue Hero Banner with Favorite Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                CourtHeroBanner(
                    courtId = court.id,
                    sportType = court.sportType,
                    modifier = Modifier.fillMaxSize()
                )

                // Favorite Toggle Button
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable { onToggleFavorite() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (court.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (court.isFavorite) Color(0xFFE11D48) else SportMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Court Details
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = court.name,
                        color = SportDark,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    // Rating Pill
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SportAmber.copy(alpha = 0.12f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = SportAmber, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(text = "${court.rating}", color = SportDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Location Subtitle
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = SportMuted, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "${court.location} · ${court.distanceKm} km",
                        color = SportMuted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Time Slots Horizontal Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(court.availableTimeSlots.take(3)) { slot ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF1F5F9)
                        ) {
                            Text(
                                text = slot,
                                color = SportMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (court.availableTimeSlots.size > 3) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF1F5F9)
                            ) {
                                Text(
                                    text = "+${court.availableTimeSlots.size - 3} more",
                                    color = SportPrimaryGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = SportBorder)
                Spacer(Modifier.height(10.dp))

                // Price and Book Now CTA (Reference Image 2 & 4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Price", color = SportMuted, fontSize = 10.sp)
                        Text(
                            text = court.pricePerHour,
                            color = SportDark,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SportPrimaryGreen,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenBooking() }
                    ) {
                        Text(
                            text = "Book Now →",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightPill(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFF1F5F9)
    ) {
        Text(
            text = text,
            color = SportDark,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
