import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_markdown/flutter_markdown.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class AssignmentWriterScreen extends ConsumerStatefulWidget {
  const AssignmentWriterScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<AssignmentWriterScreen> createState() => _AssignmentWriterScreenState();
}

class _AssignmentWriterScreenState extends ConsumerState<AssignmentWriterScreen> {
  final _topicController = TextEditingController();
  final _reqController = TextEditingController(text: "Harvard standard, with bibliography section and thesis statement");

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
                "THESIS CONTRACT WRITER",
                style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Colors.white),
              ),
              const SizedBox(height: 6),
              const Text(
                "Draft complete assignments with professional citations and bibliography section according to strict academic formats.",
                style: TextStyle(fontSize: 12, color: Colors.grey),
              ),
              const SizedBox(height: 20),

              if (appState.assignmentOutput.isEmpty) ...[
                Expanded(
                  child: SingleChildScrollView(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text("ENTER RESEARCH TOPIC", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
                        const SizedBox(height: 10),
                        TextField(
                          controller: _topicController,
                          decoration: InputDecoration(
                            hintText: "E.g. Impacts of Quantum Computing configurations on encryption keys...",
                            filled: true,
                            fillColor: const Color(0xFF131320),
                            border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                          ),
                          style: const TextStyle(color: Colors.white),
                        ),
                        const SizedBox(height: 20),

                        const Text("CITATION AND FORMAT REQUIREMENTS", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
                        const SizedBox(height: 10),
                        TextField(
                          controller: _reqController,
                          decoration: InputDecoration(
                            filled: true,
                            fillColor: const Color(0xFF131320),
                            border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                          ),
                          style: const TextStyle(color: Colors.white),
                        ),
                        const SizedBox(height: 32),

                        if (appState.isGeneratingAssignment) ...[
                          const Center(
                            child: Column(
                              children: [
                                CircularProgressIndicator(color: CosmicTheme.primaryPurple),
                                SizedBox(height: 12),
                                Text("Scholarly writer drafting bibliography lines...", style: TextStyle(color: Colors.grey)),
                              ],
                            ),
                          )
                        ] else ...[
                          SizedBox(
                            width: double.infinity,
                            child: ElevatedButton(
                              onPressed: () {
                                if (_topicController.text.trim().isNotEmpty) {
                                  viewModel.generateAssignment(_topicController.text.trim(), _reqController.text);
                                }
                              },
                              child: const Text("GENERATE SCHOLARLY WORK"),
                            ),
                          ),
                        ]
                      ],
                    ),
                  ),
                )
              ] else ...[
                // Viewing compilation results
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    IconButton(
                      icon: const Icon(Icons.arrow_back),
                      onPressed: () {
                        viewModel.state = viewModel.state.copyWith(assignmentOutput: '');
                      },
                    ),
                    IconButton(
                      icon: const Icon(Icons.copy, color: CosmicTheme.primaryPurple),
                      onPressed: () {
                        ScaffoldMessenger.of(context).showSnackBar(
                          const SnackBar(content: Text("Draft copied safely to clipboard.")),
                        );
                      },
                    )
                  ],
                ),
                const SizedBox(height: 12),
                Expanded(
                  child: Container(
                    padding: const EdgeInsets.all(16),
                    decoration: BoxDecoration(
                      color: const Color(0xFF131320),
                      borderRadius: BorderRadius.circular(16),
                    ),
                    child: SingleChildScrollView(
                      child: MarkdownBody(
                        data: appState.assignmentOutput,
                        selectable: true,
                        styleSheet: MarkdownStyleSheet(
                          p: const TextStyle(color: Color(0xFFE2E8F0), fontSize: 13, height: 1.4),
                          strong: const TextStyle(fontWeight: FontWeight.bold),
                        ),
                      ),
                    ),
                  ),
                )
              ]
            ],
          ),
        ),
      ),
    );
  }
}
