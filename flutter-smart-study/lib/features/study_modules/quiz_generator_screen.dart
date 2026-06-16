import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/providers/app_provider.dart';
import '../../core/theme/cosmic_theme.dart';

class QuizGeneratorScreen extends ConsumerStatefulWidget {
  const QuizGeneratorScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<QuizGeneratorScreen> createState() => _QuizGeneratorScreenState();
}

class _QuizGeneratorScreenState extends ConsumerState<QuizGeneratorScreen> {
  final _topicController = TextEditingController();

  @override
  Widget build(BuildContext context) {
    final appState = ref.watch(appViewModelProvider);
    final viewModel = ref.read(appViewModelProvider.notifier);

    if (appState.isGeneratingQuiz) {
      return _buildGeneratingView();
    }

    if (appState.activeQuiz != null && appState.activeQuestions.isNotEmpty) {
      if (appState.activeQuiz!.completionStatus == 'COMPLETED') {
        return _buildResultsView(appState, viewModel);
      }
      return _buildPlayerView(appState, viewModel);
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
                "DIAGNOSTIC ASSESSMENT",
                style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Colors.white),
              ),
              const SizedBox(height: 6),
              const Text(
                "Verify syllabus threshold criteria using interactive scenario questions with explanations.",
                style: TextStyle(fontSize: 12, color: Colors.grey),
              ),
              const SizedBox(height: 24),

              const Text("ENTER STUDY TOPIC FOR MOCK GENERATION", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
              const SizedBox(height: 10),
              TextField(
                controller: _topicController,
                decoration: InputDecoration(
                  hintText: "E.g. ACID Properties, Database Normalization Form, socket TCP parameters...",
                  filled: true,
                  fillColor: const Color(0xFF131320),
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                ),
                style: const TextStyle(color: Colors.white),
              ),
              const SizedBox(height: 24),

              if (appState.quizError.isNotEmpty) ...[
                Text(appState.quizError, style: const TextStyle(color: Colors.redAccent, fontSize: 13)),
                const SizedBox(height: 12),
              ],

              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: () {
                    if (_topicController.text.trim().isNotEmpty) {
                      viewModel.generateQuiz(_topicController.text.trim());
                    }
                  },
                  child: const Text("GENERATE ACTIVE MOCK EXAM"),
                ),
              ),

              const SizedBox(height: 40),
              const Text("PREVIOUS ASSESSMENT METRICS", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14, color: Colors.white70)),
              const SizedBox(height: 12),
              Expanded(
                child: appState.quizList.isEmpty
                    ? const Text("No logged assessments exist. Generate your initial board evaluation above.", style: TextStyle(color: Colors.grey, fontSize: 12))
                    : ListView.builder(
                        itemCount: appState.quizList.length,
                        itemBuilder: (context, index) {
                          final quiz = appState.quizList[index];
                          return Card(
                            margin: const EdgeInsets.only(bottom: 8),
                            child: ListTile(
                              title: Text(quiz.title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
                              subtitle: Text("Performance: ${quiz.score}/${quiz.questionCount} correct  •  ${quiz.percentage.toStringAsFixed(1)}% Accuracy"),
                              trailing: Icon(
                                quiz.percentage >= 80 ? Icons.stars : Icons.check_circle_outline,
                                color: quiz.percentage >= 80 ? Colors.amber : Colors.greenAccent,
                              ),
                              onTap: () async {
                                // Load historical quiz
                                final qList = ref.read(appViewModelProvider).activeQuestions;
                                viewModel.state = viewModel.state.copyWith(
                                  activeQuiz: quiz,
                                  activeQuestions: qList.where((element) => element.quizId == quiz.id).toList(),
                                  activeQuestionIndex: 0,
                                );
                              },
                            ),
                          );
                        },
                      ),
              ),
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
              "CURRICULUM DEPUTY ACTIVATING...",
              style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16, color: Colors.white, letterSpacing: 1.5),
            ),
            SizedBox(height: 8),
            Text("Developing custom scenario objectives, key benchmarks, and explanations.", style: TextStyle(color: Colors.grey, fontSize: 12)),
          ],
        ),
      ),
    );
  }

  Widget _buildPlayerView(AppState appState, AppViewModel viewModel) {
    final curIdx = appState.activeQuestionIndex;
    final question = appState.activeQuestions[curIdx];

    return Scaffold(
      appBar: AppBar(
        title: Text("Exam Play: ${curIdx + 1}/${appState.activeQuestions.length}"),
        centerTitle: true,
        actions: [
          Row(
            children: [
              const Icon(Icons.timer, size: 16, color: Colors.redAccent),
              const SizedBox(width: 4),
              Text(
                "${(appState.quizTimerSeconds / 60).floor()}:${(appState.quizTimerSeconds % 60).toString().padLeft(2, '0')}",
                style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold, fontSize: 14),
              ),
              const SizedBox(width: 16),
            ],
          )
        ],
        leading: IconButton(
          icon: const Icon(Icons.close),
          onPressed: () => viewModel.exitQuiz(),
        ),
      ),
      body: Padding(
        padding: const EdgeInsets.all(20.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Progress Bar
            LinearProgressIndicator(
              value: (curIdx + 1) / appState.activeQuestions.length,
              color: CosmicTheme.primaryPurple,
              backgroundColor: const Color(0xFF131320),
            ),
            const SizedBox(height: 24),

            // Question Box
            Text(
              question.question,
              style: const TextStyle(fontSize: 16, fontWeight: FontWeight.bold, color: Colors.white, height: 1.4),
            ),
            const SizedBox(height: 24),

            // Option Cards
            Expanded(
              child: ListView(
                children: [
                  _buildOptionCard(viewModel, question, 'A', question.optionA),
                  _buildOptionCard(viewModel, question, 'B', question.optionB),
                  _buildOptionCard(viewModel, question, 'C', question.optionC),
                  _buildOptionCard(viewModel, question, 'D', question.optionD),
                ],
              ),
            ),

            // Action Trigger Buttons
            SizedBox(
              width: double.infinity,
              child: ElevatedButton(
                onPressed: question.userAns != null
                    ? () => viewModel.nextQuestion()
                    : null,
                child: Text(curIdx == appState.activeQuestions.length - 1 ? "FINISH DIAGNOSIS" : "SUBMIT & NEXT"),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildOptionCard(AppViewModel viewModel, QuestionEntity question, String code, String text) {
    final isSelected = question.userAns == code;

    return GestureDetector(
      onTap: () {
        viewModel.submitQuestionAnswer(code);
      },
      child: Container(
        margin: const EdgeInsets.only(bottom: 12),
        padding: const EdgeInsets.all(16),
        decoration: BoxDecoration(
          color: isSelected ? const Color(0xFF2E2B43) : const Color(0xFF131320),
          border: Border.all(
            color: isSelected ? CosmicTheme.primaryPurple : const Color(0xFF2A283E),
            width: isSelected ? 2 : 1,
          ),
          borderRadius: BorderRadius.circular(12),
        ),
        child: Row(
          children: [
            Container(
              width: 32,
              height: 32,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                color: isSelected ? CosmicTheme.primaryPurple : const Color(0xFF2A283E),
              ),
              child: Center(
                child: Text(
                  code,
                  style: const TextStyle(fontWeight: FontWeight.bold, color: Colors.white),
                ),
              ),
            ),
            const SizedBox(width: 16),
            Expanded(
              child: Text(
                text,
                style: TextStyle(color: Colors.white, fontSize: 14, fontWeight: isSelected ? FontWeight.bold : FontWeight.normal),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildResultsView(AppState appState, AppViewModel viewModel) {
    final quiz = appState.activeQuiz!;

    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(24.0),
          child: Column(
            children: [
              const Icon(Icons.stars, color: Colors.amber, size: 72),
              const SizedBox(height: 16),
              const Text("EVALUATION MATRIX COMPLETE", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18, color: Colors.white, letterSpacing: -0.5)),
              const SizedBox(height: 4),
              Text(quiz.title, style: const TextStyle(color: Colors.grey, fontSize: 12)),
              const SizedBox(height: 24),

              // Score overview board
              Container(
                padding: const EdgeInsets.all(20),
                decoration: BoxDecoration(color: const Color(0xFF131320), borderRadius: BorderRadius.circular(16)),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceAround,
                  children: [
                    Column(
                      children: [
                        Text("${quiz.score}/${quiz.questionCount}", style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold, color: Colors.white)),
                        const Text("CORRECT OBJECTIVES", style: TextStyle(fontSize: 10, color: Colors.grey)),
                      ],
                    ),
                    Column(
                      children: [
                        Text("${quiz.percentage.toStringAsFixed(1)}%", style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold, color: Colors.greenAccent)),
                        const Text("ACCURACY RATING", style: TextStyle(fontSize: 10, color: Colors.grey)),
                      ],
                    )
                  ],
                ),
              ),
              const SizedBox(height: 16),

              Expanded(
                child: ListView.builder(
                  itemCount: appState.activeQuestions.length,
                  itemBuilder: (context, idx) {
                    final q = appState.activeQuestions[idx];
                    final correct = q.userAns == q.correctAnswer;

                    return Container(
                      margin: const EdgeInsets.only(bottom: 12),
                      padding: const EdgeInsets.all(14),
                      decoration: BoxDecoration(
                        color: const Color(0xFF161522),
                        border: Border.all(color: correct ? Colors.green.withOpacity(0.3) : Colors.red.withOpacity(0.3)),
                        borderRadius: BorderRadius.circular(10),
                      ),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Row(
                            children: [
                              Icon(correct ? Icons.check_circle : Icons.error, color: correct ? Colors.green : Colors.red, size: 18),
                              const SizedBox(width: 8),
                              Expanded(
                                child: Text(q.question, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white)),
                              ),
                            ],
                          ),
                          const SizedBox(height: 8),
                          Text("Your response: ${q.userAns}  •  Correct answer: ${q.correctAnswer}", style: const TextStyle(fontSize: 11, color: Colors.grey)),
                          const SizedBox(height: 6),
                          Text("Explanation: ${q.explanation}", style: const TextStyle(fontSize: 11, color: Color(0xFFCBD5E1), height: 1.3)),
                        ],
                      ),
                    );
                  },
                ),
              ),

              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: () => viewModel.exitQuiz(),
                  child: const Text("RETURN TO ASSESSMENT BASE"),
                ),
              )
            ],
          ),
        ),
      ),
    );
  }
}
