import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_markdown/flutter_markdown.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class MindMapScreen extends ConsumerStatefulWidget {
  const MindMapScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<MindMapScreen> createState() => _MindMapScreenState();
}

class _MindMapScreenState extends ConsumerState<MindMapScreen> {
  final _topicController = TextEditingController();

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
                "CONCEPT MAP ARCHITECT",
                style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Colors.white),
              ),
              const SizedBox(height: 6),
              const Text(
                "Map coordinates, branches, and logical links for any complex theme instantly.",
                style: TextStyle(fontSize: 12, color: Colors.grey),
              ),
              const SizedBox(height: 20),

              if (appState.mindMapOutput.isEmpty) ...[
                Expanded(
                  child: SingleChildScrollView(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text("WHAT TOPIC SHALL BE MAP-STRUCTURED?", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
                        const SizedBox(height: 10),
                        TextField(
                          controller: _topicController,
                          decoration: InputDecoration(
                            hintText: "E.g. Cell Division hierarchy, Blockchain hashes linking nodes...",
                            filled: true,
                            fillColor: const Color(0xFF131320),
                            border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                          ),
                          style: const TextStyle(color: Colors.white),
                        ),
                        const SizedBox(height: 32),

                        if (appState.isGeneratingMindMap) ...[
                          const Center(
                            child: Column(
                              children: [
                                CircularProgressIndicator(color: CosmicTheme.primaryPurple),
                                SizedBox(height: 12),
                                Text("Tracing cognitive linked hierarchy...", style: TextStyle(color: Colors.grey)),
                              ],
                            ),
                          )
                        ] else ...[
                          SizedBox(
                            width: double.infinity,
                            child: ElevatedButton(
                              onPressed: () {
                                if (_topicController.text.trim().isNotEmpty) {
                                  viewModel.generateMindMap(_topicController.text.trim());
                                }
                              },
                              child: const Text("MAP LINK PARADIGMS"),
                            ),
                          ),
                        ]
                      ],
                    ),
                  ),
                )
              ] else ...[
                // Viewing mindmap lines
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    IconButton(
                      icon: const Icon(Icons.arrow_back),
                      onPressed: () {
                        viewModel.state = viewModel.state.copyWith(mindMapOutput: '');
                      },
                    ),
                    IconButton(
                      icon: const Icon(Icons.share, color: Colors.cyanAccent),
                      onPressed: () {
                        ScaffoldMessenger.of(context).showSnackBar(
                          const SnackBar(content: Text("Hierarchy mapping copied safely to system clipboard.")),
                        );
                      },
                    )
                  ],
                ),
                const SizedBox(height: 12),
                Expanded(
                  child: Container(
                    width: double.infinity,
                    padding: const EdgeInsets.all(18),
                    decoration: BoxDecoration(
                      color: const Color(0xFF0C0A15),
                      borderRadius: BorderRadius.circular(16),
                      border: Border.all(color: const Color(0xFF1E193C)),
                    ),
                    child: SingleChildScrollView(
                      child: MarkdownBody(
                        data: appState.mindMapOutput,
                        selectable: true,
                        styleSheet: MarkdownStyleSheet(
                          p: const TextStyle(color: Color(0xFFCBD5E1), fontSize: 13, height: 1.4, fontFamily: 'monospace'),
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
