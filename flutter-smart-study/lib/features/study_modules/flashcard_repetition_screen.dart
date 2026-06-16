import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class SpacedRepetitionScreen extends ConsumerStatefulWidget {
  const SpacedRepetitionScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<SpacedRepetitionScreen> createState() => _SpacedRepetitionScreenState();
}

class _SpacedRepetitionScreenState extends ConsumerState<SpacedRepetitionScreen> {
  final _topicController = TextEditingController();

  @override
  Widget build(BuildContext context) {
    final appState = ref.watch(appViewModelProvider);
    final viewModel = ref.read(appViewModelProvider.notifier);

    if (appState.isGeneratingFlashcards) {
      return _buildGeneratingView();
    }

    if (appState.activeDeck != null && appState.activeDeckCards.isNotEmpty) {
      return _buildActiveDeckPlayer(appState, viewModel);
    }

    return _buildSetupView(appState, viewModel);
  }

  Widget _buildSetupView(AppState appState, AppViewModel viewModel) {
    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(20.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const Text(
                "SPACED RETENTION DECKS",
                style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Colors.white),
              ),
              const SizedBox(height: 6),
              const Text(
                "Trigger automatic concept formulation cards and review them using scheduled SM-2 spaced repetition scales.",
                style: TextStyle(fontSize: 12, color: Colors.grey),
              ),
              const SizedBox(height: 24),

              const Text("ENTER STUDY TOPIC FOR CONCEPT DECKS", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
              const SizedBox(height: 10),
              TextField(
                controller: _topicController,
                decoration: InputDecoration(
                  hintText: "E.g. Neuroanatomy cranial nerves, computer networks OSI protocol levels...",
                  filled: true,
                  fillColor: const Color(0xFF131320),
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                ),
                style: const TextStyle(color: Colors.white),
              ),
              const SizedBox(height: 24),

              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: () {
                    if (_topicController.text.trim().isNotEmpty) {
                      viewModel.generateFlashcards(_topicController.text.trim());
                    }
                  },
                  child: const Text("FORGE SPACED RETENTION DECKS"),
                ),
              ),

              const SizedBox(height: 40),
              const Text("YOUR LOCAL DECKS", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14, color: Colors.white70)),
              const SizedBox(height: 12),
              Expanded(
                child: appState.flashcardDecks.isEmpty
                    ? const Text("No generated decks saved in local cache. Formulate new flashcard sets above.", style: TextStyle(color: Colors.grey, fontSize: 12))
                    : ListView.builder(
                        itemCount: appState.flashcardDecks.length,
                        itemBuilder: (context, index) {
                          final deck = appState.flashcardDecks[index];
                          return Card(
                            margin: const EdgeInsets.only(bottom: 8),
                            child: ListTile(
                              title: Text(deck.title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
                              subtitle: Text("Cards in set: ${deck.cardCount}  •  Let us start review loops"),
                              trailing: const Icon(Icons.psychology, color: Colors.amberAccent),
                              onTap: () {
                                final cList = ref.read(appViewModelProvider).activeDeckCards;
                                viewModel.state = viewModel.state.copyWith(
                                  activeDeck: deck,
                                  activeDeckCards: cList.where((element) => element.deckId == deck.id).toList(),
                                  activeDeckCardIndex: 0,
                                  isDeckCardFlipped: false,
                                );
                              },
                            ),
                          );
                        },
                      ),
              )
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildGeneratingView() {
    return const Scaffold(
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            CircularProgressIndicator(color: CosmicTheme.primaryPurple),
            SizedBox(height: 24),
            Text(
              "EXTRACTING CONCEPT CARDS...",
              style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16, color: Colors.white, letterSpacing: 1.5),
            ),
            SizedBox(height: 8),
            Text("Extracting key formulas, definitions, and theorems under scheduling algorithms.", style: TextStyle(color: Colors.grey, fontSize: 12)),
          ],
        ),
      ),
    );
  }

  Widget _buildActiveDeckPlayer(AppState appState, AppViewModel viewModel) {
    final curIdx = appState.activeDeckCardIndex;
    final card = appState.activeDeckCards[curIdx];

    return Scaffold(
      appBar: AppBar(
        title: Text("Spaced Review: ${curIdx + 1}/${appState.activeDeckCards.length}"),
        leading: IconButton(
          icon: const Icon(Icons.close),
          onPressed: () => viewModel.exitFlashcards(),
        ),
      ),
      body: Padding(
        padding: const EdgeInsets.all(24.0),
        child: Column(
          children: [
            Expanded(
              child: GestureDetector(
                onTap: () => viewModel.flipCard(),
                child: Container(
                  width: double.infinity,
                  padding: const EdgeInsets.all(24),
                  decoration: BoxDecoration(
                    gradient: const LinearGradient(
                      colors: [Color(0xFF1E1E2E), Color(0xFF131320)],
                      begin: Alignment.topCenter,
                      end: Alignment.bottomCenter,
                    ),
                    borderRadius: BorderRadius.circular(20),
                    border: Border.all(color: CosmicTheme.primaryPurple, width: 2),
                    boxShadow: [
                      BoxShadow(
                        color: CosmicTheme.primaryPurple.withOpacity(0.1),
                        blurRadius: 10,
                        spreadRadius: 2,
                      )
                    ],
                  ),
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Text(
                        appState.isDeckCardFlipped ? "EXAMINATION REVEALED" : "RECALL INQUIRY",
                        style: TextStyle(
                            fontSize: 11,
                            fontWeight: FontWeight.bold,
                            color: appState.isDeckCardFlipped ? Colors.amberAccent : CosmicTheme.primaryPurple,
                            letterSpacing: 1.5),
                      ),
                      const SizedBox(height: 32),
                      Text(
                        appState.isDeckCardFlipped ? card.backText : card.frontText,
                        style: const TextStyle(fontSize: 18, color: Colors.white, height: 1.4),
                        textAlign: TextAlign.center,
                      ),
                      const SizedBox(height: 48),
                      const Icon(Icons.touch_app, size: 24, color: Colors.grey),
                      const SizedBox(height: 6),
                      const Text("Tap card to flip over", style: TextStyle(fontSize: 10, color: Colors.grey)),
                    ],
                  ),
                ),
              ),
            ),
            const SizedBox(height: 32),

            if (!appState.isDeckCardFlipped) ...[
              const Text("Flip over card to self-rate recall capability", style: TextStyle(color: Colors.grey, fontSize: 13)),
              const SizedBox(height: 20),
            ] else ...[
              const Text("How accurately did you recall this concept?", style: TextStyle(color: Colors.white, fontSize: 13, fontWeight: FontWeight.bold)),
              const SizedBox(height: 16),
              Row(
                children: [
                  Expanded(
                    child: ElevatedButton(
                      onPressed: () => viewModel.rateCardDifficulty("Hard"),
                      style: ElevatedButton.styleFrom(backgroundColor: Colors.redAccent, foregroundColor: Colors.white),
                      child: const Text("HARD"),
                    ),
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: ElevatedButton(
                      onPressed: () => viewModel.rateCardDifficulty("Medium"),
                      style: ElevatedButton.styleFrom(backgroundColor: Colors.amberAccent, foregroundColor: Colors.black),
                      child: const Text("MEDIUM"),
                    ),
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: ElevatedButton(
                      onPressed: () => viewModel.rateCardDifficulty("Easy"),
                      style: ElevatedButton.styleFrom(backgroundColor: Colors.greenAccent, foregroundColor: Colors.black),
                      child: const Text("EASY"),
                    ),
                  ),
                ],
              ),
            ]
          ],
        ),
      ),
    );
  }
}
