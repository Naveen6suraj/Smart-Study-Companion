import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';
import '../study_modules/notes_generator_screen.dart';
import '../study_modules/quiz_generator_screen.dart';
import '../study_modules/flashcard_repetition_screen.dart';
import '../study_modules/pdf_chat_screen.dart';
import '../study_modules/study_plans_screen.dart';
import '../study_modules/assignment_writer_screen.dart';
import '../study_modules/mind_map_screen.dart';
import '../agent_hub/agent_hub_screen.dart';
import '../interaction_services/viva_coach_screen.dart';
import '../interaction_services/doubt_solver_screen.dart';
import '../settings/settings_screen.dart';
import '../showcase/showcase_suite.dart';

class DashboardScreen extends ConsumerStatefulWidget {
  final VoidCallback onResetOnboarding;

  const DashboardScreen({Key? key, required this.onResetOnboarding}) : super(key: key);

  @override
  ConsumerState<DashboardScreen> createState() => _DashboardScreenState();
}

class _DashboardScreenState extends ConsumerState<DashboardScreen> {
  int _activeTab = 0; // 0: Home, 1: Modules, 2: Agent Hub, 3: Viva Board, 4: Settings

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Row(
          children: [
            const Icon(Icons.auto_awesome, color: CosmicTheme.primaryPurple, size: 24),
            const SizedBox(width: 8),
            const Text(
              "Smart Study",
              style: TextStyle(fontWeight: FontWeight.bold, fontSize: 20, letterSpacing: -0.5),
            ),
          ],
        ),
        actions: [
          IconButton(
            icon: const Icon(Icons.psychology, color: Colors.blueAccent),
            onPressed: () {
              Navigator.push(
                context,
                MaterialPageRoute(builder: (context) => const ShowcaseSuiteScreen()),
              );
            },
            tooltip: "Diagnostics Showcase Suite",
          ),
          IconButton(
            icon: const Icon(Icons.refresh, color: Colors.amber),
            onPressed: widget.onResetOnboarding,
            tooltip: "Reset Onboarding",
          ),
        ],
        backgroundColor: Colors.transparent,
        elevation: 0,
      ),
      body: _buildBody(),
      bottomNavigationBar: BottomNavigationBar(
        currentIndex: _activeTab > 4 ? 0 : _activeTab,
        selectedItemColor: CosmicTheme.primaryPurple,
        unselectedItemColor: Colors.grey,
        backgroundColor: const Color(0xFF131320),
        type: BottomNavigationBarType.fixed,
        onTap: (index) {
          setState(() {
            _activeTab = index;
          });
        },
        items: const [
          BottomNavigationBarItem(icon: Icon(Icons.space_dashboard), label: "Home"),
          BottomNavigationBarItem(icon: Icon(Icons.menu_book), label: "Modules"),
          BottomNavigationBarItem(icon: Icon(Icons.support_agent), label: "Agent Hub"),
          BottomNavigationBarItem(icon: Icon(Icons.mic), label: "Viva Coach"),
          BottomNavigationBarItem(icon: Icon(Icons.settings), label: "Settings"),
        ],
      ),
    );
  }

  Widget _buildBody() {
    switch (_activeTab) {
      case 0:
        return _buildHomeTab();
      case 1:
        return _buildModulesTab();
      case 2:
        return const AgentHubScreen();
      case 3:
        return const VivaVoceScreen();
      case 4:
        return const SettingsScreen();
      // Nested features called from main dashboard grid
      case 5:
        return const NotesGeneratorScreen();
      case 6:
        return const QuizGeneratorScreen();
      case 7:
        return const SpacedRepetitionScreen();
      case 8:
        return const PdfChatScreen();
      case 9:
        return const StudyPlansScreen();
      case 10:
        return const DoubtSolverScreen();
      case 11:
        return const AssignmentWriterScreen();
      case 12:
        return const MindMapScreen();
      default:
        return _buildHomeTab();
    }
  }

  Widget _buildHomeTab() {
    final appState = ref.watch(appViewModelProvider);
    final currentCourse = appState.courses.firstWhere(
      (element) => element.id == appState.selectedCourseId,
      orElse: () => appState.courses.first,
    );

    final numNotes = appState.notesList.length;
    final numQuizzes = appState.quizList.length;
    final numDecks = appState.flashcardDecks.length;

    return SingleChildScrollView(
      padding: const EdgeInsets.symmetric(horizontal: 20.0, vertical: 12.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Stat HUD Header
          Container(
            padding: const EdgeInsets.all(18),
            decoration: BoxDecoration(
              gradient: const LinearGradient(
                colors: [Color(0xFF2E1B4E), Color(0xFF16112C)],
                begin: Alignment.topLeft,
                end: Alignment.bottomRight,
              ),
              borderRadius: BorderRadius.circular(20),
              border: Border.all(color: const Color(0xFF3B2E60), width: 1.5),
            ),
            child: Row(
              children: [
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text(
                        "ACADEMIC STATUS",
                        style: TextStyle(
                          fontSize: 12,
                          fontWeight: FontWeight.bold,
                          color: CosmicTheme.primaryPurple,
                          letterSpacing: 1.5,
                        ),
                      ),
                      const SizedBox(height: 6),
                      Text(
                        currentCourse.title,
                        style: const TextStyle(fontSize: 16, fontWeight: FontWeight.bold, color: Colors.white),
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                      const SizedBox(height: 12),
                      Row(
                        children: [
                          _buildMiniStat(Icons.local_fire_department, "${appState.userStreak} Day Streak", Colors.amber),
                          const SizedBox(width: 12),
                          _buildMiniStat(Icons.bolt, "${appState.userXp} XP Points", Colors.cyan),
                        ],
                      ),
                    ],
                  ),
                ),
                Container(
                  width: 64,
                  height: 64,
                  decoration: const BoxDecoration(
                    shape: BoxShape.circle,
                    gradient: LinearGradient(colors: [Colors.purple, Colors.deepPurpleAccent]),
                  ),
                  child: Center(
                    child: Text(
                      "Lvl ${(appState.userXp / 100).floor() + 1}",
                      style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16, color: Colors.white),
                    ),
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 24),

          // Target Progress Banner
          if (appState.onboardingContext.isNotEmpty) ...[
            Container(
              padding: const EdgeInsets.all(14),
              decoration: BoxDecoration(
                color: const Color(0xFF1C1A2F),
                borderRadius: BorderRadius.circular(12),
                border: Border.all(color: const Color(0xFF2D2550)),
              ),
              child: Row(
                children: [
                  const Icon(Icons.track_changes, color: Colors.redAccent),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text("CURRENT FOCUS GOALS", style: TextStyle(fontSize: 11, fontWeight: FontWeight.bold, color: Colors.grey)),
                        const SizedBox(height: 4),
                        Text(
                          appState.onboardingContext,
                          style: const TextStyle(fontSize: 13, color: Color(0xFFCBD5E1)),
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 24),
          ],

          // Action Grid Header
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              const Text("QUICK STUDY ACCELERATORS", style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold, letterSpacing: -0.5, color: Colors.white)),
              TextButton(
                onPressed: () {
                  setState(() {
                    _activeTab = 1; // Go to Modules List
                  });
                },
                child: const Text("View All", style: TextStyle(color: CosmicTheme.primaryPurple)),
              ),
            ],
          ),
          const SizedBox(height: 12),

          // Primary Functional Action Buttons Grid
          GridView.count(
            crossAxisCount: 2,
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            crossAxisSpacing: 16,
            mainAxisSpacing: 16,
            childAspectRatio: 1.35,
            children: [
              _buildLargeGridCard(
                Icons.auto_stories,
                "Notes Forge",
                "Synthesize markdown summaries",
                () => setState(() => _activeTab = 5),
                Colors.orangeAccent,
              ),
              _buildLargeGridCard(
                Icons.quiz,
                "Diagnostic Quiz",
                "Generate tests with explanation",
                () => setState(() => _activeTab = 6),
                Colors.emerald,
              ),
              _buildLargeGridCard(
                Icons.hourglass_empty,
                "Spaced Revise",
                "Review decks with SM-2",
                () => setState(() => _activeTab = 7),
                Colors.redAccent,
              ),
              _buildLargeGridCard(
                Icons.mic,
                "Viva Voce Coach",
                "Interactive verbal evaluation",
                () => setState(() => _activeTab = 3),
                Colors.purpleAccent,
              ),
            ],
          ),
          const SizedBox(height: 24),

          // Historical Summaries List
          const Text("HISTORICAL CACHE COUNTS", style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold, color: Colors.white)),
          const SizedBox(height: 12),

          Row(
            children: [
              Expanded(child: _buildMetricBlock("Generated Notes", "$numNotes Notes finished", Colors.amber)),
              const SizedBox(width: 12),
              Expanded(child: _buildMetricBlock("Completed Quizzes", "$numQuizzes Attempts", Colors.teal)),
              const SizedBox(width: 12),
              Expanded(child: _buildMetricBlock("Flashcard Decks", "$numDecks Retention Decks", Colors.deepPurpleAccent)),
            ],
          ),
          const SizedBox(height: 24),

          // Premium Subscription tier callout
          if (!appState.isPremium) ...[
            Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                gradient: const LinearGradient(colors: [Color(0xFFEA580C), Color(0xFFD97706)]),
                borderRadius: BorderRadius.circular(16),
              ),
              child: Row(
                children: [
                  const Icon(Icons.star, size: 36, color: Colors.white),
                  const SizedBox(width: 16),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text("PREMIUM UNLOCKED FOR DEEP RUN", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 15, color: Colors.white)),
                        const SizedBox(height: 4),
                        const Text("Unlock continuous AI loops, diagnostic performance charts, and speech viva evaluations.", style: TextStyle(fontSize: 12, color: Colors.white70)),
                        const SizedBox(height: 8),
                        ElevatedButton(
                          onPressed: () {
                            ref.read(appViewModelProvider.notifier).switchPremium(true);
                          },
                          style: ElevatedButton.styleFrom(
                            backgroundColor: Colors.white,
                            foregroundColor: Colors.orange,
                            padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
                            textStyle: const TextStyle(fontSize: 11, fontWeight: FontWeight.bold),
                          ),
                          child: const Text("UPGRADE $0 (FREE TEST)"),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ] else ...[
            Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                color: const Color(0xFF0F2D24),
                borderRadius: BorderRadius.circular(16),
                border: Border.all(color: const Color(0xFF10B981)),
              ),
              child: const Row(
                children: [
                  Icon(Icons.stars, size: 28, color: Color(0xFF10B981)),
                  SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text("PREMIUM SUBSCRIPTION ACTIVE", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14, color: Colors.white)),
                        SizedBox(height: 2),
                        Text("All diagnostic generators, tutors, and speaking reviews unlocked and ready.", style: TextStyle(fontSize: 11, color: Colors.grey)),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ],
        ],
      ),
    );
  }

  Widget _buildModulesTab() {
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        const Text(
          "ACADEMIC TOOLBOX",
          style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Colors.white),
        ),
        const SizedBox(height: 6),
        const Text("Select any specialized cognitive workflow below to trigger your research generator.", style: TextStyle(color: Colors.grey, fontSize: 13)),
        const SizedBox(height: 20),

        _buildModuleItem(Icons.auto_stories, "Notes Forge summary generators", "Formulate thorough markdown notebooks on any lecture", () => setState(() => _activeTab = 5)),
        _buildModuleItem(Icons.quiz, "Diagnostic Assessment Quiz play", "Test subject matter thresholds with detailed feedback", () => setState(() => _activeTab = 6)),
        _buildModuleItem(Icons.repeat, "Spaced Repetition Flashcards review", "Reinforce critical theorems with standard SM-2 intervals", () => setState(() => _activeTab = 7)),
        _buildModuleItem(Icons.picture_as_pdf, "Textbook Source PDF context chat", "Submit lecture slides, query indexes, and generate answers", () => setState(() => _activeTab = 8)),
        _buildModuleItem(Icons.calendar_today, "Smart Exam Study planner", "Prepare checklists adaptively leading up to set dead-lines", () => setState(() => _activeTab = 9)),
        _buildModuleItem(Icons.help, "Textbook Doubt AI solver", "Upload question statements and review logical steps instantly", () => setState(() => _activeTab = 10)),
        _buildModuleItem(Icons.article, "Academic Homework & Thesis writer", "Draft structured papers with standard bibliography guidelines", () => setState(() => _activeTab = 11)),
        _buildModuleItem(Icons.hub, "Textual Concept Mind Map visualizer", "Trace logical hierarchies, structures, and links instantly", () => setState(() => _activeTab = 12)),
      ],
    );
  }

  Widget _buildMiniStat(IconData icon, String text, Color color) {
    return Row(
      children: [
        Icon(icon, size: 16, color: color),
        const SizedBox(width: 4),
        Text(text, style: const TextStyle(fontSize: 12, fontWeight: FontWeight.w600, color: Colors.white70)),
      ],
    );
  }

  Widget _buildLargeGridCard(IconData icon, String title, String desc, VoidCallback tapAction, Color color) {
    return Card(
      child: InkWell(
        onTap: tapAction,
        borderRadius: BorderRadius.circular(16),
        child: Padding(
          padding: const EdgeInsets.all(16.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Icon(icon, size: 28, color: color),
              Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 14, color: Colors.white)),
                  const SizedBox(height: 3),
                  Text(desc, style: const TextStyle(fontSize: 10, color: Colors.grey), maxLines: 2, overflow: TextOverflow.ellipsis),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildMetricBlock(String label, String detail, Color color) {
    return Container(
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: const Color(0xFF131320),
        border: Border.all(color: const Color(0xFF25233A)),
        borderRadius: BorderRadius.circular(12),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(label, style: const TextStyle(fontSize: 10, color: Colors.grey, fontWeight: FontWeight.bold)),
          const SizedBox(height: 6),
          Text(detail, style: const TextStyle(fontSize: 12, color: Colors.white, fontWeight: FontWeight.bold), maxLines: 1, overflow: TextOverflow.ellipsis),
        ],
      ),
    );
  }

  Widget _buildModuleItem(IconData icon, String title, String subtitle, VoidCallback callback) {
    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      child: ListTile(
        leading: Icon(icon, color: CosmicTheme.primaryPurple),
        title: Text(title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 15)),
        subtitle: Text(subtitle, style: const TextStyle(fontSize: 12, color: Colors.grey)),
        trailing: const Icon(Icons.chevron_right, color: Colors.grey),
        onTap: callback,
      ),
    );
  }
}
