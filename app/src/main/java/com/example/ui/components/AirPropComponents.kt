package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBlueLight
import com.example.ui.theme.AirPropBlueTint
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropCanvas
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropFieldBorder
import com.example.ui.theme.AirPropMutedButtonBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropRequiredRed
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextBody
import com.example.ui.theme.AirPropTextPlaceholder
import com.example.ui.theme.AirPropTextSecondary

enum class WorkspaceTab(val label: String) {
  DASHBOARD("Dashboard"),
  LEADS("Leads"),
  PROPERTIES("Properties"),
  SITE_VISITS("Site Visits"),
  MORE("More"),
}

@Composable
fun AirPropLogoBox(
  size: Dp = 64.dp,
  cornerRadius: Dp = 16.dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(RoundedCornerShape(cornerRadius))
      .background(AirPropNavy),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(size * 0.52f)) {
      val w = this.size.width
      val h = this.size.height
      val stroke = w * 0.085f

      val housePath = Path().apply {
        moveTo(w * 0.14f, h * 0.48f)
        lineTo(w * 0.50f, h * 0.16f)
        lineTo(w * 0.86f, h * 0.48f)
        moveTo(w * 0.24f, h * 0.42f)
        lineTo(w * 0.24f, h * 0.84f)
        lineTo(w * 0.76f, h * 0.84f)
        lineTo(w * 0.76f, h * 0.42f)
      }
      drawPath(
        path = housePath,
        color = Color.White,
        style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )

      val doorPath = Path().apply {
        moveTo(w * 0.42f, h * 0.84f)
        lineTo(w * 0.42f, h * 0.58f)
        lineTo(w * 0.58f, h * 0.58f)
        lineTo(w * 0.58f, h * 0.84f)
      }
      drawPath(
        path = doorPath,
        color = AirPropBlueLight,
        style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    }
  }
}

@Composable
fun AirPropBackgroundContainer(
  modifier: Modifier = Modifier,
  showBottomSkyline: Boolean = true,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFFF3F8FD), Color(0xFFFFFFFF), Color(0xFFF2F7FC)),
        ),
      ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      // Subtle concentric rings at top right matching AirProp design screens
      val center = Offset(size.width * 0.96f, size.height * 0.03f)
      drawCircle(
        color = Color(0xFFE7F0FA).copy(alpha = 0.75f),
        radius = size.width * 0.36f,
        center = center,
      )
      drawCircle(
        color = Color(0xFFDCE8F6).copy(alpha = 0.65f),
        radius = size.width * 0.47f,
        center = center,
        style = Stroke(width = 2.dp.toPx()),
      )

      if (showBottomSkyline) {
        val baseY = size.height
        val lineColor = Color(0xFFDCE5F0).copy(alpha = 0.65f)
        val fillColor = Color(0xFFE9F0F8).copy(alpha = 0.45f)
        val stroke = 1.2.dp.toPx()

        // Left tower
        val t1Left = size.width * 0.04f
        val t1W = size.width * 0.11f
        val t1H = size.height * 0.13f
        drawRect(fillColor, Offset(t1Left, baseY - t1H), Size(t1W, t1H))
        drawRect(lineColor, Offset(t1Left, baseY - t1H), Size(t1W, t1H), style = Stroke(stroke))
        for (i in 1..3) {
          val wy = baseY - t1H + (t1H * 0.18f * i)
          drawLine(lineColor, Offset(t1Left + t1W * 0.25f, wy), Offset(t1Left + t1W * 0.75f, wy), stroke)
        }

        // Small pitched house left
        val h1Left = size.width * 0.15f
        val h1W = size.width * 0.10f
        val h1H = size.height * 0.075f
        val h1Path = Path().apply {
          moveTo(h1Left, baseY)
          lineTo(h1Left, baseY - h1H * 0.72f)
          lineTo(h1Left + h1W / 2f, baseY - h1H)
          lineTo(h1Left + h1W, baseY - h1H * 0.72f)
          lineTo(h1Left + h1W, baseY)
        }
        drawPath(h1Path, fillColor)
        drawPath(h1Path, lineColor, style = Stroke(stroke))

        // Mid-left midrise
        val m1Left = size.width * 0.27f
        val m1W = size.width * 0.11f
        val m1H = size.height * 0.095f
        drawRect(fillColor, Offset(m1Left, baseY - m1H), Size(m1W, m1H))
        drawRect(lineColor, Offset(m1Left, baseY - m1H), Size(m1W, m1H), style = Stroke(stroke))

        // Right tall tower with pitched roof
        val t2Left = size.width * 0.65f
        val t2W = size.width * 0.115f
        val t2H = size.height * 0.155f
        val t2Path = Path().apply {
          moveTo(t2Left, baseY)
          lineTo(t2Left, baseY - t2H * 0.85f)
          lineTo(t2Left + t2W / 2f, baseY - t2H)
          lineTo(t2Left + t2W, baseY - t2H * 0.85f)
          lineTo(t2Left + t2W, baseY)
        }
        drawPath(t2Path, fillColor)
        drawPath(t2Path, lineColor, style = Stroke(stroke))
        for (i in 1..3) {
          val wy = baseY - t2H * 0.75f + (t2H * 0.14f * i)
          drawLine(lineColor, Offset(t2Left + t2W * 0.25f, wy), Offset(t2Left + t2W * 0.75f, wy), stroke)
        }

        // Far right house & tower
        val h2Left = size.width * 0.78f
        val h2W = size.width * 0.105f
        val h2H = size.height * 0.085f
        val h2Path = Path().apply {
          moveTo(h2Left, baseY)
          lineTo(h2Left, baseY - h2H * 0.68f)
          lineTo(h2Left + h2W / 2f, baseY - h2H)
          lineTo(h2Left + h2W, baseY - h2H * 0.68f)
          lineTo(h2Left + h2W, baseY)
        }
        drawPath(h2Path, fillColor)
        drawPath(h2Path, lineColor, style = Stroke(stroke))

        val t3Left = size.width * 0.89f
        val t3W = size.width * 0.085f
        val t3H = size.height * 0.11f
        drawRect(fillColor, Offset(t3Left, baseY - t3H), Size(t3W, t3H))
        drawRect(lineColor, Offset(t3Left, baseY - t3H), Size(t3W, t3H), style = Stroke(stroke))
      }
    }
    content()
  }
}

@Composable
fun AirPropMiniSkyline(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxWidth().height(34.dp)) {
    val lineColor = Color(0xFFE2E8F0)
    val stroke = 1.dp.toPx()
    val baseY = size.height
    drawLine(lineColor, Offset(size.width * 0.12f, baseY), Offset(size.width * 0.88f, baseY), stroke)

    val blocks = listOf(
      Triple(0.18f, 0.055f, 0.65f),
      Triple(0.24f, 0.065f, 0.92f),
      Triple(0.31f, 0.05f, 0.55f),
      Triple(0.64f, 0.05f, 0.58f),
      Triple(0.70f, 0.065f, 0.92f),
      Triple(0.77f, 0.055f, 0.65f),
    )
    blocks.forEach { (xFrac, wFrac, hFrac) ->
      val left = size.width * xFrac
      val width = size.width * wFrac
      val height = size.height * hFrac
      drawRoundRect(
        color = lineColor,
        topLeft = Offset(left, baseY - height),
        size = Size(width, height),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
        style = Stroke(stroke),
      )
    }
  }
}

@Composable
fun AirPropAuthHeader(
  onBackClick: () -> Unit,
  badgeText: String? = null,
  progressFraction: Float? = null,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .padding(horizontal = 20.dp, vertical = 10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Surface(
        onClick = onBackClick,
        shape = CircleShape,
        color = AirPropSurface,
        border = BorderStroke(1.dp, AirPropBorder),
        modifier = Modifier.size(48.dp).testTag("auth_back_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Navigate back",
            tint = AirPropNavy,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        AirPropLogoBox(size = 34.dp, cornerRadius = 9.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "AirProp",
          style = MaterialTheme.typography.titleLarge,
          color = AirPropNavy,
        )
      }

      if (badgeText != null) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = AirPropSurface,
          border = BorderStroke(1.dp, AirPropBorder),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = AirPropTextSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      } else {
        Spacer(modifier = Modifier.size(48.dp))
      }
    }

    if (progressFraction != null) {
      Spacer(modifier = Modifier.height(14.dp))
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(AirPropBorder),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
            .height(4.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(AirPropBlue),
        )
      }
    }
  }
}

@Composable
fun AirPropWorkspaceTopBar(
  title: String,
  onBackClick: () -> Unit,
  notificationCount: Int = 0,
  onNotificationsClick: (() -> Unit)? = null,
  onAvatarClick: () -> Unit = {},
) {
  Surface(
    color = AirPropSurface,
    shadowElevation = 0.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBackClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("workspace_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = AirPropNavy,
          )
        }

        AirPropLogoBox(size = 32.dp, cornerRadius = 8.dp)
        Spacer(modifier = Modifier.width(10.dp))

        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = AirPropNavy,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )

        if (onNotificationsClick != null) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .clickable(onClick = onNotificationsClick)
              .testTag("notifications_button"),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              shape = CircleShape,
              color = AirPropSurface,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.size(36.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.NotificationsNone,
                  contentDescription = "Notifications",
                  tint = AirPropNavy,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
            if (notificationCount > 0) {
              Box(
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(top = 4.dp, end = 4.dp)
                  .size(18.dp)
                  .clip(CircleShape)
                  .background(AirPropRequiredRed),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = notificationCount.toString(),
                  color = Color.White,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.width(4.dp))
        Surface(
          onClick = onAvatarClick,
          shape = CircleShape,
          color = AirPropNavy,
          border = BorderStroke(1.5.dp, AirPropBorder),
          modifier = Modifier.size(38.dp).testTag("header_avatar_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = "AM",
              color = Color.White,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
      HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
    }
  }
}

@Composable
fun AirPropBottomNavBar(
  currentTab: WorkspaceTab,
  onSelectTab: (WorkspaceTab) -> Unit,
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
        WorkspaceTab.entries.forEach { tab ->
          val selected = tab == currentTab
          val icon = when (tab) {
            WorkspaceTab.DASHBOARD -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
            WorkspaceTab.LEADS -> if (selected) Icons.Filled.PersonSearch else Icons.Outlined.PersonSearch
            WorkspaceTab.PROPERTIES -> if (selected) Icons.Filled.Apartment else Icons.Outlined.Apartment
            WorkspaceTab.SITE_VISITS -> if (selected) Icons.Filled.CalendarToday else Icons.Outlined.CalendarToday
            WorkspaceTab.MORE -> if (selected) Icons.Filled.MoreHoriz else Icons.Outlined.MoreHoriz
          }
          val tint = if (selected) AirPropNavy else AirPropTextSecondary

          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .clickable { onSelectTab(tab) }
              .minimumInteractiveComponentSize()
              .padding(vertical = 4.dp)
              .testTag("bottom_nav_${tab.name.lowercase()}"),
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
fun AirPropCard(
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(18.dp),
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = AirPropSurface,
    border = BorderStroke(1.dp, AirPropBorder),
    shadowElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

@Composable
fun AirPropCardHeader(
  icon: ImageVector,
  title: String,
  trailingContent: (@Composable () -> Unit)? = null,
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = AirPropBlue,
          modifier = Modifier.size(19.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
          color = AirPropNavy,
        )
      }
      if (trailingContent != null) {
        trailingContent()
      }
    }
    Spacer(modifier = Modifier.height(12.dp))
    HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
    Spacer(modifier = Modifier.height(14.dp))
  }
}

@Composable
fun AirPropFieldLabel(
  label: String,
  required: Boolean = false,
  trailingLabel: String? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = buildAnnotatedString {
        append(label)
        if (required) {
          append(" ")
          withStyle(SpanStyle(color = AirPropRequiredRed, fontWeight = FontWeight.Bold)) {
            append("*")
          }
        }
      },
      style = MaterialTheme.typography.labelMedium,
      color = AirPropNavy,
    )
    if (trailingLabel != null) {
      Text(
        text = trailingLabel,
        style = MaterialTheme.typography.bodySmall,
        color = AirPropTextSecondary,
      )
    }
  }
}

@Composable
fun AirPropTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  modifier: Modifier = Modifier,
  required: Boolean = false,
  leadingIcon: ImageVector? = null,
  leadingTextPrefix: String? = null,
  isPassword: Boolean = false,
  errorMessage: String? = null,
  readOnly: Boolean = false,
  singleLine: Boolean = true,
  minLines: Int = 1,
  keyboardType: KeyboardType = KeyboardType.Text,
  testTag: String = "",
) {
  var passwordVisible by remember { mutableStateOf(false) }
  val isError = !errorMessage.isNullOrBlank()

  Column(modifier = modifier.fillMaxWidth()) {
    if (label.isNotEmpty()) {
      AirPropFieldLabel(label = label, required = required)
      Spacer(modifier = Modifier.height(6.dp))
    }

    val borderColor = if (isError) AirPropError else AirPropFieldBorder
    val bgColor = if (readOnly) AirPropFieldBg else AirPropSurface

    Surface(
      shape = RoundedCornerShape(10.dp),
      color = bgColor,
      border = BorderStroke(1.2.dp, borderColor),
      modifier = Modifier
        .fillMaxWidth()
        .then(if (singleLine) Modifier.height(50.dp) else Modifier),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = if (singleLine) 0.dp else 12.dp),
        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
      ) {
        if (leadingTextPrefix != null) {
          Text(
            text = leadingTextPrefix,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = AirPropTextBody,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Box(
            modifier = Modifier
              .width(1.dp)
              .height(24.dp)
              .background(AirPropBorder),
          )
          Spacer(modifier = Modifier.width(12.dp))
        } else if (leadingIcon != null) {
          Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = AirPropTextSecondary,
            modifier = Modifier
              .padding(top = if (singleLine) 0.dp else 2.dp)
              .size(19.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
        }

        Box(modifier = Modifier.weight(1f)) {
          if (value.isEmpty()) {
            Text(
              text = placeholder,
              style = MaterialTheme.typography.bodyLarge,
              color = AirPropTextPlaceholder,
            )
          }
          BasicTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            singleLine = singleLine,
            minLines = minLines,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = AirPropTextBody),
            keyboardOptions = KeyboardOptions(
              keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
            ),
            visualTransformation = if (isPassword && !passwordVisible) {
              PasswordVisualTransformation()
            } else {
              VisualTransformation.None
            },
            modifier = Modifier
              .fillMaxWidth()
              .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
          )
        }

                       if (isPassword) {
          IconButton(
            onClick = { passwordVisible = !passwordVisible },
            modifier = Modifier
              .size(36.dp)
              .testTag("${testTag}_visibility"),
          ) {
            Icon(
              imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
              contentDescription = if (passwordVisible) "Hide password" else "Show password",
              tint = AirPropTextSecondary,
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }
    }

    if (isError) {
      Spacer(modifier = Modifier.height(5.dp))
      Text(
        text = errorMessage ?: "",
        style = MaterialTheme.typography.bodySmall,
        color = AirPropError,
      )
    }
  }
}

@Composable
fun AirPropDropdownField(
  value: String,
  options: List<String>,
  onOptionSelected: (String) -> Unit,
  label: String,
  placeholder: String,
  modifier: Modifier = Modifier,
  required: Boolean = false,
  leadingIcon: ImageVector? = null,
  errorMessage: String? = null,
  testTag: String = "",
) {
  var expanded by remember { mutableStateOf(false) }
  val isError = !errorMessage.isNullOrBlank()

  Column(modifier = modifier.fillMaxWidth()) {
    AirPropFieldLabel(label = label, required = required)
    Spacer(modifier = Modifier.height(6.dp))

    Box(modifier = Modifier.fillMaxWidth()) {
      Surface(
        onClick = { expanded = true },
        shape = RoundedCornerShape(10.dp),
        color = AirPropSurface,
        border = BorderStroke(1.2.dp, if (isError) AirPropError else AirPropFieldBorder),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
      ) {
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (leadingIcon != null) {
            Icon(
              imageVector = leadingIcon,
              contentDescription = null,
              tint = AirPropTextSecondary,
              modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
          }
          Text(
            text = value.ifEmpty { placeholder },
            style = MaterialTheme.typography.bodyLarge,
            color = if (value.isEmpty()) AirPropTextPlaceholder else AirPropTextBody,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = "Select option",
            tint = AirPropTextSecondary,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        modifier = Modifier.background(AirPropSurface),
      ) {
        options.forEach { option ->
          DropdownMenuItem(
            text = {
              Text(
                text = option,
                style = MaterialTheme.typography.bodyLarge,
                color = if (option == value) AirPropBlue else AirPropTextBody,
              )
            },
            onClick = {
              onOptionSelected(option)
              expanded = false
            },
          )
        }
      }
    }

    if (isError) {
      Spacer(modifier = Modifier.height(5.dp))
      Text(
        text = errorMessage ?: "",
        style = MaterialTheme.typography.bodySmall,
        color = AirPropError,
      )
    }
  }
}

@Composable
fun AirPropRadioCard(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "",
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = AirPropSurface,
    border = BorderStroke(1.2.dp, if (selected) AirPropBlue else AirPropFieldBorder),
    modifier = modifier
      .height(50.dp)
      .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(20.dp)
          .clip(CircleShape)
          .background(if (selected) AirPropBlue else Color.Transparent)
          .border(
            width = if (selected) 0.dp else 1.5.dp,
            color = if (selected) AirPropBlue else AirPropTextSecondary,
            shape = CircleShape,
          ),
        contentAlignment = Alignment.Center,
      ) {
        if (selected) {
          Box(
            modifier = Modifier
              .size(7.dp)
              .clip(CircleShape)
              .background(Color.White),
          )
        }
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge.copy(
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        ),
        color = AirPropNavy,
      )
    }
  }
}

@Composable
fun AirPropStepperCard(
  currentStepIndex: Int,
  steps: List<String>,
  onStepSelected: (Int) -> Unit,
) {
  val total = steps.size
  val currentNumber = currentStepIndex + 1
  val currentTitle = steps.getOrElse(currentStepIndex) { "" }

  AirPropCard(contentPadding = PaddingValues(16.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Step $currentNumber of $total",
        style = MaterialTheme.typography.labelMedium,
        color = AirPropBlue,
      )
      Text(
        text = currentTitle,
        style = MaterialTheme.typography.bodyMedium,
        color = AirPropTextSecondary,
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(5.dp)
        .clip(RoundedCornerShape(999.dp))
        .background(AirPropBorder),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth((currentNumber.toFloat() / total.toFloat()).coerceIn(0f, 1f))
          .height(5.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(AirPropBlue),
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      steps.forEachIndexed { idx, label ->
        val active = idx == currentStepIndex
        Surface(
          onClick = { onStepSelected(idx) },
          shape = RoundedCornerShape(10.dp),
          color = if (active) AirPropNavy else AirPropSurface,
          border = if (active) null else BorderStroke(1.dp, AirPropBorder),
          modifier = Modifier.height(38.dp).testTag("step_pill_${idx + 1}"),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp),
          ) {
            Text(
              text = "${idx + 1}. $label",
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
              ),
              color = if (active) Color.White else AirPropTextSecondary,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
fun AirPropPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  isMuted: Boolean = false,
  containerColor: Color = if (isMuted) AirPropMutedButtonBg else AirPropBlue,
  contentColor: Color = if (isMuted) AirPropNavy else Color.White,
  leadingContent: (@Composable () -> Unit)? = null,
  trailingContent: (@Composable () -> Unit)? = null,
  testTag: String = "",
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(12.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = containerColor,
      contentColor = contentColor,
      disabledContainerColor = AirPropMutedButtonBg,
      disabledContentColor = AirPropNavy.copy(alpha = 0.6f),
    ),
    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    modifier = modifier
      .height(52.dp)
      .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
  ) {
    if (leadingContent != null) {
      leadingContent()
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
    )
    if (trailingContent != null) {
      Spacer(modifier = Modifier.width(8.dp))
      trailingContent()
    }
  }
}

@Composable
fun AirPropSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "",
) {
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, AirPropBorder),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = AirPropSurface,
      contentColor = AirPropNavy,
    ),
    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    modifier = modifier
      .height(52.dp)
      .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
    )
  }
}
