package com.example.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BuyerEntity
import com.example.data.CommissionApprovalHistoryEntity
import com.example.data.CommissionPayoutEntity
import com.example.data.PropertyEntity
import com.example.data.SellerEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionTimelineEntity
import com.example.ui.components.AirPropAmber
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSearchField
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.components.HeaderPillAction
import com.example.ui.components.MainAnalyticsBottomNavBar
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.PartnerSubPageTopBar
import com.example.ui.components.PropertyHeroBanner
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBlueTint
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSuccess
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate

// Screen 13: Transaction Listing
@Composable
fun TransactionListingScreen(
  transactions: List<TransactionEntity>,
  onBackClick: () -> Unit,
  onNewDealClick: () -> Unit,
  onOpenCommissions: (Int) -> Unit,
  onTransactionClick: (Int) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
  onOpenApprovals: ((Int) -> Unit)? = null,
  onOpenPayouts: (() -> Unit)? = null,
) {
  var searchQuery by remember { mutableStateOf("") }
  var stageFilter by remember { mutableStateOf("All Stages") }
  var statusFilter by remember { mutableStateOf("All Statuses") }
  var sortOrder by remember { mutableStateOf("Date: Newest") }
  var quickFilterMode by remember { mutableStateOf("None") }

  val filteredTransactions = remember(transactions, searchQuery, stageFilter, statusFilter, sortOrder, quickFilterMode) {
    val q = searchQuery.trim().lowercase()
    val list = transactions.filter { txn ->
      val matchesQ = q.isEmpty() ||
        txn.propertyTitle.lowercase().contains(q) ||
        txn.propertyLocation.lowercase().contains(q) ||
        txn.buyerName.lowercase().contains(q) ||
        txn.sellerName.lowercase().contains(q) ||
        txn.txnCode.lowercase().contains(q)
      val matchesStage = stageFilter == "All Stages" || txn.dealStage.equals(stageFilter, ignoreCase = true)
      val matchesStatus = statusFilter == "All Statuses" ||
        txn.approvalStatus.equals(statusFilter, ignoreCase = true) ||
        txn.payoutStatus.equals(statusFilter, ignoreCase = true)
      val matchesQuick = when (quickFilterMode) {
        "Approvals" -> txn.approvalStatus.equals("Pending Approval", ignoreCase = true)
        "Payouts" -> !txn.payoutStatus.equals("Paid", ignoreCase = true)
        else -> true
      }
      matchesQ && matchesStage && matchesStatus && matchesQuick
    }
    when (sortOrder) {
      "Date: Oldest" -> list.sortedBy { it.createdAt }
      "Property A–Z" -> list.sortedBy { it.propertyTitle }
      else -> list.sortedByDescending { it.createdAt }
    }
  }

  Scaffold(
    topBar = {
      Surface(color = AirPropSurface, modifier = Modifier.fillMaxWidth()) {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              onClick = onBackClick,
              shape = CircleShape,
              color = AirPropSurface,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.size(40.dp).testTag("txn_list_back"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AirPropNavy, modifier = Modifier.size(18.dp))
              }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = "Transactions",
              style = MaterialTheme.typography.titleLarge,
              color = AirPropNavy,
              modifier = Modifier.weight(1f),
            )
            HeaderPillAction(
              text = "New Deal",
              onClick = onNewDealClick,
              isPrimary = true,
              leadingIcon = {
                Icon(Icons.Outlined.PostAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
              },
              modifier = Modifier.testTag("txn_new_deal_btn"),
            )
          }
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
        }
      }
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.ANALYTICS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AirPropSearchField(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search property, buyer, seller...",
            modifier = Modifier.fillMaxWidth(),
            testTag = "txn_search_input",
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            val defaultTxnId = filteredTransactions.firstOrNull()?.id ?: transactions.firstOrNull()?.id ?: 1
            TransactionQuickShortcut(
              icon = Icons.Outlined.Percent,
              label = "Commissions",
              active = false,
              onClick = { onOpenCommissions(defaultTxnId) },
              modifier = Modifier.weight(1f).testTag("txn_shortcut_commissions"),
            )
            TransactionQuickShortcut(
              icon = Icons.Outlined.FactCheck,
              label = "Approvals",
              active = quickFilterMode == "Approvals",
              onClick = {
                if (onOpenApprovals != null) {
                  onOpenApprovals(defaultTxnId)
                } else {
                  quickFilterMode = if (quickFilterMode == "Approvals") "None" else "Approvals"
                }
              },
              modifier = Modifier.weight(1f).testTag("txn_shortcut_approvals"),
            )
            TransactionQuickShortcut(
              icon = Icons.Outlined.Payments,
              label = "Payouts",
              active = quickFilterMode == "Payouts",
              onClick = {
                if (onOpenPayouts != null) {
                  onOpenPayouts()
                } else {
                  quickFilterMode = if (quickFilterMode == "Payouts") "None" else "Payouts"
                }
              },
              modifier = Modifier.weight(1f).testTag("txn_shortcut_payouts"),
            )
          }

          AirPropCard(contentPadding = PaddingValues(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.FilterList, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Filters & Sort", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
              }
              Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.clickable { sortOrder = sortOrder },
                ) {
                  Icon(Icons.Outlined.Refresh, contentDescription = "Refresh", tint = AirPropBlue, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(3.dp))
                  Text("Refresh", style = MaterialTheme.typography.labelSmall, color = AirPropBlue)
                }
                Text(
                  text = "Reset",
                  style = MaterialTheme.typography.labelSmall,
                  color = AirPropTextSecondary,
                  modifier = Modifier.clickable {
                    searchQuery = ""
                    stageFilter = "All Stages"
                    statusFilter = "All Statuses"
                    sortOrder = "Date: Newest"
                    quickFilterMode = "None"
                  },
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SmallDropdownChip(
                value = stageFilter,
                options = listOf("All Stages", "Negotiation", "Agreement & Token", "Documentation", "Deal Closed", "Deal Cancelled"),
                onSelected = { stageFilter = it },
              )
              SmallDropdownChip(
                value = statusFilter,
                options = listOf("All Statuses", "Pending Approval", "Approved", "Pending Payout", "Processing", "Paid"),
                onSelected = { statusFilter = it },
              )
              SmallDropdownChip(
                value = sortOrder,
                options = listOf("Date: Newest", "Date: Oldest", "Property A–Z"),
                onSelected = { sortOrder = it },
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Showing ${filteredTransactions.size} transactions",
              style = MaterialTheme.typography.bodySmall,
              color = AirPropTextSecondary,
            )
          }

          filteredTransactions.forEach { txn ->
            AirPropCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier
                .clickable { onTransactionClick(txn.id) }
                .testTag("txn_card_${txn.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${txn.txnCode} • ${txn.dateLabel}",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = AirPropBlue,
                )
                Text(
                  text = txn.amountShort,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = AirPropNavy,
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = txn.propertyTitle,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = AirPropNavy,
                  modifier = Modifier.weight(1f).padding(end = 8.dp),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                StatusPill(text = txn.dealStage, styleType = txn.dealStage)
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(txn.propertyLocation, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              Spacer(modifier = Modifier.height(10.dp))

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = AirPropFieldBg,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Buyer", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(txn.buyerName, style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Seller", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(txn.sellerName, style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("Agent: ${txn.assignedEmployee}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                Text("Partner: ${txn.channelPartner}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = AirPropNavy)
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

// Screen 14: Transaction Details
@Composable
fun TransactionDetailsScreen(
  transaction: TransactionEntity?,
  timelines: List<TransactionTimelineEntity>,
  properties: List<PropertyEntity>,
  onBackClick: () -> Unit,
  onStageChanged: (TransactionEntity, String) -> Unit,
  onManageCommission: (Int) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
  onOpenApprovalQueue: (Int) -> Unit = onManageCommission,
) {
  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Transaction Details",
        onBackClick = onBackClick,
        trailingContent = {
          if (transaction != null) {
            StatusPill(text = transaction.dealStage, styleType = transaction.dealStage)
          }
        },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.ANALYTICS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (transaction == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("Transaction not found.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

    val matchedProp = properties.firstOrNull { it.id == transaction.propertyId }
    val firstPhoto = matchedProp?.photoUrisCsv?.split(",")?.firstOrNull { it.isNotBlank() } ?: ""
    val txnEvents = timelines.filter { it.transactionId == transaction.id }.ifEmpty { timelines }

    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AirPropCard(contentPadding = PaddingValues(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = AirPropFieldBg,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.size(68.dp),
              ) {
                PropertyHeroBanner(
                  propertyType = matchedProp?.propertyType ?: "Apartment",
                  photoUri = firstPhoto,
                  modifier = Modifier.fillMaxSize(),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${transaction.txnCode} • ${transaction.dateLabel}",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = AirPropBlue,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = transaction.propertyTitle,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = AirPropNavy,
                )
                Text(
                  text = transaction.propertyLocation,
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropTextSecondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "${transaction.amountFull} (${transaction.amountShort})",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = AirPropNavy,
                )
              }
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Deal Stage Management", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(10.dp))
            AirPropDropdownField(
              value = transaction.dealStage,
              options = listOf("Negotiation", "Agreement & Token", "Documentation", "Deal Closed", "Deal Cancelled"),
              onOptionSelected = { newStage -> onStageChanged(transaction, newStage) },
              label = "Current Deal Stage",
              placeholder = "Documentation",
            )
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Parties & Deal Attribution", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(8.dp))
            KeyValRow("Buyer", "${transaction.buyerName} (${transaction.buyerPhone})")
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Seller", "${transaction.sellerName} (${transaction.sellerPhone})")
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Assigned Employee", "${transaction.assignedEmployee} (Senior RM)")
            HorizontalDivider(color = AirPropBorder)
            KeyValRow(
              "Channel Partner",
              if (transaction.channelPartner == "Direct Deal") "Direct Deal" else "${transaction.channelPartner} (CP-104)",
            )
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Deal Attribution", transaction.dealAttribution, valueColor = AirPropBlue)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Commission Summary", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              StatusPill(text = transaction.approvalStatus, styleType = transaction.approvalStatus)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = AirPropFieldBg,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("Commission Rate", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                  Text(transaction.commissionRate, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("Total Commission", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                  Text(transaction.totalCommission, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
                }
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropPrimaryButton(
                text = "Manage Commission",
                onClick = { onManageCommission(transaction.id) },
                modifier = Modifier.weight(1f),
                testTag = "txn_manage_commission_btn",
              )
              AirPropSecondaryButton(
                text = "Approval Queue",
                onClick = { onOpenApprovalQueue(transaction.id) },
                modifier = Modifier.weight(1f),
                testTag = "txn_approval_queue_btn",
              )
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Transaction Timeline", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))
            txnEvents.forEachIndexed { idx, event ->
              val dotColor = when (event.dotColorType.lowercase()) {
                "green" -> AirPropSuccess
                "amber" -> AirPropAmber
                else -> AirPropBlue
              }
              Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                verticalAlignment = Alignment.Top,
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.width(18.dp).fillMaxHeight(),
                ) {
                  Box(
                    modifier = Modifier
                      .padding(top = 4.dp)
                      .size(9.dp)
                      .clip(CircleShape)
                      .background(dotColor),
                  )
                  if (idx < txnEvents.lastIndex) {
                    Box(
                      modifier = Modifier
                        .width(1.5.dp)
                        .weight(1f)
                        .padding(vertical = 3.dp)
                        .background(AirPropBorder),
                    )
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f).padding(bottom = if (idx < txnEvents.lastIndex) 12.dp else 0.dp)) {
                  Text(event.title, style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  Text(event.subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

// Screen 15: Create Transaction
@Composable
fun CreateTransactionScreen(
  properties: List<PropertyEntity>,
  buyers: List<BuyerEntity>,
  sellers: List<SellerEntity>,
  formState: CreateTransactionFormState,
  onUpdate: ((CreateTransactionFormState) -> CreateTransactionFormState) -> Unit,
  onSaveClick: () -> Unit,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val today = rememberCurrentDate()
  val selectedProp = properties.firstOrNull { it.id == formState.selectedPropertyId } ?: properties.firstOrNull()
  val propertyLabels = properties.map { prop ->
    val cityPart = prop.neighborhood.substringAfterLast(",").trim().ifBlank { prop.neighborhood }
    "${prop.title} ($cityPart)"
  }
  val currentPropLabel = selectedProp?.let { prop ->
    val cityPart = prop.neighborhood.substringAfterLast(",").trim().ifBlank { prop.neighborhood }
    "${prop.title} ($cityPart)"
  } ?: "The Meridian Loft — Unit 14B (Mumbai)"

  val buyerOptions = (buyers.map { it.fullName } + listOf("Ananya Sharma", "Sophia Chen", "Vikram Malhotra", "Rohan Deshmukh")).distinct()
  val sellerOptions = (sellers.map { it.fullName } + listOf("Rajeshwar Kulkarni", "S. Singhania", "Meenakshi Iyer", "Kapoor Ent.")).distinct()

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Create Transaction",
        onBackClick = onBackClick,
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.ANALYTICS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          if (!formState.errorMessage.isNullOrBlank()) {
            ErrorBanner(formState.errorMessage)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            AirPropDropdownField(
              value = currentPropLabel,
              options = propertyLabels.ifEmpty { listOf("The Meridian Loft — Unit 14B (Mumbai)") },
              onOptionSelected = { chosen ->
                val idx = propertyLabels.indexOf(chosen)
                val targetId = properties.getOrNull(idx)?.id
                onUpdate { it.copy(selectedPropertyId = targetId) }
              },
              label = "Select Property",
              placeholder = "Select property",
              required = true,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropDropdownField(
                value = formState.buyerName,
                options = buyerOptions,
                onOptionSelected = { v ->
                  val matchedPhone = buyers.firstOrNull { it.fullName == v }?.phone ?: formState.buyerPhone
                  onUpdate { it.copy(buyerName = v, buyerPhone = matchedPhone) }
                },
                label = "Select Buyer",
                placeholder = "Select Buyer",
                required = true,
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = formState.sellerName,
                options = sellerOptions,
                onOptionSelected = { v ->
                  val matchedPhone = sellers.firstOrNull { it.fullName == v }?.phone ?: formState.sellerPhone
                  onUpdate { it.copy(sellerName = v, sellerPhone = matchedPhone) }
                },
                label = "Select Seller",
                placeholder = "Select Seller",
                required = true,
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropDropdownField(
                value = formState.assignedEmployee,
                options = listOf("Priya Nair", "Rahul Kumar", "Arjun Mehta", "Kavita Rao"),
                onOptionSelected = { v -> onUpdate { it.copy(assignedEmployee = v) } },
                label = "Assigned Employee",
                placeholder = "Priya Nair",
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = formState.channelPartner,
                options = listOf("Apex Realty", "Crestline Partners", "Direct Deal", "Horizon Advisory"),
                onOptionSelected = { v -> onUpdate { it.copy(channelPartner = v) } },
                label = "Channel Partner",
                placeholder = "Apex Realty",
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropTextField(
                value = formState.amountInr,
                onValueChange = { v -> onUpdate { it.copy(amountInr = v) } },
                label = "Amount (₹ INR)",
                placeholder = "3,45,00,000",
                leadingTextPrefix = "₹",
                keyboardType = KeyboardType.Number,
                required = true,
                modifier = Modifier.weight(1f),
              )
              AirPropTextField(
                value = formState.transactionDate.ifBlank { AirPropDateTime.formatDate(today) },
                onValueChange = { v -> onUpdate { it.copy(transactionDate = v) } },
                label = "Transaction Date",
                placeholder = AirPropDateTime.formatDate(today),
                required = true,
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.notes,
              onValueChange = { v -> onUpdate { it.copy(notes = v) } },
              label = "Notes",
              placeholder = "Token agreement signed. Sale deed registration scheduled next week.",
              singleLine = false,
              minLines = 3,
            )
          }

          AirPropPrimaryButton(
            text = "Save Transaction",
            onClick = onSaveClick,
            modifier = Modifier.fillMaxWidth(),
            testTag = "create_transaction_save_btn",
          )

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

// Screen 16: Commission Management
@Composable
fun CommissionManagementScreen(
  transaction: TransactionEntity?,
  onBackClick: () -> Unit,
  onApproveCommission: (TransactionEntity, String) -> Unit,
  onUpdatePayoutStatus: (TransactionEntity, String) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
  onOpenApprovalScreen: ((Int) -> Unit)? = null,
  onOpenPayoutScreen: (() -> Unit)? = null,
) {
  var showApprovalDialog by remember { mutableStateOf(false) }
  var showPayoutDialog by remember { mutableStateOf(false) }
  var rateInput by remember { mutableStateOf("2.0") }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Commission Management",
        onBackClick = onBackClick,
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.ANALYTICS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (transaction == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("Transaction not found.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

    if (showApprovalDialog) {
      AlertDialog(
        onDismissRequest = { showApprovalDialog = false },
        containerColor = AirPropSurface,
        title = {
          Text("Approval Review", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
        },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Confirm agreed brokerage rate (%) for ${transaction.txnCode} (${transaction.amountShort}) to calculate entitlement splits.",
              style = MaterialTheme.typography.bodySmall,
              color = AirPropTextSecondary,
            )
            AirPropTextField(
              value = rateInput,
              onValueChange = { rateInput = it },
              label = "Commission Rate (%)",
              placeholder = "2.0",
              keyboardType = KeyboardType.Decimal,
            )
          }
        },
        confirmButton = {
          TextButton(
            onClick = {
              onApproveCommission(transaction, rateInput)
              showApprovalDialog = false
            },
          ) {
            Text("Approve Commission", color = AirPropBlue, fontWeight = FontWeight.Bold)
          }
        },
        dismissButton = {
          TextButton(onClick = { showApprovalDialog = false }) {
            Text("Cancel", color = AirPropTextSecondary)
          }
        },
      )
    }

    if (showPayoutDialog) {
      AlertDialog(
        onDismissRequest = { showPayoutDialog = false },
        containerColor = AirPropSurface,
        title = {
          Text("Update Payout Status", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
        },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Pending Payout", "Processing", "Paid").forEach { option ->
              val selected = transaction.payoutStatus.equals(option, ignoreCase = true)
              Surface(
                onClick = {
                  onUpdatePayoutStatus(transaction, option)
                  showPayoutDialog = false
                },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) AirPropBlueTint else AirPropFieldBg,
                border = BorderStroke(1.dp, if (selected) AirPropBlue else AirPropBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(option, style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  StatusPill(text = option, styleType = option)
                }
              }
            }
          }
        },
        confirmButton = {},
        dismissButton = {
          TextButton(onClick = { showPayoutDialog = false }) {
            Text("Close", color = AirPropTextSecondary)
          }
        },
      )
    }

    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(transaction.txnCode, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = AirPropBlue)
                Spacer(modifier = Modifier.height(2.dp))
                Text(transaction.propertyTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "Deal Value: ${transaction.amountFull} (${transaction.amountShort})",
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropTextSecondary,
                )
              }
              StatusPill(text = transaction.approvalStatus, styleType = transaction.approvalStatus)
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Commission Terms & Summary", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(8.dp))
            KeyValRow("Commission Rate / %", transaction.commissionRate)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Total Commission", transaction.totalCommission)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Commission Terms", transaction.commissionTerms)
            HorizontalDivider(color = AirPropBorder)
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Approval Status", style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary)
              StatusPill(text = transaction.approvalStatus, styleType = transaction.approvalStatus)
            }
            HorizontalDivider(color = AirPropBorder)
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Payout Status", style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary)
              StatusPill(text = transaction.payoutStatus, styleType = transaction.payoutStatus)
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Entitlement Breakdown", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(10.dp))

            EntitlementRowCard(
              title = "${transaction.assignedEmployee} (Assigned Employee)",
              subtitle = "Employee Share: ${transaction.employeeShareLabel.removePrefix("Employee Share: ")}",
              amount = transaction.employeeAmountLabel,
            )
            Spacer(modifier = Modifier.height(8.dp))
            EntitlementRowCard(
              title = if (transaction.channelPartner == "Direct Deal") "Direct Deal (No External Partner)" else "${transaction.channelPartner} (Channel Partner)",
              subtitle = "Partner Share: ${transaction.partnerShareLabel.removePrefix("Partner Share: ")}",
              amount = transaction.partnerAmountLabel,
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AirPropPrimaryButton(
              text = "Approval Review",
              onClick = {
                if (onOpenApprovalScreen != null) {
                  onOpenApprovalScreen(transaction.id)
                } else {
                  showApprovalDialog = true
                }
              },
              leadingContent = { Icon(Icons.Outlined.FactCheck, contentDescription = null, modifier = Modifier.size(17.dp)) },
              modifier = Modifier.weight(1f),
              testTag = "commission_approval_review_btn",
            )
            OutlinedButton(
              onClick = {
                if (onOpenPayoutScreen != null) {
                  onOpenPayoutScreen()
                } else {
                  showPayoutDialog = true
                }
              },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, AirPropBorder),
              colors = ButtonDefaults.outlinedButtonColors(containerColor = AirPropSurface, contentColor = AirPropNavy),
              modifier = Modifier.weight(1f).height(52.dp).testTag("commission_payout_status_btn"),
            ) {
              Icon(Icons.Outlined.Payments, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(17.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Payout Status", style = MaterialTheme.typography.labelLarge)
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

@Composable
private fun TransactionQuickShortcut(
  icon: ImageVector,
  label: String,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (active) AirPropBlueTint else AirPropSurface,
    border = BorderStroke(1.dp, if (active) AirPropBlue else AirPropBorder),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(icon, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = AirPropNavy,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun EntitlementRowCard(
  title: String,
  subtitle: String,
  amount: String,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = AirPropFieldBg,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      }
      Text(
        text = amount,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
        color = AirPropNavy,
      )
    }
  }
}

// Screen 17: Commission Approval
@Composable
fun CommissionApprovalScreen(
  transaction: TransactionEntity?,
  approvalHistory: List<CommissionApprovalHistoryEntity>,
  remarks: String,
  onRemarksChange: (String) -> Unit,
  onApproveClick: (TransactionEntity, String) -> Unit,
  onRejectClick: (TransactionEntity, String) -> Unit,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val shortStatus = when {
    transaction == null -> "Pending"
    transaction.approvalStatus.equals("Pending Approval", ignoreCase = true) -> "Pending"
    else -> transaction.approvalStatus
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Commission Approval",
        onBackClick = onBackClick,
        trailingContent = {
          StatusPill(text = shortStatus, styleType = shortStatus)
        },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.ANALYTICS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (transaction == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("Commission approval request not found.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

    val historyForTxn = approvalHistory.filter { it.transactionId == transaction.id }.ifEmpty { approvalHistory }
    val entitledEmp = transaction.assignedEmployee.substringBefore(" (").trim()
    val partnerDisplay = if (transaction.channelPartner.equals("Direct Deal", ignoreCase = true)) {
      "Direct Deal"
    } else {
      transaction.channelPartner.substringBefore(" (").trim()
    }

    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text(
              text = "REQ-COM-412 • ${transaction.txnCode}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = AirPropBlue,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = transaction.propertyTitle,
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
              color = AirPropNavy,
            )
            Spacer(modifier = Modifier.height(8.dp))
            KeyValRow("Entitled Employee", entitledEmp)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Channel Partner", partnerDisplay)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Deal Value", transaction.amountFull)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Requested Commission", transaction.totalCommission)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text(
              text = "Approval / Rejection Remarks",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = AirPropNavy,
            )
            Spacer(modifier = Modifier.height(8.dp))
            AirPropTextField(
              value = remarks,
              onValueChange = onRemarksChange,
              label = "",
              placeholder = "Add finance or compliance remarks...",
              singleLine = false,
              minLines = 3,
              testTag = "commission_approval_remarks_input",
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = { onRejectClick(transaction, remarks) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AirPropErrorBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = AirPropErrorBg,
                  contentColor = AirPropError,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(50.dp)
                  .testTag("commission_reject_btn"),
              ) {
                Icon(Icons.Outlined.Close, contentDescription = null, tint = AirPropError, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reject", style = MaterialTheme.typography.labelLarge, color = AirPropError)
              }
              AirPropPrimaryButton(
                text = "Approve",
                onClick = { onApproveClick(transaction, remarks) },
                leadingContent = {
                  Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                },
                modifier = Modifier.weight(1f).height(50.dp),
                testTag = "commission_approve_btn",
              )
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text(
              text = "Approval History",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = AirPropNavy,
            )
            Spacer(modifier = Modifier.height(12.dp))
            historyForTxn.forEachIndexed { idx, item ->
              val dotColor = when (item.dotColorType.lowercase()) {
                "green" -> AirPropSuccess
                "red" -> AirPropError
                "amber" -> AirPropAmber
                else -> AirPropBlue
              }
              Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                verticalAlignment = Alignment.Top,
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.width(18.dp).fillMaxHeight(),
                ) {
                  Box(
                    modifier = Modifier
                      .padding(top = 4.dp)
                      .size(9.dp)
                      .clip(CircleShape)
                      .background(dotColor),
                  )
                  if (idx < historyForTxn.lastIndex) {
                    Box(
                      modifier = Modifier
                        .width(1.5.dp)
                        .weight(1f)
                        .padding(vertical = 3.dp)
                        .background(AirPropBorder),
                    )
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f).padding(bottom = if (idx < historyForTxn.lastIndex) 12.dp else 0.dp)) {
                  Text(item.title, style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

// Screen 18: Commission Payout
@Composable
fun CommissionPayoutScreen(
  payouts: List<CommissionPayoutEntity>,
  onUpdatePayout: (CommissionPayoutEntity, String, String, String) -> Unit,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val today = rememberCurrentDate()
  var statusFilter by remember { mutableStateOf("All Payouts") }
  var editingPayout by remember { mutableStateOf<CommissionPayoutEntity?>(null) }
  var editStatus by remember { mutableStateOf("Paid") }
  var editRef by remember { mutableStateOf("") }
  var editDate by remember { mutableStateOf("") }

  val filteredPayouts = remember(payouts, statusFilter) {
    if (statusFilter == "All Payouts") payouts
    else payouts.filter { it.status.equals(statusFilter, ignoreCase = true) }
  }

  editingPayout?.let { target ->
    AlertDialog(
      onDismissRequest = { editingPayout = null },
      containerColor = AirPropSurface,
      title = {
        Text("Update Payout • ${target.txnCode}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(target.recipientLabel, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
          AirPropDropdownField(
            value = editStatus,
            options = listOf("Pending", "Approved", "Paid"),
            onOptionSelected = { editStatus = it },
            label = "Payout Status",
            placeholder = "Paid",
          )
          AirPropTextField(
            value = editDate.ifBlank { AirPropDateTime.formatDate(today) },
            onValueChange = { editDate = it },
            label = "Payout Date",
            placeholder = AirPropDateTime.formatDate(today),
          )
          AirPropTextField(
            value = editRef,
            onValueChange = { editRef = it },
            label = "Payment Reference (UTR)",
            placeholder = "UTR-HDFC-992014",
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            onUpdatePayout(target, editStatus, editRef, editDate)
            editingPayout = null
          },
        ) {
          Text("Save Payout", color = AirPropBlue, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { editingPayout = null }) {
          Text("Cancel", color = AirPropTextSecondary)
        }
      },
    )
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Commission Payout",
        onBackClick = onBackClick,
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.ANALYTICS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            PayoutSummaryTile(
              label = "Approved",
              value = "[₹ TBD]",
              valueColor = AirPropNavy,
              selected = statusFilter == "Approved",
              onClick = { statusFilter = if (statusFilter == "Approved") "All Payouts" else "Approved" },
              modifier = Modifier.weight(1f).testTag("payout_summary_approved"),
            )
            PayoutSummaryTile(
              label = "Pending",
              value = "[₹ TBD]",
              valueColor = AirPropAmber,
              selected = statusFilter == "Pending",
              onClick = { statusFilter = if (statusFilter == "Pending") "All Payouts" else "Pending" },
              modifier = Modifier.weight(1f).testTag("payout_summary_pending"),
            )
            PayoutSummaryTile(
              label = "Paid",
              value = "[₹ TBD]",
              valueColor = AirPropSuccessText,
              selected = statusFilter == "Paid",
              onClick = { statusFilter = if (statusFilter == "Paid") "All Payouts" else "Paid" },
              modifier = Modifier.weight(1f).testTag("payout_summary_paid"),
            )
          }

          AirPropCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Payout Status",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = AirPropNavy,
              )
              SmallDropdownChip(
                value = statusFilter,
                options = listOf("All Payouts", "Pending", "Approved", "Paid"),
                onSelected = { statusFilter = it },
              )
            }
          }

          filteredPayouts.forEach { payout ->
            AirPropCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier
                .clickable {
                  editStatus = payout.status
                  editDate = if (payout.payoutDate == "Awaiting Approval") AirPropDateTime.formatDate(today) else payout.payoutDate
                  editRef = if (payout.paymentReference == "—") "" else payout.paymentReference
                  editingPayout = payout
                }
                .testTag("payout_card_${payout.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                  Text(
                    text = "${payout.txnCode} • ${payout.propertyShort}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = AirPropBlue,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = payout.recipientLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AirPropNavy,
                  )
                }
                StatusPill(text = payout.status, styleType = payout.status)
              }

              Spacer(modifier = Modifier.height(10.dp))

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = AirPropFieldBg,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  val amountRowLabel = if (payout.status.equals("Paid", ignoreCase = true)) "Paid Commission" else "Pending Payout"
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(amountRowLabel, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Text(payout.amountLabel, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
                  }
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Payout Date", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Text(
                      text = payout.payoutDate,
                      style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (payout.payoutDate == "Awaiting Approval") FontWeight.Medium else FontWeight.SemiBold,
                      ),
                      color = if (payout.payoutDate == "Awaiting Approval") AirPropTextSecondary else AirPropNavy,
                    )
                  }
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Payment Reference", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Text(
                      text = payout.paymentReference,
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                      color = if (payout.paymentReference == "—") AirPropTextSecondary else AirPropNavy,
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

@Composable
private fun PayoutSummaryTile(
  label: String,
  value: String,
  valueColor: Color,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = if (selected) AirPropBlueTint else AirPropSurface,
    border = BorderStroke(1.dp, if (selected) AirPropBlue else AirPropBorder),
    shadowElevation = 1.dp,
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
      Text(label, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
        color = valueColor,
      )
    }
  }
}

