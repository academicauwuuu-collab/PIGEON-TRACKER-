package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.export.PdfAndReportHelper
import com.example.data.local.entity.MarketplaceListingEntity
import com.example.data.local.entity.MarketplaceMessageEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.PigeonSex
import com.example.data.local.entity.SaleType
import com.example.data.preferences.LoftProfile
import com.example.ui.theme.AmberWarningBg
import com.example.ui.theme.AmberWarningInk
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.SoftMintContainer
import java.util.Locale

private val PaymentOptions = listOf("GCash", "Maya", "Bank Transfer", "Cash on Pickup")
private val ShippingOptions = listOf("Loft Pickup", "Scheduled Meetup", "Pet Transpo/Bus", "Domestic Air Cargo")

@Composable
fun MarketplaceSellDialog(
    pigeons: List<PigeonEntity>,
    loftProfile: LoftProfile,
    onOpenGpsSettings: () -> Unit,
    onDismiss: () -> Unit,
    onPublish: (MarketplaceListingEntity) -> Unit
) {
    val byRing = remember(pigeons) { pigeons.associateBy { it.ringNumber.trim().uppercase() } }
    var selectedBird by remember { mutableStateOf<PigeonEntity?>(pigeons.firstOrNull()) }
    var ringNumber by remember { mutableStateOf(selectedBird?.ringNumber ?: "") }
    var birdName by remember { mutableStateOf(selectedBird?.name ?: "") }
    var strain by remember { mutableStateOf(selectedBird?.strain ?: "") }
    var color by remember { mutableStateOf(selectedBird?.color ?: "Blue Bar") }
    var sex by remember { mutableStateOf(selectedBird?.sex ?: PigeonSex.UNKNOWN) }
    var achievements by remember { mutableStateOf(selectedBird?.achievements ?: "") }
    var pedigreeSummary by remember {
        mutableStateOf(
            selectedBird?.let {
                PdfAndReportHelper.buildPedigreeLines(it, byRing, 4).joinToString("\n")
            } ?: ""
        )
    }

    var saleType by remember { mutableStateOf(SaleType.FIXED_PRICE) }
    var priceText by remember { mutableStateOf("2500") }
    var negotiable by remember { mutableStateOf(true) }
    var bidIncrementText by remember { mutableStateOf("250") }
    var auctionHoursText by remember { mutableStateOf("48") }
    var selectedPayments by remember { mutableStateOf(setOf("GCash", "Cash on Pickup")) }
    var selectedShippings by remember { mutableStateOf(setOf("Loft Pickup", "Pet Transpo/Bus")) }
    var city by remember { mutableStateOf(loftProfile.cityAddress) }
    var notes by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("List Pigeon on Marketplace", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)

                if (!loftProfile.hasGps) {
                    Surface(shape = RoundedCornerShape(12.dp), color = AmberWarningBg) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Loft GPS coordinates are not set — radius buyers won't see distance.", style = MaterialTheme.typography.bodySmall, color = AmberWarningInk)
                            TextButton(onClick = {
                                onDismiss()
                                onOpenGpsSettings()
                            }) { Text("Set Loft GPS") }
                        }
                    }
                }

                if (pigeons.isNotEmpty()) {
                    Text("Quick-fill from My Pigeons", style = MaterialTheme.typography.labelLarge)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pigeons.forEach { bird ->
                            FilterChip(
                                selected = selectedBird?.id == bird.id,
                                onClick = {
                                    selectedBird = bird
                                    ringNumber = bird.ringNumber
                                    birdName = bird.name
                                    strain = bird.strain
                                    color = bird.color
                                    sex = bird.sex
                                    achievements = bird.achievements
                                    pedigreeSummary = PdfAndReportHelper.buildPedigreeLines(bird, byRing, 4).joinToString("\n")
                                },
                                label = { Text(bird.ringNumber) }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ringNumber, onValueChange = { ringNumber = it.uppercase() }, label = { Text("Ring # *") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = birdName, onValueChange = { birdName = it }, label = { Text("Bird Name") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = strain, onValueChange = { strain = it }, label = { Text("Strain") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = color, onValueChange = { color = it }, label = { Text("Color") }, singleLine = true, modifier = Modifier.weight(1f))
                }

                Text("Sale Mode (PHP)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SaleType.entries.forEach { st ->
                        FilterChip(selected = saleType == st, onClick = { saleType = st }, label = { Text(st.label) })
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text(if (saleType == SaleType.FIXED_PRICE) "Price (PHP)" else "Starting Bid (PHP)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (saleType == SaleType.LIVE_AUCTION) {
                        OutlinedTextField(
                            value = bidIncrementText,
                            onValueChange = { bidIncrementText = it },
                            label = { Text("Increment") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                        OutlinedTextField(
                            value = auctionHoursText,
                            onValueChange = { auctionHoursText = it },
                            label = { Text("Hours") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                }

                if (saleType == SaleType.FIXED_PRICE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Negotiable / Open to Offers", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = negotiable, onCheckedChange = { negotiable = it })
                    }
                }

                Text("Payment Methods", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentOptions.forEach { p ->
                        val active = selectedPayments.contains(p)
                        FilterChip(
                            selected = active,
                            onClick = { selectedPayments = if (active && selectedPayments.size > 1) selectedPayments - p else selectedPayments + p },
                            label = { Text(p) }
                        )
                    }
                }

                Text("Shipping / Pickup Options", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShippingOptions.forEach { s ->
                        val active = selectedShippings.contains(s)
                        FilterChip(
                            selected = active,
                            onClick = { selectedShippings = if (active && selectedShippings.size > 1) selectedShippings - s else selectedShippings + s },
                            label = { Text(s) }
                        )
                    }
                }

                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Pickup / Loft City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = achievements, onValueChange = { achievements = it }, label = { Text("Achievements / Awards") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pedigreeSummary, onValueChange = { pedigreeSummary = it }, label = { Text("4-Gen Pedigree Summary (Auto-attached)") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Seller Notes") }, maxLines = 3, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = ringNumber.isNotBlank(),
                        onClick = {
                            val hrs = auctionHoursText.toLongOrNull() ?: 48L
                            onPublish(
                                MarketplaceListingEntity(
                                    pigeonId = selectedBird?.id,
                                    ringNumber = ringNumber.trim().uppercase(),
                                    birdName = birdName.trim(),
                                    strain = strain.trim(),
                                    color = color.trim().ifBlank { "Blue Bar" },
                                    sex = sex,
                                    photoPath = selectedBird?.photoPath,
                                    pedigreeSummary = pedigreeSummary.trim(),
                                    achievements = achievements.trim(),
                                    saleType = saleType,
                                    pricePhp = priceText.toDoubleOrNull() ?: 0.0,
                                    negotiable = negotiable,
                                    bidIncrementPhp = bidIncrementText.toDoubleOrNull() ?: 250.0,
                                    auctionEndMillis = if (saleType == SaleType.LIVE_AUCTION) {
                                        System.currentTimeMillis() + hrs * 3_600_000L
                                    } else null,
                                    paymentMethodsCsv = selectedPayments.joinToString(", "),
                                    shippingMethodsCsv = selectedShippings.joinToString(", "),
                                    city = city.trim(),
                                    lat = loftProfile.homeLat,
                                    lng = loftProfile.homeLng,
                                    sellerLoft = loftProfile.loftName,
                                    isMyListing = true,
                                    notes = notes.trim()
                                )
                            )
                        }
                    ) { Text("Publish Listing") }
                }
            }
        }
    }
}

@Composable
fun MarketplaceActionDialog(
    listing: MarketplaceListingEntity,
    messages: List<MarketplaceMessageEntity>,
    loftProfile: LoftProfile,
    onSendOfferOrMessage: (MarketplaceMessageEntity) -> Unit,
    onUpdateListingPrice: (MarketplaceListingEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    var offerInput by remember {
        mutableStateOf(
            if (listing.saleType == SaleType.LIVE_AUCTION) {
                (listing.pricePhp + listing.bidIncrementPhp).toInt().toString()
            } else {
                listing.pricePhp.toInt().toString()
            }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("${listing.ringNumber} • ${listing.birdName.ifBlank { listing.color }}", style = MaterialTheme.typography.titleLarge, color = DarkForestHeading)
                Text(
                    text = String.format(Locale.US, "%s • PHP %,.0f • %s", listing.saleType.label, listing.pricePhp, listing.sellerLoft),
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestGreenPrimary
                )
                if (listing.pedigreeSummary.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(12.dp), color = SoftMintContainer.copy(alpha = 0.5f)) {
                        Text(listing.pedigreeSummary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth().padding(10.dp))
                    }
                }
                Text("Payment: ${listing.paymentMethodsCsv}", style = MaterialTheme.typography.bodySmall)
                Text("Shipping: ${listing.shippingMethodsCsv}", style = MaterialTheme.typography.bodySmall)

                OutlinedTextField(
                    value = offerInput,
                    onValueChange = { offerInput = it },
                    label = { Text(if (listing.saleType == SaleType.LIVE_AUCTION) "Bid Amount (PHP)" else "Offer / Buy Price (PHP)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    label = { Text("Message to Seller / Buyer") },
                    placeholder = { Text("Ask about pedigree, shipping, or meetup...") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (messages.isNotEmpty()) {
                    Text("Conversation", style = MaterialTheme.typography.labelLarge)
                    Column(
                        modifier = Modifier.heightIn(max = 120.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        messages.forEach { m ->
                            Surface(shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, GlassBorderColor)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                    Text(m.senderName, style = MaterialTheme.typography.labelSmall, color = ForestGreenPrimary)
                                    Text(m.messageText, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Close") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val offer = offerInput.toDoubleOrNull()
                            val msgText = messageInput.trim().ifBlank {
                                if (listing.saleType == SaleType.LIVE_AUCTION) {
                                    "Placed live bid of PHP ${String.format(Locale.US, "%,.0f", offer ?: listing.pricePhp)}"
                                } else {
                                    "Sent buy request / offer of PHP ${String.format(Locale.US, "%,.0f", offer ?: listing.pricePhp)}"
                                }
                            }
                            onSendOfferOrMessage(
                                MarketplaceMessageEntity(
                                    listingId = listing.id,
                                    listingTitle = "${listing.ringNumber} (${listing.birdName.ifBlank { listing.color }})",
                                    senderName = loftProfile.loftName,
                                    messageText = msgText,
                                    offerAmountPhp = offer
                                )
                            )
                            if (listing.saleType == SaleType.LIVE_AUCTION && offer != null && offer > listing.pricePhp) {
                                onUpdateListingPrice(listing.copy(pricePhp = offer))
                            }
                            onDismiss()
                        }
                    ) {
                        Text(if (listing.saleType == SaleType.LIVE_AUCTION) "Place Bid" else "Send Request")
                    }
                }
            }
        }
    }
}
