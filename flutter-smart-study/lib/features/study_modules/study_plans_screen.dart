import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class StudyPlansScreen extends ConsumerStatefulWidget {
  const StudyPlansScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<StudyPlansScreen> createState() => _StudyPlansScreenState();
}

class _StudyPlansScreenState extends ConsumerState<StudyPlansScreen> {
  final _goalController = TextEditingController();
  final _dateController = TextEditingController(text: "3 Days");

  @override
  Widget build(BuildContext context) {
    final appState = ref.watch(appViewModelProvider);
    final viewModel = ref.read(appViewModelProvider.notifier);

    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(20.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const Text(
                "SMART EXAM PLANNER",
                style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Colors.white),
              ),
              const SizedBox(height: 6),
              const Text(
                "Prepare an adaptive study calendar with checkable items and task urgency labels adaptively.",
                style: TextStyle(fontSize: 12, color: Colors.grey),
              ),
              const SizedBox(height: 20),

              if (appState.activeStudyPlan == null) ...[
                Expanded(
                  child: SingleChildScrollView(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text("WHAT TOPIC IS THE TEST HIGHLIGHTING?", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
                        const SizedBox(height: 10),
                        TextField(
                          controller: _goalController,
                          decoration: InputDecoration(
                            hintText: "E.g. Computer Networks midterm, focusing on congestion models...",
                            filled: true,
                            fillColor: const Color(0xFF131320),
                            border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                          ),
                          style: const TextStyle(color: Colors.white),
                        ),
                        const SizedBox(height: 20),

                        const Text("TIME FRAME UNTIL TEST DATE", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
                        const SizedBox(height: 10),
                        TextField(
                          controller: _dateController,
                          decoration: InputDecoration(
                            filled: true,
                            fillColor: const Color(0xFF131320),
                            border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                          ),
                          style: const TextStyle(color: Colors.white),
                        ),
                        const SizedBox(height: 32),

                        if (appState.isGeneratingStudyPlan) ...[
                          const Center(
                            child: Column(
                              children: [
                                CircularProgressIndicator(color: CosmicTheme.primaryPurple),
                                SizedBox(height: 12),
                                Text("Developing custom daily checkpoints...", style: TextStyle(color: Colors.grey)),
                              ],
                            ),
                          )
                        ] else ...[
                          SizedBox(
                            width: double.infinity,
                            child: ElevatedButton(
                              onPressed: () {
                                if (_goalController.text.trim().isNotEmpty) {
                                  viewModel.generateStudyPlan(_dateController.text, _goalController.text.trim());
                                }
                              },
                              child: const Text("AUTOMATE EXAM PREP PLAN"),
                            ),
                          ),
                        ],

                        const SizedBox(height: 40),
                        const Text("YOUR SAVED CALENDARS", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14, color: Colors.white70)),
                        const SizedBox(height: 12),
                        if (appState.studyPlans.isEmpty) ...[
                          const Text("No active study plans saved locally. Inform the Planner above.", style: TextStyle(color: Colors.grey, fontSize: 12))
                        ] else ...[
                          ListView.builder(
                            shrinkWrap: true,
                            physics: const NeverScrollableScrollPhysics(),
                            itemCount: appState.studyPlans.length,
                            itemBuilder: (context, index) {
                              final plan = appState.studyPlans[index];
                              return Card(
                                margin: const EdgeInsets.only(bottom: 8),
                                child: ListTile(
                                  title: Text(plan.title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
                                  subtitle: Text("Time: ${plan.examDate}  •  Overall Progress: ${(plan.progress * 100).toStringAsFixed(0)}%"),
                                  trailing: const Icon(Icons.keyboard_arrow_right),
                                  onTap: () {
                                    final tasks = viewModel.state.activeStudyTasks;
                                    viewModel.state = viewModel.state.copyWith(
                                      activeStudyPlan: plan,
                                      activeStudyTasks: ref.read(databaseServiceProvider).getStudyTasks(plan.id),
                                    );
                                  },
                                ),
                              );
                            },
                          ),
                        ]
                      ],
                    ),
                  ),
                ),
              ] else ...[
                // Viewing active study plan's tasks checklist
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    IconButton(
                      icon: const Icon(Icons.arrow_back),
                      onPressed: () {
                        viewModel.state = viewModel.state.copyWith(activeStudyPlan: null, activeStudyTasks: []);
                      },
                    ),
                    Text(
                      "Progress: ${(appState.activeStudyPlan!.progress * 100).toStringAsFixed(0)}%",
                      style: const TextStyle(fontWeight: FontWeight.bold, color: Colors.greenAccent),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                Text(appState.activeStudyPlan!.title, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold, color: Colors.white)),
                const SizedBox(height: 4),
                Text("Target deadline: ${appState.activeStudyPlan!.examDate}", style: const TextStyle(color: Colors.grey, fontSize: 12)),
                const SizedBox(height: 20),

                Expanded(
                  child: ListView.builder(
                    itemCount: appState.activeStudyTasks.length,
                    itemBuilder: (context, idx) {
                      final t = appState.activeStudyTasks[idx];
                      return Container(
                        margin: const EdgeInsets.only(bottom: 10),
                        decoration: BoxDecoration(
                          color: const Color(0xFF131320),
                          borderRadius: BorderRadius.circular(10),
                        ),
                        child: CheckboxListTile(
                          value: t.isCompleted,
                          title: Text(
                            t.title,
                            style: TextStyle(
                              fontSize: 14,
                              color: t.isCompleted ? Colors.grey : Colors.white,
                              decoration: t.isCompleted ? TextDecoration.lineThrough : null,
                            ),
                          ),
                          subtitle: Text("Target: ${t.dueDate}  •  Urgency: ${t.urgency}", style: const TextStyle(fontSize: 11)),
                          activeColor: CosmicTheme.primaryPurple,
                          onChanged: (val) {
                            viewModel.toggleTask(t);
                          },
                        ),
                      );
                    },
                  ),
                ),
              ]
            ],
          ),
        ),
      ),
    );
  }
}
