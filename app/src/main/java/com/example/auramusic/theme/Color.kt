package com.example.auramusic.theme

import androidx.compose.ui.graphics.Color

// ─── TATAKAE Color System ───────────────────────────────────────
// Inspired by Mikasa Ackerman, Attack on Titan, luxury audio hardware

// Core Backgrounds
val TatakaeBlack       = Color(0xFF050505)  // Ultimate deep black background
val TatakaeSurface     = Color(0xFF101010)  // Elevated surface
val TatakaeCard        = Color(0xFF161616)  // Card backgrounds
val TatakaeCardLight   = Color(0xFF1C1C1C)  // Slightly elevated card variant

// Primary Accent — Mikasa's Crimson Scarf
val CrimsonPrimary     = Color(0xFFA30015)  // Deep blood crimson
val CrimsonSecondary   = Color(0xFFD1112E)  // Bright crimson accent
val CrimsonGlow        = Color(0x33D1112E)  // Subtle red glow (20% alpha)
val CrimsonDim         = Color(0xFF5A0010)  // Muted deep red

// Text Colors
val TextWhite          = Color(0xFFEEEEEE)  // Primary text
val TextGray           = Color(0xFF8A8A8A)  // Secondary text
val TextDim            = Color(0xFF555555)  // Tertiary/disabled text

// Borders & Separators
val BorderSubtle       = Color(0xFF222222)  // Subtle card borders
val BorderActive       = Color(0xFF333333)  // Slightly visible borders
val DividerColor       = Color(0xFF1A1A1A)  // Dividers between items

// Status & Functional Colors
val ActiveGreen        = Color(0xFF2ECC71)  // Active/online indicator
val WarningAmber       = Color(0xFFF39C12)  // Warning states
val ErrorRed           = Color(0xFFE74C3C)  // Error states

// Legacy compatibility aliases (used by existing components)
val DarkBg             = TatakaeBlack
val DarkSurface        = TatakaeSurface
val AuraPink           = CrimsonSecondary   // Remap pink → crimson
val AuraBlue           = CrimsonPrimary     // Remap blue → deep crimson
val AuraPurple         = CrimsonPrimary     // Remap purple → deep crimson
val AuraIndigo         = TatakaeSurface     // Remap indigo → surface

// Glassmorphism replacements (now solid dark)
val GlassBgDark        = Color(0xFF141414)
val GlassBgLight       = Color(0xFFF5F5F5)
val GlassBorderDark    = Color(0xFF2A2A2A)
val GlassBorderLight   = Color(0x3B000000)

// Material mappings
val PrimaryDark        = CrimsonSecondary
val SecondaryDark      = CrimsonPrimary
val TertiaryDark       = TextGray
val PrimaryLight       = CrimsonPrimary
val SecondaryLight     = CrimsonSecondary
val TertiaryLight      = TextGray

// Light mode backgrounds
val LightBg            = Color(0xFFF8F8F8)
val LightSurface       = Color(0xFFFFFFFF)
