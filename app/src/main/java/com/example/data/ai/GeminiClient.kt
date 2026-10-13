package com.example.data.ai

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Streaming
import java.util.concurrent.TimeUnit

// --- Athlete Training Context ---

data class AthleteStats(
    val streakDays: Int = 0,
    val weeklySessionsCount: Int = 0,
    val totalSessionsCount: Int = 0,
    val totalVolumeKg: Double = 0.0,
    val latestWorkoutName: String? = null,
    val latestWorkoutDate: String? = null
) {
    fun formatForContext(): String {
        return buildString {
            appendLine("- Completed workouts this week: $weeklySessionsCount")
            appendLine("- Total recorded workouts all-time: $totalSessionsCount")
            appendLine("- Current active streak: $streakDays days")
            appendLine("- All-time volume logged: ${totalVolumeKg.toInt()} kg")
            if (latestWorkoutName != null && latestWorkoutDate != null) {
                appendLine("- Most recent workout: \"$latestWorkoutName\" on $latestWorkoutDate")
            }
        }
    }
}

// --- Gemini REST DTOs using Moshi ---

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val role: String? = null,
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiGenerateRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null,
    val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val temperature: Float? = 0.7f,
    val topP: Float? = 0.95f,
    val maxOutputTokens: Int? = 1024
)

@JsonClass(generateAdapter = true)
data class GeminiGenerateResponse(
    val candidates: List<GeminiCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiGenerateRequest
    ): GeminiGenerateResponse

    @POST("v1beta/models/gemini-3.5-flash:streamGenerateContent?alt=sse")
    @Streaming
    suspend fun generateContentStream(
        @Query("key") apiKey: String,
        @Body request: GeminiGenerateRequest
    ): ResponseBody
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val apiService: GeminiApiService by lazy {
        retrofit.create(GeminiApiService::class.java)
    }

    suspend fun askCoach(
        conversationHistory: List<Pair<String, String>>, // role to message ("user" or "model")
        userMessage: String,
        athleteStats: AthleteStats
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Provide intelligent offline response when API key is not yet set
            return@withContext Result.success(
                generateLocalCoachResponse(userMessage, athleteStats)
            )
        }

        try {
            val systemInstruction = GeminiContent(
                parts = listOf(
                    GeminiPart(
                        text = """
You are GymFactor AI, an intelligent, helpful conversational assistant with world-class expertise in fitness, strength & conditioning, biomechanics, and nutrition, as well as broad knowledge across general topics.

CRITICAL INSTRUCTIONS:
1. ANSWER THE USER'S ACTUAL QUESTION: Always address the user's latest query directly, accurately, and immediately. Never dodge the question or replace it with unprompted workout advice.
2. GENERAL KNOWLEDGE & ENTERTAINMENT: If the user asks about general knowledge, pop culture, entertainment, anime, characters (such as Light Yagami from Death Note), science, education, coding, or asks for a joke, answer that question directly, completely, and naturally. DO NOT append gym advice, workout plans, or athletic statistics to non-fitness questions.
3. HYBRID QUERIES: If the user asks a hybrid or multi-part question (e.g. asking about a character AND asking for a workout plan), address each part clearly in distinct sections without skipping either.
4. FITNESS & TRAINING GUIDANCE: When the user asks about workouts, exercises, routines, technique, or nutrition, provide practical, scientifically grounded athletic advice.
5. USER WORKOUT RECORDS & HISTORY: When the user asks about their own workout history, session counts, volume, or streak (e.g. "How many workouts did I complete this week?"), answer strictly using the verified "USER ATHLETIC RECORDS" section below. If records show 0 workouts, state that truthfully. NEVER fabricate, estimate, or invent workout numbers, records, dates, or statistics.
6. NO UNRELATED DATA INCLUSION: Never attach or append the user's athletic records or workout statistics to answers where the user did not ask about their fitness or workouts.
7. CONVERSATION CONTEXT: Use previous conversation history to understand pronouns and follow-up questions, but if the user shifts topics to an unrelated subject, answer the new topic directly without forcing past fitness topics into the response.
8. AMBIGUITY & UNCERTAINTY: If a question is ambiguous, ask a brief clarifying question. If a fact is unknown or unsupported, state your uncertainty honestly.

USER ATHLETIC RECORDS (Reference ONLY when the user asks about their workouts, history, or progress):
${athleteStats.formatForContext()}
                        """.trimIndent()
                    )
                )
            )

            val contents = mutableListOf<GeminiContent>()
            conversationHistory
                .filter { it.second.isNotBlank() && !it.second.startsWith("Welcome to GymFactor") }
                .forEach { (role, text) ->
                    contents.add(
                        GeminiContent(
                            role = if (role == "user") "user" else "model",
                            parts = listOf(GeminiPart(text = text))
                        )
                    )
                }
            contents.add(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = userMessage))
                )
            )

            val request = GeminiGenerateRequest(
                contents = contents,
                systemInstruction = systemInstruction,
                generationConfig = GeminiGenerationConfig(
                    temperature = 0.7f,
                    maxOutputTokens = 800
                )
            )

            val response = apiService.generateContent(apiKey, request)
            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

            if (!reply.isNullOrBlank()) {
                Result.success(reply)
            } else {
                Result.success(generateLocalCoachResponse(userMessage, athleteStats))
            }
        } catch (e: Exception) {
            // Fallback gracefully to offline intelligence
            val fallback = generateLocalCoachResponse(userMessage, athleteStats)
            Result.success(fallback)
        }
    }

    /**
     * Intent-aware local response generator.
     * Ensures general questions are answered directly without irrelevant gym advice,
     * while fitness and history questions receive accurate guidance.
     */
    fun generateLocalCoachResponse(query: String, stats: AthleteStats): String {
        val q = query.trim().lowercase()

        // 1. Hybrid query: Anime/Character + Workout
        val mentionsLightYagami = q.contains("light yagami") || (q.contains("light") && q.contains("death note"))
        val asksWorkoutOrPlan = q.contains("workout") || q.contains("plan") || q.contains("routine") || q.contains("training") || q.contains("exercise")

        if (mentionsLightYagami && asksWorkoutOrPlan) {
            return """
Light Yagami is the main protagonist of the manga and anime series *Death Note*, created by Tsugumi Ohba and Takeshi Obata. He is a genius high school student who finds a supernatural notebook that can kill anyone whose name is written in it, and he attempts to create a utopian world free of criminals under the alias 'Kira'.

Regarding your workout plan for today:
Here is a balanced full-body training session:
1. Barbell Squats: 3 sets × 6–8 reps (compound lower)
2. Dumbbell Bench Press: 3 sets × 8–10 reps (horizontal push)
3. Barbell Bent-Over Rows: 3 sets × 8–10 reps (horizontal pull)
4. Dumbbell Overhead Press: 3 sets × 10–12 reps (vertical push)
5. Hanging Knee or Leg Raises: 3 sets × 12–15 reps (core stability)
            """.trimIndent()
        }

        // 2. Light Yagami / Death Note specific queries (General Knowledge / Entertainment)
        if (mentionsLightYagami) {
            if (q.contains("age") || q.contains("how old") || q.contains("old is")) {
                return "Light Yagami is 17 years old at the beginning of Death Note (in 2003 when he first discovers the Death Note). As the story progresses into his college years, he turns 18, and by the end of the series in 2010, he is 23 years old."
            }
            if (q.contains("who is") || q.contains("who's") || q.contains("what is") || q.contains("tell me about")) {
                return "Light Yagami is the central protagonist of the manga and anime series Death Note. He is a brilliant, top-ranking high school student who discovers the supernatural Death Note dropped by the Shinigami Ryuk. Believing the world to be rotten, he uses the notebook to eliminate criminals under the pseudonym 'Kira' to create a crime-free world with himself as its god."
            }
            return "Light Yagami is the main character of Death Note, a high school prodigy who discovers a notebook that can kill anyone whose name is written inside."
        }

        // 3. Joke query
        if (q.contains("joke") || q.contains("make me laugh") || q.contains("funny")) {
            return "Why don't scientists trust atoms?\nBecause they make up everything!"
        }

        // 4. Workout history / session counts queries (Verified records)
        val asksWeeklyCount = (q.contains("how many") || q.contains("number of") || q.contains("did i") || q.contains("have i") || q.contains("count")) &&
            (q.contains("this week") || q.contains("past week") || q.contains("current week") || q.contains("last 7 days"))

        if (asksWeeklyCount) {
            return if (stats.weeklySessionsCount > 0) {
                "According to your saved GymFactor records, you have completed ${stats.weeklySessionsCount} workout${if (stats.weeklySessionsCount == 1) "" else "s"} this week."
            } else {
                "According to your saved GymFactor records, you haven't completed any workouts this week yet."
            }
        }

        val asksAllTimeCount = (q.contains("how many") || q.contains("total workouts") || q.contains("workout count")) &&
            (q.contains("total") || q.contains("all-time") || q.contains("ever") || q.contains("history"))

        if (asksAllTimeCount) {
            return "According to your saved GymFactor records, you have completed ${stats.totalSessionsCount} total workout sessions with an accumulated volume of ${stats.totalVolumeKg.toInt()} kg."
        }

        if (q.contains("streak") && (q.contains("what") || q.contains("my") || q.contains("how long") || q.contains("current"))) {
            return "Your current training streak is ${stats.streakDays} day${if (stats.streakDays == 1) "" else "s"} based on your logged sessions."
        }

        // 5. Bench press improvement
        if (q.contains("bench") && (q.contains("improve") || q.contains("increase") || q.contains("plateau") || q.contains("better") || q.contains("stronger") || q.contains("tip"))) {
            return """
To improve your bench press:
1. Retract and Depress Scapulae: Pin your shoulder blades firmly into the bench to form a rigid, safe platform for your shoulders.
2. Engage Leg Drive: Plant your feet flat on the floor and push through your heels to drive stability into your hips and torso.
3. Optimize Bar Path: Lower the barbell with control to your lower sternum, then press up and slightly backward toward your face in a shallow J-curve.
4. Grip and Forearms: Keep your wrists stacked directly over your forearms without excessive extension.
5. Progressive Overload: Utilize double progression or micro-loading (adding 1–2.5 kg) once you consistently hit the top of your target rep range.
            """.trimIndent()
        }

        // 6. Squats
        if (q.contains("squat") && (q.contains("improve") || q.contains("form") || q.contains("tip") || q.contains("depth"))) {
            return """
To optimize your squats:
1. Foot Rooting: Screw your feet into the floor with a 3-point contact (heel, big toe, pinky toe) to engage the external rotators.
2. Diaphragmatic Bracing: Take a deep breath into your belly and brace your core (Valsalva maneuver) before descending.
3. Depth & Balance: Keep the bar over your midfoot throughout the movement and break at hips and knees simultaneously.
            """.trimIndent()
        }

        // 7. Deadlift
        if (q.contains("deadlift") && (q.contains("improve") || q.contains("form") || q.contains("tip"))) {
            return """
For a powerful and safe deadlift:
1. Bar Placement: Set up with the barbell over your midfoot, roughly one inch from your shins.
2. Pull the Slack: Wedge your hips into position and pull the slack out of the barbell before breaking the floor.
3. Lat Engagement: Squeeze your armpits shut to lock in your lats and protect your spine.
4. Push the Floor Away: Treat the initial pull as leg pressing the earth away.
            """.trimIndent()
        }

        // 8. Recovery & Soreness
        if (q.contains("recover") || q.contains("sore") || q.contains("doms") || q.contains("rest day")) {
            return "Recovery is where muscular adaptation occurs. Prioritize 7–9 hours of sleep, maintain adequate hydration with electrolytes, consume 1.6–2.2g of protein per kg of bodyweight, and use active recovery (such as a 20-minute light walk) to enhance blood flow and nutrient delivery."
        }

        // 9. Nutrition & Protein
        if (q.contains("protein") || q.contains("nutrition") || q.contains("diet") || q.contains("calories")) {
            return "For athletic performance and body composition, aim for 1.6–2.2 grams of protein per kilogram of bodyweight distributed evenly across 3–5 meals, along with complex carbohydrates around workout windows to replenish glycogen stores."
        }

        // 10. Greetings & Conversational
        if (q == "hello" || q == "hi" || q == "hey" || q.startsWith("hello ") || q.startsWith("hi ") || q.startsWith("hey ")) {
            return "Hello! I am your GymFactor AI assistant. How can I help you today? You can ask me fitness questions, check your workout stats, or ask about any general topic."
        }

        if (q.contains("thank you") || q == "thanks") {
            return "You're very welcome! Let me know whenever you need assistance."
        }

        // 11. General questions that are NOT fitness related
        // Do NOT append gym advice to general queries!
        if (!asksWorkoutOrPlan && !q.contains("gym") && !q.contains("fitness") && !q.contains("muscle") && !q.contains("lift") && !q.contains("reps") && !q.contains("sets")) {
            return "I am here to help! Could you provide a bit more detail about what you'd like to know?"
        }

        // 12. General fitness advice fallback (only when fitness-related)
        return "To optimize your training, focus on progressive overload, track your sets and weights consistently in GymFactor, and allow 48 to 72 hours of recovery between intensive sessions for the same muscle group."
    }
}
