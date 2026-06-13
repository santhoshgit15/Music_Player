package com.example.auramusic.theme

import androidx.compose.ui.graphics.Color

// ─── WAVE Color System ──────────────────────────────────────────
// Inspired by Braun, Teenage Engineering, Sony Walkman premium hardware
// Philosophy: Calm, tactile, expensive, intentional.

// ── Backgrounds ─────────────────────────────────────────────────
val WaveBackground     = Color(0xFFF6F4F1)  // Warm off-white background
val WaveSurface        = Color(0xFFFFFFFF)  // Pure white surface
val WaveSecondSurface  = Color(0xFFF1EEEA)  // Light cream — secondary surface
val WaveCard           = Color(0xFFF1EEEA)  // Card backgrounds

// ── Borders & Dividers ───────────────────────────────────────────
val WaveBorder         = Color(0xFFE8E5E1)  // Subtle warm border
val WaveDivider        = Color(0xFFECE9E5)  // Section dividers

// ── Text ─────────────────────────────────────────────────────────
val WaveTextPrimary    = Color(0xFF121212)  // Near-black primary text
val WaveTextSecondary  = Color(0xFF777777)  // Mid-grey secondary text
val WaveTextDisabled   = Color(0xFFAAAAAA)  // Disabled / label text

// ── Accent — single accent only ──────────────────────────────────
val WaveAccent         = Color(0xFF8B0000)  // Deep crimson — for active states, playhead, knob indicator

// ── Knob palette ─────────────────────────────────────────────────
val KnobSurface        = Color(0xFFFFFFFF)  // Knob body center
val KnobEdge           = Color(0xFFD4D0CB)  // Knob body edge (gives physical depth)
val KnobBezel          = Color(0xFFE8E5E1)  // Outer bezel ring
val KnobTickInactive   = Color(0xFFD4D0CB)  // Inactive tick LED
val KnobTickActive     = Color(0xFF8B0000)  // Active tick LED

// ─── Legacy aliases (kept so existing component imports compile) ──
// All dark tokens now map to WAVE equivalents
val TatakaeBlack       = WaveBackground
val TatakaeSurface     = WaveSurface
val TatakaeCard        = WaveCard
val TatakaeCardLight   = WaveSecondSurface
val CrimsonPrimary     = WaveAccent
val CrimsonSecondary   = WaveAccent
val CrimsonGlow        = Color(0x00000000)
val CrimsonDim         = WaveAccent.copy(alpha = 0.6f)
val TextWhite          = WaveTextPrimary
val TextGray           = WaveTextSecondary
val TextDim            = WaveTextDisabled
val BorderSubtle       = WaveBorder
val BorderActive       = WaveBorder
val DividerColor       = WaveDivider
val ActiveGreen        = Color(0xFF2ECC71)
val WarningAmber       = Color(0xFFF39C12)
val ErrorRed           = Color(0xFFE74C3C)
val DarkBg             = WaveBackground
val DarkSurface        = WaveSurface
val AuraPink           = WaveAccent
val AuraBlue           = WaveAccent
val AuraPurple         = WaveAccent
val AuraIndigo         = WaveSurface
val GlassBgDark        = WaveCard
val GlassBgLight       = WaveSurface
val GlassBorderDark    = WaveBorder
val GlassBorderLight   = WaveBorder
val PrimaryDark        = WaveAccent
val SecondaryDark      = WaveAccent
val TertiaryDark       = WaveTextSecondary
val PrimaryLight       = WaveAccent
val SecondaryLight     = WaveAccent
val TertiaryLight      = WaveTextSecondary
val LightBg            = WaveBackground
val LightSurface       = WaveSurface
