package com.example.domain.model

enum class MarketCategory(val displayName: String, val apiValue: String) {
    POLITICS("POLITICS", "Politics"),
    ECONOMY("ECONOMY", "Economy"),
    SPORTS("SPORTS", "Sports"),
    TECHNOLOGY("TECHNOLOGY", "Technology");

    companion object {
        fun fromString(value: String): MarketCategory {
            return entries.find { 
                it.name.equals(value, ignoreCase = true) || 
                it.displayName.equals(value, ignoreCase = true) || 
                it.apiValue.equals(value, ignoreCase = true) 
            } ?: ECONOMY
        }
    }
}

enum class SortOption(val displayName: String) {
    MOST_ACTIVE("Most Active"),
    ENDING_SOON("Ending Soon"),
    MOST_VOTES("Most Votes"),
    NEWEST("Newest");

    companion object {
        fun fromString(value: String): SortOption {
            return entries.find { it.displayName.equals(value, ignoreCase = true) } ?: MOST_ACTIVE
        }
    }
}

enum class TimeRange(val displayName: String) {
    ALL_TIME("All Time"),
    PAST_24_HOURS("Past 24 Hours"),
    PAST_7_DAYS("Past 7 Days"),
    PAST_30_DAYS("Past 30 Days");

    companion object {
        fun fromString(value: String): TimeRange {
            return entries.find { it.displayName.equals(value, ignoreCase = true) } ?: ALL_TIME
        }
    }
}

enum class OutcomeType(val value: String, val displayName: String) {
    BINARY("yes_no", "Yes / No"),
    MULTIPLE("multiple", "Multiple");

    companion object {
        fun fromString(value: String): OutcomeType {
            return entries.find { it.value.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true) } ?: BINARY
        }
    }
}

enum class ApprovalState(
    val index: Int, 
    val displayName: String, 
    val fraction: String, 
    val description: String
) {
    SUBMITTED(0, "Submitted", "1/4", "Your market has been submitted and is now under review."),
    UNDER_REVIEW(1, "Under Review", "2/4", "Our moderators are verifying compliance. This usually takes under 24 hours."),
    APPROVED(2, "Approved", "3/4", "Your market was approved and is now active for predictive trades!"),
    REJECTED(3, "Rejected", "4/4", "We couldn't approve your market. The validation criteria was too ambiguous.");

    companion object {
        fun fromIndex(index: Int): ApprovalState {
            return entries.find { it.index == index } ?: SUBMITTED
        }
    }
}
