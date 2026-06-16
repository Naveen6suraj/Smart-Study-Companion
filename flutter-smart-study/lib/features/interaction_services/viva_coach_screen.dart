import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:percent_indicator/percent_indicator.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class VivaVoceScreen extends ConsumerStatefulWidget {
  const VivaVoceScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<VivaVoceScreen> createState() => _VivaVoceScreenState();
}

class _VivaVoceScreenState extends ConsumerState<VivaVoceScreen> {
  final _answerController = TextEditingController();
  final _topicController = TextEditingController(text: "TCP Congestion slide protocols and handshakes");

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
              // Header
              const Text(
                "VIVA VOCE COACH",
                style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Colors.white),
              ),
              const SizedBox(height: 6),
              const Text(
                "Rigorous oral exam simulation. Recite concepts verbally, receive critiques, and adapt difficulty levels dynamically.",
                style: TextStyle(fontSize: 12, color: Colors.grey),
              ),
              const SizedBox(height: 20),

              if (!appState.isVivaSessionActive) ...[
                // Quick session parameters builder
                Expanded(
                  child: SingleChildScrollView(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text("DEFINE ADAPTIVE TOPICAL TARGET", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
                        const SizedBox(height: 10),
                        TextField(
                          controller: _topicController,
                          decoration: InputDecoration(
                            filled: true,
                            fillColor: const Color(0xFF131320),
                            border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                          ),
                          style: const TextStyle(color: Colors.white, fontSize: 13),
                        ),
                        const SizedBox(height: 24),

                        SizedBox(
                          width: double.infinity,
                          child: ElevatedButton(
                            onPressed: () {
                              if (_topicController.text.trim().isNotEmpty) {
                                viewModel.startVivaSession('EXAM', 'General Exam', _topicController.text.trim());
                              }
                            },
                            child: const Text("LAUNCH ORAL PRACTICE BOARD"),
                          ),
                        ),
                        const SizedBox(height: 40),

                        const Text("PREV PERFORMANCE OUTCOMES", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14, color: Colors.white70)),
                        const SizedBox(height: 12),
                        ListView.builder(
                          shrinkWrap: true,
                          physics: const NeverScrollableScrollPhysics(),
                          itemCount: appState.vivaSessions.isEmpty ? 1 : appState.vivaSessions.length,
                          itemBuilder: (context, index) {
                            if (appState.vivaSessions.isEmpty) {
                              return const Text("No completed sessions. Spark your first oral practice above.", style: TextStyle(color: Colors.grey, fontSize: 12));
                            }
                            final session = appState.vivaSessions[index];
                            return Card(
                              child: ListTile(
                                title: Text(session.title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 13)),
                                subtitle: Text("Subject: ${session.subject}   •   Score: ${session.overallScore}/100"),
                                trailing: const Icon(Icons.stars, color: Colors.amber),
                              ),
                            );
                          },
                        ),
                      ],
                    ),
                  ),
                )
              ] else ...[
                // Main Active Viva voice console
                Expanded(
                  child: Column(
                    children: [
                      // Active Professor Box
                      Container(
                        padding: const EdgeInsets.all(16),
                        decoration: BoxDecoration(
                          color: const Color(0xFF1E1E2E),
                          borderRadius: BorderRadius.circular(16),
                          border: Border.all(color: CosmicTheme.primaryPurple),
                        ),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            const Row(
                              children: [
                                Icon(Icons.school, size: 20, color: Colors.amberAccent),
                                SizedBox(width: 8),
                                Text(
                                  "PROFESSOR (EXAMINER ENGINES)",
                                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 12, color: Colors.amberAccent),
                                )
                              ],
                            ),
                            const SizedBox(height: 12),
                            Text(
                              appState.currentVivaProfessorSpeech,
                              style: const TextStyle(fontSize: 14, color: Colors.white, height: 1.4, fontWeight: FontWeight.w600),
                            ),
                          ],
                        ),
                      ),
                      const SizedBox(height: 16),

                      // Simulated animated sound visualizer
                      _buildSoundVisualizer(appState),
                      const SizedBox(height: 16),

                      // Custom Analytical Feedback Dashboard (displays if feedback is generated)
                      if (appState.vivaSpeechFeedback.isNotEmpty) ...[
                        Container(
                          padding: const EdgeInsets.all(14),
                          decoration: BoxDecoration(color: const Color(0xFF131320), borderRadius: BorderRadius.circular(12)),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              const Row(
                                children: [
                                  Icon(Icons.query_stats, size: 16, color: Colors.greenAccent),
                                  SizedBox(width: 8),
                                  Text("DIAGNOSTIC FEEDBACK SUMMARY", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 11, color: Colors.greenAccent)),
                                ],
                              ),
                              const SizedBox(height: 6),
                              Text(appState.vivaSpeechFeedback, style: const TextStyle(color: Colors.grey, fontSize: 11, height: 1.3)),
                            ],
                          ),
                        ),
                        const SizedBox(height: 16),
                      ],

                      // Student Answer dialogue bubble
                      Expanded(
                        child: Container(
                          width: double.infinity,
                          padding: const EdgeInsets.all(14),
                          decoration: BoxDecoration(color: const Color(0xFF0F0E17), borderRadius: BorderRadius.circular(12)),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              const Text("STUDENT ANSWER STREAM", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 11, color: Colors.grey)),
                              const SizedBox(height: 10),
                              Expanded(
                                child: SingleChildScrollView(
                                  child: Text(
                                    appState.recordedVoiceText.isEmpty ? "(Speak or type your scientific explanations below...)" : appState.recordedVoiceText,
                                    style: TextStyle(color: Colors.white.withOpacity(0.9), fontSize: 13, fontStyle: appState.recordedVoiceText.isEmpty ? FontStyle.italic : FontStyle.normal),
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                      const SizedBox(height: 12),

                      // Keyboard fallback console or speaking button
                      Row(
                        children: [
                          Expanded(
                            child: TextField(
                              controller: _answerController,
                              style: const TextStyle(color: Colors.white, fontSize: 13),
                              decoration: InputDecoration(
                                hintText: "Compose verbal lines...",
                                filled: true,
                                fillColor: const Color(0xFF131320),
                                border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                              ),
                              onSubmitted: (val) {
                                if (val.trim().isNotEmpty) {
                                  viewModel.submitVivaSpeechAnswer(val.trim());
                                  _answerController.clear();
                                }
                              },
                            ),
                          ),
                          const SizedBox(width: 8),
                          IconButton(
                            icon: const Icon(Icons.send, color: CosmicTheme.primaryPurple),
                            onPressed: () {
                              if (_answerController.text.trim().isNotEmpty) {
                                viewModel.submitVivaSpeechAnswer(_answerController.text.trim());
                                _answerController.clear();
                              }
                            },
                          ),
                          const SizedBox(width: 4),
                          IconButton(
                            icon: Icon(appState.isVoiceListening ? Icons.pause_circle : Icons.mic, color: Colors.redAccent),
                            onPressed: () {
                              if (appState.isVoiceListening) {
                                viewModel.stopListeningSimulator();
                                viewModel.submitVivaSpeechAnswer("Object-oriented programming layouts optimize architectural modularity.");
                              } else {
                                viewModel.startListeningSimulator();
                              }
                            },
                          )
                        ],
                      ),
                      const SizedBox(height: 12),

                      Row(
                        children: [
                          Expanded(
                            child: OutlinedButton(
                              onPressed: () => viewModel.stopVivaSession(),
                              style: OutlinedButton.styleFrom(side: const BorderSide(color: Colors.grey)),
                              child: const Text("STOP BOARD SESSION", style: TextStyle(color: Colors.white)),
                            ),
                          )
                        ],
                      ),
                    ],
                  ),
                )
              ]
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildSoundVisualizer(AppState appState) {
    return Container(
      width: double.infinity,
      height: 48,
      decoration: BoxDecoration(
        color: const Color(0xFF131320),
        borderRadius: BorderRadius.circular(10),
      ),
      child: Center(
        child: Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: List.generate(15, (index) {
            return AnimatedContainer(
              duration: Duration(milliseconds: appState.isVoiceListening ? 150 + (index * 50) % 200 : 300),
              margin: const EdgeInsets.symmetric(horizontal: 2),
              width: 3.5,
              height: appState.isVoiceListening ? 10.0 + (index * 7) % 25 : 4,
              color: appState.isVoiceListening ? Colors.redAccent : Colors.grey,
            );
          }),
        ),
      ),
    );
  }
}
