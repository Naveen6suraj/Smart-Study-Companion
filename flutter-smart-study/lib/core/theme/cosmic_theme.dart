import 'package:flutter/material.dart';

class CosmicTheme {
  static const Color spaceBackground = Color(0xFF0F0E17);
  static const Color darkCardColor = Color(0x1F22283A);
  static const Color neonPurple = Color(0xFFE53935); // We can align nicely
  static const Color accentNeon = Color(0xFF6200EE);
  static const Color textAccent = Color(0xFFFF9E80);
  
  static const Color primaryDark = Color(0xFF1E1B24);
  static const Color primaryPurple = Color(0xFFA78BFA);
  static const Color successGreen = Color(0xFF10B981);
  static const Color warningOrange = Color(0xFFF59E0B);
  static const Color errorRed = Color(0xFFEF4444);

  static ThemeData get darkTheme {
    return ThemeData(
      brightness: Brightness.dark,
      scaffoldBackgroundColor: spaceBackground,
      primaryColor: primaryPurple,
      colorScheme: const ColorScheme.dark(
        primary: primaryPurple,
        secondary: Color(0xFF818CF8),
        background: spaceBackground,
        surface: Color(0xFF1E1E2E),
        onPrimary: Colors.white,
        onSecondary: Colors.white,
        onSurface: Color(0xFFE2E8F0),
        onError: Colors.white,
        error: errorRed,
      ),
      cardTheme: CardTheme(
        color: const Color(0xFF1A1926),
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(16),
          side: const BorderSide(color: Color(0xFF2E2B43), width: 1.5),
        ),
        elevation: 4,
      ),
      elevatedButtonTheme: ElevatedButtonThemeData(
        style: ElevatedButton.styleFrom(
          backgroundColor: primaryPurple,
          foregroundColor: const Color(0xFF0F0E17),
          textStyle: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16),
          padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 16),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
        ),
      ),
      textTheme: const TextTheme(
        displayLarge: TextStyle(fontSize: 32, fontWeight: FontWeight.bold, color: Colors.white, letterSpacing: -0.5),
        titleLarge: TextStyle(fontSize: 22, fontWeight: FontWeight.w600, color: Colors.white),
        bodyLarge: TextStyle(fontSize: 16, color: Color(0xFFCBD5E1), height: 1.5),
        bodyMedium: TextStyle(fontSize: 14, color: Color(0xFF94A3B8)),
      ),
    );
  }
}
