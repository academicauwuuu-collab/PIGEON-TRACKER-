package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.MarketplaceListingEntity
import com.example.data.local.entity.MarketplaceMessageEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.SaleType
import com.example.data.local.entity.TelemetryMath
import com.example.data.preferences.LoftProfile
import com.example.ui.components.EmptyLoftState
import com.example.ui.components.NatureTopAppBar
import com.example.ui.components.RingNumberBadge
import com.example.ui.components.formatDateTime
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SoftMintContainer
import java.util.Locale

@Composable
fun MarketplaceScreen(
    listings: List<MarketplaceListingEntity>,
    messages: List<MarketplaceMessageEntity>,
    pigeons: List<PigeonEntity>,
    loftProfile: LoftProfile,
    onSaveListing: (MarketplaceListingEntity) -> Unit,
    onToggleSold: (MarketplaceListingEntity) -> Unit,
    onDeleteListing: (Long) -> Unit,
    onSendMessage: (MarketplaceMessageEntity) -> Unit,
    onOpenGpsSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) } // 0 = Browse, 1 = My Birds, 2 = Requests, 3 = Inbox
    var searchQuery by remember { mutableStateOf("") }
    var showSold by remember { mutableStateOf(false) }
    var saleTypeFilter by remember { mutableStateOf<SaleType?>(null) }
    var sortBy by remember { mutableStateOf("Newest") } // Newest, Price Low, Price High
    var radiusKm by remember { mutableStateOf<Int?>(null) } // null = All, 25, 50, 100, 250

    var showSellDialog by remember { mutableStateOf(false) }
    var activeListing by remember { mutableStateOf<MarketplaceListingEntity?>(null) }

    val filteredListings = remember(listings, tab, searchQuery, showSold, saleTypeFilter, sortBy, radiusKm, loftProfile) {
        val q = searchQuery.trim().lowercase()
        val list = listings.filter { l ->
            val tabOk = if (tab == 1) l.isMyListing else true
            val soldOk = showSold || !l.isSold
            val typeOk = saleTypeFilter == null || l.saleType == saleTypeFilter
            val queryOk = q.isEmpty() || l.ringNumber.lowercase().contains(q) ||
                l.birdName.lowercase().contains(q) || l.strain.lowercase().contains(q) || l.city.lowercase().contains(q)
            val radOk = if (radiusKm != null && loftProfile.hasGps && l.lat != null && l.lng != null) {
                TelemetryMath.haversineKm(loftProfile.homeLat!!, loftProfile.homeLng!!, l.lat, l.lng) <= radiusKm!!
            } else true
            tabOk && soldOk && typeOk && queryOk && radOk
        }
        when (sortBy) {
            "Price Low" -> list.sortedBy { it.pricePhp }
            "Price High" -> list.sortedByDescending { it.pricePhp }
            else -> list.sortedByDescending { it.createdAt }
        }
    }

    val requests = remember(messages) { messages.filter { it.offerAmountPhp != null } }

    Column(modifier = modifier.fillMaxSize()) {
        NatureTopAppBar(
            title = "Marketplace",
            subtitle = "PHP Pigeon Exchange & Auctions",
            onBack = onBack,
            trailing = {
                Button(onClick = { showSellDialog = true }, modifier = Modifier.testTag("marketplace_sell_button")) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sell")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Browse (${listings.size})") })
                    FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("My Birds (${listings.count { it.isMyListing }})") })
                    FilterChip(selected = tab == 2, onClick = { tab = 2 }, label = { Text("Requests (${requests.size})") })
                    FilterChip(selected = tab == 3, onClick = { tab = 3 }, label = { Text("Inbox (${messages.size})") })
                }
            }

            if (tab == 0 || tab == 1) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search ring #, bird name, strain, city...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = saleTypeFilter == null, onClick = { saleTypeFilter = null }, label = { Text("All Types") })
                            SaleType.entries.forEach { st ->
                                FilterChip(selected = saleTypeFilter == st, onClick = { saleTypeFilter = st }, label = { Text(st.label) })
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Sold", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(4.dp))
                            Switch(checked = showSold, onCheckedChange = { showSold = it })
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Newest", "Price Low", "Price High").forEach { s ->
                            FilterChip(selected = sortBy == s, onClick = { sortBy = s }, label = { Text(s) })
                        }
                        listOf(null to "All Distance", 25 to "25 km", 50 to "50 km", 100 to "100 km", 250 to "250 km").forEach { (r, lbl) ->
                            FilterChip(selected = radiusKm == r, onClick = { radiusKm = r }, label = { Text(lbl) })
                        }
                    }
                }

                if (filteredListings.isEmpty()) {
                    item {
                        EmptyLoftState(
                            icon = Icons.Rounded.Storefront,
                            title = "No Matching Pigeons Found",
                            subtitle = "List a pigeon from your loft with auto-attached 4-generation pedigree, payment, and shipping options.",
                            action = {
                                Button(onClick = { showSellDialog = true }) { Text("List a Pigeon for Sale") }
                            }
                        )
                    }
                } else {
                    items(filteredListings, key = { it.id }) { listing ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { activeListing = listing },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GlassBorderColor)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        RingNumberBadge(ringNumber = listing.ringNumber)
                                        Surface(shape = RoundedCornerShape(8.dp), color = SoftMintContainer) {
                                            Text(
                                                text = if (listing.isSold) "SOLD" else listing.saleType.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ForestGreenPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = String.format(Locale.US, "PHP %,.0f", listing.pricePhp),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                                        color = ForestGreenPrimary
                                    )
                                }
                                Text(listing.birdName.ifBlank { "${listing.color} ${listing.sex.label}" }, style = MaterialTheme.typography.titleMedium, color = DarkForestHeading)
                                Text(
                                    text = listOfNotNull(
                                        listing.strain.takeIf { it.isNotBlank() },
                                        listing.city.takeIf { it.isNotBlank() },
                                        listing.paymentMethodsCsv
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { activeListing = listing }, modifier = Modifier.weight(1f)) {
                                        Text(if (listing.saleType == SaleType.LIVE_AUCTION) "Bid / Details" else "Offer / Message")
                                    }
                                    if (listing.isMyListing) {
                                        OutlinedButton(onClick = { onToggleSold(listing) }) {
                                            Text(if (listing.isSold) "Reopen" else "Mark Sold")
                                        }
                                        IconButton(onClick = { onDeleteListing(listing.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete listing")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val listMsgs = if (tab == 2) requests else messages
                if (listMsgs.isEmpty()) {
                    item {
                        EmptyLoftState(
                            icon = Icons.Rounded.Storefront,
                            title = if (tab == 2) "No Buy Requests or Bids" else "Inbox Is Empty",
                            subtitle = "Offers, bids, and seller inquiries appear here."
                        )
                    }
                } else {
                    items(listMsgs, key = { it.id }) { m ->
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, GlassBorderColor)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(m.listingTitle, style = MaterialTheme.typography.titleSmall, color = DarkForestHeading)
                                    m.offerAmountPhp?.let {
                                        Text(String.format(Locale.US, "PHP %,.0f", it), style = MaterialTheme.typography.labelLarge, color = ForestGreenPrimary)
                                    }
                                }
                                Text("${m.senderName}: ${m.messageText}", style = MaterialTheme.typography.bodyMedium)
                                Text(formatDateTime(m.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSellDialog) {
        MarketplaceSellDialog(
            pigeons = pigeons,
            loftProfile = loftProfile,
            onOpenGpsSettings = onOpenGpsSettings,
            onDismiss = { showSellDialog = false },
            onPublish = {
                onSaveListing(it)
                showSellDialog = false
            }
        )
    }

    activeListing?.let { current ->
        MarketplaceActionDialog(
            listing = current,
            messages = messages.filter { it.listingId == current.id },
            loftProfile = loftProfile,
            onSendOfferOrMessage = onSendMessage,
            onUpdateListingPrice = onSaveListing,
            onDismiss = { activeListing = null }
        )
    }
}
