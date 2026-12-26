package com.group_finity.mascot.menu;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Pet menu labels in the same language order as the tray. */
public final class MenuText {
    private MenuText() {}

    private static final List<String> KEYS = List.of(
            "name",
            "add", "split", "remove", "actions", "follow", "scale", "limit", "unit",
            "increase", "decrease", "language", "settings", "quit",
            "appearance", "normal", "glass", "opacityHint",
            "ai", "aiWorking", "aiAsking", "aiUnread",
            "CAT", "SIT", "DANGLE", "WATCH",
            "RUN", "CRAWL", "JUMP", "HUG", "TOSS");
    private static final Map<String, List<String>> LABELS = new LinkedHashMap<>();

    static {
        add("en-GB", "English", "Add",
                "Split", "Remove", "Actions", "Follow cursor", "Pet size", "Pet limit", "",
                "Raise limit", "Lower limit", "Language", "Settings", "Quit",
                "Appearance", "Normal", "Liquid Glass", "Scroll to adjust opacity",
                "AI link", "Show working", "Show questions", "Show unread",
                "Pet the cat", "Sit down", "Swing legs", "Sit facing cursor",
                "Run", "Crawl", "Jump", "Hug a friend", "Toss a friend");
        add("ar-SA", "العربية", "إضافة",
                "انقسام", "إزالة", "الحركات", "تتبع المؤشر", "حجم الجميع", "الحد الأقصى", "",
                "زيادة الحد الأقصى", "خفض الحد الأقصى", "اللغة", "الإعدادات", "خروج",
                "المظهر", "عادي", "زجاج سائل", "مرّر لضبط التعتيم",
                "ربط الذكاء الاصطناعي", "إظهار حالة العمل", "إظهار الأسئلة", "إظهار غير المقروء",
                "ملاعبة القطة", "جلوس", "أرجحة الساقين", "جلوس باتجاه المؤشر",
                "ركض", "زحف", "قفز", "عناق صديقة", "قذف صديقة للأعلى");
        add("ca-ES", "Català", "Afegeix",
                "Duplica", "Elimina", "Accions", "Segueix el cursor", "Mida de totes", "Límit total", "",
                "Apuja el límit", "Abaixa el límit", "Idioma", "Configuració", "Surt",
                "Aspecte", "Normal", "Vidre líquid", "Desplaça la roda per ajustar l’opacitat",
                "Enllaç amb la IA", "Mostra l’activitat", "Mostra les preguntes", "Mostra els missatges no llegits",
                "Juga amb el gat", "Seu", "Mou les cames", "Mira el cursor",
                "Corre", "Arrossega’t", "Salta", "Abraça una amiga", "Llança una amiga");
        add("de-DE", "Deutsch", "Hinzufügen",
                "Verdoppeln", "Entfernen", "Aktionen", "Mauszeiger folgen", "Größe für alle", "Höchstzahl", "",
                "Limit erhöhen", "Limit senken", "Sprache", "Einstellungen", "Beenden",
                "Aussehen", "Normal", "Liquid Glass", "Zum Ändern der Deckkraft scrollen",
                "KI-Verknüpfung", "Aktivität anzeigen", "Fragen anzeigen", "Ungelesenes anzeigen",
                "Katze streicheln", "Hinsetzen", "Beine schwingen", "Zum Zeiger blicken",
                "Rennen", "Kriechen", "Springen", "Freundin umarmen", "Freundin hochwerfen");
        add("es-ES", "Español", "Añadir",
                "Duplicar", "Eliminar", "Acciones", "Seguir al cursor", "Tamaño de todas", "Límite total", "",
                "Aumentar el límite", "Reducir el límite", "Idioma", "Ajustes", "Salir",
                "Apariencia", "Normal", "Cristal líquido", "Desplázate para ajustar la opacidad",
                "Vínculo con IA", "Mostrar actividad", "Mostrar preguntas", "Mostrar mensajes sin leer",
                "Jugar con el gato", "Sentarse", "Mover las piernas", "Mirar al cursor",
                "Correr", "Gatear", "Saltar", "Abrazar a una amiga", "Lanzar a una amiga");
        add("fr-FR", "Français", "Ajouter",
                "Dédoubler", "Retirer", "Actions", "Suivre le curseur", "Taille globale", "Limite totale", "",
                "Augmenter la limite", "Réduire la limite", "Langue", "Paramètres", "Quitter",
                "Apparence", "Normal", "Verre liquide", "Faites défiler pour régler l’opacité",
                "Liaison IA", "Afficher l’activité", "Afficher les questions", "Afficher les messages non lus",
                "Caresser le chat", "S’asseoir", "Balancer les jambes", "Regarder le curseur",
                "Courir", "Ramper", "Sauter", "Enlacer une amie", "Lancer une amie");
        add("hr-HR", "Hrvatski", "Dodaj",
                "Udvostruči", "Ukloni", "Radnje", "Prati pokazivač", "Veličina svih", "Najviše", "",
                "Povećaj ograničenje", "Smanji ograničenje", "Jezik", "Postavke", "Izađi",
                "Izgled", "Obično", "Tekuće staklo", "Kotačićem prilagodi neprozirnost",
                "Povezivanje s AI-jem", "Prikaži aktivnost", "Prikaži pitanja", "Prikaži nepročitane poruke",
                "Pomazi mačku", "Sjedni", "Njiši nogama", "Gledaj pokazivač",
                "Trči", "Puži", "Skoči", "Zagrli prijateljicu", "Baci prijateljicu uvis");
        add("it-IT", "Italiano", "Aggiungi",
                "Duplica", "Rimuovi", "Azioni", "Segui il cursore", "Dimensione globale", "Limite totale", "",
                "Aumenta il limite", "Riduci il limite", "Lingua", "Impostazioni", "Esci",
                "Aspetto", "Normale", "Vetro liquido", "Scorri per regolare l’opacità",
                "Collega IA", "Mostra attività", "Mostra domande", "Mostra messaggi non letti",
                "Gioca col gatto", "Siediti", "Dondola le gambe", "Guarda il cursore",
                "Corri", "Striscia", "Salta", "Abbraccia un’amica", "Lancia un’amica");
        add("nl-NL", "Nederlands", "Toevoegen",
                "Splitsen", "Verwijderen", "Acties", "Cursor volgen", "Algemene grootte", "Maximum", "",
                "Maximum verhogen", "Maximum verlagen", "Taal", "Instellingen", "Afsluiten",
                "Uiterlijk", "Normaal", "Vloeibaar glas", "Scrol om de dekking aan te passen",
                "AI-koppeling", "Activiteit tonen", "Vragen tonen", "Ongelezen berichten tonen",
                "Kat aaien", "Zitten", "Benen laten bungelen", "Naar cursor kijken",
                "Rennen", "Kruipen", "Springen", "Vriendin knuffelen", "Vriendin opgooien");
        add("pl-PL", "Polski", "Dodaj",
                "Powiel", "Usuń", "Akcje", "Podążaj za kursorem", "Rozmiar wszystkich", "Łączny limit", "",
                "Zwiększ limit", "Zmniejsz limit", "Język", "Ustawienia", "Zakończ",
                "Wygląd", "Zwykły", "Płynne szkło", "Przewiń, aby zmienić krycie",
                "Połączenie z AI", "Pokaż aktywność", "Pokaż pytania", "Pokaż nieprzeczytane wiadomości",
                "Pogłaszcz kota", "Usiądź", "Machaj nogami", "Patrz na kursor",
                "Biegnij", "Czołgaj się", "Skocz", "Przytul koleżankę", "Podrzuć koleżankę");
        add("pt-BR", "Português (Brasil)", "Adicionar",
                "Duplicar", "Remover", "Ações", "Seguir o cursor", "Tamanho geral", "Limite total", "",
                "Aumentar o limite", "Diminuir o limite", "Idioma", "Configurações", "Sair",
                "Aparência", "Normal", "Vidro líquido", "Role para ajustar a opacidade",
                "Integração com IA", "Mostrar atividade", "Mostrar perguntas", "Mostrar mensagens não lidas",
                "Brincar com o gato", "Sentar", "Balançar as pernas", "Olhar para o cursor",
                "Correr", "Engatinhar", "Pular", "Abraçar uma amiga", "Lançar uma amiga");
        add("pt-PT", "Português (Portugal)", "Adicionar",
                "Duplicar", "Remover", "Ações", "Seguir o ponteiro", "Tamanho geral", "Limite total", "",
                "Aumentar o limite", "Reduzir o limite", "Idioma", "Definições", "Sair",
                "Aspeto", "Normal", "Vidro líquido", "Desloque para ajustar a opacidade",
                "Ligação à IA", "Mostrar atividade", "Mostrar perguntas", "Mostrar mensagens por ler",
                "Acariciar o gato", "Sentar-se", "Balançar as pernas", "Olhar para o ponteiro",
                "Correr", "Rastejar", "Saltar", "Abraçar uma amiga", "Atirar a amiga ao ar");
        add("ru-RU", "Русский", "Добавить",
                "Раздвоиться", "Удалить", "Действия", "Следовать за курсором", "Размер для всех", "Общий лимит", "",
                "Увеличить лимит", "Уменьшить лимит", "Язык", "Настройки", "Выйти",
                "Внешний вид", "Обычный", "Жидкое стекло", "Прокрутите для изменения непрозрачности",
                "Связь с ИИ", "Показывать активность", "Показывать вопросы", "Показывать непрочитанное",
                "Погладить кота", "Сесть", "Болтать ногами", "Смотреть на курсор",
                "Бежать", "Ползти", "Прыгнуть", "Обнять подругу", "Подбросить подругу");
        add("ro-RO", "Română", "Adaugă",
                "Duplică", "Elimină", "Acțiuni", "Urmărește cursorul", "Mărime globală", "Limită totală", "",
                "Mărește limita", "Redu limita", "Limbă", "Setări", "Ieși",
                "Aspect", "Normal", "Sticlă lichidă", "Derulează pentru a regla opacitatea",
                "Conectare la IA", "Arată activitatea", "Arată întrebările", "Arată mesajele necitite",
                "Mângâie pisica", "Așază-te", "Leagănă picioarele", "Privește cursorul",
                "Aleargă", "Târăște-te", "Sari", "Îmbrățișează o prietenă", "Aruncă o prietenă în sus");
        add("sr-RS", "Srpski", "Dodaj",
                "Udvostruči", "Ukloni", "Radnje", "Prati kursor", "Veličina svih", "Najviše", "",
                "Povećaj ograničenje", "Smanji ograničenje", "Jezik", "Podešavanja", "Izađi",
                "Izgled", "Obično", "Tečno staklo", "Točkićem podesi neprozirnost",
                "Povezivanje sa AI", "Prikaži aktivnost", "Prikaži pitanja", "Prikaži nepročitane poruke",
                "Pomazi mačku", "Sedi", "Njiši nogama", "Gledaj kursor",
                "Trči", "Puzi", "Skoči", "Zagrli drugaricu", "Baci drugaricu uvis");
        add("fi-FI", "Suomi", "Lisää",
                "Kahdenna", "Poista", "Toiminnot", "Seuraa osoitinta", "Kaikkien koko", "Enintään", "",
                "Nosta rajaa", "Laske rajaa", "Kieli", "Asetukset", "Lopeta",
                "Ulkoasu", "Tavallinen", "Nestelasi", "Säädä peittävyyttä vierittämällä",
                "Tekoälyyhteys", "Näytä työskentely", "Näytä kysymykset", "Näytä lukemattomat viestit",
                "Silitä kissaa", "Istu", "Heiluttele jalkoja", "Katso osoitinta",
                "Juokse", "Ryömi", "Hyppää", "Halaa ystävää", "Heitä ystävä ilmaan");
        add("vi-VN", "Tiếng Việt", "Thêm",
                "Phân thân", "Xóa", "Hành động", "Đi theo con trỏ", "Cỡ chung", "Tối đa", "",
                "Tăng giới hạn", "Giảm giới hạn", "Ngôn ngữ", "Cài đặt", "Thoát",
                "Giao diện", "Thông thường", "Kính lỏng", "Cuộn để điều chỉnh độ mờ đục",
                "Liên kết AI", "Hiện trạng thái đang làm việc", "Hiện câu hỏi", "Hiện tin chưa đọc",
                "Chơi với mèo", "Ngồi xuống", "Ngồi đung đưa chân", "Ngồi nhìn con trỏ",
                "Chạy", "Bò", "Nhảy", "Ôm bạn", "Tung bạn lên");
        add("zh-CN", "简体中文", "添加",
                "分化", "删除", "动作", "跟随鼠标", "全局缩放", "全局上限", "只",
                "增加上限", "降低上限", "语言", "设置", "退出",
                "外观", "普通", "液态玻璃", "滚动调整不透明度，100% 最清晰",
                "AI 联动", "显示工作中状态", "显示询问状态", "显示未读状态",
                "逗猫", "坐下", "坐下荡腿", "坐下面向鼠标",
                "奔跑", "爬行", "跳跃", "拥抱同伴", "抛起同伴");
        add("zh-TW", "繁體中文", "新增",
                "分身", "刪除", "動作", "跟隨滑鼠", "全域縮放", "數量上限", "隻",
                "提高上限", "降低上限", "語言", "設定", "結束",
                "外觀", "普通", "液態玻璃", "捲動調整不透明度，100% 最清晰",
                "AI 連動", "顯示工作中狀態", "顯示詢問狀態", "顯示未讀狀態",
                "逗貓", "坐下", "坐著晃腿", "坐著面向滑鼠",
                "奔跑", "爬行", "跳躍", "擁抱同伴", "拋起同伴");
        add("ko-KR", "한국어", "추가",
                "분신 만들기", "삭제", "동작", "마우스 따라가기", "전체 크기", "최대 수", "마리",
                "최대 수 늘리기", "최대 수 줄이기", "언어", "설정", "종료",
                "모양", "일반", "리퀴드 글래스", "스크롤하여 불투명도 조절",
                "AI 연동", "작업 중 표시", "질문 표시", "읽지 않음 표시",
                "고양이 쓰다듬기", "앉기", "앉아서 다리 흔들기", "앉아서 마우스 보기",
                "달리기", "기어가기", "점프", "친구 안아 주기", "친구를 위로 던지기");
        add("ja-JP", "日本語", "追加",
                "分身", "削除", "アクション", "カーソルを追う", "全体のサイズ", "上限", "匹",
                "上限を増やす", "上限を減らす", "言語", "設定", "終了",
                "外観", "通常", "リキッドグラス", "スクロールで不透明度を調整",
                "AI 連携", "作業中の表示", "質問の表示", "未読の表示",
                "猫をなでる", "座る", "座って足をぶらぶら", "座ってカーソルを見る",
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
