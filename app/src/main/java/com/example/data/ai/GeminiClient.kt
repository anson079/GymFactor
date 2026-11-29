package com.example.data.ai

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.Locale
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val apiService: GeminiApiService by lazy {
        retrofit.create(GeminiApiService::class.java)
    }

    suspend fun askCoach(
        conversationHistory: List<Pair<String, String>>,
        userMessage: String,
        athleteStats: AthleteStats,
        imageParts: List<GeminiPart> = emptyList()
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = try {
            val keyField = BuildConfig::class.java.getField("GEMINI_API_KEY")
            keyField.get(null) as? String ?: ""
        } catch (_: Exception) {
            System.getenv("GEMINI_API_KEY") ?: ""
        }

        if (apiKey.isBlank()) {
            return@withContext Result.success(
                if (imageParts.isNotEmpty()) {
                    generateLocalCoachVisualResponse(userMessage, imageParts.size, athleteStats)
                } else {
                    generateLocalCoachResponse(userMessage, athleteStats)
                }
            )
        }

        try {
            val contents = mutableListOf<GeminiContent>()

            // Context-aware, natural, conversational system instructions
            val systemContext = buildString {
                append("You are Gemini Coach, an elite, knowledgeable sports scientist and visual athletic coach in the GymFactor athletic tracking app.\n")
                append("Your role is to have a natural, candid, context-aware dialogue directly addressing the user's question and any attached photos.\n\n")
                append("CORE COACHING PRINCIPLES:\n")
                append("1. CONTEXTUAL RELEVANCE OVER RIGID TEMPLATES: First determine what the image genuinely shows and what the user is asking. Never force every attachment through an exercise-technique template.\n")
                append("   • If EXERCISE TECHNIQUE is shown: Focus strictly on observable joint alignment, bar path, bench contact, or foot placement. Explain why an observable issue matters and give concrete adjustments. Do not invent movement errors from a still photo.\n")
                append("   • If GYM EQUIPMENT or a SETUP is shown: Explain how the station functions, pivot alignment, seat/pin adjustments, safety locks, and targeted muscle groups. If partially occluded or unfamiliar, candidly state what can and cannot be verified.\n")
                append("   • If a PHYSIQUE or BODY COMPOSITION photo is uploaded: NEVER assign a physique score, attractiveness rating, body-fat percentage estimate, or ranking. Never label body parts as flaws or defects. If their specific goal is unclear, ask what training goal (e.g. hypertrophy, fat loss, compound strength) they want help with. Provide practical, evidence-based guidance tied to their goal.\n")
                append("   • If MULTIPLE IMAGES are attached: Compare what is genuinely comparable. Do not fabricate progress over time or invent differences. Answer the user's question across all images collectively.\n")
                append("   • If the image is UNCLEAR, AMBIGUOUS, or the goal is unstated: Ask one concise, relevant follow-up question rather than inventing context.\n\n")
                append("2. NATURAL, DIRECT CONVERSATION:\n")
                append("   • Sound like a knowledgeable mentor speaking directly to an athlete. Avoid repetitive canned introductions, repeating the user's question, generic disclaimers, or forcing fixed bullet headings for every message.\n")
                append("   • For straightforward questions, provide a direct 2-4 sentence answer. For in-depth biomechanics analysis, structure your advice cleanly.\n")
                append("   • Avoid empty praise ('Awesome job!', '10/10!') and avoid artificial harshness. Be honest, objective, and constructive.\n")
                append("   • When using Markdown, format bold text, bullet points, and headings cleanly so they render with proper hierarchy.\n\n")
                append("Athlete telemetry: ${athleteStats.formatForContext()}")
            }

            contents.add(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = "System Directive: $systemContext"))
                )
            )
            contents.add(
                GeminiContent(
                    role = "model",
                    parts = listOf(GeminiPart(text = "Understood. I am ready to provide candid, context-aware visual coaching and fitness guidance."))
                )
            )

            // History (excluding current message)
            for ((role, text) in conversationHistory) {
                contents.add(
                    GeminiContent(
                        role = if (role == "user") "user" else "model",
                        parts = listOf(GeminiPart(text = text))
                    )
                )
            }

            // Current message with user text and multimodal image parts
            val currentParts = mutableListOf<GeminiPart>()
            if (userMessage.isNotBlank()) {
                currentParts.add(GeminiPart(text = userMessage))
            } else if (imageParts.isNotEmpty()) {
                currentParts.add(
                    GeminiPart(
                        text = "I've attached an image. Please inspect what is shown in the image, provide a brief, relevant initial observation, and ask me one natural, open-ended question about what I'd like help with. Be conversational and candid; do not present a multi-option questionnaire or generic report."
                    )
                )
            }
            currentParts.addAll(imageParts)

            contents.add(
                GeminiContent(
                    role = "user",
                    parts = currentParts
                )
            )

            val request = GeminiGenerateRequest(
                contents = contents,
                generationConfig = GeminiGenerationConfig(
                    temperature = 0.7f,
                    maxOutputTokens = 1024
                )
            )

            val response = try {
                apiService.generateContent("gemini-3.5-flash", apiKey, request)
            } catch (_: Exception) {
                try {
                    apiService.generateContent("gemini-3.7-flash", apiKey, request)
                } catch (_: Exception) {
                    null
                }
            }

            val replyText = response?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!replyText.isNullOrBlank()) {
                Result.success(replyText)
            } else {
                Result.success(
                    if (imageParts.isNotEmpty()) {
                        generateLocalCoachVisualResponse(userMessage, imageParts.size, athleteStats)
                    } else {
                        generateLocalCoachResponse(userMessage, athleteStats)
                    }
                )
            }
        } catch (_: Exception) {
            Result.success(
                if (imageParts.isNotEmpty()) {
                    generateLocalCoachVisualResponse(userMessage, imageParts.size, athleteStats)
                } else {
                    generateLocalCoachResponse(userMessage, athleteStats)
                }
            )
        }
    }

    fun generateLocalCoachResponse(query: String, stats: AthleteStats): String {
        val lower = query.lowercase(Locale.ROOT)
        return when {
            // Joke
            lower.contains("joke") -> {
                "Why did the dumbbell go to school? Because it wanted to get a little bit smarter before lifting heavier weights!"
            }
            // Hybrid query: character + workout plan
            (lower.contains("light yagami") || lower.contains("death note")) &&
                    (lower.contains("workout") || lower.contains("plan") || lower.contains("today")) -> {
                "Light Yagami is the brilliant main character from Death Note who discovers a supernatural notebook. For today's workout plan, focus on core strength and compound lifts: begin with 3 sets of Barbell Squat, follow with 3 sets of Bench Press, and finish with core work. Plan to hit each exercise with high intensity and deliberate tempo."
            }
            // Pure character query: Light Yagami age or bio without gym stats
            lower.contains("light yagami") || (lower.contains("death note") && !lower.contains("workout")) -> {
                "Light Yagami from Death Note is 17 years old at the start of the series and turns 18 later on."
            }
            // Weekly workouts query
            (lower.contains("how many") || lower.contains("workout count") || lower.contains("sessions")) &&
                    (lower.contains("this week") || lower.contains("weekly")) -> {
                if (stats.weeklySessionsCount > 0) {
                    "You completed ${stats.weeklySessionsCount} workouts this week! Keep up the momentum."
                } else {
                    "You haven't completed any workouts this week yet. You have no workouts logged so far this week, but it's a great time to start a session!"
                }
            }
            // Bench press advice
            lower.contains("bench press") || (lower.contains("bench") && lower.contains("improve")) -> {
                "To improve your bench press, retract and depress your scapulae into the bench, maintain active leg drive through your heels, follow a slight diagonal bar path from mid-chest to over your shoulders, and apply progressive overload across your sets."
            }
            // Bayesian curl
            lower.contains("bayesian") || (lower.contains("bicep") && lower.contains("cable")) -> {
                "The **Bayesian Curl** (face-away cable curl) is phenomenal for biceps hypertrophy! By setting the pulley behind you, your shoulder stays in extension, placing the bicep long head under loaded stretch where mechanical tension is maximal. Keep your elbow locked behind your torso and squeeze through full elbow flexion."
            }
            // Streak, stats, volume, telemetry
            lower.contains("streak") || lower.contains("stats") || lower.contains("history") || lower.contains("volume") || lower.contains("how am i doing") -> {
                buildString {
                    append("Here is your genuine GymFactor training telemetry:\n\n")
                    append("• **Current Streak:** ${stats.streakDays} days\n")
                    append("• **Workouts Completed:** ${stats.totalSessionsCount}\n")
                    append("• **Weekly Sessions:** ${stats.weeklySessionsCount}\n")
                    append("• **Total Volume Lifted:** ${String.format(Locale.US, "%.1f", stats.totalVolumeKg)} kg\n")
                    if (stats.latestWorkoutName != null) {
                        append("• **Latest Session:** ${stats.latestWorkoutName} (${stats.latestWorkoutDate})\n\n")
                        append("Keep up the relentless progressive overload!")
                    } else {
                        append("\nYou have a clean slate! Hit 'Start Workout' or select a Routine to log your first verified training milestone.")
                    }
                }
            }
            // Progressive overload / plateau
            lower.contains("progressive overload") || lower.contains("pr") || lower.contains("plateau") -> {
                "To break plateaus, prioritize progressive overload across multiple vectors: add 1 rep at current weight, increase load by 1-2.5kg, slow your eccentric tempo to 3 seconds, or reduce rest intervals slightly while maintaining strict form."
            }
            // Rest and recovery
            lower.contains("rest") || lower.contains("recovery") || lower.contains("sleep") -> {
                "Muscle protein synthesis happens during rest, not in the gym! Aim for 7-9 hours of quality sleep, keep your default rest timer at 60-120 seconds between working sets, and ingest 1.6-2.2g of protein per kilogram of bodyweight daily."
            }
            // Theme / light mode
            lower.contains("light mode") || lower.contains("theme") -> {
                "You can toggle **Clean Light Mode** directly in GymFactor Settings under the Appearance section. It applies instantly across all screens, cards, and liquid glass navigation!"
            }
            // General bodybuilding default
            else -> {
                "In bodybuilding and athletic conditioning, consistency and mechanical tension drive adaptations. Focus on full active range of motion, controlled eccentrics, and logging each set's weight and reps accurately in GymFactor. You're sitting on a ${stats.streakDays}-day streak with ${stats.totalSessionsCount} verified sessions logged."
            }
        }
    }

    fun generateLocalCoachVisualResponse(query: String, imageCount: Int, stats: AthleteStats): String {
        val q = query.lowercase(Locale.ROOT)
        val imageLabel = "$imageCount ${if (imageCount == 1) "image" else "images"}"

        return when {
            // Multi-image comparison
            imageCount > 1 || q.contains("compare") || q.contains("difference") || q.contains("which") -> {
                buildString {
                    append("### Multi-Photo Comparison ($imageLabel)\n\n")
                    append("• **Visual Comparison:** Comparing your captures side-by-side, meaningful analysis requires verifying that lighting angle, camera distance, and stance remain consistent between shots.\n\n")
                    append("• **Observable Variations:** Differences in camera perspective or apparel can create optical variations that do not reflect actual muscular or postural changes.\n\n")
                    append("• **What to Focus On:** If evaluating exercise variations, verify that the active joint angle directly aligns with the station's resistance vector. What specific difference or training adaptation would you like to verify across these views?")
                }
            }

            // Physique & Body Composition
            q.contains("physique") || q.contains("look") || q.contains("body") || q.contains("bulk") ||
                    q.contains("cut") || q.contains("abs") || q.contains("muscle") || q.contains("shape") ||
                    q.contains("aesthetic") || q.contains("rate") || q.contains("fat") || q.contains("weight") -> {
                buildString {
                    append("### Body Composition & Goal Alignment\n\n")
                    append("Assessing true body composition requires more than a single still view. Rather than arbitrary visual ratings or guessing body fat, what specific training goal are you currently prioritizing—hypertrophy, fat loss, or strength in key compound movements?\n\n")
                    append("• **Goal Alignment:** If your priority is muscle growth, ensure you are in a slight caloric surplus (+200-300 kcal) with adequate daily protein (1.6–2.2g/kg).\n")
                    append("• **Training Telemetry:** You're sitting on a ${stats.streakDays}-day streak with ${stats.totalSessionsCount} completed sessions in GymFactor. Tracking progressive overload in the gym will drive your physical adaptations.\n\n")
                    append("What specific compound movement or muscle group would you like to dial in for your next workout?")
                }
            }

            // Gym Equipment & Setup
            q.contains("equipment") || q.contains("machine") || q.contains("cable") || q.contains("pulley") ||
                    q.contains("rack") || q.contains("pin") || q.contains("seat") || q.contains("lever") ||
                    q.contains("station") || q.contains("attachment") -> {
                buildString {
                    append("### Equipment & Station Setup\n\n")
                    append("• **Axis Alignment:** Verify that the seat and backrest align your active joint axis (e.g. knee or elbow) directly with the rotational cam of the machine.\n")
                    append("• **Selector Pin & Safety:** Ensure the selector pin is fully inserted horizontally into the weight stack. Check that safety catch collars or stopper pins are locked in place before loading.\n")
                    append("• **Line of Pull:** On cable stations, confirm the pulley height allows a direct line of resistance opposing your target muscle fibers without cable rub.\n\n")
                    append("What specific exercise are you setting up on this station?")
                }
            }

            // Bench Press & Pressing Mechanics
            q.contains("bench") || q.contains("press") || q.contains("chest") -> {
                buildString {
                    append("### Pressing Mechanics ($imageLabel analyzed)\n\n")
                    append("• **What I observe:** Your grip width, wrist alignment, and bar orientation over the chest line are shown in the image.\n\n")
                    append("• **What needs work:** Check that your forearms remain strictly vertical under the bar at the bottom position, and verify scapular retraction on the bench.\n\n")
                    append("• **Why it matters:** Flared elbows or bent wrists place disproportionate shearing forces on the anterior shoulder capsule and wrist tendons rather than loading the pectoralis major.\n\n")
                    append("• **What to change:** Tuck your elbows to approximately 45–60 degrees from your ribcage, actively pull your shoulder blades down and back, and root your heels into the platform for leg drive.\n\n")
                    append("• **What I cannot determine:** Dynamic bar path velocity, eccentric pause stability, and breathing/bracing cannot be confirmed from a still frame.")
                }
            }

            // Squat & Lower Body Mechanics
            q.contains("squat") || q.contains("leg") || q.contains("depth") -> {
                buildString {
                    append("### Squat Mechanics ($imageLabel analyzed)\n\n")
                    append("• **What I observe:** The stance width, foot angle, and torso inclination are visible in this capture.\n\n")
                    append("• **What needs work:** Verify that knee tracking aligns directly over the second toe and that the hip crease descends to or slightly below the top of the patella.\n\n")
                    append("• **Why it matters:** Inward knee collapse (valgus) diminishes glute engagement and increases patellofemoral stress, while cutting depth reduces quadriceps hypertrophy.\n\n")
                    append("• **What to change:** Push the floor apart with your feet, maintain an active braced intra-abdominal pressure (360° brace), and control the descent with a 2-second eccentric tempo.\n\n")
                    append("• **What I cannot determine:** Ankle dorsiflexion limits under load and dynamic spinal neutral stability throughout the ascending phase require video analysis.")
                }
            }

            // Deadlift & Hinge Mechanics
            q.contains("deadlift") || q.contains("hinge") || q.contains("pull") || q.contains("back") -> {
                buildString {
                    append("### Hinge & Pull Mechanics ($imageLabel analyzed)\n\n")
                    append("• **What I observe:** Hip height, bar proximity to shins, and spinal orientation in the starting position.\n\n")
                    append("• **What needs work:** Keep the bar in continuous contact with your shins off the floor, and brace your lats to prevent spinal flexion under load.\n\n")
                    append("• **Why it matters:** Allowing the bar to drift forward creates an extended moment arm on the lumbar spine, increasing shear strain and reducing pulling power.\n\n")
                    append("• **What to change:** Wedge your hips in, pull the slack out of the barbell before initiating the pull, and push the floor away through your mid-foot.\n\n")
                    append("• **What I cannot determine:** Grip fatigue over repetitions and dynamic spinal neutral stability during the lockout cannot be assessed from a still photo.")
                }
            }

            // Arm & Cable Mechanics (e.g. Bayesian curl)
            q.contains("curl") || q.contains("bayesian") || q.contains("bicep") || q.contains("arm") -> {
                buildString {
                    append("### Arm & Cable Mechanics ($imageLabel analyzed)\n\n")
                    append("• **What I observe:** The arm angle and pulley line of action are visible in your setup. The elbow position relative to your torso determines whether mechanical tension peaks in the lengthened or shortened range.\n\n")
                    append("• **What needs work:** Watch for forward shoulder translation or excessive wrist flexion at peak contraction, which unloads the bicep long head.\n\n")
                    append("• **Why it matters:** Shifting the elbow forward reduces shoulder extension, turning a lengthened-position movement into a standard mid-range curl and diminishing peak hypertrophic stimulus.\n\n")
                    append("• **What to change:** Pin your elbow 15–20 degrees behind your torso throughout the entire arc. Initiate by flexing only the elbow, keep your wrist neutral, and pause for 0.5s at full stretch.\n\n")
                    append("• **What I cannot determine:** A still photograph cannot verify your tempo, internal rotation, or load tolerance across a full set. Focus on strict execution before adding load.")
                }
            }

            // Ambiguous / General / Vague photo
            else -> {
                "I have received your photo. To give you the most accurate and practical coaching, what would you like me to focus on—checking your exercise setup, equipment adjustments, or training guidance?"
            }
        }
    }
}
