import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class SettingsScreen extends ConsumerStatefulWidget {
  const SettingsScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends ConsumerState<SettingsScreen> {
  final _keyController = TextEditingController();

  @override
  void initState() {
    super.initState();
    _keyController.text = ref.read(appViewModelProvider).apiKey;
  }

  @override
  Widget build(BuildContext context) {
    final appState = ref.watch(appViewModelProvider);
    final viewModel = ref.read(appViewModelProvider.notifier);

    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(24.0),
          child: ListView(
            children: [
              const Text(
                "SYSTEM SETTINGS",
                style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Colors.white),
              ),
              const SizedBox(height: 6),
              const Text(
                "Manage system keys, offline cache operations, subscription triggers, and database indices.",
                style: TextStyle(fontSize: 12, color: Colors.grey),
              ),
              const SizedBox(height: 24),

              // API Credentials Row
              const Text("ENTER GEMINI SUITE API KEY", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
              const SizedBox(height: 10),
              TextField(
                controller: _keyController,
                style: const TextStyle(color: Colors.white, fontSize: 13),
                decoration: InputDecoration(
                  filled: true,
                  fillColor: const Color(0xFF131320),
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                  suffixIcon: IconButton(
                    icon: const Icon(Icons.check, color: Colors.green),
                    onPressed: () {
                      viewModel.updateApiKey(_keyController.text.trim());
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(content: Text("Gemini API Credential parameters saved.")),
                      );
                    },
                  ),
                ),
              ),
              const SizedBox(height: 24),

              // Offline Toggle Card
              SwitchListTile(
                title: const Text("Offline Mode Override", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
                subtitle: const Text("Simulates disconnected textbook status, using preloaded local model buffers.", style: TextStyle(fontSize: 11, color: Colors.grey)),
                value: appState.isOffline,
                activeColor: CosmicTheme.primaryPurple,
                onChanged: (val) {
                  viewModel.switchOffline(val);
                },
              ),
              const Divider(color: Color(0xFF2E2B43)),

              // Premium Toggle Card
              SwitchListTile(
                title: const Text("Premium Tier Sync", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
                subtitle: const Text("Activates continuous dialogue tutor features, audio viva speech analysis, and performance timelines.", style: TextStyle(fontSize: 11, color: Colors.grey)),
                value: appState.isPremium,
                activeColor: CosmicTheme.primaryPurple,
                onChanged: (val) {
                  viewModel.switchPremium(val);
                },
              ),
              const Divider(color: Color(0xFF2E2B43)),

              const SizedBox(height: 16),
              const Text("DATABASE OPERATIONS", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
              const SizedBox(height: 12),

              ElevatedButton.icon(
                icon: const Icon(Icons.delete_forever, size: 18),
                label: const Text("PURGE ALL ACTIVE LOCAL CACHES"),
                onPressed: () {
                  showDialog(
                    context: context,
                    builder: (context) => AlertDialog(
                      title: const Text("Reset Database?"),
                      content: const Text("This cleans notes lists, quiz attempts, long term memories, and plan checklists from local device storage."),
                      actions: [
                        TextButton(
                          onPressed: () => Navigator.pop(context),
                          child: const Text("CANCEL"),
                        ),
                        TextButton(
                          onPressed: () {
                            viewModel.resetAllData();
                            Navigator.pop(context);
                            ScaffoldMessenger.of(context).showSnackBar(
                              const SnackBar(content: Text("Database cleared successfully to default states.")),
                            );
                          },
                          child: const Text("RESET", style: TextStyle(color: Colors.redAccent)),
                        )
                      ],
                    ),
                  );
                },
                style: ElevatedButton.styleFrom(
                  backgroundColor: Colors.red.withOpacity(0.15),
                  foregroundColor: Colors.redAccent,
                  elevation: 0,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
