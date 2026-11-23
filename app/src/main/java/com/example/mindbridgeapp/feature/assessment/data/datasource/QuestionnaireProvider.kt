package com.example.mindbridgeapp.feature.assessment.data.datasource

import com.example.mindbridgeapp.feature.assessment.domain.model.Question
import com.example.mindbridgeapp.feature.assessment.domain.model.QuestionCategory

object QuestionnaireProvider {

    val questions: List<Question> = listOf(
        Question(
            id = "q_academic_workload",
            number = 1,
            category = QuestionCategory.ACADEMIC_WORKLOAD,
            text = "How often do you feel overwhelmed by the amount of course material you need to study?"
        ),
        Question(
            id = "q_exam_pressure",
            number = 2,
            category = QuestionCategory.EXAM_PRESSURE,
            text = "How often do you experience worry or tension when thinking about upcoming exams or grades?"
        ),
        Question(
            id = "q_sleep_rest",
            number = 3,
            category = QuestionCategory.SLEEP_REST,
            text = "How often do you find it difficult to get restful sleep or maintain a regular sleep schedule?"
        ),
        Question(
            id = "q_concentration",
            number = 4,
            category = QuestionCategory.CONCENTRATION,
            text = "How often do you struggle to stay focused or maintain concentration during study sessions?"
        ),
        Question(
            id = "q_emotional_tension",
            number = 5,
            category = QuestionCategory.EMOTIONAL_TENSION,
            text = "How often do you feel emotionally tense or irritable when managing academic deadlines?"
        ),
        Question(
            id = "q_time_management",
            number = 6,
            category = QuestionCategory.TIME_MANAGEMENT,
            text = "How often do you find it challenging to balance study time with personal rest or hobbies?"
        ),
        Question(
            id = "q_motivation",
            number = 7,
            category = QuestionCategory.MOTIVATION,
            text = "How often do you feel a lack of energy or motivation to start your planned study tasks?"
        ),
        Question(
            id = "q_social_support",
            number = 8,
            category = QuestionCategory.SOCIAL_SUPPORT,
            text = "How often do you feel you lack someone to talk to or seek support from when feeling stressed?"
        ),
        Question(
            id = "q_fatigue",
            number = 9,
            category = QuestionCategory.FATIGUE,
            text = "How often do you feel mentally or physically exhausted at the end of a study day?"
        ),
        Question(
            id = "q_relaxation",
            number = 10,
            category = QuestionCategory.RELAXATION,
            text = "How often do you find it hard to unwind and stop thinking about schoolwork during free time?"
        )
    )
}
