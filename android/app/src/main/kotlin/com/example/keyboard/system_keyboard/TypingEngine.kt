package com.example.keyboard.system_keyboard

import android.graphics.PointF
import android.graphics.RectF
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

data class SuggestionResult(
    val words: List<String>,
    val autoCorrectReplacement: String? = null,
    val emojis: List<String> = emptyList(),
    val shortcutExpansion: String? = null,
    val detectedLanguage: String? = null
)

class TypingEngine(private val prefs: KeyboardPreferences) {

    private val whitespaceRegex = Regex("""\s+""")
    private val nonAzRegex = Regex("""[^a-z]""")
    private val lastTokenRegex = Regex("""([^\s]+)$""")
    private val prevWordAfterSpaceRegex = Regex("""([a-zA-Z\u0900-\u097F]+)\s+$""")
    private val composingWordRegex = Regex("""([a-zA-Z'\u0900-\u097F]+)$""")
    private val prevWordBeforeComposingRegex = Regex("""([a-zA-Z\u0900-\u097F]+)\s+[a-zA-Z'\u0900-\u097F]+$""")

    private var cachedVocabLang: String? = null
    private var cachedVocabVersion: Int = -1
    private var cachedVocab: List<String> = emptyList()
    private var cachedVocabLowerSet: Set<String> = emptySet()

    private val englishWords = listOf(
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "I", "it", "for", "not", "on", "with",
        "he", "as", "you", "do", "at", "this", "but", "his", "by", "from", "they", "we", "say", "her",
        "she", "or", "an", "will", "my", "one", "all", "would", "there", "their", "what", "so", "up",
        "out", "if", "about", "who", "get", "which", "go", "me", "when", "make", "can", "like", "time",
        "no", "just", "him", "know", "take", "people", "into", "year", "your", "good", "some", "could",
        "them", "see", "other", "than", "then", "now", "look", "only", "come", "its", "over", "think",
        "also", "back", "after", "use", "two", "how", "our", "work", "first", "well", "way", "even",
        "new", "want", "because", "any", "these", "give", "day", "most", "us", "hello", "hey", "hi",
        "morning", "night", "evening", "afternoon", "thanks", "thank", "please", "sorry", "love", "miss",
        "happy", "birthday", "congratulations", "awesome", "amazing", "great", "nice", "cool", "super",
        "funny", "laugh", "smile", "friend", "friends", "family", "home", "office", "meeting", "call",
        "message", "reply", "send", "wait", "soon", "today", "tomorrow", "yesterday", "tonight", "weekend",
        "busy", "free", "ready", "done", "sure", "okay", "yes", "yeah", "nope", "maybe", "always", "never",
        "really", "actually", "literally", "definitely", "probably", "honestly", "seriously", "seriously",
        "please", "welcome", "excuse", "problem", "issue", "help", "support", "question", "answer", "idea",
        "plan", "party", "dinner", "lunch", "breakfast", "coffee", "tea", "water", "food", "pizza",
        "movie", "music", "song", "game", "play", "watch", "read", "write", "sleep", "wake", "drive",
        "travel", "trip", "flight", "train", "car", "bike", "phone", "laptop", "email", "address",
        "number", "name", "place", "city", "country", "india", "world", "life", "heart", "dream",
        "success", "peace", "joy", "hope", "luck", "wish", "bless", "festival", "diwali", "holi",
        "celebrate", "weekend", "monday", "tuesday", "wednesday", "thursday", "friday", "saturday",
        "sunday", "January", "February", "March", "April", "May", "June", "July", "August",
        "September", "October", "November", "December", "beautiful", "wonderful", "fantastic", "perfect",
        "understand", "remember", "forget", "believe", "agree", "disagree", "promise", "check", "update",
        "share", "photo", "video", "status", "story", "post", "comment", "follow", "trending", "viral"
    )

    private val hinglishAndRegionalWords = listOf(
        "hi", "bro", "bhai", "yaar", "dost", "kya", "kar", "raha", "rahi", "hai", "hain", "kaise",
        "ho", "aaj", "kal", "parso", "mera", "meri", "tera", "teri", "nahi", "haan", "hanji", "accha",
        "theek", "chal", "chalo", "kaha", "kahan", "idhar", "udhar", "jaldi", "aao", "karo", "mujhe",
        "tujhe", "hum", "tum", "aap", "baat", "batao", "bata", "sun", "suno", "dekho", "milte", "milo",
        "khana", "khaya", "paani", "chai", "ghar", "kaam", "paisa", "mast", "zabardast", "bahut",
        "badiya", "shukriya", "dhanyawad", "namaste", "subah", "raat", "shaam", "pyaar", "dil",
        "khush", "udaas", "mazak", "maza", "sahi", "galat", "bilkul", "zaroor", "abhi", "baad",
        // Nimadi & Malvi preserved from original KeyboardService
        "kai", "kathe", "jaano", "aayo", "choro", "chori", "kha", "pivo", "bhari", "motiyar", "dikra",
        "kahu", "padio", "jaye", "karto", "kay", "katha", "jana", "aana", "bhaya", "dada", "bhiya",
        "bataw", "riyo", "he", "ni", "tharo", "maro", "hove", "aai", "gai", "dikro", "rayu"
    )

    private val hindiWords = listOf(
        // अभिवादन और शिष्टाचार (Greetings & Politeness)
        "नमस्ते", "नमस्कार", "प्रणाम", "सुप्रभात", "शुभ", "रात्रि", "प्रभात", "संध्या", "स्वागत", "अलविदा",
        "धन्यवाद", "शुक्रिया", "कृपया", "माफ़", "क्षमा", "ज़रूर", "बिल्कुल", "अवश्य", "स्वागतम्", "आभार",
        "बधाई", "शुभकामनाएँ", "मुबारक", "जन्मदिन", "सालगिरह", "त्योहार", "दीवाली", "होली", "रक्षाबंधन", "ईद",

        // सर्वनाम और संबंधवाचक (Pronouns & Determiners)
        "मैं", "मैंने", "मुझे", "मेरा", "मेरी", "मेरे", "हम", "हमने", "हमें", "हमारा", "हमारी", "हमारे",
        "तुम", "तुम्हें", "तुम्हारा", "तुम्हारी", "तुम्हारे", "तू", "तेरा", "तेरी", "तेरे",
        "आप", "आपने", "आपको", "आपका", "आपकी", "आपके", "स्वयं", "खुद",
        "यह", "वह", "ये", "वे", "इस", "उस", "इन", "उन", "इसका", "उसका", "इनका", "उनका",
        "जो", "जिस", "जिसे", "कौन", "क्या", "क्यों", "कब", "कहाँ", "कैसे", "कैसा", "कैसी", "कितना", "कितनी", "कितने",
        "कोई", "कुछ", "सब", "सभी", "सारा", "सारी", "हर", "प्रत्येक", "अपना", "अपनी", "अपने", "दूसरा", "अन्य",

        // सहायक और सामान्य क्रियाएँ (Common Verbs)
        "है", "हैं", "हूँ", "हो", "था", "थी", "थे", "होगा", "होगी", "होंगे", "हुआ", "हुई", "हुए",
        "कर", "करो", "करना", "करता", "करती", "करते", "किया", "की", "किए", "करूँगा", "करेंगे",
        "रहा", "रही", "रहे", "जा", "जाओ", "जाना", "जाता", "जाती", "जाते", "गया", "गयी", "गई", "गए", "जाएँगे",
        "आ", "आओ", "आना", "आता", "आती", "आते", "आया", "आयी", "आई", "आए", "आएँगे",
        "ले", "लो", "लेना", "लिया", "दे", "दो", "देना", "दिया", "बता", "बताओ", "बताना", "बताया",
        "देख", "देखो", "देखना", "देखा", "सुन", "सुनो", "सुनना", "सुना", "बोल", "बोलो", "बोलना", "बोला",
        "कह", "कहो", "कहना", "कहा", "पढ़", "पढ़ो", "पढ़ना", "पढ़ा", "लिख", "लिखो", "लिखना", "लिखा",
        "खा", "खाओ", "खाना", "खाया", "पी", "पियो", "पीना", "पिया", "सो", "सोना", "सोया", "उठ", "उठना", "जागना",
        "मिल", "मिलो", "मिलना", "मिला", "मिलते", "चल", "चलो", "चलना", "चला", "रुक", "रुको", "रुकना",
        "बैठ", "बैठो", "बैठना", "खड़े", "समझ", "समझो", "समझना", "समझा", "जान", "जानना", "जानता", "मानना",
        "चाह", "चाहिए", "चाहता", "चाहती", "चाहते", "लगता", "लगती", "लगा", "सकता", "सकती", "सकते", "पाना",
        "भेज", "भेजो", "भेजना", "भेजा", "लाना", "लाओ", "खोलो", "बंद", "रख", "रखो", "रखना", "दिलाना",
        "सोच", "सोचो", "सोचना", "सोचा", "पूछ", "पूछो", "पूछना", "पूछा", "बनाना", "बनाओ", "सीखना", "सिखाना",

        // संयोजक, पूर्वसर्ग और अव्यय (Conjunctions, Postpositions, Adverbs)
        "और", "या", "लेकिन", "परंतु", "मगर", "किंतु", "क्योंकि", "इसलिए", "ताकि", "अगर", "यदि", "तो", "भी", "ही",
        "में", "पर", "से", "को", "का", "के", "की", "लिए", "साथ", "बिना", "तक", "पास", "दूर", "अंदर", "बाहर",
        "ऊपर", "नीचे", "आगे", "पीछे", "पहले", "बाद", "सामने", "बीच", "तरफ", "ओर", "द्वारा",
        "नहीं", "ना", "मत", "हाँ", "हाँजी", "जी", "शायद", "पक्का", "सच", "झूठ", "फिर", "दोबारा",
        "यहाँ", "वहाँ", "इधर", "उधर", "जहाँ", "कहीं", "हरदम", "हमेशा", "कभी", "तभी", "अभी", "तुरंत", "जल्दी", "धीरे",

        // समय और दिन (Time, Days & Calendar)
        "आज", "कल", "परसों", "सुबह", "दोपहर", "शाम", "रात", "सवेरे", "दिन", "सप्ताह", "महीना", "साल", "वर्ष",
        "समय", "वक़्त", "घंटा", "मिनट", "सेकंड", "क्षण", "पल", "तारीख", "अवकाश", "छुट्टी",
        "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार", "रविवार",
        "जनवरी", "फरवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर",

        // विशेषण और भावनाएँ (Adjectives & Emotions)
        "अच्छा", "अच्छी", "अच्छे", "बढ़िया", "बेहतरीन", "शानदार", "लाजवाब", "मस्त", "ज़बरदस्त", "सुंदर", "खूबसूरत",
        "प्यारा", "प्यारी", "ठीक", "सही", "गलत", "बुरा", "खराब", "बड़ा", "बड़ी", "बड़े", "छोटा", "छोटी", "छोटे",
        "नया", "नयी", "नई", "नए", "पुराना", "पुरानी", "लंबा", "ऊँचा", "गहरा", "तेज़", "धीमा", "आसान", "मुश्किल", "कठिन",
        "ज़रूरी", "महत्वपूर्ण", "विशेष", "साधारण", "पूरा", "पूरी", "आधा", "थोड़ा", "कम", "ज़्यादा", "अधिक", "बहुत",
        "खुश", "खुशी", "प्रसन्न", "उदास", "दुखी", "गुस्सा", "नाराज़", "प्यार", "प्रेम", "स्नेह", "दोस्ती", "आशा", "उम्मीद",
        "शांति", "आनंद", "मज़ा", "थकान", "नींद", "भूख", "प्यास", "ताज़ा", "गर्म", "ठंडा", "मीठा", "तीखा", "साफ़",

        // परिवार, लोग और रिश्ते (Family & People)
        "दोस्त", "मित्र", "यार", "भाई", "भैया", "बहन", "दीदी", "माँ", "माता", "मम्मी", "पापा", "पिता", "बेटा", "बेटी",
        "बच्चा", "बच्चे", "लड़का", "लड़की", "आदमी", "औरत", "व्यक्ति", "लोग", "परिवार", "घर", "सदस्य",
        "दादा", "दादी", "नाना", "नानी", "चाचा", "चाची", "मामा", "मामी", "पति", "पत्नी", "मेहमान", "पड़ोसी", "गुरु", "शिक्षक",

        // दैनिक जीवन, काम, पढ़ाई और स्थान (Daily Life, Work, Study & Places)
        "काम", "कार्य", "नौकरी", "ऑफ़िस", "दफ़्तर", "बैठक", "व्यापार", "दुकान", "बाज़ार", "पैसा", "रुपया", "रुपये", "कीमत",
        "स्कूल", "विद्यालय", "कॉलेज", "कक्षा", "परीक्षा", "पढ़ाई", "किताब", "पुस्तक", "कागज़", "कलम", "सवाल", "जवाब", "उत्तर",
        "फ़ोन", "मोबाइल", "कंप्यूटर", "इंटरनेट", "संदेश", "ख़बर", "समाचार", "फ़ोटो", "तस्वीर", "वीडियो", "गाना", "संगीत", "खेल",
        "चाय", "कॉफ़ी", "पानी", "जल", "दूध", "रोटी", "चावल", "दाल", "सब्ज़ी", "फल", "मिठाई", "नाश्ता", "भोजन", "खाना",
        "कमरा", "दरवाज़ा", "खिड़की", "रास्ता", "सड़क", "गाड़ी", "बस", "ट्रेन", "यात्रा", "सफ़र", "शहर", "गाँव", "देश", "भारत", "दुनिया",
        "ईश्वर", "भगवान", "प्रार्थना", "मंदिर", "जीवन", "ज़िंदगी", "सपना", "सफलता", "मेहनत", "हिम्मत", "विश्वास", "भरोसा",
        "बात", "बातें", "कहानी", "शब्द", "भाषा", "हिन्दी", "हिंदी", "अंग्रेज़ी", "मतलब", "कारण", "तरीका", "समस्या", "मदद", "सहायता",

        // गिनती (Numbers)
        "एक", "दो", "तीन", "चार", "पाँच", "छह", "सात", "आठ", "नौ", "दस", "सौ", "हज़ार", "लाख", "करोड़", "पहला", "दूसरा", "तीसरा"
    )

    private val hindiTranslitMap = mapOf(
        "namaste" to "नमस्ते",
        "namaskar" to "नमस्कार",
        "suprabhat" to "सुप्रभात",
        "dhanyawad" to "धन्यवाद",
        "shukriya" to "शुक्रिया",
        "kripya" to "कृपया",
        "maaf" to "माफ़",
        "zaroor" to "ज़रूर",
        "bilkul" to "बिल्कुल",
        "kya" to "क्या",
        "kaise" to "कैसे",
        "kaisa" to "कैसा",
        "kaisi" to "कैसी",
        "kyu" to "क्यों",
        "kyun" to "क्यों",
        "kab" to "कब",
        "kaha" to "कहाँ",
        "kahan" to "कहाँ",
        "kaun" to "कौन",
        "hai" to "है",
        "hain" to "हैं",
        "hoon" to "हूँ",
        "ho" to "हो",
        "haan" to "हाँ",
        "nahi" to "नहीं",
        "nhi" to "नहीं",
        "theek" to "ठीक",
        "accha" to "अच्छा",
        "bahut" to "बहुत",
        "badiya" to "बढ़िया",
        "sab" to "सब",
        "kuch" to "कुछ",
        "aur" to "और",
        "lekin" to "लेकिन",
        "bhai" to "भाई",
        "behen" to "बहन",
        "dost" to "दोस्त",
        "parivar" to "परिवार",
        "pyaar" to "प्यार",
        "dil" to "दिल",
        "khush" to "खुश",
        "khushi" to "खुशी",
        "ghar" to "घर",
        "kaam" to "काम",
        "samay" to "समय",
        "aaj" to "आज",
        "kal" to "कल",
        "parso" to "परसों",
        "abhi" to "अभी",
        "subah" to "सुबह",
        "shaam" to "शाम",
        "raat" to "रात",
        "khana" to "खाना",
        "paani" to "पानी",
        "chai" to "चाय",
        "madad" to "मदद",
        "bharat" to "भारत",
        "hindi" to "हिन्दी",
        "zindagi" to "ज़िंदगी",
        "bhagwan" to "भगवान",
        "janamdin" to "जन्मदिन",
        "badhai" to "बधाई",
        "diwali" to "दीवाली",
        "holi" to "होली"
    )

    private val hinglishToHindiMap = mapOf(
        "namaste" to "नमस्ते",
        "namaskar" to "नमस्कार",
        "pranam" to "प्रणाम",
        "kya" to "क्या",
        "kaise" to "कैसे",
        "kaisa" to "कैसा",
        "kaisi" to "कैसी",
        "hai" to "है",
        "hain" to "हैं",
        "hoon" to "हूँ",
        "hu" to "हूँ",
        "ho" to "हो",
        "tha" to "था",
        "thi" to "थी",
        "the" to "थे",
        "haan" to "हाँ",
        "han" to "हाँ",
        "hanji" to "हाँजी",
        "nahi" to "नहीं",
        "nhi" to "नहीं",
        "na" to "ना",
        "theek" to "ठीक",
        "thik" to "ठीक",
        "accha" to "अच्छा",
        "acha" to "अच्छा",
        "acchi" to "अच्छी",
        "shukriya" to "शुक्रिया",
        "dhanyawad" to "धन्यवाद",
        "dhanyavad" to "धन्यवाद",
        "bhai" to "भाई",
        "bhaiya" to "भैया",
        "bhiya" to "भिया",
        "behen" to "बहन",
        "dost" to "दोस्त",
        "yaar" to "यार",
        "pyaar" to "प्यार",
        "pyar" to "प्यार",
        "dil" to "दिल",
        "ghar" to "घर",
        "aaj" to "आज",
        "kal" to "कल",
        "parso" to "परसों",
        "abhi" to "अभी",
        "baad" to "बाद",
        "subah" to "सुबह",
        "shaam" to "शाम",
        "sham" to "शाम",
        "raat" to "रात",
        "suprabhat" to "सुप्रभात",
        "shubh" to "शुभ",
        "ratriy" to "रात्रि",
        "ratri" to "रात्रि",
        "khana" to "खाना",
        "paani" to "पानी",
        "pani" to "पानी",
        "chai" to "चाय",
        "bahut" to "बहुत",
        "bht" to "बहुत",
        "badiya" to "बढ़िया",
        "badhiya" to "बढ़िया",
        "mast" to "मस्त",
        "maza" to "मज़ा",
        "khush" to "खुश",
        "khushi" to "खुशी",
        "main" to "मैं",
        "mein" to "मैं",
        "hum" to "हम",
        "tum" to "तुम",
        "aap" to "आप",
        "mera" to "मेरा",
        "meri" to "मेरी",
        "mere" to "मेरे",
        "tera" to "तेरा",
        "teri" to "तेरी",
        "tere" to "तेरे",
        "hamara" to "हमारा",
        "tumhara" to "तुम्हारा",
        "aapka" to "आपका",
        "mujhe" to "मुझे",
        "mjhe" to "मुझे",
        "tujhe" to "तुझे",
        "kar" to "कर",
        "karo" to "करो",
        "karna" to "करना",
        "raha" to "रहा",
        "rahi" to "रही",
        "rahe" to "रहे",
        "chal" to "चल",
        "chalo" to "चलो",
        "aao" to "आओ",
        "aaya" to "आया",
        "aayi" to "आयी",
        "gaya" to "गया",
        "gayi" to "गयी",
        "jao" to "जाओ",
        "jana" to "जाना",
        "kaha" to "कहा",
        "kahan" to "कहाँ",
        "yahan" to "यहाँ",
        "wahan" to "वहाँ",
        "idhar" to "इधर",
        "udhar" to "उधर",
        "jaldi" to "जल्दी",
        "baat" to "बात",
        "batao" to "बताओ",
        "suno" to "सुनो",
        "dekho" to "देखो",
        "samajh" to "समझ",
        "pata" to "पता",
        "kaam" to "काम",
        "samay" to "समय",
        "paisa" to "पैसा",
        "zindagi" to "ज़िंदगी",
        "duniya" to "दुनिया",
        "bhagwan" to "भगवान",
        "ishwar" to "ईश्वर",
        "janamdin" to "जन्मदिन",
        "badhai" to "बधाई",
        "mubarak" to "मुबारक",
        "diwali" to "दीवाली",
        "holi" to "होली",
        "bharat" to "भारत",
        "hindi" to "हिन्दी",
        "maaf" to "माफ़",
        "kripya" to "कृपया",
        "zaroor" to "ज़रूर",
        "bilkul" to "बिल्कुल",
        "sahi" to "सही",
        "galat" to "गलत",
        "thoda" to "थोड़ा",
        "zyada" to "ज़्यादा",
        "bada" to "बड़ा",
        "chhota" to "छोटा",
        "naya" to "नया",
        "purana" to "पुराना",
        "ji" to "जी",
        "ram" to "राम",
        "krishna" to "कृष्ण",
        "eesu" to "ईसु",
        "isu" to "ईसु",
        "lajarya" to "लाजर्या",
        "laajarya" to "लाजर्या",
        "yeshu" to "यीशु",
        "surya" to "सूर्य",
        "ladka" to "लड़का",
        "ladki" to "लड़की",
        "parivar" to "परिवार",
        "subh" to "शुभ",
        "milte" to "मिलते",
        "milo" to "मिलो",
        "ja" to "जा",
        "aa" to "आ",
        "le" to "ले",
        "de" to "दे",
        "se" to "से",
        "ko" to "को",
        "ka" to "का",
        "ki" to "की",
        "ke" to "के",
        "me" to "में",
        "par" to "पर",
        "aur" to "और",
        "ya" to "या",
        "bhi" to "भी",
        "hi" to "ही",
        "to" to "तो",
        "ab" to "अब",
        "kab" to "कब",
        "jab" to "जब",
        "tab" to "तब",
        "kyu" to "क्यों",
        "kyun" to "क्यों",
        "kaun" to "कौन",
        "kitna" to "कितना",
        "kitni" to "कितनी",
        "kitne" to "कितने",
        "kaisa" to "कैसा",
        "kaisi" to "कैसी",
        "kyunki" to "क्योंकि",
        "isliye" to "इसलिए",
        "lekin" to "लेकिन",
        "magar" to "मगर",
        "agar" to "अगर",
        "phir" to "फिर",
        "fir" to "फिर",
        "sab" to "सब",
        "sabhi" to "सभी",
        "kuch" to "कुछ",
        "koi" to "कोई",
        "apna" to "अपना",
        "apni" to "अपनी",
        "apne" to "अपने",
        "aapko" to "आपको",
        "aapke" to "आपके",
        "aapki" to "आपकी",
        "hamari" to "हमारी",
        "hamare" to "हमारे",
        "tumhara" to "तुम्हारा",
        "tumhari" to "तुम्हारी",
        "tumhare" to "तुम्हारे",
        "humko" to "हमको",
        "humein" to "हमें",
        "tumhe" to "तुम्हें",
        "maine" to "मैंने",
        "aapne" to "आपने",
        "usne" to "उसने",
        "isne" to "इसने",
        "uska" to "उसका",
        "uski" to "उसकी",
        "uske" to "उसके",
        "iska" to "इसका",
        "iski" to "इसकी",
        "iske" to "इसके",
        "saath" to "साथ",
        "liye" to "लिए",
        "bina" to "बिना",
        "paas" to "पास",
        "door" to "दूर",
        "pehle" to "पहले",
        "uppar" to "ऊपर",
        "upar" to "ऊपर",
        "neeche" to "नीचे",
        "niche" to "नीचे",
        "aage" to "आगे",
        "peeche" to "पीछे",
        "piche" to "पीछे",
        "andar" to "अंदर",
        "bahar" to "बाहर",
        "hamesha" to "हमेशा",
        "kabhi" to "कभी",
        "shayad" to "शायद",
        "sach" to "सच",
        "jhooth" to "झूठ",
        "juth" to "झूठ",
        "maa" to "माँ",
        "mummy" to "मम्मी",
        "papa" to "पापा",
        "beta" to "बेटा",
        "beti" to "बेटी",
        "baccha" to "बच्चा",
        "bacche" to "बच्चे",
        "didi" to "दीदी",
        "dada" to "दादा",
        "dadi" to "दादी",
        "nana" to "नाना",
        "nani" to "नानी",
        "chacha" to "चाचा",
        "mama" to "मामा",
        "log" to "लोग",
        "aadmi" to "आदमी",
        "aurat" to "औरत",
        "mitra" to "मित्र",
        "dosti" to "दोस्ती",
        "madad" to "मदद",
        "sahayata" to "सहायता",
        "bhejo" to "भेजो",
        "bhejna" to "भेजना",
        "bheja" to "भेजा",
        "likho" to "लिखो",
        "likhna" to "लिखना",
        "padho" to "पढ़ो",
        "padhna" to "पढ़ना",
        "padhai" to "पढ़ाई",
        "bol" to "बोल",
        "bolo" to "बोलो",
        "bolna" to "बोलना",
        "kahaan" to "कहाँ",
        "kehna" to "कहना",
        "kaho" to "कहो",
        "socho" to "सोचो",
        "sochna" to "सोचना",
        "pucho" to "पूछो",
        "puchna" to "पूछना",
        "dekh" to "देख",
        "dekhna" to "देखना",
        "dekha" to "देखा",
        "sun" to "सुन",
        "sunna" to "सुनना",
        "suna" to "सुना",
        "chahiye" to "चाहिए",
        "chahta" to "चाहता",
        "chahti" to "चाहती",
        "sakta" to "सकता",
        "sakti" to "सकती",
        "sakte" to "सकते",
        "bana" to "बना",
        "banao" to "बनाओ",
        "banana" to "बनाना",
        "rakho" to "रखो",
        "rakhna" to "रखना",
        "ruko" to "रुको",
        "rukna" to "रुकना",
        "baitho" to "बैठो",
        "baithna" to "बैठना",
        "kholo" to "खोलो",
        "band" to "बंद",
        "shuru" to "शुरू",
        "khatam" to "ख़त्म",
        "khabar" to "ख़बर",
        "samachar" to "समाचार",
        "sandesh" to "संदेश",
        "bhasha" to "भाषा",
        "shabd" to "शब्द",
        "matlab" to "मतलब",
        "sawal" to "सवाल",
        "jawab" to "जवाब",
        "samasya" to "समस्या",
        "din" to "दिन",
        "mahina" to "महीना",
        "saal" to "साल",
        "dopahar" to "दोपहर",
        "chhutti" to "छुट्टी",
        "chutti" to "छुट्टी",
        "somwar" to "सोमवार",
        "mangalwar" to "मंगलवार",
        "budhwar" to "बुधवार",
        "guruwar" to "गुरुवार",
        "shukrawar" to "शुक्रवार",
        "shaniwar" to "शनिवार",
        "raviwar" to "रविवार",
        "shandar" to "शानदार",
        "behtareen" to "बेहतरीन",
        "sundar" to "सुंदर",
        "khoobsurat" to "खूबसूरत",
        "pyaara" to "प्यारा",
        "pyaari" to "प्यारी",
        "asli" to "असली",
        "zaroori" to "ज़रूरी",
        "jaruri" to "ज़रूरी",
        "mushkil" to "मुश्किल",
        "aasan" to "आसान",
        "poora" to "पूरा",
        "aadha" to "आधा",
        "kam" to "कम",
        "jyada" to "ज़्यादा",
        "gussa" to "गुस्सा",
        "naraz" to "नाराज़",
        "udaas" to "उदास",
        "neend" to "नींद",
        "bhookh" to "भूख",
        "pyaas" to "प्यास",
        "garam" to "गर्म",
        "thanda" to "ठंडा",
        "meetha" to "मीठा",
        "saaf" to "साफ़",
        "roti" to "रोटी",
        "chawal" to "चावल",
        "doodh" to "दूध",
        "mithai" to "मिठाई",
        "nashta" to "नाश्ता",
        "bhojan" to "भोजन",
        "shehar" to "शहर",
        "gaon" to "गाँव",
        "desh" to "देश",
        "raasta" to "रास्ता",
        "safar" to "सफ़र",
        "yatra" to "यात्रा",
        "naukri" to "नौकरी",
        "dukaan" to "दुकान",
        "bazaar" to "बाज़ार",
        "rupaya" to "रुपया",
        "rupaye" to "रुपये",
        "kitaab" to "किताब",
        "gaana" to "गाना",
        "sangeet" to "संगीत",
        "khel" to "खेल",
        "sapna" to "सपना",
        "mehnat" to "मेहनत",
        "himmat" to "हिम्मत",
        "vishwas" to "विश्वास",
        "bharosa" to "भरोसा",
        "prarthana" to "प्रार्थना",
        "mandir" to "मंदिर",
        "shanti" to "शांति",
        "anand" to "आनंद",
        "swagat" to "स्वागत",
        "alvida" to "अलविदा",
        "ek" to "एक",
        "char" to "चार",
        "paanch" to "पाँच",
        "chhah" to "छह",
        "saat" to "सात",
        "aath" to "आठ",
        "nau" to "नौ",
        "das" to "दस",
        "sau" to "सौ",
        "hazaar" to "हज़ार",
        "hajar" to "हज़ार",
        "lakh" to "लाख",
        "crore" to "करोड़"
    )

    private val commonTypos = mapOf(
        "teh" to "the",
        "adn" to "and",
        "taht" to "that",
        "waht" to "what",
        "hwat" to "what",
        "hte" to "the",
        "recieve" to "receive",
        "seperate" to "separate",
        "occured" to "occurred",
        "definately" to "definitely",
        "definatly" to "definitely",
        "tommorow" to "tomorrow",
        "tomorow" to "tomorrow",
        "becuase" to "because",
        "becasue" to "because",
        "beacuse" to "because",
        "untill" to "until",
        "wich" to "which",
        "whcih" to "which",
        "thier" to "their",
        "freind" to "friend",
        "frend" to "friend",
        "im" to "I'm",
        "i'm" to "I'm",
        "dont" to "don't",
        "didnt" to "didn't",
        "cant" to "can't",
        "wont" to "won't",
        "isnt" to "isn't",
        "arent" to "aren't",
        "wasnt" to "wasn't",
        "werent" to "weren't",
        "couldnt" to "couldn't",
        "wouldnt" to "wouldn't",
        "shouldnt" to "shouldn't",
        "ive" to "I've",
        "ill" to "I'll",
        "id" to "I'd",
        "youre" to "you're",
        "theyre" to "they're",
        "theres" to "there's",
        "whats" to "what's",
        "thats" to "that's",
        "lets" to "let's",
        "helllo" to "hello",
        "helo" to "hello",
        "thnks" to "thanks",
        "thx" to "thanks",
        "plz" to "please",
        "pls" to "please",
        "msg" to "message",
        "bday" to "birthday",
        "gud" to "good",
        "mrng" to "morning",
        "nyt" to "night",
        "luv" to "love",
        "u" to "you",
        "r" to "are",
        "kese" to "kaise",
        "nhi" to "nahi",
        "h" to "hai",
        "mjhe" to "mujhe",
        "bht" to "bahut"
    )

    private val nextWordBigrams = mapOf(
        "good" to listOf("morning", "night", "evening", "job", "luck", "idea"),
        "happy" to listOf("birthday", "new", "anniversary", "weekend", "to"),
        "thank" to listOf("you", "god", "so"),
        "thanks" to listOf("a", "so", "for", "bro", "yaar"),
        "how" to listOf("are", "is", "was", "about", "much"),
        "are" to listOf("you", "we", "they", "doing"),
        "see" to listOf("you", "ya", "tomorrow", "soon"),
        "on" to listOf("my", "the", "time", "it"),
        "my" to listOf("way", "friend", "love", "phone", "home"),
        "i" to listOf("am", "will", "have", "love", "think", "know"),
        "i'm" to listOf("on", "good", "busy", "sorry", "happy", "ready"),
        "what" to listOf("are", "is", "happened", "about", "time"),
        "where" to listOf("are", "is", "you", "we"),
        "call" to listOf("me", "you", "later", "now"),
        "let" to listOf("me", "us", "know"),
        "let's" to listOf("go", "meet", "do", "talk"),
        "kya" to listOf("kar", "hal", "hua", "baat", "scene"),
        "kaise" to listOf("ho", "hain", "aap", "bro"),
        "kar" to listOf("raha", "rahi", "rahe", "do", "lo"),
        "theek" to listOf("hai", "hoon", "tha", "bro"),
        "bahut" to listOf("badiya", "accha", "mast", "shukriya"),
        "aaj" to listOf("kya", "kal", "sham", "raat"),
        "नमस्ते" to listOf("कैसे", "भाई", "दोस्त", "जी"),
        "कैसे" to listOf("हैं", "हो", "रहा", "लगा"),
        "क्या" to listOf("है", "कर", "हुआ", "बात"),
        "मैं" to listOf("ठीक", "अभी", "घर", "काम"),
        "आप" to listOf("कैसे", "क्या", "कहाँ", "ठीक"),
        "हम" to listOf("सब", "लोग", "कल", "आज"),
        "तुम" to listOf("कैसे", "क्या", "कहाँ", "कब"),
        "बहुत" to listOf("अच्छा", "बढ़िया", "धन्यवाद", "खुश"),
        "शुभ" to listOf("रात्रि", "प्रभात", "दिन", "संध्या"),
        "ठीक" to listOf("है", "हूँ", "था", "लगा"),
        "आज" to listOf("क्या", "शाम", "सुबह", "रात"),
        "कल" to listOf("मिलते", "सुबह", "आऊँगा", "बात"),
        "घर" to listOf("पर", "जा", "आ", "में"),
        "काम" to listOf("कर", "है", "पर", "हो"),
        "मेरा" to listOf("नाम", "घर", "काम", "दोस्त"),
        "buenos" to listOf("dias", "tardes"),
        "buenas" to listOf("noches", "tardes"),
        "bonjour" to listOf("comment", "mon", "tout"),
        "merci" to listOf("beaucoup", "bien", "mon")
    )

    fun detectLanguage(text: String): String? {
        if (text.isBlank()) return null
        if (text.any { it in '\u0900'..'\u097F' }) return "hi_IN"

        val words = text.lowercase()
            .split(whitespaceRegex)
            .map { it.replace(nonAzRegex, "") }
            .filter { it.length >= 2 }
            .takeLast(6)
        if (words.isEmpty()) return null

        val hinglishMarkers = setOf(
            "kya", "kaise", "hai", "hain", "haan", "nahi", "nhi", "bhai", "yaar", "dost",
            "aaj", "kal", "mera", "meri", "tera", "teri", "theek", "kar", "raha", "rahi",
            "chalo", "chal", "kaha", "kahan", "mujhe", "tujhe", "hum", "tum", "aap", "baat",
            "batao", "suno", "dekho", "accha", "bahut", "badiya", "shukriya", "namaste",
            "kai", "kathe", "jaano", "aayo", "choro", "chori", "bhaya", "bhiya", "dikra", "tharo", "maro"
        )

        var hingScore = 0
        for (w in words) {
            if (hinglishMarkers.contains(w)) hingScore++
        }
        return if (hingScore > 0) "hinglish" else null
    }

    fun transliterateRomanToHindi(input: String): String {
        val clean = input.trim().lowercase()
        if (clean.isEmpty() || !clean.all { it in 'a'..'z' }) return input
        hinglishToHindiMap[clean]?.let { return it }

        val sb = StringBuilder()
        var i = 0
        var prevWasConsonant = false

        val multiConsonants = listOf(
            "ksh" to "क्ष", "gy" to "ज्ञ", "sh" to "श", "chh" to "छ", "ch" to "च",
            "kh" to "ख", "gh" to "घ", "jh" to "झ", "th" to "थ", "dh" to "ध",
            "ph" to "फ", "bh" to "भ"
        )
        val singleConsonants = mapOf(
            'k' to "क", 'g' to "ग", 'c' to "च", 'j' to "ज", 't' to "त", 'd' to "द",
            'n' to "न", 'p' to "प", 'f' to "फ", 'b' to "ब", 'm' to "म", 'y' to "य",
            'r' to "र", 'l' to "ल", 'v' to "व", 'w' to "व", 's' to "स", 'h' to "ह",
            'z' to "ज़", 'q' to "क", 'x' to "क्स"
        )
        val multiVowelsInd = listOf("aa" to "आ", "ai" to "ऐ", "au" to "औ", "ee" to "ई", "oo" to "ऊ", "ri" to "ऋ")
        val singleVowelsInd = mapOf('a' to "अ", 'i' to "इ", 'u' to "उ", 'e' to "ए", 'o' to "ओ")
        val multiMatras = listOf("aa" to "ा", "ai" to "ै", "au" to "ौ", "ee" to "ी", "oo" to "ू", "ri" to "ृ")
        val singleMatras = mapOf('i' to "ि", 'u' to "ु", 'e' to "े", 'o' to "ो")

        while (i < clean.length) {
            val rest = clean.substring(i)

            // 1. Check multi-char vowel
            val mvMatch = if (prevWasConsonant) multiMatras.firstOrNull { rest.startsWith(it.first) }
            else multiVowelsInd.firstOrNull { rest.startsWith(it.first) }
            if (mvMatch != null) {
                sb.append(mvMatch.second)
                i += mvMatch.first.length
                prevWasConsonant = false
                continue
            }

            // 2. Check single vowel
            val ch = clean[i]
            if (ch in "aeiou") {
                if (prevWasConsonant) {
                    if (ch == 'a') {
                        // Trailing 'a' after consonant in 3+ letter words usually represents 'ा' (e.g. mera, lajarya)
                        if (i == clean.length - 1 && clean.length >= 3) {
                            sb.append("ा")
                        }
                    } else {
                        sb.append(singleMatras[ch] ?: "")
                    }
                } else {
                    sb.append(singleVowelsInd[ch] ?: "")
                }
                i++
                prevWasConsonant = false
                continue
            }

            // 3. Check multi-char consonant
            val mcMatch = multiConsonants.firstOrNull { rest.startsWith(it.first) }
            if (mcMatch != null) {
                if (prevWasConsonant) sb.append("्")
                sb.append(mcMatch.second)
                i += mcMatch.first.length
                prevWasConsonant = true
                continue
            }

            // 4. Single consonant
            val sc = singleConsonants[ch]
            if (sc != null) {
                if (prevWasConsonant) sb.append("्")
                sb.append(sc)
                i++
                prevWasConsonant = true
                continue
            }

            i++
            prevWasConsonant = false
        }
        return sb.toString()
    }

    fun activeVocabulary(overrideLanguage: String? = null): List<String> {
        val cfg = prefs.getConfig()
        val lang = overrideLanguage ?: cfg.activeLanguage
        val version = prefs.vocabVersion
        if (cachedVocabLang == lang && cachedVocabVersion == version && cachedVocab.isNotEmpty()) {
            return cachedVocab
        }
        val combined = LinkedHashSet<String>()
        combined.addAll(prefs.getCustomDictionary())
        when (lang) {
            "hinglish" -> {
                combined.addAll(hindiWords)
                combined.addAll(hinglishToHindiMap.values)
                combined.addAll(hinglishAndRegionalWords)
                combined.addAll(englishWords)
            }
            "hi_IN" -> {
                combined.addAll(hindiWords)
                combined.addAll(hinglishToHindiMap.values)
                combined.addAll(hindiTranslitMap.values)
                combined.addAll(hinglishAndRegionalWords)
                combined.addAll(englishWords)
            }
            else -> {
                combined.addAll(englishWords)
                combined.addAll(hinglishAndRegionalWords)
            }
        }
        val list = combined.toList()
        cachedVocabLang = lang
        cachedVocabVersion = version
        cachedVocab = list
        cachedVocabLowerSet = list.mapTo(HashSet(list.size * 2)) { it.lowercase() }
        return list
    }

    fun getSuggestions(textBeforeCursor: String): SuggestionResult {
        val cfg = prefs.getConfig()
        val shortcuts = prefs.getShortcuts()
        // Respect explicit Hinglish/Hindi mode; only auto-detect when in English mode
        val detectedLang = if (cfg.autoDetectLanguage && cfg.activeLanguage == "en_IN") detectLanguage(textBeforeCursor) else null
        val effectiveLang = if (cfg.activeLanguage == "hinglish" || cfg.activeLanguage == "hi_IN") {
            cfg.activeLanguage
        } else {
            detectedLang ?: cfg.activeLanguage
        }

        val trimmedEnd = textBeforeCursor.trimEnd()
        val lastToken = lastTokenRegex.find(textBeforeCursor)?.value ?: ""

        if (lastToken == "/date") {
            val today = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            return SuggestionResult(words = listOf(today), shortcutExpansion = today, detectedLanguage = detectedLang)
        }
        if (lastToken == "/time") {
            val now = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            return SuggestionResult(words = listOf(now), shortcutExpansion = now, detectedLanguage = detectedLang)
        }
        if (lastToken == "/dt") {
            val dt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            return SuggestionResult(words = listOf(dt), shortcutExpansion = dt, detectedLanguage = detectedLang)
        }
        if (lastToken.isNotEmpty() && shortcuts.containsKey(lastToken)) {
            val expanded = shortcuts[lastToken]!!
            return SuggestionResult(words = listOf(expanded), shortcutExpansion = expanded, detectedLanguage = detectedLang)
        }

        // Next-word prediction after Space
        if (textBeforeCursor.endsWith(" ")) {
            if (!cfg.nextWordPredictionEnabled) return SuggestionResult(emptyList(), detectedLanguage = detectedLang)
            val prevWord = prevWordAfterSpaceRegex.find(textBeforeCursor)?.groupValues?.getOrNull(1)?.lowercase()
            if (prevWord == null) {
                val starter = when (effectiveLang) {
                    "hinglish", "hi_IN" -> listOf("क्या", "हाँ", "कैसे", "आज")
                    else -> listOf("I", "Hi", "Yes", "Thanks")
                }
                return SuggestionResult(starter, detectedLanguage = detectedLang)
            }

            val combinedNext = LinkedHashSet<String>()
            combinedNext.addAll(prefs.getLearnedNextWords(prevWord))
            nextWordBigrams[prevWord]?.let { combinedNext.addAll(it) }
            if (combinedNext.size < 4) {
                val personalTop = prefs.getWordFrequencies().entries.sortedByDescending { it.value }.map { it.key }.take(3)
                combinedNext.addAll(personalTop)
                val defaults = when (effectiveLang) {
                    "hinglish", "hi_IN" -> listOf("है", "हो", "रहा", "भाई")
                    else -> listOf("and", "the", "to", "for")
                }
                combinedNext.addAll(defaults)
            }
            val emojis = if (cfg.emojiPredictionEnabled) EmojiRepository.predictEmojisForText(prevWord) else emptyList()
            return SuggestionResult(words = combinedNext.take(4), emojis = emojis.take(2), detectedLanguage = detectedLang)
        }

        // Composing current word (Latin or Hindi Devanagari)
        val wordMatch = composingWordRegex.find(textBeforeCursor)
        if (wordMatch == null) {
            return SuggestionResult(emptyList(), detectedLanguage = detectedLang)
        }

        val composing = wordMatch.value
        val lower = composing.lowercase()
        val vocab = activeVocabulary(effectiveLang)
        val freqs = prefs.getWordFrequencies()

        // In Hinglish mode, always put Hindi Devanagari transliteration first!
        if (cfg.activeLanguage == "hinglish" && lower.all { it in 'a'..'z' }) {
            val hindiWord = transliterateRomanToHindi(lower)
            val candidates = LinkedHashSet<String>()
            candidates.add(hindiWord)
            hinglishToHindiMap.entries
                .filter { it.key.startsWith(lower) && it.key != lower }
                .take(3)
                .forEach { candidates.add(it.value) }
            candidates.add(composing)
            val predictedEmojis = if (cfg.emojiPredictionEnabled) EmojiRepository.predictEmojisForText(trimmedEnd) else emptyList()
            return SuggestionResult(
                words = candidates.take(4),
                autoCorrectReplacement = hindiWord,
                emojis = predictedEmojis.take(2),
                detectedLanguage = "hinglish"
            )
        }

        val prevWordMatch = prevWordBeforeComposingRegex.find(textBeforeCursor)
        val prevWord = prevWordMatch?.groupValues?.getOrNull(1)?.lowercase()
        val learnedFollowers = if (prevWord != null) prefs.getLearnedNextWords(prevWord).toSet() else emptySet()
        val builtInFollowers = if (prevWord != null) (nextWordBigrams[prevWord]?.toSet() ?: emptySet()) else emptySet()

        var autoCorrect: String? = null
        if (cfg.autoCorrectEnabled) {
            autoCorrect = commonTypos[lower]
            if (autoCorrect == null && lower.length >= 4 && !cachedVocabLowerSet.contains(lower)) {
                autoCorrect = findClosestWord(lower, vocab)
            }
        }

        val candidates = LinkedHashSet<String>()
        if ((effectiveLang == "hi_IN" || effectiveLang == "hinglish") && hindiTranslitMap.containsKey(lower)) {
            candidates.add(hindiTranslitMap[lower]!!)
        }
        if (autoCorrect != null) {
            candidates.add(autoCorrect)
        }

        val prefixMatches = vocab
            .filter { it.lowercase().startsWith(lower) && !it.equals(lower, ignoreCase = true) }
            .sortedByDescending { w ->
                val lw = w.lowercase()
                val learnedBoost = if (learnedFollowers.contains(lw)) 1000 else 0
                val bigramBoost = if (builtInFollowers.contains(lw)) 500 else 0
                learnedBoost + bigramBoost + (freqs[lw] ?: 0)
            }

        candidates.addAll(prefixMatches)

        val formatted = candidates.take(4).map { w ->
            if (composing.isNotEmpty() && composing[0].isUpperCase() && w.isNotEmpty() && w[0].isLetter()) {
                w.replaceFirstChar { it.titlecase(Locale.getDefault()) }
            } else {
                w
            }
        }

        val predictedEmojis = if (cfg.emojiPredictionEnabled) {
            EmojiRepository.predictEmojisForText(trimmedEnd)
        } else emptyList()

        return SuggestionResult(
            words = formatted,
            autoCorrectReplacement = autoCorrect,
            emojis = predictedEmojis.take(2),
            detectedLanguage = detectedLang
        )
    }

    fun getAutoCorrectOnSpace(wordBeforeSpace: String): String? {
        val cfg = prefs.getConfig()
        if (wordBeforeSpace.isBlank()) return null

        val shortcuts = prefs.getShortcuts()
        if (shortcuts.containsKey(wordBeforeSpace)) return shortcuts[wordBeforeSpace]

        // In Hinglish mode, convert typed Roman word directly into Hindi Devanagari!
        if (cfg.activeLanguage == "hinglish" && wordBeforeSpace.all { it in 'a'..'z' || it in 'A'..'Z' }) {
            return transliterateRomanToHindi(wordBeforeSpace)
        }

        if (!cfg.autoCorrectEnabled) return null

        val lower = wordBeforeSpace.lowercase()
        if (commonTypos.containsKey(lower)) {
            val fixed = commonTypos[lower]!!
            return if (wordBeforeSpace[0].isUpperCase() && fixed[0].isLowerCase()) {
                fixed.replaceFirstChar { it.titlecase(Locale.getDefault()) }
            } else fixed
        }

        val vocab = activeVocabulary()
        if (lower.length >= 4 && !vocab.any { it.equals(lower, ignoreCase = true) }) {
            val closest = findClosestWord(lower, vocab)
            if (closest != null) {
                return if (wordBeforeSpace[0].isUpperCase()) {
                    closest.replaceFirstChar { it.titlecase(Locale.getDefault()) }
                } else closest
            }
        }
        return null
    }

    private fun findClosestWord(input: String, vocab: List<String>): String? {
        var best: String? = null
        var bestDist = 2 // max edit distance 1 for crisp auto-correct
        for (word in vocab) {
            if (abs(word.length - input.length) > 1) continue
            val d = editDistance(input, word.lowercase())
            if (d < bestDist) {
                bestDist = d
                best = word
                if (d == 1) break
            }
        }
        return best
    }

    private fun editDistance(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }

    // --- Swipe / Glide Typing ---
    fun decodeSwipePath(points: List<PointF>, keyBounds: Map<String, RectF>): List<String> {
        if (points.size < 3 || keyBounds.isEmpty()) return emptyList()

        // Convert raw touch points into sequence of distinct hovered letters
        val keySequence = mutableListOf<Char>()
        for (pt in points) {
            val hit = findNearestLetterKey(pt, keyBounds) ?: continue
            if (keySequence.isEmpty() || keySequence.last() != hit) {
                keySequence.add(hit)
            }
        }
        if (keySequence.size < 2) return emptyList()

        val firstChar = keySequence.first()
        val lastChar = keySequence.last()
        val seqStr = keySequence.joinToString("")
        val freqs = prefs.getWordFrequencies()

        val scored = mutableListOf<Pair<String, Float>>()
        for (word in activeVocabulary()) {
            val w = word.lowercase()
            if (w.length < 2 || !w.all { it in 'a'..'z' }) continue
            if (w.first() != firstChar && !isAdjacentKey(w.first(), firstChar, keyBounds)) continue
            if (w.last() != lastChar && !isAdjacentKey(w.last(), lastChar, keyBounds)) continue

            // Subsequence match score + length similarity
            var idx = 0
            for (ch in seqStr) {
                if (idx < w.length && w[idx] == ch) idx++
            }
            val coverage = idx.toFloat() / w.length.toFloat()
            val lenPenalty = abs(w.length - keySequence.size) * 0.08f
            val startBonus = if (w.first() == firstChar) 0.35f else 0f
            val endBonus = if (w.last() == lastChar) 0.35f else 0f
            val freqBonus = ((freqs[w] ?: 0).coerceAtMost(20)) * 0.01f
            val score = coverage + startBonus + endBonus + freqBonus - lenPenalty

            if (score > 0.75f) {
                scored.add(word to score)
            }
        }

        return scored
            .sortedByDescending { it.second }
            .map { it.first }
            .distinct()
            .take(4)
    }

    private fun findNearestLetterKey(pt: PointF, keyBounds: Map<String, RectF>): Char? {
        var bestChar: Char? = null
        var bestDist = Float.MAX_VALUE
        for ((label, rect) in keyBounds) {
            if (label.length != 1) continue
            val ch = label[0].lowercaseChar()
            if (ch !in 'a'..'z') continue
            if (rect.contains(pt.x, pt.y)) return ch
            val dist = hypot((pt.x - rect.centerX()).toDouble(), (pt.y - rect.centerY()).toDouble()).toFloat()
            if (dist < bestDist) {
                bestDist = dist
                bestChar = ch
            }
        }
        return bestChar
    }

    private fun isAdjacentKey(a: Char, b: Char, keyBounds: Map<String, RectF>): Boolean {
        val r1 = keyBounds[a.toString()] ?: keyBounds[a.uppercase()] ?: return false
        val r2 = keyBounds[b.toString()] ?: keyBounds[b.uppercase()] ?: return false
        val dist = hypot((r1.centerX() - r2.centerX()).toDouble(), (r1.centerY() - r2.centerY()).toDouble())
        return dist <= r1.width() * 1.6f
    }
}
