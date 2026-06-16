import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_markdown/flutter_markdown.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class PdfChatScreen extends ConsumerStatefulWidget {
  const PdfChatScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<PdfChatScreen> createState() => _PdfChatScreenState();
}

class _PdfChatScreenState extends ConsumerState<PdfChatScreen> {
  final _msgController = TextEditingController();
  final _scrollController = ScrollController();

  void _scrollToBottom() {
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (_scrollController.hasClients) {
        _scrollController.animateTo(
          _scrollController.position.maxScrollExtent,
          duration: const Duration(milliseconds: 200),
          curve: Curves.easeOut,
        );
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    final appState = ref.watch(appViewModelProvider);
    final viewModel = ref.read(appViewModelProvider.notifier);

    // Call scroll to bottom whenever message count modifications trigger
    ref.listen<AppState>(appViewModelProvider, (prev, next) {
      if (prev?.pdfChatMessages.length != next.pdfChatMessages.length) {
        _scrollToBottom();
      }
    });

    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(20.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Header Row
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text(
                        "SOURCE TEXTBOOKS CHAT",
                        style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold, color: Colors.white),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        appState.pdfChatMessages.isNotEmpty ? "Context parsed. Ask specific lectures context." : "Submit textbooks context to trigger chat.",
                        style: const TextStyle(fontSize: 11, color: Colors.grey),
                      ),
                    ],
                  ),
                  Row(
                    children: [
                      IconButton(
                        icon: const Icon(Icons.delete_outline, color: Colors.grey),
                        onPressed: () => viewModel.clearPdfChat(),
                        tooltip: "Clear Memory logs",
                      ),
                    ],
                  )
                ],
              ),
              const SizedBox(height: 20),

              if (appState.pdfChatMessages.isEmpty) ...[
                // Mock File Upload Widget
                Expanded(
                  child: Center(
                    child: Container(
                      padding: const EdgeInsets.all(24),
                      decoration: BoxDecoration(
                        color: const Color(0xFF131320),
                        borderRadius: BorderRadius.circular(16),
                        border: Border.all(color: const Color(0xFF2A283E), width: 1.5),
                      ),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          const Icon(Icons.picture_as_pdf, color: Colors.redAccent, size: 48),
                          const SizedBox(height: 16),
                          const Text(
                            "SUBMIT LECTURE PDF DOCUMENTS",
                            style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14, color: Colors.white),
                          ),
                          const SizedBox(height: 8),
                          const Text(
                            "Select and context-upload textbook PDFs. The Gemini prompt model parses information and answers questions.",
                            style: TextStyle(fontSize: 11, color: Colors.grey),
                            textAlign: TextAlign.center,
                          ),
                          const SizedBox(height: 24),
                          Wrap(
                            spacing: 12,
                            runSpacing: 12,
                            children: [
                              _buildMockFileBtn(viewModel, "cranial_nerves_v2.pdf", "Cranial nerve structures. Nuclei of central midbrain."),
                              _buildMockFileBtn(viewModel, "tcp_congestion_control.pdf", "TCP Sliding window parameters. Congestion thresholds."),
                              _buildMockFileBtn(viewModel, "quantitative_logic_cheatsheet.pdf", "Quantitative solving matrices. Syllogism verbal logic questions."),
                            ],
                          )
                        ],
                      ),
                    ),
                  ),
                ),
              ] else ...[
                // Chat bubbles pane
                Expanded(
                  child: ListView.builder(
                    controller: _scrollController,
                    itemCount: appState.pdfChatMessages.length,
                    itemBuilder: (context, index) {
                      final msg = appState.pdfChatMessages[index];
                      final isUser = msg.sender == 'USER';

                      return Align(
                        alignment: isUser ? Alignment.centerRight : Alignment.centerLeft,
                        child: Container(
                          margin: const EdgeInsets.only(bottom: 12),
                          padding: const EdgeInsets.all(14),
                          constraints: BoxConstraints(maxWidth: MediaQuery.of(context).size.width * 0.78),
                          decoration: BoxDecoration(
                            color: isUser ? const Color(0xFF3B2E60) : const Color(0xFF131320),
                            borderRadius: BorderRadius.only(
                              topLeft: const Radius.circular(14),
                              topRight: const Radius.circular(14),
                              bottomLeft: isUser ? const Radius.circular(14) : const Radius.circular(0),
                              bottomRight: isUser ? const Radius.circular(0) : const Radius.circular(14),
                            ),
                          ),
                          child: MarkdownBody(
                            data: msg.text,
                            styleSheet: MarkdownStyleSheet(
                              p: TextStyle(color: isUser ? Colors.white : const Color(0xFFE2E8F0), fontSize: 13, height: 1.4),
                              strong: const TextStyle(fontWeight: FontWeight.bold),
                            ),
                          ),
                        ),
                      );
                    },
                  ),
                ),
                const SizedBox(height: 12),

                // Question submission textbox
                Row(
                  children: [
                    Expanded(
                      child: TextField(
                        controller: _msgController,
                        decoration: InputDecoration(
                          hintText: "Query document topic context...",
                          filled: true,
                          fillColor: const Color(0xFF131320),
                          border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                        ),
                        style: const TextStyle(color: Colors.white, fontSize: 13),
                        onSubmitted: (val) {
                          if (val.trim().isNotEmpty) {
                            viewModel.sendPdfChatMessage(val.trim());
                            _msgController.clear();
                          }
                        },
                      ),
                    ),
                    const SizedBox(width: 8),
                    Container(
                      decoration: const BoxDecoration(shape: BoxShape.circle, color: CosmicTheme.primaryPurple),
                      child: IconButton(
                        icon: const Icon(Icons.send, color: Colors.white, size: 20),
                        onPressed: () {
                          if (_msgController.text.trim().isNotEmpty) {
                            viewModel.sendPdfChatMessage(_msgController.text.trim());
                            _msgController.clear();
                          }
                        },
                      ),
                    )
                  ],
                )
              ]
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildMockFileBtn(AppViewModel viewModel, String name, String details) {
    return ElevatedButton.icon(
      icon: const Icon(Icons.picture_as_pdf, size: 16),
      label: Text(name, style: const TextStyle(fontSize: 12)),
      onPressed: () {
        viewModel.uploadDocumentSimulation(name, details);
      },
      style: ElevatedButton.styleFrom(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
        backgroundColor: const Color(0xFF1E1E2E),
        foregroundColor: Colors.white70,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
      ),
    );
  }
}
