import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'core/theme/cosmic_theme.dart';
import 'core/services/database_service.dart';
import 'core/providers/app_provider.dart';
import 'features/onboarding/onboarding_screen.dart';
import 'features/dashboard/dashboard_screen.dart';

void main() async {
  // Ensure Flutter engine integrations are initialized
  WidgetsFlutterBinding.ensureInitialized();

  // Set system UI navigation colors to transparent / dark
  SystemChrome.setSystemUIOverlayStyle(const SystemUiOverlayStyle(
    statusBarColor: Colors.transparent,
    statusBarIconBrightness: Brightness.light,
    systemNavigationBarColor: CosmicTheme.spaceBackground,
    systemNavigationBarIconBrightness: Brightness.light,
  ));

  // Pre-load persistent Database Service
  final dbService = await DatabaseService.init();

  runApp(
    ProviderScope(
      overrides: [
        databaseServiceProvider.overrideWithValue(dbService),
      ],
      child: const SmartStudyFlutterApp(),
    ),
  );
}

class SmartStudyFlutterApp extends ConsumerStatefulWidget {
  const SmartStudyFlutterApp({Key? key}) : super(key: key);

  @override
  ConsumerState<SmartStudyFlutterApp> createState() => _SmartStudyFlutterAppState();
}

class _SmartStudyFlutterAppState extends ConsumerState<SmartStudyFlutterApp> {
  bool _showOnboarding = true;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Smart Study Companion',
      theme: CosmicTheme.darkTheme,
      darkTheme: CosmicTheme.darkTheme,
      themeMode: ThemeMode.dark,
      debugShowCheckedModeBanner: false,
      home: _showOnboarding
          ? OnboardingScreen(
              onComplete: () {
                setState(() {
                  _showOnboarding = false;
                });
              },
            )
          : DashboardScreen(
              onResetOnboarding: () {
                setState(() {
                  _showOnboarding = true;
                });
              },
            ),
    );
  }
}
