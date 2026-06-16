import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:flutter_smart_study/core/services/database_service.dart';
import 'package:flutter_smart_study/core/providers/app_provider.dart';
import 'package:flutter_smart_study/features/onboarding/onboarding_screen.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  group('Smart Study Companion App State & Onboarding Widget Tests', () {
    late DatabaseService dbService;

    setUp(() async {
      SharedPreferences.setMockInitialValues({});
      final prefs = await SharedPreferences.getInstance();
      dbService = DatabaseService(prefs);
    });

    test('Initial State Flow Values & Preferences mapping', () {
      final container = ProviderScope(
        overrides: [
          databaseServiceProvider.overrideWithValue(dbService),
        ],
        child: const SizedBox(),
      );

      final ProviderContainer provContainer = ProviderContainer(
        overrides: [
          databaseServiceProvider.overrideWithValue(dbService),
        ],
      );

      final state = provContainer.read(appViewModelProvider);

      expect(state.apiKey, equals('AI_STUDIO_MOCK_DEV_KEY'));
      expect(state.userStreak, equals(3));
      expect(state.userXp, equals(120));
      expect(state.courses.length, equals(3));
      expect(state.subjects.length, equals(6));
    });

    testWidgets('Renders onboarding and fires clicks', (WidgetTester tester) async {
      await tester.pumpWidget(
        ProviderScope(
          overrides: [
            databaseServiceProvider.overrideWithValue(dbService),
          ],
          child: MaterialApp(
            home: OnboardingScreen(
              onComplete: () {},
            ),
          ),
        ),
      );

      // Verify Welcome Step elements exist
      expect(find.text("LAUNCH ONBOARDING"), findsOneWidget);
      expect(find.text("SMART STUDY COMPANION"), findsOneWidget);

      // Tap launch onboarding
      await tester.tap(find.text("LAUNCH ONBOARDING"));
      await tester.pumpAndSettle();

      // Verify discipline selection list is loaded
      expect(find.text("SELECT YOUR DISCIPLINE"), findsOneWidget);
      expect(find.text("Computer Science & Engineering"), findsOneWidget);
    });
  });
}
