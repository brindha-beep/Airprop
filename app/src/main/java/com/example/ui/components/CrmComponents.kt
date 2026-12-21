package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Photo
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropFieldBg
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
      .background(AirPropFieldBg),
    contentAlignment = Alignment.Center,
  ) {
    Icon(Icons.Outlined.Photo, contentDescription = "No property photo", tint = AirPropTextSecondary)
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
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(AirPropFieldBg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Outlined.Photo, contentDescription = "No property photo", tint = AirPropTextSecondary)
      }
    }
  }
}
