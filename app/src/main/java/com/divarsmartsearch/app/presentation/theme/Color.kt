package com.divarsmartsearch.app.presentation.theme

import androidx.compose.ui.graphics.Color

// Explicit coffee-brown / cream palette, as requested: a rich roasted-
// coffee brown as the primary accent against warm cream/latte neutrals —
// deliberately avoiding the generic purple/blue Material defaults for a
// distinctive, cozy feel.
//
// Variable names are kept as-is (Terracotta*, Sage*, Gold*) since they're
// referenced from Theme.kt/ListingCard.kt/etc. — only the actual hex
// values changed to the new brown/cream direction.

// Light theme
val TerracottaLight = Color(0xFF6F4E37) // roasted-coffee brown
val TerracottaLightContainer = Color(0xFFF0DFC8) // latte cream
val OnTerracottaContainerLight = Color(0xFF2B1B0E)
val SurfaceLight = Color(0xFFFFFBF2) // cream background
val SurfaceVariantLight = Color(0xFFEFE1CC) // warm cream-beige
val OnSurfaceLight = Color(0xFF261C12)
val OnSurfaceVariantLight = Color(0xFF54453A)
val OutlineLight = Color(0xFF8A7863)
val SuccessLight = Color(0xFF3F7D4F)
val ErrorLight = Color(0xFFBA1B1B)
// Muted sage-green secondary accent — pairs with coffee-brown without
// competing with it, used for the bottom-nav selection indicator and
// other secondary emphasis.
val SageLight = Color(0xFF5B6E4F)
val SageContainerLight = Color(0xFFDCE8CC)
val OnSageContainerLight = Color(0xFF19230D)
// Warm caramel/gold tertiary — reserved for positive "likely owner" signals.
val GoldLight = Color(0xFF95661E)
val GoldContainerLight = Color(0xFFFFDDA8)
val OnGoldContainerLight = Color(0xFF2E1D00)

// Dark theme
val TerracottaDark = Color(0xFFE0BD9C) // pale caramel on dark
val TerracottaDarkContainer = Color(0xFF4A2F18)
val OnTerracottaContainerDark = Color(0xFFF0DFC8)
val SurfaceDark = Color(0xFF19140E) // dark espresso
val SurfaceVariantDark = Color(0xFF4A3B2C)
val OnSurfaceDark = Color(0xFFEDE1D3)
val OnSurfaceVariantDark = Color(0xFFD6C4B0)
val OutlineDark = Color(0xFFA08D74)
val SuccessDark = Color(0xFFA5D5AE)
val ErrorDark = Color(0xFFFFB4A9)
val SageDark = Color(0xFFC1D2AF)
val SageContainerDark = Color(0xFF445238)
val OnSageContainerDark = Color(0xFFDCE8CC)
val GoldDark = Color(0xFFEAC27E)
val GoldContainerDark = Color(0xFF6B4E10)
val OnGoldContainerDark = Color(0xFFFFDDA8)

// Shared / neutral accents used for chips, badges, etc.
val AgencyWarningColor = Color(0xFF8A4B2C)
val OwnerBadgeColorLight = Color(0xFF3F7D4F)
val OwnerBadgeColorDark = Color(0xFFA5D5AE)
