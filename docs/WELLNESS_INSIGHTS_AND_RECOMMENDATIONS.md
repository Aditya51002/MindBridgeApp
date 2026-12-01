# Wellness Insights & Recommendations

## Feature Overview
The Wellness Insights and Recommendations feature provides users with a comprehensive view of their well-being and study habits. It aggregates data from Mood Check-ins, Stress Assessments, and Study Sessions to generate personalized, rule-based recommendations. It focuses on identifying patterns in the user's routine without making medical claims or clinical diagnoses.

## Data Sources
- **Mood Check-ins:** `MoodDao` retrieves daily mood records, calculating average intensity and missing days.
- **Stress Assessments:** `AssessmentDao` provides historical stress scores and categories to detect heightened stress periods.
- **Study Planner:** `PlannerDao` supplies completed study sessions and scheduled tasks to calculate focus time and task completion rates.

## Aggregation Logic
The data aggregation layer acts as a mediator between the local database and the recommendation engine.
- **Metrics and Formulas:**
  - `MoodSummary`: Average mood intensity (sum of intensities / count), mood distribution map (frequencies of each mood type).
  - `StressSummary`: Latest assessment score and category, plus the previous score for historical comparison.
  - `StudySummary`: Total focused time (excluding paused time) from completed sessions, and a count of planned vs. completed tasks for the active date range.
- **Date Range Handling:** Aggregations are strictly scoped to the user-selected date range (Last 7, 30, or 90 days), with start and end times dynamically calculated in epoch milliseconds and converted to local calendar dates when required.

## Pattern Detection Rules & Threshold Configuration
The `WellnessRecommendationEngine` implements transparent, rule-based pattern analysis:
1. **Academic Workload:** Detects if `plannedTasks > 3` and the completion ratio (`completedTasks / plannedTasks`) is less than 0.5 (50%).
2. **Repeated Low Mood:** Detects if `averageIntensity <= 2.5` across at least 3 check-ins within the selected period.
3. **High Stress:** Detects if the latest stress assessment category falls into Elevated or High Stress.
4. **Balanced Routine:** Detects if the user has completed at least 3 study sessions with an average focus time of 20 minutes or more per session.

## Recommendation Rules and Lifecycle
- **Deduplication Strategy:** Recommendations are uniquely identified and deduplicated based on `userId`, `ruleId`, and `relatedPeriodStart`. If a recommendation for a specific rule and time period already exists, it is not regenerated.
- **Recommendation Lifecycle:**
  - **ACTIVE:** The recommendation has been generated and is visible on the dashboard.
  - **COMPLETED:** The user marked the action as done.
  - **DISMISSED:** The user dismissed the recommendation.
  - Users can view their completed and dismissed recommendations in the "Recommendation History" section.
- **Privacy Considerations:** All data is calculated locally on the device using Room. No wellness data is transmitted to external servers.

## Database Changes and Migrations
- Added `WellnessRecommendationEntity` and `RecommendationDao` to persist generated recommendations.
- Implemented `MIGRATION_4_5` in `CalmWeekDatabase` to safely create the `wellness_recommendations` table and associated indices for fast querying by user and period.

## Known Limitations
- The system relies heavily on the user consistently logging their data. Incomplete or missing data might result in fewer or less accurate recommendations.
- **Disclaimer:** The generated recommendations are general wellness suggestions to encourage healthy habits and are *not* clinical assessments or medical advice.

## Testing Instructions
1. Navigate to the Insights Dashboard via the "Wellness Insights" card on the Home Screen.
2. Toggle the Date Range (7, 30, 90 days) and observe changes in the summary metrics.
3. Trigger recommendations by creating heavily skewed data (e.g., plan 10 tasks but complete 0 to trigger the Academic Workload recommendation).
4. Click "Complete" or "Dismiss" on a recommendation, then view it in the "Recommendation History" section.
