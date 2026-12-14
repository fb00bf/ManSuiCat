package com.group_finity.mascot.menu;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Pet menu labels in the same language order as the tray. */
public final class MenuText {
    private MenuText() {}

    private static final List<String> KEYS = List.of(
            "name",
            "split", "remove", "actions", "follow", "scale", "limit", "unit",
            "increase", "decrease", "language", "settings", "quit",
            "appearance", "normal", "glass", "opacityHint",
            "HEART", "CAT", "SIT", "DANGLE", "WATCH",
            "RUN", "CRAWL", "JUMP", "HUG", "TOSS");
    private static final Map<String, List<String>> LABELS = new LinkedHashMap<>();

    static {
        add("en-GB", "English",
                "Split", "Remove", "Actions", "Follow cursor", "Pet size", "Pet limit", "",
                "Raise limit", "Lower limit", "Language", "Settings", "Quit",
                "Appearance", "Normal", "Liquid Glass", "Scroll to adjust opacity",
                "Make a heart", "Pet the cat", "Sit down", "Swing legs", "Sit facing cursor",
                "Run", "Crawl", "Jump", "Hug a friend", "Toss a friend");
        add("ar-SA", "العربية",
                "انقسام", "إزالة", "الحركات", "تتبع المؤشر", "حجم الجميع", "الحد الأقصى", "",
                "زيادة الحد الأقصى", "خفض الحد الأقصى", "اللغة", "الإعدادات", "خروج",
                "المظهر", "عادي", "زجاج سائل", "مرّر لضبط التعتيم",
                "رسم قلب باليدين", "ملاعبة القطة", "جلوس", "أرجحة الساقين", "جلوس باتجاه المؤشر",
                "ركض", "زحف", "قفز", "عناق صديقة", "قذف صديقة للأعلى");
        add("ca-ES", "Català",
                "Duplica", "Elimina", "Accions", "Segueix el cursor", "Mida de totes", "Límit total", "",
                "Apuja el límit", "Abaixa el límit", "Idioma", "Configuració", "Surt",
                "Aspecte", "Normal", "Vidre líquid", "Desplaça la roda per ajustar l’opacitat",
                "Fes un cor", "Juga amb el gat", "Seu", "Mou les cames", "Mira el cursor",
                "Corre", "Arrossega’t", "Salta", "Abraça una amiga", "Llança una amiga");
        add("de-DE", "Deutsch",
                "Verdoppeln", "Entfernen", "Aktionen", "Mauszeiger folgen", "Größe für alle", "Höchstzahl", "",
                "Limit erhöhen", "Limit senken", "Sprache", "Einstellungen", "Beenden",
                "Aussehen", "Normal", "Liquid Glass", "Zum Ändern der Deckkraft scrollen",
                "Herz formen", "Katze streicheln", "Hinsetzen", "Beine schwingen", "Zum Zeiger blicken",
                "Rennen", "Kriechen", "Springen", "Freundin umarmen", "Freundin hochwerfen");
        add("es-ES", "Español",
                "Duplicar", "Eliminar", "Acciones", "Seguir al cursor", "Tamaño de todas", "Límite total", "",
                "Aumentar el límite", "Reducir el límite", "Idioma", "Ajustes", "Salir",
                "Apariencia", "Normal", "Cristal líquido", "Desplázate para ajustar la opacidad",
                "Hacer un corazón", "Jugar con el gato", "Sentarse", "Mover las piernas", "Mirar al cursor",
                "Correr", "Gatear", "Saltar", "Abrazar a una amiga", "Lanzar a una amiga");
        add("fr-FR", "Français",
                "Dédoubler", "Retirer", "Actions", "Suivre le curseur", "Taille globale", "Limite totale", "",
                "Augmenter la limite", "Réduire la limite", "Langue", "Paramètres", "Quitter",
                "Apparence", "Normal", "Verre liquide", "Faites défiler pour régler l’opacité",
                "Faire un cœur", "Caresser le chat", "S’asseoir", "Balancer les jambes", "Regarder le curseur",
                "Courir", "Ramper", "Sauter", "Enlacer une amie", "Lancer une amie");
        add("hr-HR", "Hrvatski",
                "Udvostruči", "Ukloni", "Radnje", "Prati pokazivač", "Veličina svih", "Najviše", "",
                "Povećaj ograničenje", "Smanji ograničenje", "Jezik", "Postavke", "Izađi",
                "Izgled", "Obično", "Tekuće staklo", "Kotačićem prilagodi neprozirnost",
                "Napravi srce", "Pomazi mačku", "Sjedni", "Njiši nogama", "Gledaj pokazivač",
                "Trči", "Puži", "Skoči", "Zagrli prijateljicu", "Baci prijateljicu uvis");
        add("it-IT", "Italiano",
                "Duplica", "Rimuovi", "Azioni", "Segui il cursore", "Dimensione globale", "Limite totale", "",
                "Aumenta il limite", "Riduci il limite", "Lingua", "Impostazioni", "Esci",
                "Aspetto", "Normale", "Vetro liquido", "Scorri per regolare l’opacità",
                "Fai un cuore", "Gioca col gatto", "Siediti", "Dondola le gambe", "Guarda il cursore",
                "Corri", "Striscia", "Salta", "Abbraccia un’amica", "Lancia un’amica");
        add("nl-NL", "Nederlands",
                "Splitsen", "Verwijderen", "Acties", "Cursor volgen", "Algemene grootte", "Maximum", "",
                "Maximum verhogen", "Maximum verlagen", "Taal", "Instellingen", "Afsluiten",
                "Uiterlijk", "Normaal", "Vloeibaar glas", "Scrol om de dekking aan te passen",
                "Hartje maken", "Kat aaien", "Zitten", "Benen laten bungelen", "Naar cursor kijken",
                "Rennen", "Kruipen", "Springen", "Vriendin knuffelen", "Vriendin opgooien");
        add("pl-PL", "Polski",
                "Powiel", "Usuń", "Akcje", "Podążaj za kursorem", "Rozmiar wszystkich", "Łączny limit", "",
                "Zwiększ limit", "Zmniejsz limit", "Język", "Ustawienia", "Zakończ",
                "Wygląd", "Zwykły", "Płynne szkło", "Przewiń, aby zmienić krycie",
                "Pokaż serduszko", "Pogłaszcz kota", "Usiądź", "Machaj nogami", "Patrz na kursor",
                "Biegnij", "Czołgaj się", "Skocz", "Przytul koleżankę", "Podrzuć koleżankę");
        add("pt-BR", "Português (Brasil)",
                "Duplicar", "Remover", "Ações", "Seguir o cursor", "Tamanho geral", "Limite total", "",
                "Aumentar o limite", "Diminuir o limite", "Idioma", "Configurações", "Sair",
                "Aparência", "Normal", "Vidro líquido", "Role para ajustar a opacidade",
                "Fazer um coração", "Brincar com o gato", "Sentar", "Balançar as pernas", "Olhar para o cursor",
                "Correr", "Engatinhar", "Pular", "Abraçar uma amiga", "Lançar uma amiga");
        add("pt-PT", "Português (Portugal)",
                "Duplicar", "Remover", "Ações", "Seguir o ponteiro", "Tamanho geral", "Limite total", "",
                "Aumentar o limite", "Reduzir o limite", "Idioma", "Definições", "Sair",
                "Aspeto", "Normal", "Vidro líquido", "Desloque para ajustar a opacidade",
                "Fazer um coração", "Acariciar o gato", "Sentar-se", "Balançar as pernas", "Olhar para o ponteiro",
                "Correr", "Rastejar", "Saltar", "Abraçar uma amiga", "Atirar a amiga ao ar");
        add("ru-RU", "Русский",
                "Раздвоиться", "Удалить", "Действия", "Следовать за курсором", "Размер для всех", "Общий лимит", "",
                "Увеличить лимит", "Уменьшить лимит", "Язык", "Настройки", "Выйти",
                "Внешний вид", "Обычный", "Жидкое стекло", "Прокрутите для изменения непрозрачности",
                "Сложить сердечко", "Погладить кота", "Сесть", "Болтать ногами", "Смотреть на курсор",
                "Бежать", "Ползти", "Прыгнуть", "Обнять подругу", "Подбросить подругу");
        add("ro-RO", "Română",
                "Duplică", "Elimină", "Acțiuni", "Urmărește cursorul", "Mărime globală", "Limită totală", "",
                "Mărește limita", "Redu limita", "Limbă", "Setări", "Ieși",
                "Aspect", "Normal", "Sticlă lichidă", "Derulează pentru a regla opacitatea",
                "Fă o inimă", "Mângâie pisica", "Așază-te", "Leagănă picioarele", "Privește cursorul",
                "Aleargă", "Târăște-te", "Sari", "Îmbrățișează o prietenă", "Aruncă o prietenă în sus");
        add("sr-RS", "Srpski",
                "Udvostruči", "Ukloni", "Radnje", "Prati kursor", "Veličina svih", "Najviše", "",
                "Povećaj ograničenje", "Smanji ograničenje", "Jezik", "Podešavanja", "Izađi",
                "Izgled", "Obično", "Tečno staklo", "Točkićem podesi neprozirnost",
                "Napravi srce", "Pomazi mačku", "Sedi", "Njiši nogama", "Gledaj kursor",
                "Trči", "Puzi", "Skoči", "Zagrli drugaricu", "Baci drugaricu uvis");
        add("fi-FI", "Suomi",
                "Kahdenna", "Poista", "Toiminnot", "Seuraa osoitinta", "Kaikkien koko", "Enintään", "",
                "Nosta rajaa", "Laske rajaa", "Kieli", "Asetukset", "Lopeta",
                "Ulkoasu", "Tavallinen", "Nestelasi", "Säädä peittävyyttä vierittämällä",
                "Tee sydän", "Silitä kissaa", "Istu", "Heiluttele jalkoja", "Katso osoitinta",
                "Juokse", "Ryömi", "Hyppää", "Halaa ystävää", "Heitä ystävä ilmaan");
        add("vi-VN", "Tiếng Việt",
                "Phân thân", "Xóa", "Hành động", "Đi theo con trỏ", "Cỡ chung", "Tối đa", "",
                "Tăng giới hạn", "Giảm giới hạn", "Ngôn ngữ", "Cài đặt", "Thoát",
                "Giao diện", "Thông thường", "Kính lỏng", "Cuộn để điều chỉnh độ mờ đục",
                "Thả tim", "Chơi với mèo", "Ngồi xuống", "Ngồi đung đưa chân", "Ngồi nhìn con trỏ",
                "Chạy", "Bò", "Nhảy", "Ôm bạn", "Tung bạn lên");
        add("zh-CN", "简体中文",
                "分化", "删除", "动作", "跟随鼠标", "全局缩放", "全局上限", "只",
                "增加上限", "降低上限", "语言", "设置", "退出",
                "外观", "普通", "液态玻璃", "滚动调整不透明度，100% 最清晰",
                "万穗", "逗猫", "坐下", "坐下荡腿", "坐下面向鼠标",
                "奔跑", "爬行", "跳跃", "拥抱同伴", "抛起同伴");
        add("zh-TW", "繁體中文",
                "分身", "刪除", "動作", "跟隨滑鼠", "全域縮放", "數量上限", "隻",
                "提高上限", "降低上限", "語言", "設定", "結束",
                "外觀", "普通", "液態玻璃", "捲動調整不透明度，100% 最清晰",
                "比心", "逗貓", "坐下", "坐著晃腿", "坐著面向滑鼠",
                "奔跑", "爬行", "跳躍", "擁抱同伴", "拋起同伴");
        add("ko-KR", "한국어",
                "분신 만들기", "삭제", "동작", "마우스 따라가기", "전체 크기", "최대 수", "마리",
                "최대 수 늘리기", "최대 수 줄이기", "언어", "설정", "종료",
                "모양", "일반", "리퀴드 글래스", "스크롤하여 불투명도 조절",
                "하트 만들기", "고양이 쓰다듬기", "앉기", "앉아서 다리 흔들기", "앉아서 마우스 보기",
                "달리기", "기어가기", "점프", "친구 안아 주기", "친구를 위로 던지기");
        add("ja-JP", "日本語",
                "分身", "削除", "アクション", "カーソルを追う", "全体のサイズ", "上限", "匹",
                "上限を増やす", "上限を減らす", "言語", "設定", "終了",
                "外観", "通常", "リキッドグラス", "スクロールで不透明度を調整",
                "ハートを作る", "猫をなでる", "座る", "座って足をぶらぶら", "座ってカーソルを見る",
                "走る", "はう", "ジャンプ", "仲間をハグ", "仲間を放り上げる");
    }

    private static void add(String tag, String... labels) {
        if (labels.length != KEYS.size()) throw new IllegalArgumentException("Incomplete menu for " + tag);
        LABELS.put(tag, List.of(labels));
    }

    public static List<String> tags() { return List.copyOf(LABELS.keySet()); }

    public static String name(String tag) { return get(tag, "name"); }

    public static String get(String tag, String key) {
        int index = KEYS.indexOf(key);
        return index < 0 ? key : LABELS.getOrDefault(tag, LABELS.get("zh-CN")).get(index);
    }
}
