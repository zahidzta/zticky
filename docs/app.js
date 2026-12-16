(() => {
  const DEFAULT_APK_URL =
    "https://github.com/zahidzta/zticky/releases/latest/download/zticky-v1.0.0.apk";
  const RELEASES_API_URL =
    "https://api.github.com/repos/zahidzta/zticky/releases/latest";

  const PRESET_SWATCHES = [
    "#0B0B0F", "#1C1C22", "#1A1A2E", "#16213E", "#0F3460", "#533483",
    "#2F6FEE", "#FFF59D", "#FFE082", "#FFCCBC", "#F8BBD0", "#C8E6C9",
    "#B3E5FC", "#D1C4E9", "#FFFFFF", "#F2F2F5", "#1A1A1A"
  ];

  const NOTE_STYLES = [
    { id: "CLASSIC", en: "Classic", es: "Clásico" },
    { id: "FOLDED", en: "Post-it", es: "Post-it" },
    { id: "ROUNDED", en: "Extra rounded", es: "Redondeado" },
    { id: "SQUARE", en: "Square", es: "Cuadrado" },
    { id: "OUTLINED", en: "Outlined", es: "Contorno" },
    { id: "TAPED", en: "Taped", es: "Con cinta" },
    { id: "PINNED", en: "Pinned", es: "Con chincheta" },
    { id: "HEADER_CARD", en: "Header", es: "Encabezado" },
    { id: "LINED", en: "Lined", es: "Con líneas" }
  ];

  const POSITIONS = [
    { id: "TOP_LEFT", alignItems: "flex-start", justifyContent: "flex-start" },
    { id: "TOP_CENTER", alignItems: "flex-start", justifyContent: "center" },
    { id: "TOP_RIGHT", alignItems: "flex-start", justifyContent: "flex-end" },
    { id: "CENTER_LEFT", alignItems: "center", justifyContent: "flex-start" },
    { id: "CENTER", alignItems: "center", justifyContent: "center" },
    { id: "CENTER_RIGHT", alignItems: "center", justifyContent: "flex-end" },
    { id: "BOTTOM_LEFT", alignItems: "flex-end", justifyContent: "flex-start" },
    { id: "BOTTOM_CENTER", alignItems: "flex-end", justifyContent: "center" },
    { id: "BOTTOM_RIGHT", alignItems: "flex-end", justifyContent: "flex-end" }
  ];

  const FONT_STACKS = {
    sans: '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
    serif: 'Georgia, "Times New Roman", serif',
    mono: 'ui-monospace, SFMono-Regular, Menlo, Consolas, monospace',
    cursive: '"Comic Sans MS", "Bradley Hand", cursive'
  };

  const I18N = {
    en: {
      page_title: "Zticky — Sticky Notes for Wallpaper & Widgets",
      meta_desc:
        "Offline-first open-source Android app to pin customizable sticky notes onto your lock screen, home wallpaper, and interactive widgets with calendar sync.",
      nav_features: "Features",
      nav_demo: "Interactive Demo",
      nav_platforms: "Platforms",
      nav_install: "Install",
      nav_opensource: "Open Source",
      nav_download: "Download APK",
      hero_badge: "Open Source · MIT · Android 7.0+",
      hero_title: "Your tasks, always visible. Right on your screen.",
      hero_subtitle:
        "Zticky turns your reminders, checklists, and today's calendar events into custom sticky notes rendered directly onto your lock screen, home wallpaper, or interactive widgets — 100% offline.",
      hero_download: "Download APK",
      hero_try_demo: "Try Interactive Demo",
      hero_github: "GitHub Repo",
      release_meta_default: "Latest release: v1.0.0 · Signed Android APK",
      release_meta_tpl: "Latest release: {tag} · {size} · Signed Android APK",
      hero_mock_date: "Tuesday, Dec 15",
      hero_mock_title: "Today's Focus",
      hero_mock_item_1: "• 10:00 Design sync",
      hero_mock_item_2: "• Ship v1.0.0 APK",
      hero_mock_item_3: "• Review iOS PRs",
      hero_mock_widget_title: "Checklist",
      hero_mock_check_1: "Morning workout",
      hero_mock_check_2: "Reply emails",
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
      demo_eyebrow: "INTERACTIVE DEMO",
      demo_title: "Customize a sticky note right in your browser",
      demo_subtitle:
        "Test Zticky's real note styles, color palette, 3×3 wallpaper grid, calendar sync, and interactive checklist widgets before installing.",
      demo_mode_label: "Mode",
      demo_mode_wallpaper: "Wallpaper",
      demo_mode_widget: "Widget",
      demo_widget_type_label: "Widget content",
      demo_widget_list: "List",
      demo_widget_checklist: "Checklist",
      demo_note_title_label: "Note title",
      demo_tasks_label: "Tasks & reminders",
      demo_calendar_btn: "Sync calendar",
      demo_add_placeholder: "Add a reminder...",
      demo_add_btn: "Add",
      demo_style_label: "Note style (9 designs)",
      demo_colors_label: "Colors",
      demo_transparent_bg: "Transparent background",
      demo_color_bg: "Background",
      demo_color_note: "Note",
      demo_color_text: "Text",
      demo_position_label: "Screen position (3×3)",
      demo_font_label: "Font & size",
      demo_hint_wallpaper:
        "Move the sticky note across the 3×3 grid or switch to Widget mode to try interactive checkboxes.",
      demo_hint_widget_check:
        "Tap any item on the phone widget to toggle its completion state.",
      demo_hint_widget_list:
        "Switch to Checklist mode to test interactive checkboxes right on the widget.",
      demo_cal_tag: "Calendar",
      demo_default_title: "My tasks",
      demo_default_tasks: [
        { text: "Finish architecture docs", completed: false, fromCalendar: false },
        { text: "Buy coffee beans", completed: true, fromCalendar: false },
        { text: "Review open PRs", completed: false, fromCalendar: false }
      ],
      demo_calendar_events: [
        "10:00 Daily standup",
        "16:30 Project demo"
      ],
      demo_font_default: "Default",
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
      nav_demo: "Demo interactiva",
      nav_platforms: "Plataformas",
      nav_install: "Cómo instalar",
      nav_opensource: "Código abierto",
      nav_download: "Descargar APK",
      hero_badge: "Código abierto · MIT · Android 7.0+",
      hero_title: "Tus tareas, siempre visibles. Directo en tu pantalla.",
      hero_subtitle:
        "Zticky convierte tus recordatorios, listas y eventos de hoy del calendario en notas adhesivas personalizadas para tu pantalla de bloqueo, fondo de inicio o widgets interactivos — 100% offline.",
      hero_download: "Descargar APK",
      hero_try_demo: "Probar demo interactiva",
      hero_github: "Repo en GitHub",
      release_meta_default: "Última versión: v1.0.0 · APK Android firmado",
      release_meta_tpl: "Última versión: {tag} · {size} · APK Android firmado",
      hero_mock_date: "Martes, 15 de dic",
      hero_mock_title: "Enfoque de hoy",
      hero_mock_item_1: "• 10:00 Sync de diseño",
      hero_mock_item_2: "• Publicar APK v1.0.0",
      hero_mock_item_3: "• Revisar PRs de iOS",
      hero_mock_widget_title: "Checklist",
      hero_mock_check_1: "Entrenar por la mañana",
      hero_mock_check_2: "Responder correos",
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
      demo_eyebrow: "DEMO INTERACTIVA",
      demo_title: "Personaliza una nota adhesiva desde tu navegador",
      demo_subtitle:
        "Prueba los estilos reales de Zticky, paleta de colores, cuadrícula 3×3, calendario y widgets checklist antes de instalar la app.",
      demo_mode_label: "Modo",
      demo_mode_wallpaper: "Fondo",
      demo_mode_widget: "Widget",
      demo_widget_type_label: "Contenido del widget",
      demo_widget_list: "Lista",
      demo_widget_checklist: "Checklist",
      demo_note_title_label: "Título de la nota",
      demo_tasks_label: "Tareas y recordatorios",
      demo_calendar_btn: "Conectar calendario",
      demo_add_placeholder: "Agregar recordatorio...",
      demo_add_btn: "Agregar",
      demo_style_label: "Estilo de nota (9 diseños)",
      demo_colors_label: "Colores",
      demo_transparent_bg: "Fondo transparente",
      demo_color_bg: "Fondo",
      demo_color_note: "Nota",
      demo_color_text: "Texto",
      demo_position_label: "Posición en pantalla (3×3)",
      demo_font_label: "Fuente y tamaño",
      demo_hint_wallpaper:
        "Mueve la nota por la cuadrícula 3×3 o cambia a modo Widget para probar las casillas interactivas.",
      demo_hint_widget_check:
        "Toca cualquier tarea en el widget del teléfono para marcarla como completada.",
      demo_hint_widget_list:
        "Cambia a modo Checklist para probar las casillas interactivas directamente en el widget.",
      demo_cal_tag: "Calendario",
      demo_default_title: "Mis tareas",
      demo_default_tasks: [
        { text: "Terminar arquitectura", completed: false, fromCalendar: false },
        { text: "Comprar café en grano", completed: true, fromCalendar: false },
        { text: "Revisar PRs abiertos", completed: false, fromCalendar: false }
      ],
      demo_calendar_events: [
        "10:00 Daily de equipo",
        "16:30 Demo del proyecto"
      ],
      demo_font_default: "Predet.",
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

  const state = {
    mode: "wallpaper",
    widgetType: "CHECKLIST",
    title: I18N[currentLang].demo_default_title,
    titleEdited: false,
    tasks: I18N[currentLang].demo_default_tasks.map((t) => ({ ...t })),
    tasksEdited: false,
    calendarConnected: false,
    style: "FOLDED",
    pageBg: "#0B0B0F",
    transparentBg: false,
    noteColor: "#1A1A2E",
    textColor: "#F2F2F5",
    activeColorTarget: "pageBg",
    position: "CENTER",
    font: "sans",
    textSize: 14
  };

  const el = {
    titleInput: document.getElementById("demo-title-input"),
    taskEditorList: document.getElementById("demo-task-editor-list"),
    addTaskForm: document.getElementById("demo-add-task-form"),
    newTaskInput: document.getElementById("demo-new-task-input"),
    calendarBtn: document.getElementById("demo-calendar-btn"),
    widgetTypeGroup: document.getElementById("widget-type-group"),
    styleGrid: document.getElementById("demo-style-grid"),
    transparentWrap: document.getElementById("demo-transparent-wrap"),
    transparentCheck: document.getElementById("demo-transparent-bg"),
    swatchesRow: document.getElementById("demo-swatches"),
    posGroup: document.getElementById("demo-position-group"),
    posGrid: document.getElementById("demo-pos-grid"),
    sizeRange: document.getElementById("demo-size-range"),
    sizeValue: document.getElementById("demo-size-value"),
    simCanvas: document.getElementById("sim-canvas"),
    simNote: document.getElementById("sim-note"),
    simNoteTitle: document.getElementById("sim-note-title"),
    simNoteItems: document.getElementById("sim-note-items"),
    simModePill: document.getElementById("sim-mode-pill"),
    simHint: document.getElementById("sim-hint"),
    previewPageBg: document.getElementById("preview-pageBg"),
    previewNoteColor: document.getElementById("preview-noteColor"),
    previewTextColor: document.getElementById("preview-textColor"),
    releaseMetaText: document.getElementById("release-meta-text")
  };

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

    document.querySelectorAll("[data-i18n-placeholder]").forEach((node) => {
      const key = node.getAttribute("data-i18n-placeholder");
      if (dict[key] !== undefined) {
        node.setAttribute("placeholder", dict[key]);
      }
    });

    document.querySelectorAll(".lang-btn").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.lang === currentLang);
    });

    const defaultFontBtn = document.querySelector('.font-chip[data-font="sans"]');
    if (defaultFontBtn) defaultFontBtn.textContent = dict.demo_font_default;

    if (!state.titleEdited) {
      state.title = dict.demo_default_title;
    }
    if (!state.tasksEdited) {
      const calTasks = state.calendarConnected
        ? dict.demo_calendar_events.map((text) => ({
            text,
            completed: false,
            fromCalendar: true
          }))
        : [];
      state.tasks = [
        ...dict.demo_default_tasks.map((t) => ({ ...t })),
        ...calTasks
      ];
    }

    renderReleaseMeta();
    renderStyles();
    renderDemo();
  }

  function renderReleaseMeta() {
    const dict = I18N[currentLang];
    if (releaseInfo) {
      el.releaseMetaText.textContent = dict.release_meta_tpl
        .replace("{tag}", releaseInfo.tag)
        .replace("{size}", releaseInfo.size);
    } else {
      el.releaseMetaText.textContent = dict.release_meta_default;
    }
  }

  function renderStyles() {
    el.styleGrid.innerHTML = "";
    NOTE_STYLES.forEach((st) => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = `style-btn${state.style === st.id ? " active" : ""}`;
      btn.textContent = st[currentLang];
      btn.addEventListener("click", () => {
        state.style = st.id;
        renderStyles();
        renderDemo();
      });
      el.styleGrid.appendChild(btn);
    });
  }

  function renderPositionGrid() {
    el.posGrid.innerHTML = "";
    POSITIONS.forEach((pos) => {
      const cell = document.createElement("button");
      cell.type = "button";
      cell.className = `pos-cell${state.position === pos.id ? " active" : ""}`;
      cell.setAttribute("aria-label", pos.id);
      cell.addEventListener("click", () => {
        state.position = pos.id;
        renderPositionGrid();
        renderDemo();
      });
      el.posGrid.appendChild(cell);
    });
  }

  function renderSwatches() {
    const activeVal = state[state.activeColorTarget];
    el.swatchesRow.innerHTML = "";

    PRESET_SWATCHES.forEach((hex) => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = `swatch-btn${activeVal.toUpperCase() === hex ? " active" : ""}`;
      btn.style.backgroundColor = hex;
      btn.setAttribute("aria-label", hex);
      btn.addEventListener("click", () => {
        if (state.activeColorTarget === "pageBg") {
          state.transparentBg = false;
          el.transparentCheck.checked = false;
        }
        state[state.activeColorTarget] = hex;
        renderSwatches();
        renderDemo();
      });
      el.swatchesRow.appendChild(btn);
    });

    const picker = document.createElement("input");
    picker.type = "color";
    picker.className = "custom-color-input";
    picker.value = activeVal;
    picker.setAttribute("aria-label", "Custom color");
    picker.addEventListener("input", (e) => {
      if (state.activeColorTarget === "pageBg") {
        state.transparentBg = false;
        el.transparentCheck.checked = false;
      }
      state[state.activeColorTarget] = e.target.value.toUpperCase();
      renderDemo();
    });
    el.swatchesRow.appendChild(picker);
  }

  function renderTaskEditor() {
    const dict = I18N[currentLang];
    el.taskEditorList.innerHTML = "";

    state.tasks.forEach((task, idx) => {
      const li = document.createElement("li");
      li.className = "task-editor-row";

      const left = document.createElement("div");
      left.className = "task-editor-row-left";

      const span = document.createElement("span");
      span.className = "task-editor-text";
      span.textContent = task.text;
      left.appendChild(span);

      if (task.fromCalendar) {
        const tag = document.createElement("span");
        tag.className = "task-cal-tag";
        tag.textContent = dict.demo_cal_tag;
        left.appendChild(tag);
      }

      li.appendChild(left);

      if (!task.fromCalendar) {
        const rm = document.createElement("button");
        rm.type = "button";
        rm.className = "task-remove-btn";
        rm.textContent = "×";
        rm.setAttribute("aria-label", "Remove");
        rm.addEventListener("click", () => {
          state.tasksEdited = true;
          state.tasks.splice(idx, 1);
          renderDemo();
        });
        li.appendChild(rm);
      }

      el.taskEditorList.appendChild(li);
    });
  }

  function renderDemo() {
    const dict = I18N[currentLang];
    const isWidget = state.mode === "widget";
    const isChecklist = isWidget && state.widgetType === "CHECKLIST";

    el.titleInput.value = state.title;
    el.widgetTypeGroup.classList.toggle("hidden", !isWidget);
    el.transparentWrap.classList.toggle("hidden", !isWidget);
    el.posGroup.classList.toggle("hidden", isWidget);
    el.calendarBtn.classList.toggle("active", state.calendarConnected);

    el.previewPageBg.style.background =
      isWidget && state.transparentBg
        ? "repeating-conic-gradient(#808080 0% 25%, transparent 0% 50%) 50% / 8px 8px"
        : state.pageBg;
    el.previewNoteColor.style.background = state.noteColor;
    el.previewTextColor.style.background = state.textColor;

    el.sizeRange.value = String(state.textSize);
    el.sizeValue.textContent = `${state.textSize}sp`;

    // Simulator canvas
    el.simCanvas.classList.toggle("is-widget", isWidget);
    el.simCanvas.classList.toggle("has-launcher-bg", isWidget && state.transparentBg);
    el.simCanvas.style.backgroundColor =
      isWidget && state.transparentBg ? "transparent" : state.pageBg;

    const pos = POSITIONS.find((p) => p.id === state.position) || POSITIONS[4];
    el.simCanvas.style.alignItems = isWidget ? "center" : pos.alignItems;
    el.simCanvas.style.justifyContent = isWidget ? "center" : pos.justifyContent;

    el.simModePill.textContent = isWidget
      ? `${dict.demo_mode_widget} · ${
          isChecklist ? dict.demo_widget_checklist : dict.demo_widget_list
        }`
      : dict.demo_mode_wallpaper;

    el.simHint.textContent = !isWidget
      ? dict.demo_hint_wallpaper
      : isChecklist
      ? dict.demo_hint_widget_check
      : dict.demo_hint_widget_list;

    // Sticky note visual styling
    el.simNote.dataset.style = state.style;
    el.simNote.style.color = state.textColor;
    el.simNote.style.fontFamily = FONT_STACKS[state.font] || FONT_STACKS.sans;
    if (state.style === "OUTLINED") {
      el.simNote.style.backgroundColor = "transparent";
      el.simNote.style.borderColor = state.noteColor;
    } else {
      el.simNote.style.backgroundColor = state.noteColor;
      el.simNote.style.borderColor = "";
    }

    el.simNoteTitle.textContent = state.title || dict.demo_default_title;
    el.simNoteTitle.style.fontSize = `${state.textSize + 2}px`;

    el.simNoteItems.innerHTML = "";
    state.tasks.slice(0, 6).forEach((task) => {
      const li = document.createElement("li");
      li.className = "sim-note-item";
      li.style.fontSize = `${state.textSize}px`;

      if (isChecklist) {
        li.classList.add("clickable");
        if (task.completed) li.classList.add("done");

        const box = document.createElement("span");
        box.className = `sim-checkbox${task.completed ? " checked" : ""}`;
        box.textContent = task.completed ? "✓" : "";
        li.appendChild(box);

        const textSpan = document.createElement("span");
        textSpan.textContent = task.text;
        li.appendChild(textSpan);

        li.addEventListener("click", () => {
          task.completed = !task.completed;
          renderDemo();
        });
      } else {
        const textSpan = document.createElement("span");
        textSpan.textContent = `• ${task.text}`;
        li.appendChild(textSpan);
      }

      el.simNoteItems.appendChild(li);
    });

    renderTaskEditor();
  }

  // Event bindings
  document.querySelectorAll(".lang-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      currentLang = btn.dataset.lang === "es" ? "es" : "en";
      localStorage.setItem("zticky_lang", currentLang);
      applyTranslations();
    });
  });

  const themeToggle = document.getElementById("theme-toggle");
  const savedTheme = localStorage.getItem("zticky_theme") || "dark";
  document.documentElement.setAttribute("data-theme", savedTheme);
  themeToggle.addEventListener("click", () => {
    const next =
      document.documentElement.getAttribute("data-theme") === "dark"
        ? "light"
        : "dark";
    document.documentElement.setAttribute("data-theme", next);
    localStorage.setItem("zticky_theme", next);
  });

  document.querySelectorAll("[data-demo-mode]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.mode = btn.dataset.demoMode;
      document.querySelectorAll("[data-demo-mode]").forEach((b) => {
        b.classList.toggle("active", b === btn);
      });
      if (state.mode === "widget" && state.style === "FOLDED") {
        state.style = "CLASSIC";
      } else if (state.mode === "wallpaper" && state.style === "CLASSIC") {
        state.style = "FOLDED";
      }
      renderStyles();
      renderDemo();
    });
  });

  document.querySelectorAll("[data-widget-type]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.widgetType = btn.dataset.widgetType;
      document.querySelectorAll("[data-widget-type]").forEach((b) => {
        b.classList.toggle("active", b === btn);
      });
      renderDemo();
    });
  });

  el.titleInput.addEventListener("input", (e) => {
    state.titleEdited = true;
    state.title = e.target.value;
    renderDemo();
  });

  el.addTaskForm.addEventListener("submit", (e) => {
    e.preventDefault();
    const val = el.newTaskInput.value.trim();
    if (!val) return;
    state.tasksEdited = true;
    state.tasks.push({ text: val, completed: false, fromCalendar: false });
    el.newTaskInput.value = "";
    renderDemo();
  });

  el.calendarBtn.addEventListener("click", () => {
    state.calendarConnected = !state.calendarConnected;
    const calEvents = I18N[currentLang].demo_calendar_events;
    state.tasks = state.tasks.filter((t) => !t.fromCalendar);
    if (state.calendarConnected) {
      calEvents.forEach((text) => {
        state.tasks.push({ text, completed: false, fromCalendar: true });
      });
    }
    renderDemo();
  });

  el.transparentCheck.addEventListener("change", (e) => {
    state.transparentBg = e.target.checked;
    renderDemo();
  });

  document.querySelectorAll(".color-tab").forEach((tab) => {
    tab.addEventListener("click", () => {
      state.activeColorTarget = tab.dataset.colorTarget;
      document.querySelectorAll(".color-tab").forEach((t) => {
        t.classList.toggle("active", t === tab);
      });
      renderSwatches();
    });
  });

  document.querySelectorAll(".font-chip").forEach((chip) => {
    chip.addEventListener("click", () => {
      state.font = chip.dataset.font;
      document.querySelectorAll(".font-chip").forEach((c) => {
        c.classList.toggle("active", c === chip);
      });
      renderDemo();
    });
  });

  el.sizeRange.addEventListener("input", (e) => {
    state.textSize = Number(e.target.value);
    renderDemo();
  });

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

  renderPositionGrid();
  renderSwatches();
  applyTranslations();
  syncLatestRelease();
})();
