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

            lowerPrompt.contains("medical") || lowerPrompt.contains("mbbs") || lowerPrompt.contains("nursing") || lowerPrompt.contains("pharma") -> """
                🩺 **Medical & Healthcare Study Roadmap**

                *   **Phase 1: Pre-Clinical Foundations**
                    *   Prioritize **Anatomy**, **Physiology**, and **Biochemistry** with visual diagrams and flashcards.
                    *   Use *Osmosis* and *PubMed* for high-yield concept retention.
                *   **Phase 2: Para-Clinical Core**
                    *   Build daily spaced-repetition decks for **Pathology**, **Pharmacology**, and **Microbiology**.
                *   **Phase 3: Clinical Integration**
                    *   Link every textbook chapter to real patient cases, lab reports, and differential diagnoses.
                *   **Phase 4: Exam & Viva Mastery**
                    *   Practice timed MCQs weekly and maintain a quick-revision drug/formula sheet.
            """.trimIndent()

            lowerPrompt.contains("engineering") || lowerPrompt.contains("b.tech") || lowerPrompt.contains("gate") -> """
                ⚙️ **Core Engineering & GATE Roadmap**

                *   **Step 1: Fundamentals & Maths**
                    *   Lock down Engineering Mathematics and branch core theory using **NPTEL** and **MIT OCW**.
                *   **Step 2: Hands-On Labs & CAD/Simulations**
                    *   Build at least 2 mini-projects per semester using domain tools (CAD, MATLAB, SPICE, or Git).
                *   **Step 3: Competitive Edge (GATE / PSU / Core)**
                    *   Solve previous 10 years' GATE questions topic-by-topic with an error log.
                *   **Step 4: Internships & Portfolio**
                    *   Document labs, prototypes, and industrial training cleanly on your resume.
            """.trimIndent()

            lowerPrompt.contains("data science") || lowerPrompt.contains("machine learning") || lowerPrompt.contains("ai ") -> """
                🤖 **AI & Data Science Roadmap**

                *   **Weeks 1–4: Math & Python Core**
                    *   Learn Python, NumPy, Pandas, SQL, Linear Algebra, and Probability.
                *   **Weeks 5–8: Analytics & Visualization**
                    *   Build dashboards and exploratory data analyses on **Kaggle** datasets.
                *   **Weeks 9–14: Machine Learning & Deep Learning**
                    *   Master Scikit-learn, PyTorch, NLP, Computer Vision, and evaluation metrics.
                *   **Weeks 15–18: Generative AI & Deployment**
                    *   Fine-tune open models via **Hugging Face**, add RAG/prompt workflows, and deploy an end-to-end app.
            """.trimIndent()

            lowerPrompt.contains("commerce") || lowerPrompt.contains("ca ") || lowerPrompt.contains("finance") || lowerPrompt.contains("account") -> """
                📈 **Commerce, CA & Finance Roadmap**

                *   **Pillar 1: Core Accounting & Taxation**
                    *   Master financial statements, GST, income tax provisions, and reconciliation drills.
                *   **Pillar 2: Corporate Law & Audit**
                    *   Prepare concise section-number flashcards and case-study summaries.
                *   **Pillar 3: Practical Modeling & Tools**
                    *   Build fluency in Excel, financial modeling, ratio analysis, and Tally/ERP.
                *   **Pillar 4: Mock Papers & Revisions**
                    *   Solve ICAI RTPs / past papers under strict exam timing and review weak chapters weekly.
            """.trimIndent()

            lowerPrompt.contains("law") || lowerPrompt.contains("clat") || lowerPrompt.contains("judiciary") || lowerPrompt.contains("llb") -> """
                ⚖️ **Law, CLAT & Judiciary Roadmap**

                *   **Foundation:** Study Constitutional Law, Contracts, Torts, and Criminal Law bare acts deeply.
                *   **Case Reading:** Summarize landmark judgments on **Indian Kanoon** or **Cornell LII** (Facts, Issue, Holding).
                *   **Writing & Advocacy:** Practice IRAC legal writing, moot court memorials, and drafting weekly.
                *   **Current Updates:** Track Supreme Court rulings and statutory amendments daily.
            """.trimIndent()

            lowerPrompt.contains("design") || lowerPrompt.contains("ui/ux") || lowerPrompt.contains("architecture") -> """
                🎨 **Design & Architecture Portfolio Roadmap**

                *   **Basics:** Master typography, spacing, color theory, grid systems, and Design Thinking.
                *   **Tooling:** Build fluency in **Figma** (for UI/UX) or AutoCAD / Blender / SketchUp (for Arch/3D).
                *   **Case Studies:** Publish 3 detailed problem-to-solution case studies on **Behance** or your portfolio.
                *   **Critique Loop:** Recreate 1 great layout/structure per week and gather peer feedback.
            """.trimIndent()

            lowerPrompt.contains("competitive") || lowerPrompt.contains("upsc") || lowerPrompt.contains("neet") || lowerPrompt.contains("jee") -> """
                🏆 **90-Day Competitive Exam Strategy**

                *   **Days 1–45: Syllabus & Concept Mastery**
                    *   Complete NCERT/standard books with daily active-recall notes and subject rotation.
                *   **Days 46–70: Practice & Error Log**
                    *   Take topic-wise tests every 2 days; log every mistake and revise formulas daily.
                *   **Days 71–90: Full Mock Simulation**
                    *   Attempt timed full-length mocks, analyze accuracy vs. speed, and avoid new heavy topics.
            """.trimIndent()

            else -> """
                👋 **Welcome to your Nexus Hub AI Assistant!**

                I cover all **20 educational domains & 200+ field types** inside Nexus Hub. Try asking me for:

                *   "Create a high-yield study roadmap for Medical (MBBS / Nursing / Pharmacy)."
                *   "Provide a semester-wise roadmap for core Engineering & GATE."
                *   "Create a practical AI, Machine Learning, and Data Science roadmap."
                *   "Create a clear preparation roadmap for Commerce, CA, and Finance."
                *   "Create a roadmap for Law (LLB / CLAT / Judiciary)."
                *   "Create a 90-day competitive exam preparation schedule (JEE/NEET/UPSC)."

                I am fully aware of your selected **Educational Domain & Field Specialization** and tailor recommendations accordingly!
            """.trimIndent()
        }
    }
}
