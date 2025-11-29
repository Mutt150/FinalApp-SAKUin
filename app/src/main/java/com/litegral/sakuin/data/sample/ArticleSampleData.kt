package com.litegral.sakuin.data.sample

import com.litegral.sakuin.domain.model.Article
import com.litegral.sakuin.domain.model.Quiz
import com.litegral.sakuin.domain.model.Question

object ArticleSampleData {
    
    fun getSampleArticles(): List<Article> {
        return listOf(
            createMenabungArticle(),
            createInvestasiArticle(),
            createBudgetingArticle(),
            createKreditArticle()
        )
    }
    
    private fun createMenabungArticle(): Article {
        return Article(
            id = "article_001",
            title = "Menabung untuk Hari Sulit",
            content = """
                Menabung untuk hari sulit adalah langkah penting dalam menjaga kestabilan keuangan. Prinsip ini mengajarkan kita untuk menyisihkan sebagian pendapatan untuk menghadapi kejadian tak terduga seperti kehilangan pekerjaan, biaya pengobatan mendadak, atau perbaikan rumah yang mendesak. Dana darurat idealnya mencakup biaya hidup selama 3–6 bulan, termasuk kebutuhan pokok seperti makanan, transportasi, dan tempat tinggal.

                Menabung secara konsisten, meski dalam jumlah kecil, akan membantu membangun rasa aman dan mengurangi stres ketika situasi darurat muncul. Gunakan rekening terpisah agar dana darurat tidak tercampur dengan dana untuk kebutuhan sehari-hari. Hindari penggunaan dana ini kecuali dalam keadaan benar-benar mendesak.
            """.trimIndent(),
            videoUrl = "https://youtu.be/sCUghGYNGC4",
            thumbnailUrl = null,
            category = "Dasar Keuangan",
            readTime = 5,
            difficulty = "Pemula",
            points = 50,
            quiz = createMenabungQuiz()
        )
    }
    
    private fun createMenabungQuiz(): Quiz {
        return Quiz(
            id = "quiz_001",
            articleId = "article_001",
            questions = listOf(
                Question(
                    id = "q1_001",
                    question = "Apa yang sebaiknya dilakukan untuk menghindari penggunaan dana darurat secara sembarangan?",
                    options = listOf(
                        "Menyimpannya di dompet",
                        "Menggunakannya untuk liburan",
                        "Menyimpannya di rekening terpisah",
                        "Menaruhnya di rumah",
                        "Membuang ke tong sampah"
                    ),
                    correctAnswer = 2,
                    explanation = "Menyimpan dana darurat di rekening terpisah membantu mencegah penggunaan yang tidak perlu dan memastikan dana tersedia saat dibutuhkan.",
                    points = 10
                ),
                Question(
                    id = "q2_001",
                    question = "Berapa lama idealnya dana darurat dapat menutupi biaya hidup?",
                    options = listOf(
                        "1-2 bulan",
                        "3-6 bulan",
                        "6-12 bulan",
                        "1-2 tahun",
                        "Tidak perlu dana darurat"
                    ),
                    correctAnswer = 1,
                    explanation = "Dana darurat idealnya mencakup biaya hidup selama 3-6 bulan untuk memberikan keamanan finansial yang cukup.",
                    points = 10
                ),
                Question(
                    id = "q3_001",
                    question = "Kapan sebaiknya dana darurat digunakan?",
                    options = listOf(
                        "Untuk membeli barang yang diinginkan",
                        "Untuk investasi jangka panjang",
                        "Hanya dalam keadaan benar-benar mendesak",
                        "Untuk liburan keluarga",
                        "Untuk membayar tagihan rutin"
                    ),
                    correctAnswer = 2,
                    explanation = "Dana darurat hanya boleh digunakan dalam keadaan benar-benar mendesak seperti kehilangan pekerjaan atau biaya medis mendadak.",
                    points = 10
                ),
                Question(
                    id = "q4_001",
                    question = "Apa manfaat utama memiliki dana darurat?",
                    options = listOf(
                        "Mendapat bunga tinggi",
                        "Membangun rasa aman dan mengurangi stres",
                        "Menghindari pajak",
                        "Mendapat diskon khusus",
                        "Meningkatkan kredit score"
                    ),
                    correctAnswer = 1,
                    explanation = "Dana darurat memberikan rasa aman dan mengurangi stres finansial ketika menghadapi situasi darurat.",
                    points = 10
                ),
                Question(
                    id = "q5_001",
                    question = "Bagaimana cara terbaik untuk membangun dana darurat?",
                    options = listOf(
                        "Menabung dalam jumlah besar sekaligus",
                        "Menabung secara konsisten meski dalam jumlah kecil",
                        "Meminjam dari bank",
                        "Menggunakan kartu kredit",
                        "Menjual aset berharga"
                    ),
                    correctAnswer = 1,
                    explanation = "Menabung secara konsisten, meski dalam jumlah kecil, adalah cara terbaik untuk membangun dana darurat secara bertahap.",
                    points = 10
                )
            ),
            totalPoints = 50
        )
    }
    
    private fun createInvestasiArticle(): Article {
        return Article(
            id = "article_002",
            title = "Berinvestasi untuk Masa Depan",
            content = """
                Investasi adalah cara yang efektif untuk mengembangkan kekayaan jangka panjang. Dengan berinvestasi, uang Anda dapat bekerja dan menghasilkan keuntungan yang melebihi inflasi. Ada berbagai jenis investasi yang dapat dipilih, mulai dari saham, obligasi, reksa dana, hingga properti.

                Penting untuk memahami profil risiko Anda sebelum memulai investasi. Investor pemula sebaiknya memulai dengan investasi yang relatif aman dan belajar secara bertahap. Diversifikasi portofolio juga merupakan kunci untuk mengurangi risiko dan meningkatkan potensi keuntungan.
            """.trimIndent(),
            videoUrl = null,
            thumbnailUrl = null,
            category = "Investasi",
            readTime = 7,
            difficulty = "Menengah",
            points = 75,
            quiz = createInvestasiQuiz()
        )
    }
    
    private fun createInvestasiQuiz(): Quiz {
        return Quiz(
            id = "quiz_002",
            articleId = "article_002",
            questions = listOf(
                Question(
                    id = "q1_002",
                    question = "Apa manfaat utama dari berinvestasi?",
                    options = listOf(
                        "Mendapat uang cepat",
                        "Mengembangkan kekayaan jangka panjang",
                        "Menghindari pajak",
                        "Mendapat diskon belanja",
                        "Meningkatkan kredit score"
                    ),
                    correctAnswer = 1,
                    explanation = "Investasi bertujuan untuk mengembangkan kekayaan jangka panjang dengan memanfaatkan pertumbuhan ekonomi.",
                    points = 15
                ),
                Question(
                    id = "q2_002",
                    question = "Apa yang harus dipahami sebelum memulai investasi?",
                    options = listOf(
                        "Harga saham terbaru",
                        "Profil risiko pribadi",
                        "Berita terkini",
                        "Prediksi cuaca",
                        "Harga emas hari ini"
                    ),
                    correctAnswer = 1,
                    explanation = "Memahami profil risiko pribadi sangat penting untuk memilih jenis investasi yang sesuai dengan kemampuan dan tujuan finansial.",
                    points = 15
                ),
                Question(
                    id = "q3_002",
                    question = "Apa yang dimaksud dengan diversifikasi portofolio?",
                    options = listOf(
                        "Menjual semua investasi",
                        "Membeli satu jenis investasi saja",
                        "Menyebar investasi ke berbagai jenis aset",
                        "Menggunakan semua uang untuk investasi",
                        "Menghindari investasi sama sekali"
                    ),
                    correctAnswer = 2,
                    explanation = "Diversifikasi portofolio berarti menyebar investasi ke berbagai jenis aset untuk mengurangi risiko.",
                    points = 15
                ),
                Question(
                    id = "q4_002",
                    question = "Investor pemula sebaiknya memulai dengan investasi yang:",
                    options = listOf(
                        "Berisiko tinggi",
                        "Relatif aman",
                        "Membutuhkan modal besar",
                        "Tidak ada regulasi",
                        "Berjangka pendek"
                    ),
                    correctAnswer = 1,
                    explanation = "Investor pemula sebaiknya memulai dengan investasi yang relatif aman untuk belajar dan memahami pasar.",
                    points = 15
                ),
                Question(
                    id = "q5_002",
                    question = "Apa tujuan utama diversifikasi portofolio?",
                    options = listOf(
                        "Meningkatkan risiko",
                        "Mengurangi risiko dan meningkatkan potensi keuntungan",
                        "Menyulitkan manajemen",
                        "Menghabiskan lebih banyak uang",
                        "Mengikuti tren pasar"
                    ),
                    correctAnswer = 1,
                    explanation = "Diversifikasi bertujuan untuk mengurangi risiko dan meningkatkan potensi keuntungan dengan menyebar investasi.",
                    points = 15
                )
            ),
            totalPoints = 75
        )
    }
    
    private fun createBudgetingArticle(): Article {
        return Article(
            id = "article_003",
            title = "Budgeting 101",
            content = """
                Budgeting atau penganggaran adalah fondasi dari manajemen keuangan yang baik. Dengan membuat anggaran, Anda dapat mengontrol pengeluaran, mengidentifikasi area yang membutuhkan perhatian, dan memastikan bahwa Anda menabung untuk tujuan masa depan.

                Metode 50/30/20 adalah salah satu pendekatan populer dalam budgeting. 50% dari pendapatan untuk kebutuhan, 30% untuk keinginan, dan 20% untuk tabungan dan investasi. Penting untuk mencatat semua pengeluaran dan mengevaluasi anggaran secara berkala.
            """.trimIndent(),
            videoUrl = null,
            thumbnailUrl = null,
            category = "Penganggaran",
            readTime = 6,
            difficulty = "Pemula",
            points = 40,
            quiz = createBudgetingQuiz()
        )
    }
    
    private fun createBudgetingQuiz(): Quiz {
        return Quiz(
            id = "quiz_003",
            articleId = "article_003",
            questions = listOf(
                Question(
                    id = "q1_003",
                    question = "Apa manfaat utama dari budgeting?",
                    options = listOf(
                        "Mendapat uang lebih banyak",
                        "Mengontrol pengeluaran dan mengidentifikasi area yang perlu perhatian",
                        "Menghindari semua pengeluaran",
                        "Mendapat diskon khusus",
                        "Meningkatkan gaji"
                    ),
                    correctAnswer = 1,
                    explanation = "Budgeting membantu mengontrol pengeluaran dan mengidentifikasi area yang membutuhkan perhatian dalam keuangan.",
                    points = 8
                ),
                Question(
                    id = "q2_003",
                    question = "Menurut metode 50/30/20, berapa persen pendapatan yang sebaiknya dialokasikan untuk kebutuhan?",
                    options = listOf(
                        "30%",
                        "50%",
                        "20%",
                        "70%",
                        "40%"
                    ),
                    correctAnswer = 1,
                    explanation = "Menurut metode 50/30/20, 50% pendapatan sebaiknya dialokasikan untuk kebutuhan pokok.",
                    points = 8
                ),
                Question(
                    id = "q3_003",
                    question = "Berapa persen pendapatan yang sebaiknya dialokasikan untuk tabungan dan investasi?",
                    options = listOf(
                        "10%",
                        "20%",
                        "30%",
                        "50%",
                        "5%"
                    ),
                    correctAnswer = 1,
                    explanation = "Menurut metode 50/30/20, 20% pendapatan sebaiknya dialokasikan untuk tabungan dan investasi.",
                    points = 8
                ),
                Question(
                    id = "q4_003",
                    question = "Apa yang termasuk dalam kategori 'kebutuhan' dalam budgeting?",
                    options = listOf(
                        "Liburan",
                        "Makanan, tempat tinggal, dan transportasi",
                        "Hobi",
                        "Entertainment",
                        "Gadget terbaru"
                    ),
                    correctAnswer = 1,
                    explanation = "Kebutuhan mencakup hal-hal pokok seperti makanan, tempat tinggal, dan transportasi.",
                    points = 8
                ),
                Question(
                    id = "q5_003",
                    question = "Seberapa sering sebaiknya anggaran dievaluasi?",
                    options = listOf(
                        "Setahun sekali",
                        "Secara berkala",
                        "Tidak perlu dievaluasi",
                        "Hanya saat ada masalah",
                        "Setiap hari"
                    ),
                    correctAnswer = 1,
                    explanation = "Anggaran sebaiknya dievaluasi secara berkala untuk memastikan tetap relevan dengan kondisi keuangan.",
                    points = 8
                )
            ),
            totalPoints = 40
        )
    }
    
    private fun createKreditArticle(): Article {
        return Article(
            id = "article_004",
            title = "Memahami Skor Kredit",
            content = """
                Skor kredit adalah angka yang menunjukkan seberapa baik kemampuan Anda dalam mengelola kredit. Skor ini sangat penting karena mempengaruhi kemampuan Anda untuk mendapatkan pinjaman, kartu kredit, dan bahkan sewa rumah dengan syarat yang menguntungkan.

                Skor kredit dipengaruhi oleh beberapa faktor seperti riwayat pembayaran, jumlah utang, panjang riwayat kredit, jenis kredit, dan aplikasi kredit baru. Untuk meningkatkan skor kredit, bayarlah tagihan tepat waktu, jaga rasio utang tetap rendah, dan hindari aplikasi kredit yang tidak perlu.
            """.trimIndent(),
            videoUrl = null,
            thumbnailUrl = null,
            category = "Kredit",
            readTime = 8,
            difficulty = "Menengah",
            points = 60,
            quiz = createKreditQuiz()
        )
    }
    
    private fun createKreditQuiz(): Quiz {
        return Quiz(
            id = "quiz_004",
            articleId = "article_004",
            questions = listOf(
                Question(
                    id = "q1_004",
                    question = "Apa yang dimaksud dengan skor kredit?",
                    options = listOf(
                        "Jumlah uang yang dimiliki",
                        "Angka yang menunjukkan kemampuan mengelola kredit",
                        "Nilai properti yang dimiliki",
                        "Jumlah tabungan di bank",
                        "Gaji bulanan"
                    ),
                    correctAnswer = 1,
                    explanation = "Skor kredit adalah angka yang menunjukkan seberapa baik kemampuan seseorang dalam mengelola kredit.",
                    points = 12
                ),
                Question(
                    id = "q2_004",
                    question = "Faktor apa yang paling mempengaruhi skor kredit?",
                    options = listOf(
                        "Warna mata",
                        "Riwayat pembayaran",
                        "Hobi",
                        "Tempat tinggal",
                        "Makanan favorit"
                    ),
                    correctAnswer = 1,
                    explanation = "Riwayat pembayaran adalah faktor yang paling mempengaruhi skor kredit.",
                    points = 12
                ),
                Question(
                    id = "q3_004",
                    question = "Bagaimana cara meningkatkan skor kredit?",
                    options = listOf(
                        "Mengajukan banyak kredit",
                        "Membayar tagihan tepat waktu dan menjaga rasio utang tetap rendah",
                        "Menghindari semua kredit",
                        "Menggunakan semua limit kredit",
                        "Tidak pernah membayar tagihan"
                    ),
                    correctAnswer = 1,
                    explanation = "Membayar tagihan tepat waktu dan menjaga rasio utang tetap rendah adalah cara terbaik untuk meningkatkan skor kredit.",
                    points = 12
                ),
                Question(
                    id = "q4_004",
                    question = "Apa dampak skor kredit yang baik?",
                    options = listOf(
                        "Mendapat diskon belanja",
                        "Mudah mendapatkan pinjaman dengan syarat menguntungkan",
                        "Mendapat hadiah",
                        "Meningkatkan gaji",
                        "Menghindari pajak"
                    ),
                    correctAnswer = 1,
                    explanation = "Skor kredit yang baik memudahkan mendapatkan pinjaman, kartu kredit, dan sewa rumah dengan syarat yang menguntungkan.",
                    points = 12
                ),
                Question(
                    id = "q5_004",
                    question = "Faktor apa yang termasuk dalam perhitungan skor kredit?",
                    options = listOf(
                        "Umur",
                        "Riwayat pembayaran, jumlah utang, dan panjang riwayat kredit",
                        "Berat badan",
                        "Tinggi badan",
                        "Warna rambut"
                    ),
                    correctAnswer = 1,
                    explanation = "Skor kredit dipengaruhi oleh riwayat pembayaran, jumlah utang, panjang riwayat kredit, jenis kredit, dan aplikasi kredit baru.",
                    points = 12
                )
            ),
            totalPoints = 60
        )
    }
}
