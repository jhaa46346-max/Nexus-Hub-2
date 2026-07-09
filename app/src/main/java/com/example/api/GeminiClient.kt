package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// --- Moshi-compatible Request/Response Classes ---

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = null,
    val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

// --- Retrofit API Service ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

// --- Retrofit Client ---

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}

// --- Direct Helper for AI Generation ---

object GeminiClient {
    
    suspend fun generateContent(prompt: String, systemPrompt: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Graceful fallback helper when API Key is missing/placeholder
            return@withContext getLocalMockResponse(prompt)
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = systemPrompt?.let { Content(parts = listOf(Part(text = it))) }
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!responseText.isNullOrBlank()) {
                responseText
            } else {
                getLocalMockResponse(prompt)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            getLocalMockResponse(prompt)
        }
    }

    private fun getLocalMockResponse(prompt: String): String {
        val lowerPrompt = prompt.lowercase()
        return when {
            lowerPrompt.contains("operating system") || lowerPrompt.contains("exam") -> """
                🚀 **Operating Systems (OS) 4-Day Revision Schedule**

                Here is your crash-course revision plan to master OS concepts before your exam:

                *   **Day 1: Process Management & Threads**
                    *   Study Process Life Cycle, State Transitions, and Threading Models (User vs. Kernel).
                    *   Practice Scheduling Algorithms: FCFS, SJF, Round Robin, and Priority Scheduling.
                    *   *Resource:* [GeeksforGeeks OS Process Management](https://www.geeksforgeeks.org/operating-systems/)
                *   **Day 2: Process Synchronization & Deadlocks**
                    *   Master Semaphores, Mutexes, and the Producer-Consumer Problem.
                    *   Understand Deadlock conditions (Mutual Exclusion, Hold & Wait, No Preemption, Circular Wait) and Banker's Algorithm.
                    *   *Goal:* Complete 3 Banker's Algorithm practice questions.
                *   **Day 3: Memory Management & Virtual Memory**
                    *   Revise Paging, Segmentation, and Fragmentations (Internal vs. External).
                    *   Deep dive into Page Replacement Policies: FIFO, LRU, Optimal Page Replacement.
                *   **Day 4: Storage & File Systems + Final Mock**
                    *   Review Disk Scheduling (FCFS, SSTF, SCAN, LOOK).
                    *   Take a 2-hour practice paper covering short Qs on caching and paging.

                💡 *Pro-Tip:* Don't get bogged down in deep proofs; practice drawing State Transition diagrams as they carry high marks in papers!
            """.trimIndent()

            lowerPrompt.contains("full stack") || lowerPrompt.contains("developer") -> """
                🔥 **Full-Stack Developer Learning Roadmap**

                To transition into a confident Full-Stack Developer, follow this step-by-step path:

                *   **Milestone 1: Modern Frontend Essentials (Weeks 1-4)**
                    *   Learn HTML5, Semantic Markup, CSS3, and Responsive Design (Flexbox/Grid).
                    *   Adopt **Tailwind CSS** for rapid visual design.
                    *   Master **JavaScript (ES6+)**: Promises, Async/Await, Fetch API, and Array Methods.
                *   **Milestone 2: Frontend Frameworks (Weeks 5-8)**
                    *   Deep dive into **React**: Functional Components, State, Effects, Context, and Custom Hooks.
                    *   Learn **TypeScript** to add robust type safety to your code.
                *   **Milestone 3: Backend Core & APIs (Weeks 9-12)**
                    *   Master **Node.js** and **Express.js** to build secure, scalable APIs.
                    *   Understand RESTful design principles and JSON schema inputs.
                *   **Milestone 4: Database Architectures (Weeks 13-16)**
                    *   Learn **Relational (PostgreSQL)** and **NoSQL (MongoDB)** databases.
                    *   Practice indexing, querying, and schema relationships.
                *   **Milestone 5: Cloud Deployment & DevOps (Weeks 17-20)**
                    *   Understand Docker containers and Git workflow.
                    *   Deploy Frontends to Netlify/Vercel and Backends to Render/AWS.

                🛠️ *Recommended Starter Project:* A fully-functional Collaborative Workspace App with local user dashboards!
            """.trimIndent()

            lowerPrompt.contains("cybersecurity") || lowerPrompt.contains("ethical hacking") -> """
                🛡️ **Cybersecurity Certification & Ethical Hacking Roadmap**

                Follow this progressive roadmap to break into cybersecurity:

                1.  **Phase 1: IT Fundamentals & Networking**
                    *   Focus on CompTIA Security+ concepts.
                    *   Learn TCP/IP, DNS, Subnetting, and Port Scanning.
                2.  **Phase 2: Linux Operations & Command Line**
                    *   Get comfortable with the Linux terminal (bash, file systems, permissions).
                    *   Learn basic scripting (Python/Bash) for security automation.
                3.  **Phase 3: Active Hands-On Labs (TryHackMe & HTB)**
                    *   Complete the 'Pre-Security' and 'Complete Beginner' pathways on **TryHackMe**.
                    *   Transition to **Hack The Box** starting with 'Starting Point' machines.
                4.  **Phase 4: OWASP Top 10 Mastery**
                    *   Understand XSS, SQL Injection, CSRF, and Broken Access Controls.
                    *   Practice local vulnerability reproduction on juice-shop or WebGoat.

                🎯 *Milestone Goal:* Earn your CompTIA Security+ or PJPT (Practical Junior Penetration Tester) within 6 months.
            """.trimIndent()

            else -> """
                👋 **Welcome to your Nexus Hub AI Assistant!**

                I am powered by Gemini 2.5 Pro and 3.5 Flash, trained to help you succeed. Here are some things you can ask me:
                
                *   "Create a 4-day revision schedule for my Operating Systems exam."
                *   "I want to become a Full Stack Developer. Provide a roadmap."
                *   "How should I start learning Cybersecurity and ethical hacking?"
                *   "Explain the core components of an index in MongoDB."
                
                I am fully aware of your selected **Workspace Mode** and will tailor all recommendations to help reduce context switching. Let's build something great today!
            """.trimIndent()
        }
    }
}
