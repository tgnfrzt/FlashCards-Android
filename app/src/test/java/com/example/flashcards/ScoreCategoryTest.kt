package com.example.flashcards

import com.example.flashcards.domain.model.ScoreCategory
import org.junit.Assert.*
import org.junit.Test

class ScoreCategoryTest {

    @Test fun `score 100 is CORRECT`()         { assertEquals(ScoreCategory.CORRECT,        ScoreCategory.fromScore(100)) }
    @Test fun `score 90 is CORRECT`()          { assertEquals(ScoreCategory.CORRECT,        ScoreCategory.fromScore(90))  }
    @Test fun `score 89 is MOSTLY_CORRECT`()   { assertEquals(ScoreCategory.MOSTLY_CORRECT, ScoreCategory.fromScore(89))  }
    @Test fun `score 70 is MOSTLY_CORRECT`()   { assertEquals(ScoreCategory.MOSTLY_CORRECT, ScoreCategory.fromScore(70))  }
    @Test fun `score 69 is PARTIAL`()          { assertEquals(ScoreCategory.PARTIAL,        ScoreCategory.fromScore(69))  }
    @Test fun `score 40 is PARTIAL`()          { assertEquals(ScoreCategory.PARTIAL,        ScoreCategory.fromScore(40))  }
    @Test fun `score 39 is INCORRECT`()        { assertEquals(ScoreCategory.INCORRECT,      ScoreCategory.fromScore(39))  }
    @Test fun `score 0 is INCORRECT`()         { assertEquals(ScoreCategory.INCORRECT,      ScoreCategory.fromScore(0))   }

    @Test
    fun `all scores 0-100 map to a category`() {
        for (score in 0..100) {
            val cat = ScoreCategory.fromScore(score)
            assertNotNull("Score $score should map to a category", cat)
        }
    }

    @Test
    fun `score categories have non-blank labels`() {
        ScoreCategory.entries.forEach { assertTrue(it.label.isNotBlank()) }
    }
}
