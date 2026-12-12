package com.ezanvakti.app.data.local

import com.ezanvakti.app.data.model.DuaItem
import com.ezanvakti.app.data.model.HijriHoliday

object IslamicContent {

    val zikirList = listOf(
        "Sübhanallah" to "Allah tüm noksanlıklardan münezzehtir",
        "Elhamdülillah" to "Hamd yalnızca Allah'a mahsustur",
        "Allahu Ekber" to "Allah en büyüktür",
        "Lâ ilâhe illallah" to "Allah'tan başka ilah yoktur",
        "Estağfirullah" to "Allah'tan bağışlanma dilerim",
        "Sübhanallahi ve bihamdihi" to "Allah'ı hamd ile tesbih ederim"
    )

    val dailyDuas = listOf(
        DuaItem(
            title = "Ezan Duası",
            occasion = "Ezan okunduktan sonra okunur",
            arabic = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ",
            pronunciation = "Allâhümme Rabbe hâzihid-da'vetit-tâmmeh ves-salâtil-kâimeh, âti Muhammedenil-vesîlete vel-fadîleh veb'ashü makâmen mahmûdenillezî veadteh.",
            meaning = "Ey bu eksiksiz davetin ve kılınacak namazın Rabbi olan Allah'ım! Muhammed'e vesileyi ve fazileti ver; O'nu kendisine vaat ettiğin Makam-ı Mahmud'a ulaştır."
        ),
        DuaItem(
            title = "Sabah Akşam Şükür ve Korunma Duası",
            occasion = "Her gün sabah ve akşam 3 defa",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            pronunciation = "Bismillâhillezî lâ yedurru measmihî şey'ün fil-ardı ve lâ fis-semâi ve hüves-semîul-alîm.",
            meaning = "İsmiyle birlikte yerde ve gökte hiçbir şeyin zarar veremediği Allah'ın adıyla. O, hakkıyla işiten ve her şeyi bilendir."
        ),
        DuaItem(
            title = "Sıkıntı ve Huzur Duası (İnşirah)",
            occasion = "Gönül ferahlığı ve kolaylık için",
            arabic = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي",
            pronunciation = "Rabbişrah lî sadrî ve yessir lî emrî.",
            meaning = "Rabbim! Göğsüme genişlik ver ve işimi bana kolaylaştır."
        ),
        DuaItem(
            title = "Anne Baba ve Müminler İçin Dua",
            occasion = "Her namazın ardından",
            arabic = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
            pronunciation = "Rabbenağfir lî ve li-vâlideyye velil-mü'minîne yevme yekûmul-hisâb.",
            meaning = "Ey Rabbimiz! Hesap gününde beni, anne babamı ve bütün müminleri bağışla."
        ),
        DuaItem(
            title = "Şifa ve Afiyet Duası",
            occasion = "Hastalık ve halsizlik anında",
            arabic = "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَأْسَ اشْفِ أَنْتَ الشَّافِي لَا شِفَاءَ إِلَّا شِفَاؤُكَ",
            pronunciation = "Allâhümme Rabben-nâs ezhibil-be'se işfi enteş-şâfî lâ şifâe illâ şifâük.",
            meaning = "Ey insanların Rabbi olan Allah'ım! Acıyı gider, şifa ver. Şifa veren ancak Sensin. Senin şifandan başka şifa yoktur."
        ),
        DuaItem(
            title = "Yemek Duası",
            occasion = "Sofra başında şükür için",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            pronunciation = "Elhamdülillâhillezî et'amenâ ve sekânâ ve cealenâ müslimîn.",
            meaning = "Bizi yediren, içiren ve Müslümanlardan kılan Allah'a hamdolsun."
        )
    )

    val hijriHolidays = listOf(
        HijriHoliday("Üç Ayların Başlangıcı", "1 Receb 1448", "11 Aralık 2026", "Receb, Şaban ve Ramazan manevi ikliminin başlangıcı"),
        HijriHoliday("Regaip Kandili", "2 Receb 1448", "12 Aralık 2026", "Receb ayının ilk cuma gecesi"),
        HijriHoliday("Miraç Kandili", "27 Receb 1448", "5 Ocak 2027", "Peygamber Efendimizin (s.a.v.) Miraç gecesi"),
        HijriHoliday("Berat Kandili", "15 Şaban 1448", "24 Ocak 2027", "Af ve mağfiret gecesi"),
        HijriHoliday("Ramazan Başlangıcı", "1 Ramazan 1448", "9 Şubat 2027", "On bir ayın sultanı Ramazan-ı Şerif"),
        HijriHoliday("Kadir Gecesi", "27 Ramazan 1448", "7 Mart 2027", "Bin aydan hayırlı gece"),
        HijriHoliday("Ramazan Bayramı (1. Gün)", "1 Şevval 1448", "11 Mart 2027", "Şevval ayının ilk günü"),
        HijriHoliday("Kurban Bayramı (1. Gün)", "10 Zilhicce 1448", "18 Mayıs 2027", "Zilhicce ayının 10. günü")
    )

    val hijriMonthNamesTr = mapOf(
        1 to "Muharrem",
        2 to "Safer",
        3 to "Rebiülevvel",
        4 to "Rebiülahir",
        5 to "Cemaziyelevvel",
        6 to "Cemaziyelahir",
        7 to "Receb",
        8 to "Şaban",
        9 to "Ramazan",
        10 to "Şevval",
        11 to "Zilkade",
        12 to "Zilhicce"
    )

    val gregorianMonthNamesTr = mapOf(
        1 to "Ocak",
        2 to "Şubat",
        3 to "Mart",
        4 to "Nisan",
        5 to "Mayıs",
        6 to "Haziran",
        7 to "Temmuz",
        8 to "Ağustos",
        9 to "Eylül",
        10 to "Ekim",
        11 to "Kasım",
        12 to "Aralık"
    )
}
