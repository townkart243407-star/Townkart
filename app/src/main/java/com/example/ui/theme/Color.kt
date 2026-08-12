package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Official TownKart Brand Palette
val TownKartGreen = Color(0xFF16B84E)          // Primary Green (#16B84E)
val TownKartGreenDark = Color(0xFF0F8A3A)      // Darker Green for pressed/dark states
val TownKartGreenLight = Color(0xFFE8F8EE)     // Subtle Light Green (#E8F8EE) for selected items, badges, containers
val TownKartGreenContainer = Color(0xFFC8F2D5) // Light Green container accent

val TownKartNavy = Color(0xFF0B2D4D)           // Dark Navy Blue (#0B2D4D) for headings, text, prices
val TownKartNavyDark = Color(0xFF061A2E)       // Deeper Navy
val TownKartNavyLight = Color(0xFF1E3A5F)      // Secondary Navy
val TownKartNavyMuted = Color(0xFF64748B)      // Muted Slate Grey for secondary text

val TownKartWhite = Color(0xFFFFFFFF)          // White (#FFFFFF)
val TownKartBackground = Color(0xFFF8FAFC)     // Off-white clean background (#F8FAFC)
val TownKartSurface = Color(0xFFFFFFFF)        // Clean Card Surface (#FFFFFF)
val TownKartBorder = Color(0xFFE2E8F0)         // Subtle Card Border / Divider (#E2E8F0)

// Semantic Status Colors
val StatusSuccess = Color(0xFF16B84E)          // TownKart Green
val StatusPending = Color(0xFFF59E0B)          // Amber / Pending
val StatusWarning = Color(0xFFF97316)          // Orange / Warning
val StatusError = Color(0xFFEF4444)            // Red / Error
val StatusInfo = Color(0xFF0B2D4D)             // Dark Navy / Info

// Legacy aliases for backward compatibility
val TownKartYellow = StatusPending
val TownKartOrange = StatusWarning
val DarkGreen700 = TownKartGreenDark
val LightBackground = TownKartBackground
val TextPrimary = TownKartNavy
val TextSecondary = TownKartNavyMuted
val DiscountRed = StatusError
val TownKartCardBorder = TownKartBorder


