package com.avolu.lyra.typing

/**
 * Tiny offline starter lexicon. This is deliberately conservative and is not advertised as a
 * full spell-checking dictionary. The API is designed so larger downloadable dictionaries can
 * replace this implementation without changing the IME.
 */
object OfflineLexicon {
    private val id = setOf(
        "aku","ada","agar","akan","akhir","air","aja","ajar","akan","ambil","anak","anda","apa","apakah",
        "atau","atas","awal","bagaimana","bagus","bahasa","bahkan","banyak","baru","bawa","bebas","belajar",
        "belum","benar","bentuk","besok","bisa","boleh","buat","buruk","cari","cepat","cukup","dalam","dan",
        "dapat","dari","datang","dekat","dengan","depan","di","dia","digunakan","dikit","diri","dong","dua",
        "dulu","empat","enak","enggak","gak","ga","gambar","game","gara","hari","harus","hasil","hati","hidup",
        "hitam","ide","ini","ingin","ingat","internet","itu","jadi","jalan","jam","jangan","jarang","jauh",
        "jelas","jika","juga","kabar","kadang","kalian","kami","kamu","kan","karena","kasih","kata","kecil",
        "ke","kembali","kemudian","kenapa","kerja","ketika","kita","kok","ku","kurang","lagi","lain","lalu",
        "lama","langsung","lebih","lihat","lima","luar","maaf","makan","maksud","mana","masih","masuk","mati",
        "media","memang","memberi","membuat","mencari","mendapat","menjadi","menulis","menunggu","menurut",
        "menyimpan","merasa","mereka","mesin","mudah","mungkin","mulai","nama","nanti","negara","nggak","nih",
        "nomor","normal","notifikasi","nyaman","oke","oleh","orang","pada","pagi","pakai","paling","panjang",
        "para","pas","pasti","penuh","pergi","perlu","pernah","pertama","pesan","pikir","pilih","pintar","pun",
        "pulang","saat","saja","sakit","salah","sama","sampai","sangat","saya","sayang","sebagai","sebelum",
        "sebenarnya","sebuah","secara","sedang","segala","sekarang","sekali","selalu","selesai","seluruh",
        "semua","sempat","sendiri","senang","seperti","sering","serius","setelah","setiap","siapa","sini",
        "sistem","situ","sudah","suka","supaya","tadi","tahu","tak","tambah","tangan","tanpa","tapi","tarik",
        "teks","telah","teman","tempat","tengah","tentang","terbaik","terima","terus","tetap","tidak","tiga",
        "tinggal","tolong","tombol","tugas","tulis","tunggu","tujuan","uang","ubah","untuk","urusan","usaha",
        "utama","waktu","warna","web","yang"
    )
    private val en = setOf(
        "a","about","above","account","actually","after","again","all","also","always","am","an","and","android",
        "answer","any","app","are","around","as","at","back","be","because","been","before","best","better",
        "between","big","but","by","can","change","chat","check","choose","clear","code","come","could","day",
        "did","different","do","does","done","down","each","easy","edit","else","end","enough","even","every",
        "example","fast","feel","few","file","find","first","for","from","full","get","give","go","good","great",
        "had","has","have","he","help","her","here","hey","high","him","his","home","how","i","if","in","into",
        "is","it","its","just","keep","key","keyboard","know","language","last","learn","left","let","like",
        "little","live","long","look","love","make","many","may","me","mean","message","more","most","much",
        "my","name","need","never","new","next","no","not","now","of","off","on","one","only","or","other",
        "our","out","over","own","people","please","point","put","read","really","right","run","same","say",
        "see","set","she","should","show","small","so","some","something","start","still","stop","sure","take",
        "tell","text","than","thank","that","the","their","them","then","there","these","they","thing","think",
        "this","those","through","time","to","today","too","try","turn","two","under","up","us","use","very",
        "wait","want","was","way","we","well","were","what","when","where","which","while","who","why","will",
        "with","word","work","world","would","write","yes","you","your"
    )

    fun contains(word: String, language: String): Boolean =
        word.lowercase() in if (language == "en") en else id

    fun suggest(word: String, language: String, limit: Int = 3): List<String> {
        val clean = word.trim().lowercase()
        if (clean.isEmpty() || clean.length > 24) return emptyList()
        val dictionary = if (language == "en") en else id
        val results = linkedSetOf(clean)
        dictionary.asSequence()
            .filter { it.startsWith(clean) && it != clean && it.length - clean.length <= 5 }
            .sortedBy { it.length }
            .take(limit - 1)
            .forEach(results::add)
        if (results.size < limit && clean.length >= 3 && clean !in dictionary) {
            val threshold = if (clean.length <= 5) 1 else 2
            val closest = dictionary.asSequence()
                .map { it to distance(clean, it, threshold) }
                .filter { it.second <= threshold }
                .minByOrNull { it.second }?.first
            if (closest != null) results.add(closest)
        }
        return results.take(limit)
    }

    fun bestCorrection(word: String, language: String): String? {
        val clean = word.trim().lowercase()
        if (clean.length < 3 || clean.length > 24) return null
        val dictionary = if (language == "en") en else id
        if (clean in dictionary) return null

        // Only autocorrect a clear nearest match. Suggestion-strip prefix matches must not
        // accidentally become automatic replacements, and ties are left to the user.
        val threshold = if (clean.length <= 5) 1 else 2
        val ranked = dictionary.asSequence()
            .map { candidate -> candidate to distance(clean, candidate, threshold) }
            .filter { it.second in 1..threshold }
            .sortedWith(compareBy<Pair<String, Int>> { it.second }
                .thenBy { kotlin.math.abs(it.first.length - clean.length) }
                .thenBy { it.first })
            .take(2)
            .toList()
        val best = ranked.firstOrNull() ?: return null
        if (ranked.size > 1 && ranked[1].second == best.second &&
            kotlin.math.abs(ranked[1].first.length - clean.length) ==
            kotlin.math.abs(best.first.length - clean.length)) return null
        return best.first
    }

    internal fun distance(a: String, b: String, stopAt: Int): Int {
        if (kotlin.math.abs(a.length - b.length) > stopAt) return stopAt + 1
        var previous = IntArray(b.length + 1) { it }
        for (i in a.indices) {
            val current = IntArray(b.length + 1)
            current[0] = i + 1
            var rowMin = current[0]
            for (j in b.indices) {
                val cost = if (a[i] == b[j]) 0 else 1
                current[j + 1] = minOf(
                    current[j] + 1,
                    previous[j + 1] + 1,
                    previous[j] + cost
                )
                rowMin = minOf(rowMin, current[j + 1])
            }
            if (rowMin > stopAt) return stopAt + 1
            previous = current
        }
        return previous[b.length]
    }
}
