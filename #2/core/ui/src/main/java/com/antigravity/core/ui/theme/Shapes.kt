package com.antigravity.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Anti-Gravity Shape System.
 * Consistent rounded corners throughout the app.
 */
val AntiGravityShapes = Shapes(
    // Extra small - for chips, tags
    extraSmall = RoundedCornerShape(4.dp),
    
    // Small - for buttons, small cards
    small = RoundedCornerShape(8.dp),
    
    // Medium - for cards, dialogs
    medium = RoundedCornerShape(16.dp),
    
    // Large - for bottom sheets, large cards
    large = RoundedCornerShape(24.dp),
    
    // Extra large - for full screen modals
    extraLarge = RoundedCornerShape(32.dp)
)

/**
 * Custom shape values for specific use cases.
 */
object CustomShapes {
    val VideoCard = RoundedCornerShape(12.dp)
    val VideoThumbnail = RoundedCornerShape(8.dp)
    val BottomSheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val BottomNav = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val SearchBar = RoundedCornerShape(50.dp)
    val Chip = RoundedCornerShape(50.dp)
    val Button = RoundedCornerShape(12.dp)
    val ProgressBar = RoundedCornerShape(4.dp)
    val Avatar = RoundedCornerShape(50.dp)
}
