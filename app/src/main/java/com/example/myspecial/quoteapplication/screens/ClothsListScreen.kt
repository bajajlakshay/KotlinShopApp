package com.example.myspecial.quoteapplication.screens


import android.Manifest
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myspecial.quoteapplication.RoomDatabase.CartDatabase
import com.example.myspecial.quoteapplication.components.HomeBottomBar
import com.example.myspecial.quoteapplication.components.RobotoBold
import com.example.myspecial.quoteapplication.components.RobotoRegular
import com.example.myspecial.quoteapplication.components.fontRoboto
import com.example.myspecial.quoteapplication.models.FirebaseConnect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.MultiplePermissionsState
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Locale


@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ShopListScreen(
    navController: NavHostController,
    modifier: Modifier,
    onClick: (pId: Float) -> Unit,
) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser

    val db = CartDatabase.getDatabase(context)
    val cartDao = db.cartDao()
    val cartList by cartDao.getCloth().observeAsState(emptyList())

    val viewModel = viewModel<FirebaseConnect>()
    val cloths by viewModel.cloths.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Filter states - use rememberSaveable for configuration changes
    val selectedRatings = rememberSaveable { mutableStateOf<Set<Float>>(emptySet()) }
    val selectedPriceRanges = rememberSaveable { mutableStateOf<Set<ClosedFloatingPointRange<Float>>>(emptySet()) }
    val searchQuery = rememberSaveable { mutableStateOf("") }

    // Temporary filter states for drawer - use remember for dialog state
    val tempRatings = remember { mutableStateOf(selectedRatings.value) }
    val tempPriceRanges = remember { mutableStateOf<Set<ClosedFloatingPointRange<Float>>>(emptySet()) }

    val filteredCloths = remember { mutableStateOf(cloths) }
    val keyboardController = LocalSoftwareKeyboardController.current


    // Location related states and logic
    val locationPermissionState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    )
    LocationPermissionEffect(locationPermissionState)

    val currentLocationAddress = remember { mutableStateListOf<Address>() }
    val currentLocationText = remember { mutableStateOf("Location not available") }
    LocationFetcherEffect(
        context = context,
        permissionState = locationPermissionState,
        currentLocationAddress = currentLocationAddress,
        currentLocationText = currentLocationText
    )


    // Filtered cloths calculation - moved to LaunchedEffect for clarity and efficiency
    val filteredBySearch = remember(searchQuery.value) {
        cloths.filter { cloth ->
            cloth.name?.contains(searchQuery.value.trim(), ignoreCase = true) == true
        }
    }


    LaunchedEffect(cloths, searchQuery.value, selectedRatings.value, selectedPriceRanges.value) {
        val searchedList = if (searchQuery.value.isEmpty()) cloths else filteredBySearch

        filteredCloths.value = searchedList.filter { cloth ->
            val matchesRating = selectedRatings.value.isEmpty() || selectedRatings.value.contains(cloth.rating)
            val matchesPrice = selectedPriceRanges.value.isEmpty() || selectedPriceRanges.value.any { range ->
                cloth.price != null && cloth.price >= range.start && cloth.price <= range.endInclusive
            }
            matchesRating && matchesPrice
        }
    }

    // Sync temp filters with selected filters when drawer closes
    LaunchedEffect(drawerState.isClosed) {
        if (drawerState.isClosed) {
            tempRatings.value = selectedRatings.value
            tempPriceRanges.value = selectedPriceRanges.value
        }
    }


    ModalNavigationDrawer(
        drawerContent = {
            FilterDrawerContent(
                drawerState = drawerState,
                scope = scope,
                tempRatings = tempRatings,
                tempPriceRanges = tempPriceRanges,
                selectedRatings = selectedRatings,
                selectedPriceRanges = selectedPriceRanges
            )
        },
        drawerState = drawerState,
        gesturesEnabled = true
    ) {
        Scaffold(
            topBar = {
                LocationTopBar(
                    locationPermissionState = locationPermissionState,
                    currentLocationAddress = currentLocationAddress,
                    cartListSize = cartList.size,
                    navController = navController
                )
            },
            bottomBar = {
                HomeBottomBar(user?.photoUrl, user, navController)
            }
        ) { values ->
            Surface(modifier.padding(values)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                ) {
                    SearchAndFilterRow(
                        searchQuery = searchQuery,
                        drawerState = drawerState,
                        scope = scope,
                        selectedRatings = selectedRatings,
                        selectedPriceRanges = selectedPriceRanges,
                        tempRatings = tempRatings,
                        tempPriceRanges = tempPriceRanges,
                        keyboardController = keyboardController
                    )

                    AppliedFilters(
                        selectedRatings = selectedRatings,
                        selectedPriceRanges = selectedPriceRanges,
                        onRemoveRating = { rating -> selectedRatings.value -= rating },
                        onRemovePrice = { price -> selectedPriceRanges.value -= price }
                    )

                    ClothList(
                        modifier = modifier,
                        navController = navController,
                        onClick = onClick,
                        cloths = filteredCloths.value
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
private fun LocationTopBar(
    locationPermissionState: MultiplePermissionsState,
    currentLocationAddress:  MutableList<Address>,
    cartListSize: Int,
    navController: NavHostController
) {
    TopAppBar(modifier = Modifier.fillMaxWidth(),
        title = {
            if (locationPermissionState.allPermissionsGranted) {
                currentLocationAddress.forEach {
                    Text(
                        it.getAddressLine(0),
                        fontFamily = fontRoboto,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else if (locationPermissionState.shouldShowRationale) {
                Text(
                    "Grant location access", textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 12.sp
                )
            } else {
                Text(
                    "Location permission not granted", textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 12.sp
                )
            }
        },
        actions = {
            IconButton(
                modifier = Modifier.width(80.dp),
                onClick = { navController.navigate("CartItems") }
            ) {
                if (cartListSize > 0) {
                    BadgedBox(
                        badge = {
                            Badge(content = {
                                Text(
                                    "$cartListSize",
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fontRoboto
                                )

                            }
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = "See your cart",
                            Modifier.size(30.dp)
                        )
                    }

                } else {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = "See your cart",
                        Modifier.size(30.dp)
                    )

                }
            }
        }
    )
}

@Composable
fun FilterDrawerContent(
    drawerState: DrawerState,
    scope: CoroutineScope,
    tempRatings: MutableState<Set<Float>>,
    tempPriceRanges: MutableState<Set<ClosedFloatingPointRange<Float>>>,
    selectedRatings: MutableState<Set<Float>>,
    selectedPriceRanges: MutableState<Set<ClosedFloatingPointRange<Float>>>
) {
    ModalDrawerSheet {
        Column(modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())) {
            FilterSection(tempRatings = tempRatings, tempPriceRanges = tempPriceRanges)

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                selectedRatings.value = tempRatings.value
                selectedPriceRanges.value = tempPriceRanges.value
                scope.launch { drawerState.close() }
            }) {
                RobotoBold("Apply filter",Modifier,16)
            }
        }
    }
}


@Composable
fun SearchAndFilterRow(
    searchQuery: MutableState<String>,
    drawerState: DrawerState,
    scope: CoroutineScope,
    selectedRatings: MutableState<Set<Float>>,
    selectedPriceRanges: MutableState<Set<ClosedFloatingPointRange<Float>>>,
    tempRatings: MutableState<Set<Float>>,
    tempPriceRanges: MutableState<Set<ClosedFloatingPointRange<Float>>>,
    keyboardController: SoftwareKeyboardController?
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = searchQuery.value,
            onValueChange = { searchQuery.value = it },
            placeholder = { RobotoRegular("Search", Modifier, 16) },
            modifier = Modifier
                .padding(5.dp)
                .weight(1f), // Fill available width
            shape = RoundedCornerShape(30.dp),
            maxLines = 1,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                }
            )
        )
        IconButton(onClick = {
            scope.launch {
                drawerState.apply {
                    if (isClosed) {
                        open()
                        tempRatings.value = selectedRatings.value
                        tempPriceRanges.value = selectedPriceRanges.value
                    } else {
                        close()
                    }
                }
            }
        },
            modifier = Modifier.width(85.dp)) {
            FilterBadgeIcon(selectedRatings, selectedPriceRanges)
        }
    }
}

@Composable
fun FilterBadgeIcon(
    selectedRatings: MutableState<Set<Float>>,
    selectedPriceRanges: MutableState<Set<ClosedFloatingPointRange<Float>>>
) {
    if (selectedRatings.value.isNotEmpty() || selectedPriceRanges.value.isNotEmpty()) {
        BadgedBox(
            badge = {
                Badge(content = {
                    RobotoBold(
                        "${selectedRatings.value.size + selectedPriceRanges.value.size}",
                        Modifier,
                        8
                    )
                }
                )
            },
        ) {
            Icon(
                Icons.Filled.FilterList,
                contentDescription = "Filter List",
                Modifier.size(30.dp),
            )
        }

    } else {
        Icon(
            Icons.Filled.FilterList,
            contentDescription = "Filter List",
            Modifier.size(30.dp),
        )
    }
}



@Composable
fun AppliedFilters(
    selectedRatings: MutableState<Set<Float>>,
    selectedPriceRanges: MutableState<Set<ClosedFloatingPointRange<Float>>>, // Correct type here
    onRemoveRating: (Float) -> Unit,
    onRemovePrice: (ClosedFloatingPointRange<Float>) -> Unit // Correct type here
) {
    if (selectedRatings.value.isNotEmpty() || selectedPriceRanges.value.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .padding(8.dp)
                .verticalScroll(rememberScrollState())
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            selectedRatings.value.forEach { rating ->
                FilterChip(text = "Rating: $rating⭐") {
                    onRemoveRating(rating)
                }
            }
            selectedPriceRanges.value.forEach { range ->
                val text = if (range.endInclusive == 1000f) {
                    "Price > $${range.start.toInt()}"
                } else {
                    "$${range.start.toInt()} - $${range.endInclusive.toInt()}"
                }
                FilterChip(text = text) {
                    onRemovePrice(range)
                }
            }
        }
    }
}


@Composable
fun FilterChip(text: String, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .background(Color.Gray, RoundedCornerShape(16.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = Color.White, fontFamily = fontRoboto)
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(onClick = onRemove, modifier = Modifier.size(16.dp)) {
            Icon(Icons.Filled.Close, contentDescription = "Remove filter", tint = Color.White)
        }
    }
}

@Composable
fun FilterSection(
    tempRatings: MutableState<Set<Float>>,
    tempPriceRanges: MutableState<Set<ClosedFloatingPointRange<Float>>>
) {
    RatingFilterSection(tempRatings)
    Spacer(modifier = Modifier.height(12.dp))
    PriceFilterSection(tempPriceRanges)
}

@Composable
fun RatingFilterSection(tempRatings: MutableState<Set<Float>>) {
    var isRatingExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        FilterHeader(
            title = "Filter by Rating",
            isExpanded = isRatingExpanded,
            onExpandClick = { isRatingExpanded = !isRatingExpanded }
        )

        AnimatedVisibility(isRatingExpanded){
            ExpandableContent(visible = isRatingExpanded) {
                (1..10).map { it * 0.5f }.forEach { rate ->
                    FilterCheckboxRow(
                        text = "$rate ⭐",
                        isSelected = tempRatings.value.contains(rate),
                        onCheckedChange = { isChecked ->
                            if (isChecked) tempRatings.value += rate else tempRatings.value -= rate
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PriceFilterSection(tempPriceRanges: MutableState<Set<ClosedFloatingPointRange<Float>>>) {
    var isPriceExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        FilterHeader(
            title = "Filter by Price",
            isExpanded = isPriceExpanded,
            onExpandClick = { isPriceExpanded = !isPriceExpanded }
        )

        AnimatedVisibility(isPriceExpanded) {
            ExpandableContent(visible = isPriceExpanded) {
                val priceRanges = generatePriceRanges(5f, 1000f)

                priceRanges.forEach { range ->
                    val text = if (range.endInclusive == 1000f) {
                        "Price > $${range.start.toInt()}"
                    } else {
                        "$${range.start.toInt()} - $${range.endInclusive.toInt()}"
                    }

                    FilterCheckboxRow(
                        text = text,
                        isSelected = tempPriceRanges.value.contains(range),
                        onCheckedChange = { isChecked ->
                            if (isChecked) {
                                tempPriceRanges.value += range
                            } else {
                                tempPriceRanges.value -= range
                            }
                        }
                    )
                }
            }
        }
    }
}
fun generatePriceRanges(start: Float, end: Float): List<ClosedFloatingPointRange<Float>> {
    val ranges = mutableListOf<ClosedFloatingPointRange<Float>>()
    var currentStart = start
    while (currentStart <= end) {
        val currentEnd = if (currentStart * 2 <= end) currentStart * 2 else end
        ranges.add(currentStart..currentEnd)
        currentStart = currentEnd + 1
    }
    return ranges
}
@Composable
fun FilterHeader(title: String, isExpanded: Boolean, onExpandClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onExpandClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
            Text(title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = "Expand/Collapse"
            )
    }
}

@Composable
fun ExpandableContent(visible: Boolean, content: @Composable () -> Unit) {
    if (visible) {
        Column(Modifier.padding(start = 16.dp)) {
            content()
        }
    }
}

@Composable
fun FilterCheckboxRow(text: String, isSelected: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
    ) {
        Checkbox(
            checked = isSelected,
            onCheckedChange = onCheckedChange
        )
        Text(text, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
@OptIn(ExperimentalPermissionsApi::class)
fun LocationPermissionEffect(permissionState: MultiplePermissionsState) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(key1 = lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                permissionState.launchMultiplePermissionRequest()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}


@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LocationFetcherEffect(
    context: Context,
    permissionState: MultiplePermissionsState,
    currentLocationAddress: MutableList<Address>,
    currentLocationText: MutableState<String>
) {
    val fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)
    val geocoder = Geocoder(context, Locale.ROOT)

    LaunchedEffect(permissionState.allPermissionsGranted) {
        if (permissionState.allPermissionsGranted) {
            try {
                fusedLocationProviderClient.lastLocation.addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        geocoder.getFromLocation(
                            location.latitude,
                            location.longitude,
                            1,
                            @RequiresApi(Build.VERSION_CODES.TIRAMISU)
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    currentLocationAddress.clear()
                                    currentLocationAddress.addAll(addresses)
                                    Log.d("addressLog: ", "$addresses $currentLocationAddress")
                                }

                                override fun onError(errorMessage: String?) {
                                    super.onError(errorMessage)
                                    currentLocationText.value = "Geocoder error"
                                }
                            })
                        currentLocationText.value = "${location.latitude} ${location.longitude}"
                    } else {
                        currentLocationText.value = "Location not available"
                    }
                }
            } catch (e: SecurityException) {
                currentLocationText.value = "Permission denied"
            }
        } else {
            currentLocationText.value = "Location permission not granted"
        }
    }
}
