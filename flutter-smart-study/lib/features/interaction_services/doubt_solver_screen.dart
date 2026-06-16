import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/theme/cosmic_theme.dart';

class DoubtSolverScreen extends ConsumerStatefulWidget {
  const DoubtSolverScreen({Key? key}) : super(key: key);

  @override
  ConsumerState<DoubtSolverScreen> createState() => _DoubtSolverScreenState();
}

class _DoubtSolverScreenState extends ConsumerState<DoubtSolverScreen> {
  final _inputController = TextEditingController();
  String _solutionOutput = '';
  bool _isLoading = false;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(20.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const Text(
                "TEXTBOOK DOUBT SOLVER",
                style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold, color: Colors.white),
              ),
              const SizedBox(height: 6),
              const Text(
                "Upload homework questions, textbook snippets, or formulation issues for instant step-by-step resolution details.",
                style: TextStyle(fontSize: 12, color: Colors.grey),
              ),
              const SizedBox(height: 20),

              if (_solutionOutput.isEmpty) ...[
                Expanded(
                  child: SingleChildScrollView(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text("INPUT YOUR ACADEMIC QUESTION STATEMENT", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 13, color: Colors.white70)),
                        const SizedBox(height: 10),
                        TextField(
                          controller: _inputController,
                          maxLines: 5,
                          decoration: InputDecoration(
                            hintText: "E.g. Let R(A,B,C,D) be a relational schema with functional dependencies: A->B, B->C. Decompose into BCNF...",
                            filled: true,
                            fillColor: const Color(0xFF131320),
                            border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                          ),
                          style: const TextStyle(color: Colors.white, fontSize: 13),
                        ),
                        const SizedBox(height: 24),

                        // Image attachment simulator
                        Container(
                          padding: const EdgeInsets.all(16),
                          decoration: BoxDecoration(
                            color: const Color(0xFF131320),
                            borderRadius: BorderRadius.circular(12),
                            border: Border.all(color: const Color(0xFF2E2B43)),
                          ),
                          child: Row(
                            children: [
                              const Icon(Icons.camera_alt, color: CosmicTheme.primaryPurple),
                              const SizedBox(width: 16),
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    const Text("SIMULATE PHOTO ATTACHMENT", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 12, color: Colors.white)),
                                    const SizedBox(height: 2),
                                    Text("Simulates snap-grabbing question panels.", style: TextStyle(color: Colors.white.withOpacity(0.5), fontSize: 10)),
                                  ],
                                ),
                              ),
                              ElevatedButton(
                                onPressed: () {
                                  ScaffoldMessenger.of(context).showSnackBar(
                                    const SnackBar(content: Text("Camera attached textbook screenshot captured successfully.")),
                                  );
                                },
                                style: ElevatedButton.styleFrom(
                                  padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
                                  textStyle: const TextStyle(fontSize: 11),
                                ),
                                child: const Text("ATTACH"),
                              )
                            ],
                          ),
                        ),
                        const SizedBox(height: 32),

                        if (_isLoading) ...[
                          const Center(
                            child: Column(
                              children: [
                                CircularProgressIndicator(color: CosmicTheme.primaryPurple),
                                SizedBox(height: 12),
                                Text("Developing step resolution grids...", style: TextStyle(color: Colors.grey)),
                              ],
                            ),
                          )
                        ] else ...[
                          SizedBox(
                            width: double.infinity,
                            child: ElevatedButton(
                              onPressed: () {
                                if (_inputController.text.trim().isNotEmpty) {
                                  setState(() {
                                    _isLoading = true;
                                  });
                                  Future.delayed(const Duration(seconds: 2), () {
                                    setState(() {
                                      _isLoading = false;
                                      _solutionOutput = """
### STEP-BY-STEP RESOLUTION DECOMPOSITION
**Query Submitted:** "${_inputController.text}"

1. **Rule of FD transitivity:** Given A->B and B->C, we establish A->C (via transition).
2. **Key detection:** The candidate unique key identifying all attributes is **{A}**.
3. **Boyce-Codd Normal Form evaluation:** BCNF requires that for any FD X->Y, X must be a superkey.
   - For A->B, A is indeed a superkey (Satisfied).
   - For B->C, B is not a superkey (Violation detected!).
4. **BCNF Decomposition Steps:**
   - Create schema R1 = (B, C) with key {B}.
   - Create schema R2 = (A, B, D) with key {A}.
   - **Conclusion:** Decomposed into relational tables: **R1(B, C)** and **R2(A, B, D)**, satisfying frictionless BCNF attributes rules.
                                      """;
                                    });
                                  });
                                }
                              },
                              child: const Text("SOLVE MY DOUBT INSTANTLY"),
                            ),
                          ),
                        ],
                      ],
                    ),
                  ),
                )
              ] else ...[
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    IconButton(
                      icon: const Icon(Icons.arrow_back),
                      onPressed: () {
                        setState(() {
                          _solutionOutput = '';
                        });
                      },
                    ),
                    IconButton(
                      icon: const Icon(Icons.verified, color: Colors.greenAccent),
                      onPressed: () {},
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                Expanded(
                  child: Container(
                    width: double.infinity,
                    padding: const EdgeInsets.all(16),
                    decoration: BoxDecoration(color: const Color(0xFF131320), borderRadius: BorderRadius.circular(16)),
                    child: SingleChildScrollView(
                      child: Text(
                        _solutionOutput,
                        style: const TextStyle(color: Colors.white, fontSize: 13, height: 1.4, fontFamily: 'monospace'),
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
