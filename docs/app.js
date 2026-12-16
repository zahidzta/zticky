(() => {
  const RELEASES_API_URL =
    "https://api.github.com/repos/zahidzta/zticky/releases/latest";

  const I18N = {
    en: {
      page_title: "Zticky — Sticky Notes for Wallpaper & Widgets",
      meta_desc:
        "Offline-first open-source Android app to pin customizable sticky notes onto your lock screen, home wallpaper, and interactive widgets with calendar sync.",
      nav_features: "Features",
      nav_preview: "Preview",
      nav_platforms: "Platforms",
      nav_install: "Install",
      nav_opensource: "Open Source",
      nav_download: "Download APK",
      hero_badge: "Open Source · MIT · Android 7.0+",
      hero_title: "Your tasks, always visible. Right on your screen.",
      hero_subtitle:
        "Zticky turns your reminders, checklists, and today's calendar events into custom sticky notes rendered directly onto your lock screen, home wallpaper, or interactive widgets — 100% offline.",
      hero_download: "Download APK",
      hero_see_preview: "See it in action",
      hero_github: "GitHub Repo",
      release_meta_default: "Latest release: v1.0.0 · Signed Android APK",
      release_meta_tpl: "Latest release: {tag} · {size} · Signed Android APK",
      hero_mock_date: "Tuesday, Dec 15",
      hero_mock_title: "Today's Focus",
      hero_mock_item_1: "• 10:00 Dentist appointment",
      hero_mock_item_2: "• Buy groceries",
      hero_mock_item_3: "• Pay electricity bill",
      hero_mock_widget_title: "Checklist",
      hero_mock_widget_pill: "Interactive",
      hero_mock_check_1: "Morning walk",
      hero_mock_check_2: "Pick up laundry",
      hero_mock_check_3: "Call Mom",
      features_eyebrow: "WHY ZTICKY",
      features_title:
        "Zero friction between unlocking your phone and remembering what matters",
      features_subtitle:
        "Traditional to-do apps hide behind an icon. Zticky puts your priorities where you naturally look dozens of times a day.",
      feat_1_title: "Wallpaper Sticky Notes",
      feat_1_desc:
        "Generate crisp full-resolution bitmaps tailored to your screen and apply them to your Lock Screen, Home Screen, or both in one tap.",
      feat_2_title: "Interactive Glance Widgets",
      feat_2_desc:
        "Pin Jetpack Glance widgets right onto your home screen. Choose clean bullet Lists or interactive Checklists you can check off on the spot.",
      feat_3_title: "Automatic Calendar Sync",
      feat_3_desc:
        "Connect your device calendar to merge today's events with your manual tasks automatically via WorkManager — refreshed daily and on calendar changes.",
      feat_4_title: "9 Styles & Full Color Control",
      feat_4_desc:
        "Pick from Classic, Post-it, Taped, Pinned, Lined, Header, Outlined, Extra Rounded, or Square — plus custom HSV/Hex colors and 3×3 screen placement.",
      feat_5_title: "100% Offline & Private",
      feat_5_desc:
        "Zero accounts, zero cloud servers, zero analytics, and zero ads. Everything stays in your device's local Room SQLite database.",
      feat_6_title: "Bilingual & Adaptive Theme",
      feat_6_desc:
        "Switch between Dark, Light, or System themes and English or Spanish directly inside Zticky's settings.",
      preview_eyebrow: "APP PREVIEW",
      preview_title: "See how Zticky works on Android",
      preview_subtitle:
        "Create notes, pick from 9 geometric styles, customize colors, sync your calendar, and apply them to your wallpaper or home screen in seconds.",
      preview_bullet_1: "Live preview before applying any wallpaper or widget",
      preview_bullet_2: "Interactive home-screen checklist synced with Room",
      preview_bullet_3: "Fast, clean UI with Dark & Light mode support",
      platforms_eyebrow: "PLATFORMS",
      platforms_title: "Built with Kotlin Multiplatform",
      platforms_subtitle:
        "Android is ready today. The shared Room database and business logic already compile for iOS — and you are invited to help build the iOS experience.",
      android_status: "Available now",
      android_desc:
        "Full support for Lock & Home Screen wallpapers, Jetpack Glance interactive checklist widgets, WorkManager daily refresh, and Calendar Provider sync.",
      android_cta: "Download APK",
      ios_status: "Contributors wanted",
      ios_desc:
        "The :sharedLogic module (Room v5 + NotesRepository) already targets iosArm64 and iosSimulatorArm64. Help us build the SwiftUI interface, WidgetKit widgets, and EventKit sync!",
      ios_cta_arch: "Read ARCHITECTURE.md",
      ios_cta_collab: "Join on GitHub",
      install_eyebrow: "INSTALLATION GUIDE",
      install_title: "How to install Zticky on Android",
      install_subtitle:
        "Zticky is distributed directly from GitHub Releases without Play Store trackers. Installing the signed APK takes less than a minute.",
      step_1_title: "Download the APK",
      step_1_desc:
        'Tap "Download APK" above to get the latest signed release file directly from GitHub.',
      step_2_title: "Open the file",
      step_2_desc:
        "Tap the completed download notification or locate the .apk file in your device's Downloads folder.",
      step_3_title: "Allow unknown apps",
      step_3_desc:
        "If Android asks, tap Settings and allow installing apps from your browser or file manager — standard for direct GitHub APKs.",
      step_4_title: "Install & pin",
      step_4_desc:
        "Confirm Install, create your first sticky note, and apply it as a wallpaper or home-screen widget.",
      install_video_caption: "Step-by-step APK installation walkthrough",
      oss_eyebrow: "OPEN SOURCE · MIT LICENSE",
      oss_title: "Transparent, inspectable, and community-friendly",
      oss_desc:
        "Every line of Zticky is open source under the MIT License. You can inspect how your calendar events and notes stay offline, build the APK from source with Gradle, or open a pull request to help bring Zticky to iOS.",
      oss_btn_repo: "Explore Repository",
      oss_btn_arch: "Architecture Docs",
      footer_license: "MIT License",
      footer_releases: "Releases"
    },
    es: {
      page_title: "Zticky — Notas adhesivas para fondo de pantalla y widgets",
      meta_desc:
        "App Android open source y 100% offline para fijar notas adhesivas personalizables en tu fondo de pantalla y widgets interactivos con sincronización de calendario.",
      nav_features: "Funciones",
      nav_preview: "Vista previa",
      nav_platforms: "Plataformas",
      nav_install: "Cómo instalar",
      nav_opensource: "Código abierto",
      nav_download: "Descargar APK",
      hero_badge: "Código abierto · MIT · Android 7.0+",
      hero_title: "Tus tareas, siempre visibles. Directo en tu pantalla.",
      hero_subtitle:
        "Zticky convierte tus recordatorios, listas y eventos de hoy del calendario en notas adhesivas personalizadas para tu pantalla de bloqueo, fondo de inicio o widgets interactivos — 100% offline.",
      hero_download: "Descargar APK",
      hero_see_preview: "Ver cómo funciona",
      hero_github: "Repo en GitHub",
      release_meta_default: "Última versión: v1.0.0 · APK Android firmado",
      release_meta_tpl: "Última versión: {tag} · {size} · APK Android firmado",
      hero_mock_date: "Martes, 15 de dic",
      hero_mock_title: "Pendientes de hoy",
      hero_mock_item_1: "• 10:00 Cita con el dentista",
      hero_mock_item_2: "• Hacer las compras",
      hero_mock_item_3: "• Pagar recibo de luz",
      hero_mock_widget_title: "Lista de tareas",
      hero_mock_widget_pill: "Interactivo",
      hero_mock_check_1: "Caminar por la mañana",
      hero_mock_check_2: "Recoger la ropa",
      hero_mock_check_3: "Llamar a mamá",
      features_eyebrow: "POR QUÉ ZTICKY",
      features_title:
        "Cero fricción entre desbloquear tu teléfono y recordar lo importante",
      features_subtitle:
        "Las apps tradicionales de tareas se esconden detrás de un icono. Zticky pone tus prioridades justo donde miras decenas de veces al día.",
      feat_1_title: "Notas en fondo de pantalla",
      feat_1_desc:
        "Genera imágenes nítidas a resolución nativa de tu pantalla y aplícalas en la pantalla de bloqueo, de inicio o ambas con un toque.",
      feat_2_title: "Widgets Glance interactivos",
      feat_2_desc:
        "Fija widgets de Jetpack Glance en tu pantalla de inicio. Elige entre listas limpias o checklists interactivas para marcar tareas al instante.",
      feat_3_title: "Sincronización con calendario",
      feat_3_desc:
        "Conecta el calendario de tu dispositivo para combinar tus eventos de hoy con tus tareas manuales mediante WorkManager automáticamente.",
      feat_4_title: "9 estilos y control total de color",
      feat_4_desc:
        "Elige entre Clásico, Post-it, Con cinta, Chincheta, Con líneas, Encabezado, Contorno, Redondeado o Cuadrado — con selector HSV/Hex y cuadrícula 3×3.",
      feat_5_title: "100% offline y privado",
      feat_5_desc:
        "Sin cuentas, sin servidores en la nube, sin rastreadores y sin anuncios. Todo vive en la base de datos local Room SQLite de tu dispositivo.",
      feat_6_title: "Bilingüe y tema adaptable",
      feat_6_desc:
        "Cambia entre modo Oscuro, Claro o Sistema e idioma Español o Inglés directamente desde los ajustes de Zticky.",
      preview_eyebrow: "VISTA PREVIA",
      preview_title: "Mira cómo funciona Zticky en Android",
      preview_subtitle:
        "Crea notas, elige entre 9 estilos geométricos, personaliza colores, sincroniza tu calendario y aplícalas en tu fondo o pantalla de inicio en segundos.",
      preview_bullet_1: "Vista previa en vivo antes de aplicar tu fondo o widget",
      preview_bullet_2: "Checklist interactiva en pantalla de inicio sincronizada con Room",
      preview_bullet_3: "Interfaz limpia y rápida con modo Oscuro y Claro",
      platforms_eyebrow: "PLATAFORMAS",
      platforms_title: "Construido con Kotlin Multiplatform",
      platforms_subtitle:
        "Android está disponible hoy. La base de datos Room y lógica compartida ya compilan para iOS — y estás invitado a colaborar en la versión de iOS.",
      android_status: "Disponible ahora",
      android_desc:
        "Soporte completo para fondos de pantalla de bloqueo e inicio, widgets interactivos Jetpack Glance, actualización diaria con WorkManager y calendario.",
      android_cta: "Descargar APK",
      ios_status: "Se buscan colaboradores",
      ios_desc:
        "El módulo :sharedLogic (Room v5 + NotesRepository) ya apunta a iosArm64 e iosSimulatorArm64. ¡Ayúdanos a construir la UI en SwiftUI, widgets WidgetKit y EventKit!",
      ios_cta_arch: "Leer ARCHITECTURE.md",
      ios_cta_collab: "Colaborar en GitHub",
      install_eyebrow: "GUÍA DE INSTALACIÓN",
      install_title: "Cómo instalar Zticky en Android",
      install_subtitle:
        "Zticky se distribuye directamente desde GitHub Releases sin rastreadores de tiendas. Instalar el APK firmado toma menos de un minuto.",
      step_1_title: "Descarga el APK",
      step_1_desc:
        'Toca "Descargar APK" arriba para obtener el último archivo firmado directamente desde GitHub.',
      step_2_title: "Abre el archivo",
      step_2_desc:
        "Toca la notificación de descarga completada o busca el archivo .apk en la carpeta Descargas de tu teléfono.",
      step_3_title: "Permite orígenes desconocidos",
      step_3_desc:
        "Si Android lo solicita, entra a Ajustes y permite instalar apps desde tu navegador o gestor de archivos — es normal para APKs directos de GitHub.",
      step_4_title: "Instala y fija tu nota",
      step_4_desc:
        "Confirma Instalar, crea tu primera nota adhesiva y aplícala como fondo de pantalla o widget de inicio.",
      install_video_caption: "Tutorial paso a paso para instalar el APK",
      oss_eyebrow: "CÓDIGO ABIERTO · LICENCIA MIT",
      oss_title: "Transparente, auditable y abierto a la comunidad",
      oss_desc:
        "Cada línea de Zticky es código abierto bajo licencia MIT. Puedes verificar que tus notas y calendario permanecen offline, compilar el APK desde Gradle o abrir un PR para impulsar la versión de iOS.",
      oss_btn_repo: "Explorar repositorio",
      oss_btn_arch: "Ver arquitectura",
      footer_license: "Licencia MIT",
      footer_releases: "Versiones"
    }
  };

  function detectInitialLang() {
    const saved = localStorage.getItem("zticky_lang");
    if (saved === "es" || saved === "en") return saved;
    const langs =
      Array.isArray(navigator.languages) && navigator.languages.length
        ? navigator.languages
        : [navigator.language || "en"];
    const hasEs = langs.some((l) => String(l).toLowerCase().startsWith("es"));
    return hasEs ? "es" : "en";
  }

  let currentLang = detectInitialLang();
  let releaseInfo = null;
  const releaseMetaText = document.getElementById("release-meta-text");

  function renderReleaseMeta() {
    if (!releaseMetaText) return;
    const dict = I18N[currentLang];
    if (releaseInfo) {
      releaseMetaText.textContent = dict.release_meta_tpl
        .replace("{tag}", releaseInfo.tag)
        .replace("{size}", releaseInfo.size);
    } else {
      releaseMetaText.textContent = dict.release_meta_default;
    }
  }

  function applyTranslations() {
    const dict = I18N[currentLang];
    document.documentElement.lang = currentLang;
    document.title = dict.page_title;
    const metaDesc = document.getElementById("meta-description");
    if (metaDesc) metaDesc.setAttribute("content", dict.meta_desc);

    document.querySelectorAll("[data-i18n]").forEach((node) => {
      const key = node.getAttribute("data-i18n");
      if (dict[key] !== undefined) {
        node.textContent = dict[key];
      }
    });

    document.querySelectorAll(".lang-btn").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.lang === currentLang);
    });

    renderReleaseMeta();
  }

  // Interactive Hero Widget Checkboxes
  document.querySelectorAll(".hero-check-row").forEach((row) => {
    row.addEventListener("click", () => {
      const isChecked = row.getAttribute("aria-checked") === "true";
      const next = !isChecked;
      row.setAttribute("aria-checked", String(next));
      row.classList.toggle("done", next);
      const box = row.querySelector(".mini-check");
      if (box) {
        box.classList.toggle("checked", next);
        box.textContent = next ? "✓" : "";
      }
    });
  });

  // Language switch
  document.querySelectorAll(".lang-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      currentLang = btn.dataset.lang === "es" ? "es" : "en";
      localStorage.setItem("zticky_lang", currentLang);
      applyTranslations();
    });
  });

  // Theme switch
  const themeToggle = document.getElementById("theme-toggle");
  const savedTheme = localStorage.getItem("zticky_theme") || "dark";
  document.documentElement.setAttribute("data-theme", savedTheme);
  if (themeToggle) {
    themeToggle.addEventListener("click", () => {
      const next =
        document.documentElement.getAttribute("data-theme") === "dark"
          ? "light"
          : "dark";
      document.documentElement.setAttribute("data-theme", next);
      localStorage.setItem("zticky_theme", next);
    });
  }

  // Fetch latest APK asset dynamically from GitHub Releases
  async function syncLatestRelease() {
    try {
      const res = await fetch(RELEASES_API_URL, {
        headers: { Accept: "application/vnd.github+json" }
      });
      if (!res.ok) return;
      const data = await res.json();
      const apk = (data.assets || []).find((a) =>
        String(a.name).toLowerCase().endsWith(".apk")
      );
      if (!apk || !apk.browser_download_url) return;

      document.querySelectorAll(".js-download-link").forEach((link) => {
        link.href = apk.browser_download_url;
      });
      const mb = (apk.size / (1024 * 1024)).toFixed(1);
      releaseInfo = {
        tag: data.tag_name || "v1.0.0",
        size: `${mb} MB`
      };
      renderReleaseMeta();
    } catch {
      // Keep fallback direct download URL
    }
  }

  applyTranslations();
  syncLatestRelease();
})();
