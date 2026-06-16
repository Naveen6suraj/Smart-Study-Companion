import 'dart:convert';

class Course {
  final String id;
  final String title;
  final String description;
  final int timestamp;

  Course({
    required this.id,
    required this.title,
    required this.description,
    required this.timestamp,
  });

  factory Course.fromJson(Map<String, dynamic> json) => Course(
        id: json['id'] ?? '',
        title: json['title'] ?? '',
        description: json['description'] ?? '',
        timestamp: json['timestamp'] ?? DateTime.now().millisecondsSinceEpoch,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'description': description,
        'timestamp': timestamp,
      };
}

class Subject {
  final String id;
  final String courseId;
  final String title;
  final String code;
  final int lastStudied;

  Subject({
    required this.id,
    required this.courseId,
    required this.title,
    required this.code,
    required this.lastStudied,
  });

  factory Subject.fromJson(Map<String, dynamic> json) => Subject(
        id: json['id'] ?? '',
        courseId: json['courseId'] ?? '',
        title: json['title'] ?? '',
        code: json['code'] ?? '',
        lastStudied: json['lastStudied'] ?? DateTime.now().millisecondsSinceEpoch,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'courseId': courseId,
        'title': title,
        'code': code,
        'lastStudied': lastStudied,
      };
}

class NotesEntity {
  final String id;
  final String title;
  final String? documentId;
  final String noteType; // SHORT_NOTES, DETAILED_NOTES, EXAM_NOTES, REVISION_NOTES
  final String generatedContent;
  final int generatedAt;
  final int lastViewed;
  final String subject;
  final String unit;
  final bool favorite;
  final int viewCount;

  NotesEntity({
    required this.id,
    required this.title,
    this.documentId,
    required this.noteType,
    required this.generatedContent,
    required this.generatedAt,
    required this.lastViewed,
    required this.subject,
    required this.unit,
    this.favorite = false,
    this.viewCount = 0,
  });

  factory NotesEntity.fromJson(Map<String, dynamic> json) => NotesEntity(
        id: json['id'] ?? '',
        title: json['title'] ?? '',
        documentId: json['documentId'],
        noteType: json['noteType'] ?? 'SHORT_NOTES',
        generatedContent: json['generatedContent'] ?? '',
        generatedAt: json['generatedAt'] ?? DateTime.now().millisecondsSinceEpoch,
        lastViewed: json['lastViewed'] ?? DateTime.now().millisecondsSinceEpoch,
        subject: json['subject'] ?? '',
        unit: json['unit'] ?? '',
        favorite: json['favorite'] == true || json['favorite'] == 1,
        viewCount: json['viewCount'] ?? 0,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'documentId': documentId,
        'noteType': noteType,
        'generatedContent': generatedContent,
        'generatedAt': generatedAt,
        'lastViewed': lastViewed,
        'subject': subject,
        'unit': unit,
        'favorite': favorite,
        'viewCount': viewCount,
      };

  NotesEntity copyWith({
    String? id,
    String? title,
    String? documentId,
    String? noteType,
    String? generatedContent,
    int? generatedAt,
    int? lastViewed,
    String? subject,
    String? unit,
    bool? favorite,
    int? viewCount,
  }) =>
      NotesEntity(
        id: id ?? this.id,
        title: title ?? this.title,
        documentId: documentId ?? this.documentId,
        noteType: noteType ?? this.noteType,
        generatedContent: generatedContent ?? this.generatedContent,
        generatedAt: generatedAt ?? this.generatedAt,
        lastViewed: lastViewed ?? this.lastViewed,
        subject: subject ?? this.subject,
        unit: unit ?? this.unit,
        favorite: favorite ?? this.favorite,
        viewCount: viewCount ?? this.viewCount,
      );
}

class QuizEntity {
  final String id;
  final String title;
  final String subject;
  final String unit;
  final String topic;
  final String difficulty;
  final int questionCount;
  final int createdAt;
  final String? sourceDocumentId;
  final int score;
  final double percentage;
  final String completionStatus; // NOT_STARTED, IN_PROGRESS, COMPLETED

  QuizEntity({
    required this.id,
    required this.title,
    required this.subject,
    required this.unit,
    required this.topic,
    required this.difficulty,
    required this.questionCount,
    required this.createdAt,
    this.sourceDocumentId,
    this.score = 0,
    this.percentage = 0.0,
    this.completionStatus = 'NOT_STARTED',
  });

  factory QuizEntity.fromJson(Map<String, dynamic> json) => QuizEntity(
        id: json['id'] ?? '',
        title: json['title'] ?? '',
        subject: json['subject'] ?? '',
        unit: json['unit'] ?? '',
        topic: json['topic'] ?? '',
        difficulty: json['difficulty'] ?? 'Medium',
        questionCount: json['questionCount'] ?? 0,
        createdAt: json['createdAt'] ?? DateTime.now().millisecondsSinceEpoch,
        sourceDocumentId: json['sourceDocumentId'],
        score: json['score'] ?? 0,
        percentage: (json['percentage'] as num?)?.toDouble() ?? 0.0,
        completionStatus: json['completionStatus'] ?? 'NOT_STARTED',
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'subject': subject,
        'unit': unit,
        'topic': topic,
        'difficulty': difficulty,
        'questionCount': questionCount,
        'createdAt': createdAt,
        'sourceDocumentId': sourceDocumentId,
        'score': score,
        'percentage': percentage,
        'completionStatus': completionStatus,
      };

  QuizEntity copyWith({
    String? id,
    String? title,
    String? subject,
    String? unit,
    String? topic,
    String? difficulty,
    int? questionCount,
    int? createdAt,
    String? sourceDocumentId,
    int? score,
    double? percentage,
    String? completionStatus,
  }) =>
      QuizEntity(
        id: id ?? this.id,
        title: title ?? this.title,
        subject: subject ?? this.subject,
        unit: unit ?? this.unit,
        topic: topic ?? this.topic,
        difficulty: difficulty ?? this.difficulty,
        questionCount: questionCount ?? this.questionCount,
        createdAt: createdAt ?? this.createdAt,
        sourceDocumentId: sourceDocumentId ?? this.sourceDocumentId,
        score: score ?? this.score,
        percentage: percentage ?? this.percentage,
        completionStatus: completionStatus ?? this.completionStatus,
      );
}

class QuestionEntity {
  final String id;
  final String quizId;
  final String question;
  final String optionA;
  final String optionB;
  final String optionC;
  final String optionD;
  final String correctAnswer; // A, B, C, D
  final String explanation;
  final String difficulty;
  final String sourceCitation;
  final String questionType; // MCQ, TRUE_FALSE, VIVA, etc.
  String? userAns;

  QuestionEntity({
    required this.id,
    required this.quizId,
    required this.question,
    required this.optionA,
    required this.optionB,
    required this.optionC,
    required this.optionD,
    required this.correctAnswer,
    required this.explanation,
    required this.difficulty,
    required this.sourceCitation,
    required this.questionType,
    this.userAns,
  });

  factory QuestionEntity.fromJson(Map<String, dynamic> json) => QuestionEntity(
        id: json['id'] ?? '',
        quizId: json['quizId'] ?? '',
        question: json['question'] ?? json['text'] ?? '', // Handle fallback mapping
        optionA: json['optionA'] ?? '',
        optionB: json['optionB'] ?? '',
        optionC: json['optionC'] ?? '',
        optionD: json['optionD'] ?? '',
        correctAnswer: json['correctAnswer'] ?? '',
        explanation: json['explanation'] ?? '',
        difficulty: json['difficulty'] ?? 'Medium',
        sourceCitation: json['sourceCitation'] ?? '',
        questionType: json['questionType'] ?? 'MCQ',
        userAns: json['userAns'],
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'quizId': quizId,
        'question': question,
        'optionA': optionA,
        'optionB': optionB,
        'optionC': optionC,
        'optionD': optionD,
        'correctAnswer': correctAnswer,
        'explanation': explanation,
        'difficulty': difficulty,
        'sourceCitation': sourceCitation,
        'questionType': questionType,
        'userAns': userAns,
      };

  QuestionEntity copyWith({
    String? id,
    String? quizId,
    String? question,
    String? optionA,
    String? optionB,
    String? optionC,
    String? optionD,
    String? correctAnswer,
    String? explanation,
    String? difficulty,
    String? sourceCitation,
    String? questionType,
    String? userAns,
  }) =>
      QuestionEntity(
        id: id ?? this.id,
        quizId: quizId ?? this.quizId,
        question: question ?? this.question,
        optionA: optionA ?? this.optionA,
        optionB: optionB ?? this.optionB,
        optionC: optionC ?? this.optionC,
        optionD: optionD ?? this.optionD,
        correctAnswer: correctAnswer ?? this.correctAnswer,
        explanation: explanation ?? this.explanation,
        difficulty: difficulty ?? this.difficulty,
        sourceCitation: sourceCitation ?? this.sourceCitation,
        questionType: questionType ?? this.questionType,
        userAns: userAns ?? this.userAns,
      );
}

class FlashcardDeckEntity {
  final String id;
  final String title;
  final String subject;
  final String unit;
  final String topic;
  final String? sourceDocumentId;
  final int createdAt;
  final int cardCount;
  final double masteryLevel;

  FlashcardDeckEntity({
    required this.id,
    required this.title,
    required this.subject,
    required this.unit,
    required this.topic,
    this.sourceDocumentId,
    required this.createdAt,
    this.cardCount = 0,
    this.masteryLevel = 0.0,
  });

  factory FlashcardDeckEntity.fromJson(Map<String, dynamic> json) => FlashcardDeckEntity(
        id: json['id'] ?? '',
        title: json['title'] ?? '',
        subject: json['subject'] ?? '',
        unit: json['unit'] ?? '',
        topic: json['topic'] ?? '',
        sourceDocumentId: json['sourceDocumentId'],
        createdAt: json['createdAt'] ?? DateTime.now().millisecondsSinceEpoch,
        cardCount: json['cardCount'] ?? 0,
        masteryLevel: (json['masteryLevel'] as num?)?.toDouble() ?? 0.0,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'subject': subject,
        'unit': unit,
        'topic': topic,
        'sourceDocumentId': sourceDocumentId,
        'createdAt': createdAt,
        'cardCount': cardCount,
        'masteryLevel': masteryLevel,
      };

  FlashcardDeckEntity copyWith({
    String? id,
    String? title,
    String? subject,
    String? unit,
    String? topic,
    String? sourceDocumentId,
    int? createdAt,
    int? cardCount,
    double? masteryLevel,
  }) =>
      FlashcardDeckEntity(
        id: id ?? this.id,
        title: title ?? this.title,
        subject: subject ?? this.subject,
        unit: unit ?? this.unit,
        topic: topic ?? this.topic,
        sourceDocumentId: sourceDocumentId ?? this.sourceDocumentId,
        createdAt: createdAt ?? this.createdAt,
        cardCount: cardCount ?? this.cardCount,
        masteryLevel: masteryLevel ?? this.masteryLevel,
      );
}

class FlashcardEntity {
  final String id;
  final String deckId;
  final String frontText;
  final String backText;
  final String difficulty;
  final String sourceCitation;
  final int createdAt;
  final int reviewCount;
  final int successCount;
  final double easeFactor;
  final int repetitionCount;
  final int reviewInterval;
  final int nextReviewDate;
  final bool isBookmarked;
  final bool isFavorite;
  final String cardType;

  FlashcardEntity({
    required this.id,
    required this.deckId,
    required this.frontText,
    required this.backText,
    required this.difficulty,
    required this.sourceCitation,
    required this.createdAt,
    this.reviewCount = 0,
    this.successCount = 0,
    this.easeFactor = 2.5,
    this.repetitionCount = 0,
    this.reviewInterval = 0,
    required this.nextReviewDate,
    this.isBookmarked = false,
    this.isFavorite = false,
    this.cardType = 'Concept Cards',
  });

  factory FlashcardEntity.fromJson(Map<String, dynamic> json) => FlashcardEntity(
        id: json['id'] ?? '',
        deckId: json['deckId'] ?? '',
        frontText: json['frontText'] ?? json['front'] ?? '', // Support fallback mapping style
        backText: json['backText'] ?? json['back'] ?? '',
        difficulty: json['difficulty'] ?? 'Medium',
        sourceCitation: json['sourceCitation'] ?? '',
        createdAt: json['createdAt'] ?? DateTime.now().millisecondsSinceEpoch,
        reviewCount: json['reviewCount'] ?? 0,
        successCount: json['successCount'] ?? 0,
        easeFactor: (json['easeFactor'] as num?)?.toDouble() ?? 2.5,
        repetitionCount: json['repetitionCount'] ?? 0,
        reviewInterval: json['reviewInterval'] ?? 0,
        nextReviewDate: json['nextReviewDate'] ?? DateTime.now().millisecondsSinceEpoch,
        isBookmarked: json['isBookmarked'] == true || json['isBookmarked'] == 1,
        isFavorite: json['isFavorite'] == true || json['isFavorite'] == 1,
        cardType: json['cardType'] ?? 'Concept Cards',
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'deckId': deckId,
        'frontText': frontText,
        'backText': backText,
        'difficulty': difficulty,
        'sourceCitation': sourceCitation,
        'createdAt': createdAt,
        'reviewCount': reviewCount,
        'successCount': successCount,
        'easeFactor': easeFactor,
        'repetitionCount': repetitionCount,
        'reviewInterval': reviewInterval,
        'nextReviewDate': nextReviewDate,
        'isBookmarked': isBookmarked,
        'isFavorite': isFavorite,
        'cardType': cardType,
      };

  FlashcardEntity copyWith({
    String? id,
    String? deckId,
    String? frontText,
    String? backText,
    String? difficulty,
    String? sourceCitation,
    int? createdAt,
    int? reviewCount,
    int? successCount,
    double? easeFactor,
    int? repetitionCount,
    int? reviewInterval,
    int? nextReviewDate,
    bool? isBookmarked,
    bool? isFavorite,
    String? cardType,
  }) =>
      FlashcardEntity(
        id: id ?? this.id,
        deckId: deckId ?? this.deckId,
        frontText: frontText ?? this.frontText,
        backText: backText ?? this.backText,
        difficulty: difficulty ?? this.difficulty,
        sourceCitation: sourceCitation ?? this.sourceCitation,
        createdAt: createdAt ?? this.createdAt,
        reviewCount: reviewCount ?? this.reviewCount,
        successCount: successCount ?? this.successCount,
        easeFactor: easeFactor ?? this.easeFactor,
        repetitionCount: repetitionCount ?? this.repetitionCount,
        reviewInterval: reviewInterval ?? this.reviewInterval,
        nextReviewDate: nextReviewDate ?? this.nextReviewDate,
        isBookmarked: isBookmarked ?? this.isBookmarked,
        isFavorite: isFavorite ?? this.isFavorite,
        cardType: cardType ?? this.cardType,
      );
}

class ChatMessage {
  final int id;
  final String sessionType;
  final String sender;
  String text;
  final int timestamp;
  final String? payload;

  ChatMessage({
    this.id = 0,
    required this.sessionType,
    required this.sender,
    required this.text,
    required this.timestamp,
    this.payload,
  });

  factory ChatMessage.fromJson(Map<String, dynamic> json) => ChatMessage(
        id: json['id'] ?? 0,
        sessionType: json['sessionType'] ?? '',
        sender: json['sender'] ?? '',
        text: json['text'] ?? '',
        timestamp: json['timestamp'] ?? DateTime.now().millisecondsSinceEpoch,
        payload: json['payload'],
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'sessionType': sessionType,
        'sender': sender,
        'text': text,
        'timestamp': timestamp,
        'payload': payload,
      };
}

class VivaSessionEntity {
  final String id;
  final String title;
  final String subject;
  final String topic;
  final int startedAt;
  final int endedAt;
  final int duration;
  final int overallScore;
  final int confidenceScore;
  final int communicationScore;
  final int technicalScore;
  final String vivaMode;

  VivaSessionEntity({
    required this.id,
    required this.title,
    required this.subject,
    required this.topic,
    required this.startedAt,
    required this.endedAt,
    required this.duration,
    required this.overallScore,
    required this.confidenceScore,
    required this.communicationScore,
    required this.technicalScore,
    required this.vivaMode,
  });

  factory VivaSessionEntity.fromJson(Map<String, dynamic> json) => VivaSessionEntity(
        id: json['id'] ?? '',
        title: json['title'] ?? '',
        subject: json['subject'] ?? '',
        topic: json['topic'] ?? '',
        startedAt: json['startedAt'] ?? 0,
        endedAt: json['endedAt'] ?? 0,
        duration: json['duration'] ?? 0,
        overallScore: json['overallScore'] ?? 0,
        confidenceScore: json['confidenceScore'] ?? 0,
        communicationScore: json['communicationScore'] ?? 0,
        technicalScore: json['technicalScore'] ?? 0,
        vivaMode: json['vivaMode'] ?? 'TEXT',
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'subject': subject,
        'topic': topic,
        'startedAt': startedAt,
        'endedAt': endedAt,
        'duration': duration,
        'overallScore': overallScore,
        'confidenceScore': confidenceScore,
        'communicationScore': communicationScore,
        'technicalScore': technicalScore,
        'vivaMode': vivaMode,
      };
}

class StudyPlan {
  final String id;
  final String title;
  final String examDate;
  final double progress;
  final int timestamp;

  StudyPlan({
    required this.id,
    required this.title,
    required this.examDate,
    this.progress = 0.0,
    required this.timestamp,
  });

  factory StudyPlan.fromJson(Map<String, dynamic> json) => StudyPlan(
        id: json['id'] ?? '',
        title: json['title'] ?? '',
        examDate: json['examDate'] ?? '',
        progress: (json['progress'] as num?)?.toDouble() ?? 0.0,
        timestamp: json['timestamp'] ?? DateTime.now().millisecondsSinceEpoch,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'examDate': examDate,
        'progress': progress,
        'timestamp': timestamp,
      };
}

class StudyTask {
  final String id;
  final String planId;
  final String title;
  final String dueDate;
  final bool isCompleted;
  final String urgency;

  StudyTask({
    required this.id,
    required this.planId,
    required this.title,
    required this.dueDate,
    this.isCompleted = false,
    required this.urgency,
  });

  factory StudyTask.fromJson(Map<String, dynamic> json) => StudyTask(
        id: json['id'] ?? '',
        planId: json['planId'] ?? '',
        title: json['title'] ?? '',
        dueDate: json['dueDate'] ?? '',
        isCompleted: json['isCompleted'] == true || json['isCompleted'] == 1,
        urgency: json['urgency'] ?? 'Medium',
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'planId': planId,
        'title': title,
        'dueDate': dueDate,
        'isCompleted': isCompleted,
        'urgency': urgency,
      };

  StudyTask copyWith({
    String? id,
    String? planId,
    String? title,
    String? dueDate,
    bool? isCompleted,
    String? urgency,
  }) =>
      StudyTask(
        id: id ?? this.id,
        planId: planId ?? this.planId,
        title: title ?? this.title,
        dueDate: dueDate ?? this.dueDate,
        isCompleted: isCompleted ?? this.isCompleted,
        urgency: urgency ?? this.urgency,
      );
}

class AgentMemoryEntity {
  final String id;
  final String agentType;
  final String topic;
  final String summary;
  final int timestamp;

  AgentMemoryEntity({
    required this.id,
    required this.agentType,
    required this.topic,
    required this.summary,
    required this.timestamp,
  });

  factory AgentMemoryEntity.fromJson(Map<String, dynamic> json) => AgentMemoryEntity(
        id: json['id'] ?? '',
        agentType: json['agentType'] ?? '',
        topic: json['topic'] ?? '',
        summary: json['summary'] ?? '',
        timestamp: json['timestamp'] ?? DateTime.now().millisecondsSinceEpoch,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'agentType': agentType,
        'topic': topic,
        'summary': summary,
        'timestamp': timestamp,
      };
}
