import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_markdown/flutter_markdown.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class AgentHubScreen extends ConsumerStatefulWidget {
  const AgentHubScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<AgentHubScreen> createState() => _AgentHubScreenState();
}

class _AgentHubScreenState extends ConsumerState<AgentHubScreen> with SingleTickerProviderStateMixin {
  late TabController _tabController;
  final _msgController = TextEditingController();
  final _collabController = TextEditingController();
  final _scrollController = ScrollController();

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 3, vsync: this);
  }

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

    ref.listen<AppState>(appViewModelProvider, (prev, next) {
      if (prev?.agentChatHistory.length != next.agentChatHistory.length) {
        _scrollToBottom();
      }
    });

    return Scaffold(
      appBar: PreferredSize(
        preferredSize: const Size.fromHeight(48),
        child: TabBar(
          controller: _tabController,
          indicatorColor: CosmicTheme.primaryPurple,
          labelColor: Colors.white,
          unselectedLabelColor: Colors.grey,
          tabs: const [
            Tab(text: "Active Tutors"),
            Tab(text: "Collaboration"),
            Tab(text: "Agent Memory"),
          ],
        ),
      ),
      body: TabBarView(
        controller: _tabController,
        children: [
          _buildTutorsTab(appState, viewModel),
          _buildCollaborationTab(appState, viewModel),
          _buildMemoryTab(appState, viewModel),
        ],
      ),
    );
  }

  Widget _buildTutorsTab(AppState appState, AppViewModel viewModel) {
    return Padding(
      padding: const EdgeInsets.all(16.0),
      child: Column(
        children: [
          // Agent Selector Chips
          SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            child: Row(
              children: [
                _buildAgentChip(viewModel, 'COMPUTER_SCIENCE', "CS Dean Turing", Icons.computer),
                const SizedBox(width: 8),
                _buildAgentChip(viewModel, 'MEDICAL', "Dr. Elizabeth Anatomy", Icons.local_hospital),
                const SizedBox(width: 8),
                _buildAgentChip(viewModel, 'COMPETITIVE', "Coach Stern Problems", Icons.analytics),
              ],
            ),
          ),
          const SizedBox(height: 16),

          // Dialogues scroll area
          Expanded(
            child: appState.agentChatHistory.isEmpty
                ? Center(
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        const Icon(Icons.school, size: 48, color: Colors.grey),
                        const SizedBox(height: 12),
                        const Text("Initiate discussion with your Virtual Tutor.", style: TextStyle(color: Colors.grey)),
                        const SizedBox(height: 6),
                        Text(
                          "Selected Agent: ${appState.activeAgentType == 'COMPUTER_SCIENCE' ? 'CS Dean' : appState.activeAgentType == 'MEDICAL' ? 'Medical Dean' : 'Quant Coach'}",
                          style: const TextStyle(fontSize: 11, color: Colors.grey),
                        )
                      ],
                    ),
                  )
                : ListView.builder(
                    controller: _scrollController,
                    itemCount: appState.agentChatHistory.length,
                    itemBuilder: (context, idx) {
                      final msg = appState.agentChatHistory[idx];
                      final isUser = msg.sender == 'USER';

                      return Align(
                        alignment: isUser ? Alignment.centerRight : Alignment.centerLeft,
                        child: Container(
                          margin: const EdgeInsets.only(bottom: 12),
                          padding: const EdgeInsets.all(12),
                          constraints: BoxConstraints(maxWidth: MediaQuery.of(context).size.width * 0.78),
                          decoration: BoxDecoration(
                            color: isUser ? const Color(0xFF2E1B4E) : const Color(0xFF131320),
                            borderRadius: BorderRadius.circular(12),
                          ),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                isUser ? "You" : appState.activeAgentType == 'COMPUTER_SCIENCE' ? "CS Dean Turing" : appState.activeAgentType == 'MEDICAL' ? "Dr. Elizabeth" : "Coach Stern",
                                style: TextStyle(fontWeight: FontWeight.bold, fontSize: 11, color: isUser ? CosmicTheme.primaryPurple : Colors.amberAccent),
                              ),
                              const SizedBox(height: 6),
                              MarkdownBody(
                                data: msg.text,
                                styleSheet: MarkdownStyleSheet(
                                  p: const TextStyle(color: Color(0xFFCBD5E1), fontSize: 13, height: 1.4),
                                ),
                              ),
                            ],
                          ),
                        ),
                      );
                    },
                  ),
          ),
          const SizedBox(height: 8),

          if (appState.isAgentGenerating) ...[
            const Center(child: CircularProgressIndicator(color: CosmicTheme.primaryPurple)),
            const SizedBox(height: 8),
          ],

          // Keyboard input console
          Row(
            children: [
              Expanded(
                child: TextField(
                  controller: _msgController,
                  decoration: InputDecoration(
                    hintText: "Inquire tutor...",
                    filled: true,
                    fillColor: const Color(0xFF131320),
                    border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                  ),
                  style: const TextStyle(color: Colors.white, fontSize: 13),
                  onSubmitted: (val) {
                    if (val.trim().isNotEmpty) {
                      viewModel.askAgent(val.trim());
                      _msgController.clear();
                    }
                  },
                ),
              ),
              const SizedBox(width: 8),
              IconButton(
                icon: const Icon(Icons.send, color: CosmicTheme.primaryPurple),
                onPressed: () {
                  if (_msgController.text.trim().isNotEmpty) {
                    viewModel.askAgent(_msgController.text.trim());
                    _msgController.clear();
                  }
                },
              )
            ],
          )
        ],
      ),
    );
  }

  Widget _buildCollaborationTab(AppState appState, AppViewModel viewModel) {
    return Padding(
      padding: const EdgeInsets.all(20.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text("DYNAMIC AGENTS SYMPOSIUM COLLABORATION", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
          const SizedBox(height: 6),
          const Text("Initiate a symposium. Enter a research topic, and watch Turing Dean, Dr. Elizabeth, and Coach Stern debate and combine findings.", style: TextStyle(color: Colors.grey, fontSize: 11)),
          const SizedBox(height: 20),

          TextField(
            controller: _collabController,
            decoration: InputDecoration(
              hintText: "E.g. Cognitive neural modeling architectures vs traditional socket protocols...",
              filled: true,
              fillColor: const Color(0xFF131320),
              border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
            ),
            style: const TextStyle(color: Colors.white, fontSize: 13),
          ),
          const SizedBox(height: 16),

          SizedBox(
            width: double.infinity,
            child: ElevatedButton(
              onPressed: () async {
                if (_collabController.text.trim().isNotEmpty) {
                  viewModel.setAgentType('COMPUTER_SCIENCE');
                  await viewModel.askAgent("Settle this debate: Is traditional network sliding window congestion architecture more resilient than AI-driven congestion management under extreme load?");
                  viewModel.setAgentType('MEDICAL');
                  await viewModel.askAgent("Contrast this network slide protocol with human neural routing networks. How does brain histology handle signal packet drops under cognitive load?");
                  setState(() {
                    _tabController.animateTo(0); // Switch to Chat tabs to view dialogue
                  });
                }
              },
              child: const Text("TRIGGER SYMPOSIUM WORKFLOW"),
            ),
          )
        ],
      ),
    );
  }

  Widget _buildMemoryTab(AppState appState, AppViewModel viewModel) {
    return Padding(
      padding: const EdgeInsets.all(20.0),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              const Text("LONG-TERM MEMORY TIMELINES", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
              TextButton(
                onPressed: () => viewModel.clearAgentHub(),
                child: const Text("Purge Timeline", style: TextStyle(color: Colors.redAccent, fontSize: 12)),
              ),
            ],
          ),
          const SizedBox(height: 12),
          Expanded(
            child: appState.agentMemories.isEmpty
                ? const Center(child: Text("Timeline empty. Tutors append memories as discussions are completed.", style: TextStyle(color: Colors.grey, fontSize: 12)))
                : ListView.builder(
                    itemCount: appState.agentMemories.length,
                    itemBuilder: (context, idx) {
                      final mem = appState.agentMemories[idx];
                      return Container(
                        margin: const EdgeInsets.only(bottom: 12),
                        padding: const EdgeInsets.all(12),
                        decoration: BoxDecoration(color: const Color(0xFF131320), borderRadius: BorderRadius.circular(10)),
                        child: Row(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            const Icon(Icons.history, color: Colors.blueAccent, size: 18),
                            const SizedBox(width: 12),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text("Agent: ${mem.agentType}", style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 12, color: Colors.amberAccent)),
                                  const SizedBox(height: 4),
                                  Text("Concept Focus: ${mem.topic}", style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 12, color: Colors.white)),
                                  const SizedBox(height: 4),
                                  Text(mem.summary, style: const TextStyle(fontSize: 11, color: Colors.grey, height: 1.3)),
                                ],
                              ),
                            )
                          ],
                        ),
                      );
                    },
                  ),
          ),
        ],
      ),
    );
  }

  Widget _buildAgentChip(AppViewModel viewModel, String type, String label, IconData icon) {
    final isSel = viewModel.state.activeAgentType == type;
    return ChoiceChip(
      avatar: Icon(icon, size: 14, color: isSel ? Colors.white : Colors.grey),
      label: Text(label, style: const TextStyle(fontSize: 12)),
      selected: isSel,
      selectedColor: CosmicTheme.primaryPurple,
      onSelected: (val) {
        viewModel.setAgentType(type);
      },
    );
  }
}
