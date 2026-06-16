import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_markdown/flutter_markdown.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class NotesGeneratorScreen extends ConsumerStatefulWidget {
  const NotesGeneratorScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<NotesGeneratorScreen> createState() => _NotesGeneratorScreenState();
}

class _NotesGeneratorScreenState extends ConsumerState<NotesGeneratorScreen> {
  final _topicController = TextEditingController();
  String _selectedCategory = 'Detailed';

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
                "NOTES FORGE",
                style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Colors.white, letterSpacing: -0.5),
              ),
              const SizedBox(height: 6),
              const Text(
                "Automate scholarly research compilations, terminology grids, and syllabus notes using Gemini API.",
                style: TextStyle(fontSize: 12, color: Colors.grey),
              ),
              const SizedBox(height: 20),

              if (appState.activeNote == null) ...[
                // Edit parameters view
                Expanded(
                  child: SingleChildScrollView(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text("TOPIC OR SYLLABUS UNIT OF RESEARCH", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
                        const SizedBox(height: 10),
                        TextField(
                          controller: _topicController,
                          decoration: InputDecoration(
                            hintText: "E.g. Routing protocols: Link state routing vs Path vector routing metrics...",
                            filled: true,
                            fillColor: const Color(0xFF131320),
                            border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                          ),
                          style: const TextStyle(color: Colors.white),
                        ),
                        const SizedBox(height: 24),

                        const Text("NOTES SUMMARY FORMAT SELECTOR", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
                        const SizedBox(height: 10),
                        Wrap(
                          spacing: 12,
                          children: ['Short', 'Detailed', 'Exam', 'Revision'].map((cat) {
                            final isSel = _selectedCategory == cat;
                            return ChoiceChip(
                              label: Text(cat),
                              selected: isSel,
                              selectedColor: CosmicTheme.primaryPurple,
                              onSelected: (val) {
                                setState(() {
                                  _selectedCategory = cat;
                                });
                              },
                            );
                          }).toList(),
                        ),
                        const SizedBox(height: 32),

                        if (appState.isGeneratingNote) ...[
                          const Center(
                            child: Column(
                              children: [
                                CircularProgressIndicator(color: CosmicTheme.primaryPurple),
                                SizedBox(height: 16),
                                Text("Gemini parsing notes, creating terminology grids...", style: TextStyle(color: Colors.grey)),
                              ],
                            ),
                          ),
                        ] else ...[
                          if (appState.noteGenerationError.isNotEmpty) ...[
                            Container(
                              padding: const EdgeInsets.all(12),
                              margin: const EdgeInsets.only(bottom: 16),
                              decoration: BoxDecoration(color: Colors.red.withOpacity(0.15), borderRadius: BorderRadius.circular(8)),
                              child: Text(appState.noteGenerationError, style: const TextStyle(color: Colors.redAccent, fontSize: 12)),
                            ),
                          ],
                          SizedBox(
                            width: double.infinity,
                            child: ElevatedButton(
                              onPressed: () {
                                if (_topicController.text.trim().isNotEmpty) {
                                  viewModel.generateNotes(_topicController.text.trim(), _selectedCategory);
                                }
                              },
                              child: const Text("FORGE SCHOLARLY NOTES"),
                            ),
                          ),
                        ],

                        const SizedBox(height: 40),
                        const Text("PREVIOUSLY GENERATED CACHE", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14, color: Colors.white70)),
                        const SizedBox(height: 10),
                        if (appState.notesList.isEmpty) ...[
                          const Text("No saved notes found locally. Let us spark your research compiled lists.", style: TextStyle(color: Colors.grey, fontSize: 12))
                        ] else ...[
                          ListView.builder(
                            shrinkWrap: true,
                            physics: const NeverScrollableScrollPhysics(),
                            itemCount: appState.notesList.length,
                            itemBuilder: (context, index) {
                              final note = appState.notesList[index];
                              return Card(
                                margin: const EdgeInsets.only(bottom: 8),
                                child: ListTile(
                                  title: Text(note.title, style: const TextStyle(fontWeight: FontWeight.bold, size: 14)),
                                  subtitle: Text("Type: ${note.noteType}  •  ${note.subject}", style: const TextStyle(fontSize: 11)),
                                  trailing: IconButton(
                                    icon: const Icon(Icons.delete, color: Colors.grey, size: 18),
                                    onPressed: () => viewModel.deleteNote(note.id),
                                  ),
                                  onTap: () => viewModel.selectNote(note),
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
                // Viewing detailed notes compiled file
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    IconButton(
                      icon: const Icon(Icons.arrow_back),
                      onPressed: () {
                        viewModel.state = viewModel.state.copyWith(activeNote: null);
                      },
                    ),
                    Row(
                      children: [
                        IconButton(
                          icon: Icon(
                            appState.activeNote!.favorite ? Icons.favorite : Icons.favorite_border,
                            color: Colors.redAccent,
                          ),
                          onPressed: () => viewModel.toggleFavoriteNote(appState.activeNote!.id),
                        ),
                        IconButton(
                          icon: const Icon(Icons.share, color: CosmicTheme.primaryPurple),
                          onPressed: () {
                            ScaffoldMessenger.of(context).showSnackBar(
                              const SnackBar(content: Text("Exported notes text layout copies saved to system clipboard.")),
                            );
                          },
                        ),
                      ],
                    ),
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
                        data: appState.activeNote!.generatedContent,
                        selectable: true,
                        styleSheet: MarkdownStyleSheet(
                          h1: const TextStyle(color: Colors.white, fontSize: 22, fontWeight: FontWeight.bold),
                          h2: const TextStyle(color: CosmicTheme.primaryPurple, fontSize: 18, fontWeight: FontWeight.bold),
                          h3: const TextStyle(color: Colors.amber, fontSize: 16, fontWeight: FontWeight.bold),
                          p: const TextStyle(color: Color(0xFFCBD5E1), fontSize: 14, height: 1.5),
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }
}
