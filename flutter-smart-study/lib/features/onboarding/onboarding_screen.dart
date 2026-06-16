import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class OnboardingScreen extends ConsumerWidget {
  final VoidCallback onComplete;

  const OnboardingScreen({Key? key, required this.onComplete}) : super(key: key);

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final appState = ref.watch(appViewModelProvider);
    final viewModel = ref.read(appViewModelProvider.notifier);

    return Scaffold(
      body: Container(
        decoration: const BoxDecoration(
          gradient: LinearGradient(
            colors: [CosmicTheme.spaceBackground, Color(0xFF1E1E2E)],
            begin: Alignment.topCenter,
            end: Alignment.bottomCenter,
          ),
        ),
        child: SafeArea(
          child: Padding(
            padding: const EdgeInsets.all(24.0),
            child: AnimatedSwitcher(
              duration: const Duration(milliseconds: 300),
              child: _buildStepContent(ref, appState, viewModel),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildStepContent(WidgetRef ref, AppState state, AppViewModel viewModel) {
    if (state.onboardingStep == 1) {
      return _buildWelcomeStep(state, viewModel);
    } else if (state.onboardingStep == 2) {
      return _buildDisciplineStep(state, viewModel);
    } else {
      return _buildSettingsPromptStep(state, viewModel);
    }
  }

  Widget _buildWelcomeStep(AppState state, AppViewModel viewModel) {
    return Column(
      key: const ValueKey(1),
      mainAxisAlignment: MainAxisAlignment.center,
      crossAxisAlignment: CrossAxisAlignment.center,
      children: [
        const Icon(Icons.auto_awesome, size: 84, color: CosmicTheme.primaryPurple),
        const SizedBox(height: 24),
        const Text(
          "SMART STUDY COMPANION",
          style: TextStyle(
            fontSize: 28,
            fontWeight: FontWeight.bold,
            letterSpacing: 2,
            color: Colors.white,
          ),
          textAlign: TextAlign.center,
        ),
        const SizedBox(height: 12),
        const Text(
          "Your expert AI academic accelerator. Synthesize deep notes, generate interactive diagnostic quizzes, and review with spaced repetition oral coaches.",
          style: TextStyle(fontSize: 16, color: Color(0xFF94A3B8), height: 1.5),
          textAlign: TextAlign.center,
        ),
        const SizedBox(height: 48),
        SizedBox(
          width: double.infinity,
          child: ElevatedButton(
            key: const Key('onboarding_next_button'),
            onPressed: () {
              viewModel.setOnboardingStep(2);
            },
            child: const Text("LAUNCH ONBOARDING"),
          ),
        )
      ],
    );
  }

  Widget _buildDisciplineStep(AppState state, AppViewModel viewModel) {
    return Column(
      key: const ValueKey(2),
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const Text(
          "SELECT YOUR DISCIPLINE",
          style: TextStyle(fontSize: 24, fontWeight: FontWeight.bold, letterSpacing: -0.5, color: Colors.white),
        ),
        const SizedBox(height: 8),
        const Text(
          "Customize your Virtual Agent tutors, syllabus libraries, and oral exam coaches parameters.",
          style: TextStyle(fontSize: 14, color: Color(0xFF94A3B8)),
        ),
        const SizedBox(height: 24),
        Expanded(
          child: ListView.builder(
            itemCount: state.courses.length,
            itemBuilder: (context, index) {
              final course = state.courses[index];
              final isSelected = state.selectedCourseId == course.id;

              return GestureDetector(
                onTap: () {
                  viewModel.selectCourse(course.id);
                },
                child: Container(
                  margin: const EdgeInsets.only(bottom: 16),
                  padding: const EdgeInsets.all(20),
                  decoration: BoxDecoration(
                    color: isSelected ? const Color(0xFF231E3D) : const Color(0xFF131320),
                    borderRadius: BorderRadius.circular(16),
                    border: Border.all(
                      color: isSelected ? CosmicTheme.primaryPurple : const Color(0xFF2A283E),
                      width: isSelected ? 2 : 1,
                    ),
                  ),
                  child: Row(
                    children: [
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              course.title,
                              style: TextStyle(
                                fontSize: 18,
                                fontWeight: FontWeight.w600,
                                color: isSelected ? Colors.white : const Color(0xFFCBD5E1),
                              ),
                            ),
                            const SizedBox(height: 6),
                            Text(
                              course.description,
                              style: const TextStyle(fontSize: 13, color: Color(0xFF94A3B8), height: 1.3),
                            ),
                          ],
                        ),
                      ),
                      const SizedBox(width: 12),
                      Radio<String>(
                        value: course.id,
                        groupValue: state.selectedCourseId,
                        activeColor: CosmicTheme.primaryPurple,
                        onChanged: (val) {
                          if (val != null) {
                            viewModel.selectCourse(val);
                          }
                        },
                      ),
                    ],
                  ),
                ),
              );
            },
          ),
        ),
        Row(
          children: [
            OutlinedButton(
              onPressed: () {
                viewModel.setOnboardingStep(1);
              },
              style: OutlinedButton.styleFrom(
                padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 16),
                side: const BorderSide(color: Color(0xFF2A283E)),
                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
              ),
              child: const Text("BACK", style: TextStyle(color: Colors.white)),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: ElevatedButton(
                onPressed: () {
                  viewModel.setOnboardingStep(3);
                },
                child: const Text("CONTINUE"),
              ),
            ),
          ],
        ),
      ],
    );
  }

  Widget _buildSettingsPromptStep(AppState state, AppViewModel viewModel) {
    final controller = TextEditingController(text: state.onboardingContext);

    return Column(
      key: const ValueKey(3),
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const Text(
          "TARGET STUDY FOCUS",
          style: TextStyle(fontSize: 24, fontWeight: FontWeight.bold, color: Colors.white),
        ),
        const SizedBox(height: 8),
        const Text(
          "Summarize your current study targets, upcoming examinations context, or curriculum modules details for AI adaptation.",
          style: TextStyle(fontSize: 14, color: Color(0xFF94A3B8)),
        ),
        const SizedBox(height: 24),
        Expanded(
          child: TextField(
            controller: controller,
            maxLines: 8,
            decoration: InputDecoration(
              hintText: "E.g. Computer Networks midterm, focusing on TCP/IP socket parameters, congestion control, and routing graphs...",
              filled: true,
              fillColor: const Color(0xFF131320),
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(16),
                borderSide: const BorderSide(color: Color(0xFF2A283E)),
              ),
              focusedBorder: OutlineInputBorder(
                borderRadius: BorderRadius.circular(16),
                borderSide: const BorderSide(color: CosmicTheme.primaryPurple, width: 2),
              ),
            ),
            style: const TextStyle(color: Colors.white),
            onChanged: (text) {
              viewModel.setOnboardingContext(text);
            },
          ),
        ),
        Row(
          children: [
            OutlinedButton(
              onPressed: () {
                viewModel.setOnboardingStep(2);
              },
              style: OutlinedButton.styleFrom(
                padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 16),
                side: const BorderSide(color: Color(0xFF2A283E)),
                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
              ),
              child: const Text("BACK", style: TextStyle(color: Colors.white)),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: ElevatedButton(
                onPressed: () {
                  viewModel.addXp(50); // Initial bonus XP
                  onComplete();
                },
                child: const Text("FINISH PROFILE SETUP"),
              ),
            ),
          ],
        ),
      ],
    );
  }
}
