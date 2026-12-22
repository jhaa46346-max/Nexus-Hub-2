package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CastForEducation
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class EducationalDomain(
    val id: String,
    val title: String,
    val group: String,
    val emoji: String,
    val icon: ImageVector,
    val accentHex: Long,
    val tagline: String,
    val nextActionHint: String,
    val subFields: List<String>,
    val keySubjects: List<String>,
    val roadmapTitle: String,
    val roadmapPrompt: String
) {
    val accentColor: Color
        get() = Color(accentHex)
}

data class DomainResource(
    val title: String,
    val url: String,
    val category: String,
    val desc: String
)

object EducationalDomains {

    val domainGroups = listOf(
        "All",
        "Core & School",
        "STEM & Tech",
        "Health & Life",
        "Business & Law",
        "Arts & Media",
        "Exams & Career"
    )

    val all: List<EducationalDomain> = listOf(
        EducationalDomain(
            id = "Study",
            title = "General Study",
            group = "Core & School",
            emoji = "📚",
            icon = Icons.Default.School,
            accentHex = 0xFFD0BCFF,
            tagline = "Notebook • Attendance • GPA",
            nextActionHint = "Next: Revision Session @ 3 PM",
            subFields = listOf(
                "Self Study",
                "Semester Exams",
                "Assignments & Labs",
                "Research Paper",
                "Thesis / Dissertation",
                "Time Management",
                "Memory & Active Recall"
            ),
            keySubjects = listOf("Mathematics", "English", "Research Methods", "Critical Thinking"),
            roadmapTitle = "Build a Smart Study Plan",
            roadmapPrompt = "Create a high-retention weekly study plan with Pomodoro blocks and spaced repetition."
        ),
        EducationalDomain(
            id = "School K-12",
            title = "School & K-12",
            group = "Core & School",
            emoji = "🎒",
            icon = Icons.Default.CastForEducation,
            accentHex = 0xFF90CAF9,
            tagline = "CBSE • ICSE • State Boards • NCERT",
            nextActionHint = "Next: Board Mock Test @ 4 PM",
            subFields = listOf(
                "Primary (1–5)",
                "Middle School (6–8)",
                "High School (9–10)",
                "Higher Secondary PCM",
                "Higher Secondary PCB",
                "Commerce Stream (11–12)",
                "Humanities / Arts Stream",
                "CBSE / ICSE / IB / IGCSE",
                "State Board Exams",
                "Olympiads & NTSE"
            ),
            keySubjects = listOf("Physics", "Chemistry", "Mathematics", "Biology", "English", "Social Science"),
            roadmapTitle = "Class 10/12 Board Exam Plan",
            roadmapPrompt = "Create a complete 30-day board exam revision roadmap using NCERT and mock papers."
        ),
        EducationalDomain(
            id = "Engineering",
            title = "Engineering & Tech",
            group = "STEM & Tech",
            emoji = "⚙️",
            icon = Icons.Default.Engineering,
            accentHex = 0xFF80CBC4,
            tagline = "B.Tech • M.Tech • Diploma • Core",
            nextActionHint = "Next: Core Lab Viva @ 11 AM",
            subFields = listOf(
                "Computer Science (CSE)",
                "Information Tech (IT)",
                "Mechanical (ME)",
                "Civil Engineering (CE)",
                "Electrical (EE)",
                "Electronics & Comm (ECE)",
                "Chemical Engineering",
                "Aerospace & Aeronautical",
                "Robotics & Automation",
                "Biotechnology",
                "Automobile Engineering",
                "Petroleum & Mining",
                "Industrial & Production",
                "Metallurgy & Materials",
                "Biomedical Engineering",
                "Mechatronics",
                "Marine Engineering"
            ),
            keySubjects = listOf("Engineering Maths", "Thermodynamics", "Circuit Theory", "Strength of Materials", "Signals & Systems"),
            roadmapTitle = "Core Engineering Career Roadmap",
            roadmapPrompt = "Provide a semester-wise roadmap to excel in core Engineering, labs, GATE, and internships."
        ),
        EducationalDomain(
            id = "Coding",
            title = "Coding & Software",
            group = "STEM & Tech",
            emoji = "⚡",
            icon = Icons.Default.Code,
            accentHex = 0xFFA5D6A7,
            tagline = "GitHub • LeetCode • Dev Docs",
            nextActionHint = "Next: PR Review @ 11 AM",
            subFields = listOf(
                "DSA & Competitive Prog.",
                "Full-Stack Web Dev",
                "Frontend (React / Next)",
                "Backend & Microservices",
                "Android (Kotlin/Compose)",
                "iOS (Swift / SwiftUI)",
                "Flutter / React Native",
                "Cloud & DevOps (AWS/K8s)",
                "System Design",
                "Game Dev (Unity/Unreal)",
                "Embedded & IoT",
                "Blockchain / Web3",
                "QA & Test Automation"
            ),
            keySubjects = listOf("Data Structures", "Operating Systems", "DBMS", "Computer Networks", "Software Engineering"),
            roadmapTitle = "Full-Stack Developer Roadmap",
            roadmapPrompt = "I want to become a Full Stack Developer. Provide a step-by-step roadmap."
        ),
        EducationalDomain(
            id = "AI & Data",
            title = "AI & Data Science",
            group = "STEM & Tech",
            emoji = "🤖",
            icon = Icons.Default.AutoAwesome,
            accentHex = 0xFFCE93D8,
            tagline = "ML • Deep Learning • GenAI • BI",
            nextActionHint = "Next: Model Training Run @ 5 PM",
            subFields = listOf(
                "Machine Learning (ML)",
                "Deep Learning & Neural Nets",
                "Generative AI & LLMs",
                "Prompt Engineering",
                "Natural Language Proc.",
                "Computer Vision",
                "Data Analytics & SQL",
                "Business Intelligence (BI)",
                "Data Engineering",
                "Big Data & Spark",
                "Reinforcement Learning",
                "MLOps",
                "Statistics & Probability"
            ),
            keySubjects = listOf("Linear Algebra", "Probability & Stats", "Python for Data", "Machine Learning", "SQL & Visualization"),
            roadmapTitle = "AI & Data Science Roadmap",
            roadmapPrompt = "Create a practical AI, Machine Learning, and Data Science roadmap for beginners to job-ready."
        ),
        EducationalDomain(
            id = "Cybersecurity",
            title = "Cybersecurity",
            group = "STEM & Tech",
            emoji = "🛡️",
            icon = Icons.Default.Security,
            accentHex = 0xFFFFAB91,
            tagline = "THM • HTB • OWASP • SOC",
            nextActionHint = "Next: CTF Challenge @ 8 PM",
            subFields = listOf(
                "Ethical Hacking / Pentest",
                "Network Security",
                "Web App Security (OWASP)",
                "SOC / Blue Team",
                "Cloud Security",
                "Digital Forensics (DFIR)",
                "Malware Analysis",
                "Cryptography",
                "Bug Bounty Hunting",
                "GRC & Compliance",
                "IAM & Zero Trust",
                "Mobile App Security"
            ),
            keySubjects = listOf("Networking & TCP/IP", "Linux Security", "Cryptography", "Web Exploitation", "Incident Response"),
            roadmapTitle = "Ethical Hacking Roadmap",
            roadmapPrompt = "How should I start learning Cybersecurity and ethical hacking?"
        ),
        EducationalDomain(
            id = "Medical",
            title = "Medical & Health",
            group = "Health & Life",
            emoji = "🩺",
            icon = Icons.Default.MedicalServices,
            accentHex = 0xFFEF9A9A,
            tagline = "MBBS • BDS • Nursing • Pharma",
            nextActionHint = "Next: Anatomy Practical @ 9 AM",
            subFields = listOf(
                "MBBS (Medicine)",
                "BDS (Dental Surgery)",
                "B.Sc Nursing / GNM",
                "Pharmacy (B.Pharm/M.Pharm)",
                "Pharm.D",
                "Physiotherapy (BPT/MPT)",
                "Ayurveda (BAMS)",
                "Homeopathy (BHMS)",
                "Unani / Siddha (BUMS)",
                "Public Health (MPH)",
                "Optometry & Audiology",
                "Medical Lab Tech (MLT)",
                "Radiology & Imaging",
                "Nutrition & Dietetics",
                "Clinical Psychology",
                "Occupational Therapy"
            ),
            keySubjects = listOf("Anatomy", "Physiology", "Biochemistry", "Pathology", "Pharmacology", "Microbiology"),
            roadmapTitle = "Medical & Healthcare Study Plan",
            roadmapPrompt = "Create a high-yield study roadmap for Medical (MBBS / Nursing / Pharmacy) exams and clinical prep."
        ),
        EducationalDomain(
            id = "Science",
            title = "Pure Sciences",
            group = "Health & Life",
            emoji = "🔬",
            icon = Icons.Default.Science,
            accentHex = 0xFF81D4FA,
            tagline = "B.Sc • M.Sc • Research Labs",
            nextActionHint = "Next: Lab Journal Review @ 2 PM",
            subFields = listOf(
                "Physics",
                "Chemistry (Org/Inorg/Phys)",
                "Mathematics",
                "Biology & Zoology",
                "Botany",
                "Microbiology",
                "Genetics & Genomics",
                "Biochemistry",
                "Environmental Science",
                "Astronomy & Astrophysics",
                "Geology & Earth Science",
                "Forensic Science",
                "Oceanography",
                "Actuarial Math",
                "Neuroscience"
            ),
            keySubjects = listOf("Classical Mechanics", "Organic Chemistry", "Calculus", "Cell Biology", "Quantum Physics"),
            roadmapTitle = "Pure Science Research Roadmap",
            roadmapPrompt = "Give me a structured roadmap for B.Sc/M.Sc Pure Sciences students aiming for research and fellowships."
        ),
        EducationalDomain(
            id = "Agriculture",
            title = "Agriculture & Vet",
            group = "Health & Life",
            emoji = "🌾",
            icon = Icons.Default.Agriculture,
            accentHex = 0xFFC5E1A5,
            tagline = "Agri • Vet • Forestry • Dairy",
            nextActionHint = "Next: Field Trial Log @ 7 AM",
            subFields = listOf(
                "Agronomy",
                "Horticulture",
                "Soil Science",
                "Agricultural Engineering",
                "Plant Pathology",
                "Entomology",
                "Forestry & Wildlife",
                "Fisheries Science",
                "Dairy Technology",
                "Food Technology",
                "Veterinary Science (BVSc)",
                "Agri-Business Mgmt"
            ),
            keySubjects = listOf("Crop Production", "Soil Fertility", "Animal Husbandry", "Food Processing", "Irrigation Tech"),
            roadmapTitle = "Agri & Veterinary Roadmap",
            roadmapPrompt = "Provide a career and exam roadmap for Agriculture, Food Tech, and Veterinary Science students."
        ),
        EducationalDomain(
            id = "Commerce",
            title = "Commerce & Finance",
            group = "Business & Law",
            emoji = "📈",
            icon = Icons.Default.AccountBalance,
            accentHex = 0xFFFFE082,
            tagline = "CA • CS • CMA • CFA • B.Com",
            nextActionHint = "Next: Balance Sheet Drill @ 6 PM",
            subFields = listOf(
                "Financial Accounting",
                "Chartered Accountancy (CA)",
                "Company Secretary (CS)",
                "Cost & Mgmt (CMA)",
                "CFA / FRM / CPA",
                "Banking & Insurance",
                "Taxation (GST & Income Tax)",
                "Auditing & Assurance",
                "Economics & Policy",
                "Stock Market & Trading",
                "Investment Banking",
                "Actuarial Science",
                "FinTech & Corporate Finance"
            ),
            keySubjects = listOf("Accountancy", "Corporate Law", "Taxation", "Micro & Macro Economics", "Financial Management"),
            roadmapTitle = "CA / Finance Mastery Roadmap",
            roadmapPrompt = "Create a clear preparation roadmap for Commerce, CA, CS, and Finance certifications."
        ),
        EducationalDomain(
            id = "Management",
            title = "Business & MBA",
            group = "Business & Law",
            emoji = "📊",
            icon = Icons.Default.BusinessCenter,
            accentHex = 0xFFB39DDB,
            tagline = "BBA • MBA • Strategy • Ops",
            nextActionHint = "Next: Case Study Deck @ 3 PM",
            subFields = listOf(
                "Marketing Management",
                "Human Resources (HR)",
                "Operations & Supply Chain",
                "Finance Management",
                "Entrepreneurship / Startup",
                "Product Management",
                "Project Management (PMP)",
                "Business Analytics",
                "International Business",
                "Retail & E-Commerce",
                "Healthcare Management",
                "Strategic Consulting"
            ),
            keySubjects = listOf("Organizational Behavior", "Marketing", "Financial Analysis", "Supply Chain", "Business Strategy"),
            roadmapTitle = "MBA & Management Roadmap",
            roadmapPrompt = "Outline a career roadmap for BBA/MBA students targeting Product Management and Consulting."
        ),
        EducationalDomain(
            id = "Law",
            title = "Law & Legal",
            group = "Business & Law",
            emoji = "⚖️",
            icon = Icons.Default.Gavel,
            accentHex = 0xFFBCAAA4,
            tagline = "LLB • LLM • CLAT • Judiciary",
            nextActionHint = "Next: Moot Court Prep @ 4 PM",
            subFields = listOf(
                "Constitutional Law",
                "Criminal Law (IPC/BNS)",
                "Corporate & M&A Law",
                "Civil & Contract Law",
                "Family Law",
                "Intellectual Property (IPR)",
                "Cyber & Tech Law",
                "International Law",
                "Human Rights Law",
                "Tax Law",
                "Environmental Law",
                "Labor & Employment Law",
                "Arbitration & ADR",
                "Judiciary Prep"
            ),
            keySubjects = listOf("Constitution", "Law of Torts", "Contracts", "Criminal Procedure", "Jurisprudence"),
            roadmapTitle = "Law & Judiciary Roadmap",
            roadmapPrompt = "Create a roadmap for Law (BA LLB / LLB / CLAT / Judiciary) students covering moot courts and legal writing."
        ),
        EducationalDomain(
            id = "Arts & Humanities",
            title = "Arts & Humanities",
            group = "Arts & Media",
            emoji = "🏛️",
            icon = Icons.Default.MenuBook,
            accentHex = 0xFFF48FB1,
            tagline = "BA • MA • Social Sciences • Lit",
            nextActionHint = "Next: Essay Outline @ 1 PM",
            subFields = listOf(
                "History & Archaeology",
                "Political Science",
                "Geography",
                "Sociology",
                "Philosophy & Ethics",
                "Psychology",
                "English Literature",
                "Foreign & Regional Langs",
                "Linguistics",
                "Anthropology",
                "Public Administration",
                "International Relations",
                "Social Work (BSW/MSW)",
                "Library Science",
                "Performing Arts & Music",
                "Fine Arts & Sculpture"
            ),
            keySubjects = listOf("Modern History", "Political Theory", "Sociology", "Literature", "World Geography"),
            roadmapTitle = "Humanities & Civil Services Path",
            roadmapPrompt = "Build a structured academic and career roadmap for Arts & Humanities students."
        ),
        EducationalDomain(
            id = "Design",
            title = "Design & Arch",
            group = "Arts & Media",
            emoji = "🎨",
            icon = Icons.Default.Palette,
            accentHex = 0xFFFFCC80,
            tagline = "UI/UX • B.Des • B.Arch • VFX",
            nextActionHint = "Next: Figma Critique @ 2 PM",
            subFields = listOf(
                "UI/UX & Product Design",
                "Graphic & Brand Design",
                "Architecture (B.Arch)",
                "Interior Design",
                "Fashion & Apparel Design",
                "Textile Design",
                "Industrial / Auto Design",
                "Animation & 3D Modeling",
                "VFX & Motion Graphics",
                "Game Art & Design",
                "Urban Planning",
                "Jewelry & Accessory Design"
            ),
            keySubjects = listOf("Design Thinking", "Typography", "Color Theory", "CAD / Sketching", "Prototyping"),
            roadmapTitle = "UI/UX & Design Portfolio Path",
            roadmapPrompt = "Create a portfolio-driven roadmap to learn UI/UX, Graphic Design, or Architecture tools."
        ),
        EducationalDomain(
            id = "Media",
            title = "Media & Comms",
            group = "Arts & Media",
            emoji = "🎬",
            icon = Icons.Default.Campaign,
            accentHex = 0xFF80DEEA,
            tagline = "Journalism • Film • Digital Mktg",
            nextActionHint = "Next: Edit Reel Draft @ 6 PM",
            subFields = listOf(
                "Journalism (Print/TV)",
                "Mass Communication",
                "Digital Marketing & SEO",
                "Social Media & Creator",
                "Copywriting & Content",
                "Advertising & Branding",
                "Public Relations (PR)",
                "Film Making & Direction",
                "Cinematography & Editing",
                "Photography",
                "Sound & Audio Production",
                "Podcasting & Broadcasting"
            ),
            keySubjects = listOf("Media Ethics", "Script Writing", "Video Editing", "Digital Analytics", "Public Relations"),
            roadmapTitle = "Media & Digital Marketing Path",
            roadmapPrompt = "Build a hands-on roadmap for Journalism, Mass Communication, and Digital Marketing."
        ),
        EducationalDomain(
            id = "Teaching",
            title = "Education & EdTech",
            group = "Arts & Media",
            emoji = "🧑‍🏫",
            icon = Icons.Default.Psychology,
            accentHex = 0xFFA5D6A7,
            tagline = "B.Ed • M.Ed • CTET • Pedagogy",
            nextActionHint = "Next: Lesson Plan Draft @ 5 PM",
            subFields = listOf(
                "B.Ed / M.Ed / D.El.Ed",
                "CTET / State TET",
                "UGC NET / JRF",
                "Early Childhood (ECCE)",
                "Special Education",
                "Educational Psychology",
                "Curriculum Design",
                "Instructional Design",
                "Physical Education (B.P.Ed)",
                "Corporate Training & L&D"
            ),
            keySubjects = listOf("Child Development", "Pedagogy", "Assessment Methods", "Classroom Tech", "Inclusive Education"),
            roadmapTitle = "Teaching & EdTech Roadmap",
            roadmapPrompt = "Create a preparation plan for B.Ed, CTET, UGC NET, and modern instructional design."
        ),
        EducationalDomain(
            id = "Hospitality",
            title = "Hospitality & Travel",
            group = "Exams & Career",
            emoji = "✈️",
            icon = Icons.Default.Hotel,
            accentHex = 0xFF9FA8DA,
            tagline = "Hotel • Tourism • Aviation • Culinary",
            nextActionHint = "Next: Mock Service Drill @ 10 AM",
            subFields = listOf(
                "Hotel Management (BHM)",
                "Culinary Arts & Bakery",
                "Travel & Tourism Mgmt",
                "Event Management",
                "Aviation & Commercial Pilot",
                "Cabin Crew / Air Hostess",
                "Airport Operations",
                "Cruise & Merchant Navy",
                "Luxury Brand Mgmt",
                "Sports & Wellness Mgmt"
            ),
            keySubjects = listOf("Food & Beverage", "Front Office Ops", "Hospitality Law", "Aviation Safety", "Customer Experience"),
            roadmapTitle = "Hospitality & Aviation Path",
            roadmapPrompt = "Outline a career roadmap for Hotel Management, Tourism, Culinary Arts, and Aviation."
        ),
        EducationalDomain(
            id = "Exams Prep",
            title = "Competitive Exams",
            group = "Exams & Career",
            emoji = "🏆",
            icon = Icons.Default.EmojiEvents,
            accentHex = 0xFFFFD54F,
            tagline = "JEE • NEET • UPSC • GATE • CAT",
            nextActionHint = "Next: Full Mock Paper @ 9 AM",
            subFields = listOf(
                "JEE Main & Advanced",
                "NEET UG / PG",
                "UPSC CSE (IAS/IPS)",
                "State PSC",
                "GATE",
                "CAT / XAT / MAT",
                "SSC CGL / CHSL",
                "Banking (IBPS / SBI / RBI)",
                "Railways (RRB)",
                "Defence (NDA / CDS / AFCAT)",
                "CLAT / AILET",
                "CUET UG / PG",
                "GRE / GMAT",
                "IELTS / TOEFL / PTE",
                "SAT / ACT"
            ),
            keySubjects = listOf("Quantitative Aptitude", "Logical Reasoning", "General Awareness", "Verbal Ability", "Current Affairs"),
            roadmapTitle = "Competitive Exam Strategy",
            roadmapPrompt = "Create a high-scoring 90-day competitive exam preparation schedule with mock test analysis."
        ),
        EducationalDomain(
            id = "Placement",
            title = "Career & Placement",
            group = "Exams & Career",
            emoji = "💼",
            icon = Icons.Default.Work,
            accentHex = 0xFFEFB8C8,
            tagline = "Resume • Interview • Pipeline",
            nextActionHint = "Next: Resume Mock @ 4 PM",
            subFields = listOf(
                "Resume & ATS Building",
                "Technical Interviews",
                "HR & Behavioral Prep",
                "Aptitude & GD Prep",
                "Campus Placements",
                "Off-Campus Internships",
                "LinkedIn & Networking",
                "Higher Studies Abroad (SOP)",
                "Scholarships & Grants",
                "PhD & Postdoc Track"
            ),
            keySubjects = listOf("Communication Skills", "Aptitude", "Case Interviews", "Portfolio Projects", "Negotiation"),
            roadmapTitle = "Placement & Interview Prep",
            roadmapPrompt = "Give me a 60-day campus placement and interview preparation plan with weekly milestones."
        ),
        EducationalDomain(
            id = "Freelancing",
            title = "Freelance & Skills",
            group = "Exams & Career",
            emoji = "💰",
            icon = Icons.Default.Payments,
            accentHex = 0xFF80CBC4,
            tagline = "Upwork • Notion • Client Work",
            nextActionHint = "Next: Client Demo @ 2 PM",
            subFields = listOf(
                "Web / App Freelancing",
                "UI/UX & Graphics Gigs",
                "Content & Ghostwriting",
                "Video Editing & Motion",
                "Digital Marketing Agency",
                "Data & Automation Gigs",
                "Tutoring & Online Courses",
                "No-Code / Bubble / Webflow",
                "Vocational / ITI Trades",
                "Personal Branding"
            ),
            keySubjects = listOf("Client Proposals", "Pricing & Contracts", "Portfolio Building", "Delivery Workflow", "Invoicing"),
            roadmapTitle = "Freelancing Launch Roadmap",
            roadmapPrompt = "Create a roadmap to land my first 3 high-paying freelancing clients while studying."
        )
    )

    val byId: Map<String, EducationalDomain> = all.associateBy { it.id }

    fun get(id: String): EducationalDomain {
        return byId[id] ?: all.first()
    }

    val resourceCategories: List<String> = listOf("All") + listOf(
        "AI & Data",
        "Coding",
        "Engineering",
        "Cybersecurity",
        "Medical",
        "Science",
        "Commerce",
        "Management",
        "Law",
        "Arts & Humanities",
        "Design",
        "Media",
        "School K-12",
        "Exams Prep",
        "Agriculture",
        "Teaching",
        "Hospitality",
        "Freelancing",
        "Productivity"
    )

    val curatedResources: List<DomainResource> = listOf(
        // AI & Data
        DomainResource("Gemini", "https://gemini.google.com", "AI & Data", "Multimodal AI assistant for study, reasoning, and research."),
        DomainResource("ChatGPT", "https://chatgpt.com", "AI & Data", "Conversational AI for explanations, drafting, and problem solving."),
        DomainResource("Claude", "https://claude.ai", "AI & Data", "AI assistant strong in structured writing and code reasoning."),
        DomainResource("Perplexity", "https://perplexity.ai", "AI & Data", "Citation-backed research search engine for academic work."),
        DomainResource("Kaggle", "https://www.kaggle.com", "AI & Data", "Datasets, notebooks, ML competitions, and free micro-courses."),
        DomainResource("Hugging Face", "https://huggingface.co", "AI & Data", "Open-source LLMs, datasets, and deep learning tutorials."),

        // Coding
        DomainResource("GitHub", "https://github.com", "Coding", "Code hosting, version control, and open-source collaboration."),
        DomainResource("LeetCode", "https://leetcode.com", "Coding", "DSA & interview coding practice across difficulty levels."),
        DomainResource("GeeksforGeeks", "https://www.geeksforgeeks.org", "Coding", "CS core subjects, algorithms, and coding guides."),
        DomainResource("MDN Web Docs", "https://developer.mozilla.org", "Coding", "Authoritative web development documentation and tutorials."),
        DomainResource("Android Developers", "https://developer.android.com", "Coding", "Official Kotlin and Jetpack Compose guides."),
        DomainResource("Stack Overflow", "https://stackoverflow.com", "Coding", "Developer Q&A community for debugging and architecture."),

        // Engineering
        DomainResource("NPTEL", "https://nptel.ac.in", "Engineering", "Free IIT/IISc engineering lectures across all branches."),
        DomainResource("MIT OpenCourseWare", "https://ocw.mit.edu", "Engineering", "Full university courses across ME, EE, CE, CSE, and Aero."),
        DomainResource("Coursera", "https://www.coursera.org", "Engineering", "University specializations and professional engineering certificates."),
        DomainResource("GrabCAD", "https://grabcad.com", "Engineering", "CAD models and community library for Mechanical/Civil engineers."),

        // Cybersecurity
        DomainResource("TryHackMe", "https://tryhackme.com", "Cybersecurity", "Guided hands-on labs for networking, Linux, and pentesting."),
        DomainResource("Hack The Box", "https://www.hackthebox.com", "Cybersecurity", "Real-world CTF machines and academy tracks."),
        DomainResource("OWASP Top 10", "https://owasp.org", "Cybersecurity", "Standard reference for web application vulnerabilities."),
        DomainResource("Kali Tools Docs", "https://www.kali.org/tools/", "Cybersecurity", "Documentation for penetration testing terminal tools."),

        // Medical & Health
        DomainResource("PubMed", "https://pubmed.ncbi.nlm.nih.gov", "Medical", "Biomedical literature database for MBBS, Pharma, and Nursing."),
        DomainResource("Osmosis", "https://www.osmosis.org", "Medical", "Visual medical lessons for anatomy, pathology, and pharmacology."),
        DomainResource("MedlinePlus", "https://medlineplus.gov", "Medical", "Trusted patient & clinical health reference from NIH."),
        DomainResource("WHO Academy", "https://www.who.int", "Medical", "Global public health guidelines, courses, and research data."),

        // Pure Sciences
        DomainResource("Khan Academy", "https://www.khanacademy.org", "Science", "Free mastery lessons for Physics, Chemistry, Biology, and Math."),
        DomainResource("PhET Simulations", "https://phet.colorado.edu", "Science", "Interactive virtual labs for Physics, Chem, Bio, and Earth Science."),
        DomainResource("arXiv", "https://arxiv.org", "Science", "Open-access research preprints in Physics, Math, CS, and Bio."),
        DomainResource("Wolfram Alpha", "https://www.wolframalpha.com", "Science", "Computational engine for calculus, chemistry, and equations."),

        // Commerce & Finance
        DomainResource("Investopedia", "https://www.investopedia.com", "Commerce", "Clear guides on accounting, taxation, banking, and investing."),
        DomainResource("ICAI BoS Portal", "https://www.icai.org", "Commerce", "Official CA study modules, RTPs, and mock test papers."),
        DomainResource("Corporate Finance Inst.", "https://corporatefinanceinstitute.com", "Commerce", "Valuation, financial modeling, and Excel guides."),
        DomainResource("SEBI Investor Edu", "https://investor.sebi.gov.in", "Commerce", "Official financial literacy & capital market resources."),

        // Business & Management
        DomainResource("Harvard Business Review", "https://hbr.org", "Management", "Case studies and leadership insights on strategy and orgs."),
        DomainResource("PMI Learning", "https://www.pmi.org", "Management", "Project management frameworks and certification resources."),
        DomainResource("Y Combinator Library", "https://www.ycombinator.com/library", "Management", "Startup, product, and entrepreneurship playbooks."),

        // Law & Legal
        DomainResource("Indian Kanoon", "https://indiankanoon.org", "Law", "Searchable database of judgments, acts, and case law."),
        DomainResource("Cornell LII", "https://www.law.cornell.edu", "Law", "Open legal encyclopedia, statutes, and constitutional guides."),
        DomainResource("LiveLaw", "https://www.livelaw.in", "Law", "Daily legal news, Supreme Court updates, and exam prep."),

        // Arts & Humanities
        DomainResource("Project Gutenberg", "https://www.gutenberg.org", "Arts & Humanities", "70,000+ free classic literature and philosophy eBooks."),
        DomainResource("Stanford Encyclopedia", "https://plato.stanford.edu", "Arts & Humanities", "Peer-reviewed philosophy, ethics, and political theory entries."),
        DomainResource("Britannica", "https://www.britannica.com", "Arts & Humanities", "Encyclopedia for History, Geography, Sociology, and Culture."),
        DomainResource("Google Arts & Culture", "https://artsandculture.google.com", "Arts & Humanities", "Virtual museum tours, fine art archives, and history stories."),

        // Design & Architecture
        DomainResource("Figma Learn", "https://help.figma.com", "Design", "Official UI/UX design, prototyping, and design systems guides."),
        DomainResource("Behance", "https://www.behance.net", "Design", "Design portfolios across UI/UX, Graphic, Fashion, and Arch."),
        DomainResource("ArchDaily", "https://www.archdaily.com", "Design", "Architecture case studies, floor plans, and urban design."),
        DomainResource("Laws of UX", "https://lawsofux.com", "Design", "Key psychology principles for crafting intuitive interfaces."),

        // Media & Journalism
        DomainResource("Google Digital Garage", "https://grow.google/intl/ALL_in/", "Media", "Free digital marketing, SEO, and analytics certifications."),
        DomainResource("HubSpot Academy", "https://academy.hubspot.com", "Media", "Courses in content marketing, social media, and branding."),
        DomainResource("Reuters Journalism", "https://www.reutersinstitute.politics.ox.ac.uk", "Media", "Global journalism research, ethics, and digital news reports."),

        // School & K-12
        DomainResource("NCERT Textbooks", "https://ncert.nic.in/textbook.php", "School K-12", "Official Class 1–12 textbooks across all streams."),
        DomainResource("DIKSHA Portal", "https://diksha.gov.in", "School K-12", "National digital platform for school lessons & quizzes."),
        DomainResource("CK-12 Foundation", "https://www.ck12.org", "School K-12", "Interactive K-12 STEM and Humanities textbooks."),

        // Competitive Exams
        DomainResource("SWAYAM", "https://swayam.gov.in", "Exams Prep", "Free government MOOCs covering degree & competitive syllabi."),
        DomainResource("PIB (Current Affairs)", "https://pib.gov.in", "Exams Prep", "Official government releases for UPSC, SSC, and Banking."),
        DomainResource("ETS GRE / TOEFL", "https://www.ets.org", "Exams Prep", "Official prep material and sample tests for GRE and TOEFL."),
        DomainResource("British Council IELTS", "https://takeielts.britishcouncil.org", "Exams Prep", "Official IELTS practice tests and band guides."),

        // Agriculture & Vet
        DomainResource("FAO Knowledge", "https://www.fao.org", "Agriculture", "Global agriculture, soil, forestry, and food security guides."),
        DomainResource("ICAR Portal", "https://icar.org.in", "Agriculture", "Indian agricultural research, crop tech, and vet education."),

        // Education & Teaching
        DomainResource("UNESCO Education", "https://www.unesco.org/en/education", "Teaching", "Global pedagogy standards, curriculum, and teacher guides."),
        DomainResource("edX", "https://www.edx.org", "Teaching", "Courses on instructional design, education policy, and EdTech."),

        // Hospitality & Aviation
        DomainResource("UN Tourism Academy", "https://www.unwto.org", "Hospitality", "Global tourism, hotel management, and sustainability learning."),
        DomainResource("ICAO Training", "https://www.icao.int", "Hospitality", "International civil aviation safety and career standards."),

        // Freelancing
        DomainResource("Upwork", "https://www.upwork.com", "Freelancing", "Global bidding platform for professional freelance contracts."),
        DomainResource("Fiverr", "https://www.fiverr.com", "Freelancing", "Service gig marketplace for design, dev, writing, and video."),
        DomainResource("Freelancer", "https://www.freelancer.com", "Freelancing", "Project-based marketplace across engineering and creative skills."),

        // Productivity
        DomainResource("Notion", "https://www.notion.so", "Productivity", "All-in-one workspace for wikis, notes, syllabi, and databases."),
        DomainResource("Trello", "https://trello.com", "Productivity", "Visual kanban boards for assignments and project sprints."),
        DomainResource("Zotero", "https://www.zotero.org", "Productivity", "Free citation manager and research paper organizer.")
    )
}
