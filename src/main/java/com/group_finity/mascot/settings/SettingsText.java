package com.group_finity.mascot.settings;

import com.group_finity.mascot.menu.MenuText;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Text for the settings window, keyed by the same language tags as the pet menu. */
public final class SettingsText {
    private SettingsText() {}

    private static final List<String> KEYS = List.of(
            "system", "launch", "updates", "version",
            "check", "checking", "latest", "new",
            "update", "download", "downloading", "retry",
            "error", "failed", "loginError", "loginApproval",
            "manual", "installing", "restart", "ready");
    private static final Map<String, List<String>> LABELS = new HashMap<>();

    static {
        add("en-GB", "System", "Launch at login", "Version & updates", "Current version",
                "Check for updates", "Checking…", "Up to date", "New version available",
                "Update now", "Download update", "Downloading…", "Retry",
                "Couldn’t check for updates. Try again later.", "Update failed. Download manually.",
                "Couldn’t change login settings.",
                "Allow in Login Items in System Settings.",
                "Download manually", "Installing…", "The app will restart after updating.", "Download complete. Extract the update.");
        add("ar-SA", "النظام", "التشغيل عند تسجيل الدخول", "الإصدار والتحديثات", "الإصدار الحالي",
                "تحقّق من التحديثات", "جارٍ التحقّق…", "الإصدار محدّث", "يتوفر إصدار جديد",
                "تحديث الآن", "تنزيل التحديث", "جارٍ التنزيل…", "إعادة المحاولة",
                "تعذّر التحقّق. أعد المحاولة لاحقًا.", "فشل التحديث. نزّله يدويًا.", "تعذّر تغيير إعدادات تسجيل الدخول.",
                "اسمح بالتشغيل من «عناصر الدخول» في إعدادات النظام.",
                "تنزيل يدوي", "جارٍ التثبيت…", "سيُعاد تشغيل التطبيق بعد التحديث.", "اكتمل التنزيل. فكّ ضغط التحديث.");
        add("ca-ES", "Sistema", "Obre en iniciar la sessió", "Versió i actualitzacions", "Versió actual",
                "Cerca actualitzacions", "S’està cercant…", "Al dia", "Nova versió disponible",
                "Actualitza ara", "Baixa l’actualització", "S’està baixant…", "Torna-ho a provar",
                "No s’ha pogut comprovar. Prova-ho més tard.", "Error d’actualització. Baixa-la manualment.",
                "No s’ha pogut canviar l’inici automàtic.",
                "Permet-ho a «Ítems d’inici» a la configuració del sistema.",
                "Baixa manualment", "S’està instal·lant…", "L’app es reiniciarà en acabar.", "Baixada completa. Descomprimeix el fitxer.");
        add("de-DE", "System", "Bei Anmeldung starten", "Version und Updates", "Aktuelle Version",
                "Nach Updates suchen", "Suche läuft…", "Auf dem neuesten Stand", "Neue Version verfügbar",
                "Jetzt aktualisieren", "Update laden", "Wird geladen…", "Erneut versuchen",
                "Prüfung fehlgeschlagen. Später erneut versuchen.", "Update fehlgeschlagen. Bitte manuell laden.",
                "Autostart konnte nicht geändert werden.",
                "Unter „Anmeldeobjekte“ in den Systemeinstellungen erlauben.",
                "Manuell laden", "Installation läuft…", "Die App startet nach dem Update neu.", "Download beendet. Update entpacken.");
        add("es-ES", "Sistema", "Abrir al iniciar sesión", "Versión y actualizaciones", "Versión actual",
                "Buscar actualizaciones", "Buscando…", "Al día", "Nueva versión disponible",
                "Actualizar ahora", "Descargar actualización", "Descargando…", "Reintentar",
                "Error al comprobar. Inténtalo más tarde.", "Error al actualizar. Descarga la versión a mano.",
                "No se pudo cambiar el inicio automático.",
                "Permítelo en «Ítems de inicio» en Ajustes del Sistema.",
                "Descarga manual", "Instalando…", "La app se reiniciará tras actualizarse.", "Descarga lista. Descomprime el archivo.");
        add("fr-FR", "Système", "Ouvrir à la connexion", "Version et mises à jour", "Version actuelle",
                "Vérifier les mises à jour", "Vérification…", "À jour", "Nouvelle version disponible",
                "Mettre à jour", "Télécharger la mise à jour", "Téléchargement…", "Réessayer",
                "Échec de la vérification. Réessayez plus tard.", "Échec de la mise à jour. Téléchargez-la à la main.",
                "Impossible de modifier le démarrage automatique.",
                "Autorisez l’app dans « Ouverture » des Réglages Système.",
                "Téléchargement manuel", "Installation…", "L’app redémarrera après la mise à jour.", "Fichier téléchargé. Décompressez-le.");
        add("hr-HR", "Sustav", "Pokreni pri prijavi", "Verzija i ažuriranja", "Trenutačna verzija",
                "Provjeri ažuriranja", "Provjera…", "Imate najnoviju verziju", "Dostupna je nova verzija",
                "Ažuriraj odmah", "Preuzmi ažuriranje", "Preuzimanje…", "Pokušaj opet",
                "Provjera nije uspjela. Pokušajte poslije.", "Ažuriranje nije uspjelo. Preuzmite ga ručno.",
                "Nije moguće promijeniti postavke prijave.",
                "Dopustite u Postavkama sustava pod „Stavke prijave”.",
                "Preuzmi ručno", "Instalacija…", "Aplikacija će se ponovno pokrenuti.", "Preuzeto. Raspakirajte datoteku.");
        add("it-IT", "Sistema", "Avvia all’accesso", "Versione e aggiornamenti", "Versione attuale",
                "Cerca aggiornamenti", "Ricerca…", "App aggiornata", "Nuova versione disponibile",
                "Aggiorna ora", "Scarica aggiornamento", "Download in corso…", "Riprova",
                "Verifica non riuscita. Riprova più tardi.", "Aggiornamento non riuscito. Scaricalo a mano.",
                "Impossibile modificare l’avvio automatico.",
                "Consenti in “Elementi login” in Impostazioni di Sistema.",
                "Download manuale", "Installazione…", "L’app si riavvierà dopo l’aggiornamento.", "Download completato. Estrai il file.");
        add("nl-NL", "Systeem", "Start bij aanmelden", "Versie en updates", "Huidige versie",
                "Zoek naar updates", "Zoeken…", "Bijgewerkt", "Nieuwe versie beschikbaar",
                "Nu bijwerken", "Update downloaden", "Downloaden…", "Opnieuw",
                "Controle mislukt. Probeer het later opnieuw.", "Update mislukt. Download handmatig.",
                "Automatisch starten wijzigen mislukt.",
                "Sta toe via ‘Inloggen’ in Systeeminstellingen.",
                "Handmatig downloaden", "Installeren…", "De app start opnieuw na de update.", "Download klaar. Pak het bestand uit.");
        add("pl-PL", "System", "Uruchamiaj po zalogowaniu", "Wersja i aktualizacje", "Bieżąca wersja",
                "Sprawdź aktualizacje", "Sprawdzanie…", "Wersja aktualna", "Dostępna nowa wersja",
                "Aktualizuj teraz", "Pobierz aktualizację", "Pobieranie…", "Ponów",
                "Błąd sprawdzania. Spróbuj później.", "Błąd aktualizacji. Pobierz ją ręcznie.",
                "Nie udało się zmienić autostartu.",
                "Zezwól w ustawieniach systemowych w sekcji „Logowanie”.",
                "Pobierz ręcznie", "Instalowanie…", "Po aktualizacji aplikacja uruchomi się ponownie.", "Pobrano. Rozpakuj plik.");
        add("pt-BR", "Sistema", "Abrir ao iniciar sessão", "Versão e atualizações", "Versão atual",
                "Buscar atualizações", "Verificando…", "Versão atualizada", "Nova versão disponível",
                "Atualizar agora", "Baixar atualização", "Baixando…", "Tentar de novo",
                "Falha na verificação. Tente mais tarde.", "Falha ao atualizar. Baixe manualmente.",
                "Não foi possível alterar o início automático.",
                "Permita em “Itens de Início” nos Ajustes do Sistema.",
                "Baixar manualmente", "Instalando…", "O app será reiniciado após a atualização.", "Download concluído. Extraia o arquivo.");
        add("pt-PT", "Sistema", "Abrir ao iniciar sessão", "Versão e atualizações", "Versão atual",
                "Verificar atualizações", "A verificar…", "Versão atualizada", "Nova versão disponível",
                "Atualizar agora", "Transferir atualização", "A transferir…", "Tentar de novo",
                "Erro ao verificar. Tente mais tarde.", "Erro ao atualizar. Transfira manualmente.",
                "Não foi possível alterar o arranque automático.",
                "Permita em “Elementos de início de sessão”.",
                "Transferir à mão", "A instalar…", "A aplicação reiniciará após a atualização.", "Transferência concluída. Extraia o ficheiro.");
        add("ru-RU", "Система", "Запускать при входе", "Версия и обновления", "Текущая версия",
                "Проверить обновления", "Проверка…", "Версия актуальна", "Доступна новая версия",
                "Обновить сейчас", "Скачать обновление", "Загрузка…", "Повторить",
                "Сбой проверки. Повторите позже.", "Сбой обновления. Скачайте вручную.",
                "Не удалось изменить автозапуск.",
                "Разрешите запуск в настройках «Объекты входа».",
                "Скачать вручную", "Установка…", "Приложение перезапустится после обновления.", "Загрузка завершена. Распакуйте архив.");
        add("ro-RO", "Sistem", "Pornire la conectare", "Versiune și actualizări", "Versiune curentă",
                "Caută actualizări", "Se verifică…", "La zi", "Versiune nouă disponibilă",
                "Actualizează acum", "Descarcă actualizarea", "Se descarcă…", "Reîncearcă",
                "Verificare eșuată. Reîncearcă mai târziu.", "Actualizare eșuată. Descarcă manual.",
                "Nu s-a putut schimba pornirea automată.",
                "Permite în „Articole de login” din Configurări sistem.",
                "Descarcă manual", "Se instalează…", "Aplicația va reporni după actualizare.", "Descărcare finalizată. Dezarhivează fișierul.");
        add("sr-RS", "Sistem", "Pokreni pri prijavi", "Verzija i ažuriranja", "Trenutna verzija",
                "Proveri ažuriranja", "Provera…", "Imate najnoviju verziju", "Dostupna je nova verzija",
                "Ažuriraj odmah", "Preuzmi ažuriranje", "Preuzimanje…", "Pokušaj ponovo",
                "Provera nije uspela. Pokušajte kasnije.", "Ažuriranje nije uspelo. Preuzmite ga ručno.",
                "Nije moguće promeniti automatsko pokretanje.",
                "Dozvolite pokretanje pri prijavi u podešavanjima sistema.",
                "Preuzmi ručno", "Instaliranje…", "Aplikacija će se ponovo pokrenuti.", "Preuzeto. Raspakujte datoteku.");
        add("fi-FI", "Järjestelmä", "Käynnistä kirjautuessa", "Versio ja päivitykset", "Nykyinen versio",
                "Tarkista päivitykset", "Tarkistetaan…", "Ajan tasalla", "Uusi versio saatavilla",
                "Päivitä nyt", "Lataa päivitys", "Ladataan…", "Yritä uudelleen",
                "Tarkistus epäonnistui. Yritä myöhemmin.", "Päivitys epäonnistui. Lataa se käsin.",
                "Automaattista käynnistystä ei voitu muuttaa.",
                "Salli Järjestelmäasetusten kohdassa Kirjautumiskohteet.",
                "Lataa käsin", "Asennetaan…", "Sovellus käynnistyy uudelleen päivityksen jälkeen.", "Lataus valmis. Pura tiedosto.");
        add("vi-VN", "Hệ thống", "Mở khi đăng nhập", "Phiên bản và cập nhật", "Phiên bản hiện tại",
                "Kiểm tra cập nhật", "Đang kiểm tra…", "Đã cập nhật", "Có phiên bản mới",
                "Cập nhật ngay", "Tải bản cập nhật", "Đang tải…", "Thử lại",
                "Không thể kiểm tra. Vui lòng thử lại sau.", "Cập nhật thất bại. Vui lòng tải thủ công.",
                "Không thể đổi cài đặt tự khởi động.",
                "Cho phép trong mục Đăng nhập của Cài đặt hệ thống.",
                "Tải thủ công", "Đang cài đặt…", "Ứng dụng sẽ khởi động lại sau khi cập nhật.", "Đã tải xong. Hãy giải nén tệp.");
        add("zh-CN", "系统控制", "开机自启动", "版本与更新", "当前版本",
                "检查更新", "正在检查…", "已是最新版本", "发现新版本",
                "立即更新", "下载更新", "正在下载…", "重试",
                "检查失败，请稍后重试", "更新失败，请手动下载", "无法修改登录设置",
                "请在系统设置的“登录项”中允许",
                "前往下载", "正在安装…", "更新后将重新启动", "下载完成，请解压更新");
        add("zh-TW", "系統控制", "登入時自動開啟", "版本與更新", "目前版本",
                "檢查更新", "正在檢查…", "已是最新版本", "有新版本可用",
                "立即更新", "下載更新", "正在下載…", "重試",
                "檢查失敗，請稍後再試", "更新失敗，請手動下載", "無法變更登入設定",
                "請在系統設定的「登入項目」中允許",
                "前往下載", "正在安裝…", "更新後將重新啟動", "下載完成，請解壓縮更新檔");
        add("ko-KR", "시스템", "로그인 시 자동 실행", "버전 및 업데이트", "현재 버전",
                "업데이트 확인", "확인 중…", "최신 버전입니다", "새 버전이 있습니다",
                "지금 업데이트", "업데이트 다운로드", "다운로드 중…", "다시 시도",
                "확인하지 못했습니다. 나중에 다시 시도하세요.", "업데이트 실패. 직접 다운로드하세요.", "자동 실행 설정을 변경할 수 없습니다.",
                "시스템 설정의 ‘로그인 항목’에서 허용하세요.",
                "직접 다운로드", "설치 중…", "업데이트 후 앱이 다시 시작됩니다.", "다운로드 완료. 압축을 풀어 주세요.");
        add("ja-JP", "システム", "ログイン時に自動起動", "バージョンと更新", "現在のバージョン",
                "更新を確認", "確認中…", "最新バージョンです", "新しいバージョンがあります",
                "今すぐ更新", "更新をダウンロード", "ダウンロード中…", "再試行",
                "確認できません。後でもう一度お試しください", "更新できません。手動でダウンロードしてください", "自動起動の設定を変更できません",
                "システム設定の「ログイン項目」で許可してください",
                "手動ダウンロード", "インストール中…", "更新後に再起動します", "ダウンロード完了。ファイルを展開してください");
        if (!LABELS.keySet().containsAll(MenuText.tags())) throw new IllegalStateException("Missing settings language");
    }

    private static void add(String tag, String... labels) {
        if (labels.length != KEYS.size()) throw new IllegalArgumentException("Incomplete settings for " + tag);
        LABELS.put(tag, List.of(labels));
    }

    public static String get(String tag, String key) {
        int index = KEYS.indexOf(key);
        return index < 0 ? MenuText.get(tag, key) : LABELS.getOrDefault(tag, LABELS.get("zh-CN")).get(index);
    }
}
