package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropFieldBorder
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextBody
import com.example.ui.theme.AirPropTextPlaceholder
import com.example.ui.theme.AirPropTextSecondary

enum class ClientNavTab(val label: String) {
  DASHBOARD("Dashboard"),
  PARTNERS("Partners"),
  BUYERS("Buyers"),
  SELLERS("Sellers"),
}

@Composable
fun ClientBottomNavBar(
  currentTab: ClientNavTab,
  onSelectTab: (ClientNavTab) -> Unit,
) {
  Surface(
    color = AirPropSurface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.navigationBarsPadding()) {
      HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ClientNavTab.entries.forEach { tab ->
          val selected = tab == currentTab
          val icon = when (tab) {
            ClientNavTab.DASHBOARD -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
            ClientNavTab.PARTNERS -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
            ClientNavTab.BUYERS -> if (selected) Icons.Filled.People else Icons.Outlined.People
            ClientNavTab.SELLERS -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
          }
          val tint = if (selected) AirPropNavy else AirPropTextSecondary

          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .clickable { onSelectTab(tab) }
              .minimumInteractiveComponentSize()
              .padding(vertical = 4.dp)
              .testTag("client_nav_${tab.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = tab.label,
              tint = tint,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp,
              ),
              color = tint,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
fun AirPropSearchField(
  query: String,
  onQueryChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  testTag: String = "",
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = AirPropSurface,
    border = BorderStroke(1.dp, AirPropFieldBorder),
    modifier = modifier
      .fillMaxWidth()
      .height(48.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Outlined.Search,
        contentDescription = null,
        tint = AirPropTextSecondary,
        modifier = Modifier.size(19.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Box(modifier = Modifier.weight(1f)) {
        if (query.isEmpty()) {
          Text(
            text = placeholder,
            style = MaterialTheme.typography.bodyLarge,
            color = AirPropTextPlaceholder,
          )
        }
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = AirPropTextBody),
          modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        )
      }
    }
  }
}

@Composable
fun PropertyIllustrationThumbnail(
  isVilla: Boolean = false,
  size: Dp = 58.dp,
) {
  Box(
    modifier = Modifier
      .size(size)
      .clip(RoundedCornerShape(10.dp))
      .background(
        Brush.verticalGradient(
          colors = if (isVilla) {
            listOf(Color(0xFF7DD3FC), Color(0xFFFEF3C7))
          } else {
            listOf(Color(0xFF1E3A5F), Color(0xFF3B82F6))
          },
        ),
      ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = this.size.width
      val h = this.size.height
      if (isVilla) {
        drawRect(Color(0xFF15803D), Offset(0f, h * 0.72f), Size(w, h * 0.28f))
        drawRect(Color(0xFFF8FAFC), Offset(w * 0.16f, h * 0.36f), Size(w * 0.68f, h * 0.40f))
        drawRect(Color(0xFF92400E), Offset(w * 0.12f, h * 0.30f), Size(w * 0.76f, h * 0.08f))
        drawRect(Color(0xFF1E3A5F), Offset(w * 0.26f, h * 0.45f), Size(w * 0.18f, h * 0.18f))
        drawRect(Color(0xFF1E3A5F), Offset(w * 0.56f, h * 0.45f), Size(w * 0.18f, h * 0.18f))
      } else {
        drawRect(Color(0xFF0F172A), Offset(w * 0.22f, h * 0.16f), Size(w * 0.56f, h * 0.84f))
        for (row in 0..3) {
          for (col in 0..2) {
            drawRect(
              color = Color(0xFFFDE68A),
              topLeft = Offset(w * (0.28f + col * 0.16f), h * (0.24f + row * 0.16f)),
              size = Size(w * 0.10f, h * 0.09f),
            )
          }
        }
        drawRect(Color(0xFF0B7B5C), Offset(0f, h * 0.86f), Size(w, h * 0.14f))
      }
    }
  }
}

@Composable
fun HeaderAvatarBadge(
  initials: String = "AM",
  onClick: () -> Unit = {},
) {
  Surface(
    onClick = onClick,
    shape = androidx.compose.foundation.shape.CircleShape,
    color = AirPropNavy,
    border = BorderStroke(1.5.dp, AirPropBorder),
    modifier = Modifier.size(38.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = initials,
        color = Color.White,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun HeaderPillAction(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isPrimary: Boolean = false,
  leadingIcon: (@Composable () -> Unit)? = null,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = if (isPrimary) AirPropBlue else AirPropSurface,
    border = if (isPrimary) null else BorderStroke(1.dp, AirPropBorder),
    modifier = modifier.height(38.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (leadingIcon != null) {
        leadingIcon()
        Spacer(modifier = Modifier.width(5.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = if (isPrimary) Color.White else AirPropNavy,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun PropertyHeroBanner(
  propertyType: String,
  photoUri: String = "",
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp)),
  ) {
    if (photoUri.isNotBlank()) {
      coil.compose.AsyncImage(
        model = photoUri,
        contentDescription = "$propertyType property photo",
        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      val typeLower = propertyType.lowercase()
      val skyColors = when {
        typeLower.contains("villa") -> listOf(Color(0xFF93C5FD), Color(0xFFDBEAFE), Color(0xFFFEF3C7))
        typeLower.contains("penthouse") -> listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFBAE6FD))
        typeLower.contains("commercial") -> listOf(Color(0xFF334155), Color(0xFF64748B), Color(0xFFCBD5E1))
        else -> listOf(Color(0xFF1E3A5F), Color(0xFF3B82F6), Color(0xFFFDE68A))
      }
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Brush.verticalGradient(colors = skyColors)),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          when {
            typeLower.contains("villa") -> {
              // Lush garden + 2-story modern villa
              drawRect(Color(0xFF166534), Offset(0f, h * 0.72f), Size(w, h * 0.28f))
              drawRect(Color(0xFF15803D), Offset(w * 0.04f, h * 0.66f), Size(w * 0.24f, h * 0.14f))
              drawRect(Color(0xFFF8FAFC), Offset(w * 0.22f, h * 0.30f), Size(w * 0.56f, h * 0.45f))
              drawRect(Color(0xFF78350F), Offset(w * 0.18f, h * 0.25f), Size(w * 0.64f, h * 0.06f))
              drawRect(Color(0xFF78350F), Offset(w * 0.20f, h * 0.47f), Size(w * 0.60f, h * 0.04f))
              drawRect(Color(0xFF1E293B), Offset(w * 0.28f, h * 0.34f), Size(w * 0.16f, h * 0.11f))
              drawRect(Color(0xFFFDE68A), Offset(w * 0.52f, h * 0.34f), Size(w * 0.18f, h * 0.11f))
              drawRect(Color(0xFFFDE68A), Offset(w * 0.28f, h * 0.54f), Size(w * 0.20f, h * 0.18f))
              drawRect(Color(0xFF1E293B), Offset(w * 0.54f, h * 0.54f), Size(w * 0.16f, h * 0.18f))
            }
            typeLower.contains("penthouse") -> {
              // Sea-view terrace overlooking coastline
              drawRect(Color(0xFF0369A1), Offset(0f, h * 0.58f), Size(w, h * 0.22f))
              drawRect(Color(0xFF94A3B8), Offset(0f, h * 0.76f), Size(w, h * 0.24f))
              drawRect(Color(0xFF0F172A), Offset(w * 0.66f, h * 0.12f), Size(w * 0.30f, h * 0.76f))
              for (r in 0..4) {
                drawRect(
                  Color(0xFFBAE6FD),
                  Offset(w * 0.70f, h * (0.18f + r * 0.12f)),
                  Size(w * 0.22f, h * 0.07f),
                )
              }
              drawRect(Color(0xFF334155), Offset(0f, h * 0.74f), Size(w * 0.72f, h * 0.04f))
            }
            typeLower.contains("commercial") -> {
              // Glass corporate tower facade
              drawRect(Color(0xFF1E293B), Offset(w * 0.16f, h * 0.08f), Size(w * 0.68f, h * 0.84f))
              for (r in 0..5) {
                for (c in 0..4) {
                  drawRect(
                    Color(if ((r + c) % 2 == 0) 0xFF93C5FD else 0xFF60A5FA),
                    Offset(w * (0.20f + c * 0.125f), h * (0.14f + r * 0.12f)),
                    Size(w * 0.095f, h * 0.085f),
                  )
                }
              }
              drawRect(Color(0xFF0F172A), Offset(0f, h * 0.86f), Size(w, h * 0.14f))
            }
            else -> {
              // Warm twilight residential high-rise with illuminated balconies
              drawRect(Color(0xFF0F172A), Offset(w * 0.26f, h * 0.12f), Size(w * 0.48f, h * 0.80f))
              for (r in 0..4) {
                for (c in 0..2) {
                  drawRect(
                    Color(if ((r + c) % 3 == 0) 0xFFFDE68A else 0xFFF59E0B),
                    Offset(w * (0.31f + c * 0.135f), h * (0.18f + r * 0.135f)),
                    Size(w * 0.10f, h * 0.08f),
                  )
                }
              }
              drawRect(Color(0xFF14532D), Offset(0f, h * 0.78f), Size(w, h * 0.22f))
              drawCircle(Color(0xFF166534), radius = h * 0.16f, center = Offset(w * 0.14f, h * 0.76f))
              drawCircle(Color(0xFF166534), radius = h * 0.15f, center = Offset(w * 0.86f, h * 0.77f))
            }
          }
        }
      }
    }
  }
}
