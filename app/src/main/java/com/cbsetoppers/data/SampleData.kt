package com.cbsetoppers.data

object SampleData {
    val subjects = listOf("All", "Physics", "Chemistry", "Mathematics", "Biology", "English")
    val classes = listOf("Class 10", "Class 12")

    val studyMaterials = listOf(
        StudyMaterial(
            id = "pdf_1",
            title = "Class 10 Mathematics - Chapter 1: Real Numbers Notes",
            subject = "Mathematics",
            classLevel = "Class 10",
            fileUrl = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
            fileSize = "150 KB",
            description = "Detailed formula sheets, definitions, solved examples, and previous year board exam questions for Real Numbers."
        ),
        StudyMaterial(
            id = "pdf_2",
            title = "Class 12 Physics - Chapter 1: Electrostatic Potential",
            subject = "Physics",
            classLevel = "Class 12",
            fileUrl = "https://www.learningcontainer.com/wp-content/uploads/2019/09/sample-pdf-file.pdf",
            fileSize = "1.0 MB",
            description = "Comprehensive study notes covering electrostatic potential, capacitance, dielectric effects, and key derivations."
        ),
        StudyMaterial(
            id = "pdf_3",
            title = "Class 10 Science - Chapter 5: Periodic Classification",
            subject = "Chemistry",
            classLevel = "Class 10",
            fileUrl = "https://unec.edu.az/application/uploads/2014/12/pdf-sample.pdf",
            fileSize = "80 KB",
            description = "Quick revision notes on Dobereiner's Triads, Newlands' Law of Octaves, Mendeleev's Periodic Table, and Modern Periodic Table trends."
        ),
        StudyMaterial(
            id = "pdf_4",
            title = "Class 12 Mathematics - Integration Formulas & Tricks",
            subject = "Mathematics",
            classLevel = "Class 12",
            fileUrl = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
            fileSize = "150 KB",
            description = "Formula booklet containing indefinite integrals, definite integration properties, and shortcut tricks for JEE/Boards."
        ),
        StudyMaterial(
            id = "pdf_5",
            title = "Class 12 Biology - Molecular Basis of Inheritance",
            subject = "Biology",
            classLevel = "Class 12",
            fileUrl = "https://www.learningcontainer.com/wp-content/uploads/2019/09/sample-pdf-file.pdf",
            fileSize = "1.0 MB",
            description = "Handwritten toppers notes on DNA replication, transcription, translation, lac operon, and DNA fingerprinting."
        ),
        StudyMaterial(
            id = "pdf_6",
            title = "Class 10 English - Literature Chapter Summary & QA",
            subject = "English",
            classLevel = "Class 10",
            fileUrl = "https://unec.edu.az/application/uploads/2014/12/pdf-sample.pdf",
            fileSize = "80 KB",
            description = "Summaries, themes, and important long/short questions for all prose and poetry lessons."
        )
    )

    val videoLectures = listOf(
        VideoLecture(
            id = "vid_1",
            title = "Electrostatics Class 12: Electric Field & Charges",
            subject = "Physics",
            classLevel = "Class 12",
            youtubeVideoId = "aqz-KE-bpKQ",
            duration = "10:07",
            instructor = "Dr. H. C. Verma",
            description = "Detailed conceptual lecture explaining Coulomb's Law, Electric Fields, lines of force, and Gauss's Law applications.",
            thumbnailUrl = "https://images.unsplash.com/photo-1507668077129-56e32842fceb?w=500&q=80"
        ),
        VideoLecture(
            id = "vid_2",
            title = "Chemical Bonding: Hybridization & VSEPR Theory",
            subject = "Chemistry",
            classLevel = "Class 12",
            youtubeVideoId = "aqz-KE-bpKQ",
            duration = "10:53",
            instructor = "Prof. Rajat Sen",
            description = "Learn how to find hybridization, shape, and geometry of central atoms using VSEPR theory and hybridization rules.",
            thumbnailUrl = "https://images.unsplash.com/photo-1532187863486-abf9d39d66e8?w=500&q=80"
        ),
        VideoLecture(
            id = "vid_3",
            title = "Class 10 Quadratic Equations: Complete Masterclass",
            subject = "Mathematics",
            classLevel = "Class 10",
            youtubeVideoId = "aqz-KE-bpKQ",
            duration = "0:15",
            instructor = "Anand Kumar (Super 30)",
            description = "A step-by-step lecture covering quadratic formula, nature of roots, word problems, and shortcuts for quick calculations.",
            thumbnailUrl = "https://images.unsplash.com/photo-1635070041078-e363dbe005cb?w=500&q=80"
        ),
        VideoLecture(
            id = "vid_4",
            title = "Class 12 Optics: Wave Optics & Huygen's Principle",
            subject = "Physics",
            classLevel = "Class 12",
            youtubeVideoId = "aqz-KE-bpKQ",
            duration = "0:15",
            instructor = "Dr. H. C. Verma",
            description = "Introduction to wave front, Huygen's principle, reflection and refraction proof using wave theory.",
            thumbnailUrl = "https://images.unsplash.com/photo-1506784983877-45594efa4cbe?w=500&q=80"
        ),
        VideoLecture(
            id = "vid_5",
            title = "Class 10 Heredity and Evolution: Monohybrid Cross",
            subject = "Biology",
            classLevel = "Class 10",
            youtubeVideoId = "aqz-KE-bpKQ",
            duration = "10:07",
            instructor = "Dr. Shreya Roy",
            description = "A visual explanation of Mendel's law of inheritance, monohybrid cross, Punnett square, and ratio analysis.",
            thumbnailUrl = "https://images.unsplash.com/photo-1530026405186-ed1ea0ac7a63?w=500&q=80"
        )
    )
}
