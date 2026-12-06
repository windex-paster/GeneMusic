package com.mochyy.mochymusic.ui.appearance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// =========================================================================
// CATEGORIES 16–30
// =========================================================================

@Composable
fun AtmosphereAppearanceControls(
    category: AppearanceCategory,
    appearance: GeneAppearance,
    userThemes: List<SavedAppearanceTheme>,
    onChange: (GeneAppearance) -> Unit,
    onApplyThemeWithSafeRevert: (SavedAppearanceTheme) -> Unit,
    onRequestSaveTheme: () -> Unit,
    onDeleteUserTheme: (String) -> Unit,
    onPickImage: (tag: String) -> Unit,
) {
    when (category) {
        AppearanceCategory.ICONS -> IconsPanel(appearance, onChange)
        AppearanceCategory.COMPONENTS -> ComponentsPanel(appearance, onChange)
        AppearanceCategory.MOTION -> MotionPanel(appearance, onChange)
        AppearanceCategory.LAYOUT -> LayoutPanel(appearance, onChange)
        AppearanceCategory.TEXTURES -> TexturesPanel(appearance, onChange, onPickImage)
        AppearanceCategory.VOLUME -> VolumePanel(appearance, onChange)
        AppearanceCategory.PRESS -> PressPanel(appearance, onChange)
        AppearanceCategory.DECOR -> DecorPanel(appearance, onChange)
        AppearanceCategory.PARTICLES -> ParticlesPanel(appearance, onChange)
        AppearanceCategory.AIR -> AirPanel(appearance, onChange)
        AppearanceCategory.HORIZON -> HorizonPanel(appearance, onChange)
        AppearanceCategory.TRANSITIONS -> TransitionsPanel(appearance, onChange)
        AppearanceCategory.HEADERS -> HeadersPanel(appearance, onChange, onPickImage)
        AppearanceCategory.SCOPE -> ScopePanel(appearance, onChange)
        AppearanceCategory.THEMES -> ThemesPanel(userThemes, onApplyThemeWithSafeRevert, onRequestSaveTheme, onDeleteUserTheme)
        else -> Unit
    }
}

// 16. ИКОНКИ (828s–876s)
@Composable
private fun IconsPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    var selectedTabTarget by remember { mutableIntStateOf(0) }
    var likedSample by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Набор", "Живые", "Вкладки"), tab, { tab = it })
        when (tab) {
            0 -> VisualOptionCardsRow(
                listOf(
                    Triple("LINE", "Линия", "♡"),
                    Triple("FILLED", "Заливка", "♥"),
                    Triple("DOTS", "Точки", "◌"),
                    Triple("DUOTONE", "Дуотон", "◈"),
                ),
                a.iconPack,
            ) { onChange(a.copy(iconPack = it)) }
            1 -> {
                val scale by animateFloatAsState(
                    targetValue = if (likedSample) when (a.livingIcons) {
                        "PLAYFUL" -> 1.32f
                        "SUBTLE" -> 1.14f
                        else -> 1f
                    } else 1f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
                    label = "live_icon",
                )
                CompactChipRow(listOf("NONE" to "Без анимации", "SUBTLE" to "Сдержанно", "PLAYFUL" to "Игриво"), a.livingIcons) {
                    onChange(a.copy(livingIcons = it))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EditorCardBg)
                        .clickable { likedSample = !likedSample }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Нажми на образец — так оживут лайк, пауза и очередь", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Icon(
                        Icons.Rounded.Favorite,
                        null,
                        tint = if (likedSample) Color(0xFFFF4081) else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(22.dp).scale(scale),
                    )
                }
            }
            else -> {
                CompactChipRow(
                    listOf("0" to "Главная", "1" to "Поиск", "2" to "Медиатека", "3" to "Профиль"),
                    selectedTabTarget.toString(),
                ) { selectedTabTarget = it.toIntOrNull() ?: 0 }
                val variants = when (selectedTabTarget) {
                    0 -> listOf("🏠", "⌂", "🏡", "✦", "◈", "♫", "⚡", "◉")
                    1 -> listOf("🔍", "🔎", "◎", "⊕", "✦", "🧭", "⚡", "⌗")
                    2 -> listOf("📚", "♫", "💿", "▤", "🗂", "♥", "♪", "◈")
                    else -> listOf("👤", "☺", "★", "◈", "🎭", "🎧", "⚡", "◎")
                }
                val activeIdx = when (selectedTabTarget) {
                    0 -> a.homeTabIcon
                    1 -> a.searchTabIcon
                    2 -> a.libraryTabIcon
                    else -> a.profileTabIcon
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    variants.forEachIndexed { idx, glyph ->
                        val sel = idx == activeIdx
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) Color.White else EditorCardBg)
                                .border(1.dp, if (sel) Color.White else EditorBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    onChange(
                                        when (selectedTabTarget) {
                                            0 -> a.copy(homeTabIcon = idx)
                                            1 -> a.copy(searchTabIcon = idx)
                                            2 -> a.copy(libraryTabIcon = idx)
                                            else -> a.copy(profileTabIcon = idx)
                                        },
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(glyph, fontSize = 18.sp, color = if (sel) Color.Black else Color.White)
                        }
                    }
                }
            }
        }
    }
}

// 17. КОМПОНЕНТЫ (888s–948s)
@Composable
private fun ComponentsPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(
            listOf("Кнопки", "Переключатели", "Чипы", "Слайдеры", "Поля", "Бейджи", "Шторки", "Загрузка", "Пустые", "Заставка"),
            tab,
            { tab = it },
        )
        when (tab) {
            0 -> VisualOptionCardsRow(listOf(Triple("FILL", "Заливка", "■"), Triple("OUTLINE", "Контур", "▢"), Triple("GLASS", "Стекло", "◈")), a.buttonStyle) { onChange(a.copy(buttonStyle = it)) }
            1 -> VisualOptionCardsRow(listOf(Triple("IOS", "Плавный", "◉"), Triple("MATERIAL", "Чёткий", "◎"), Triple("PILL", "Капсула", "▬")), a.switchStyle) { onChange(a.copy(switchStyle = it)) }
            2 -> CompactChipRow(listOf("FILL" to "Заливка", "OUTLINE" to "Контур", "SOFT" to "Мягкие"), a.chipStyle) { onChange(a.copy(chipStyle = it)) }
            3 -> {
                VisualOptionCardsRow(listOf(Triple("CIRCLE", "Круг", "━●━"), Triple("BAR", "Черта", "━┃━"), Triple("NONE", "Без бегунка", "━━━")), a.sliderThumb) { onChange(a.copy(sliderThumb = it)) }
                EditorSliderRow("Толщина дорожки", "${a.sliderThickness.roundToInt()} dp", a.sliderThickness, 2f..10f) { onChange(a.copy(sliderThickness = it)) }
            }
            4 -> CompactChipRow(listOf("FILL" to "Заливка", "LINE" to "Линия снизу"), a.fieldStyle) { onChange(a.copy(fieldStyle = it)) }
            5 -> CompactChipRow(listOf("DOT" to "Точка", "PILL" to "Капсула", "OUTLINE" to "Контур"), a.badgeStyle) { onChange(a.copy(badgeStyle = it)) }
            6 -> {
                CompactChipRow(listOf("BOTTOM" to "Снизу", "CENTER" to "По центру", "FULL" to "Весь экран"), a.sheetPosition) { onChange(a.copy(sheetPosition = it)) }
                EditorSliderRow("Затемнение", "${(a.sheetDim * 100).roundToInt()}%", a.sheetDim, 0f..0.85f) { onChange(a.copy(sheetDim = it)) }
                EditorSliderRow("Скругление шторки", "${a.sheetRadius} dp", a.sheetRadius.toFloat(), 0f..36f) { onChange(a.copy(sheetRadius = it.roundToInt())) }
            }
            7 -> VisualOptionCardsRow(
                listOf(Triple("SHIMMER", "Мерцание", "░"), Triple("WAVE", "Волна", "〰"), Triple("PULSE", "Пульс", "◉"), Triple("NONE", "Без анимации", "∅")),
                a.loaderStyle,
            ) { onChange(a.copy(loaderStyle = it)) }
            8 -> {
                CompactChipRow(listOf("ICON" to "Значок", "DOTS" to "Точки", "NONE" to "Без картинки"), a.emptyIconStyle) { onChange(a.copy(emptyIconStyle = it)) }
                CompactChipRow(listOf("TITLE_DESC" to "Заголовок и текст", "TITLE_ONLY" to "Только заголовок"), a.emptyTextStyle) { onChange(a.copy(emptyTextStyle = it)) }
            }
            else -> CompactChipRow(listOf("DEFAULT" to "Стандарт", "MINIMAL" to "Минимал", "LOGO_GLOW" to "Свечение лого"), a.splashStyle) { onChange(a.copy(splashStyle = it)) }
        }
    }
}

// 18. ДВИЖЕНИЕ (960s–1116s)
@Composable
private fun MotionPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(
            listOf("Переходы", "Плеер", "Нажатие", "Лайк", "Вибрация", "Звуки", "Физика", "Глубина", "Ритм", "Живой шрифт", "Формы", "Смена трека"),
            tab,
            { tab = it },
        )
        when (tab) {
            0 -> CompactChipRow(listOf("SLIDE" to "Сдвиг", "FADE" to "Растворение", "SCALE" to "Масштаб", "FROM_COVER" to "Из обложки"), a.motionTransition) { onChange(a.copy(motionTransition = it)) }
            1 -> CompactChipRow(listOf("BOTTOM" to "Снизу", "FROM_MINI" to "Из мини-плеера", "FADE" to "Растворение"), a.motionPlayerOpen) { onChange(a.copy(motionPlayerOpen = it)) }
            2 -> CompactChipRow(listOf("RIPPLE" to "Рябь", "SCALE" to "Сжатие", "GLOW" to "Подсветка"), a.motionTap) { onChange(a.copy(motionTap = it)) }
            3 -> CompactChipRow(listOf("SPLASH" to "Брызги", "BOUNCE" to "Толчок", "FILL" to "Наполнение", "SPIN" to "Поворот", "NONE" to "Нет"), a.motionLike) { onChange(a.copy(motionLike = it)) }
            4 -> {
                CompactChipRow(listOf("SYSTEM" to "Как в системе", "CRISP" to "Чёткая", "SOFT" to "Мягкая", "DULL" to "Глухая"), a.hapticStyle) { onChange(a.copy(hapticStyle = it)) }
                EditorSliderRow("Сила вибрации", "${(a.hapticStrength * 100).roundToInt()}%", a.hapticStrength, 0f..1f) { onChange(a.copy(hapticStrength = it)) }
                EditorToggleRow("Щелчки при перемотке", checked = a.hapticSeekTicks) { onChange(a.copy(hapticSeekTicks = it)) }
            }
            5 -> CompactChipRow(listOf("NONE" to "Без звука", "DULL" to "Глухие", "DROPS" to "Капли", "WOOD" to "Дерево", "GLASS" to "Стекло"), a.soundStyle) { onChange(a.copy(soundStyle = it)) }
            6 -> CompactChipRow(listOf("NATURAL" to "Естественная", "SNAPPY" to "Быстрая", "BOUNCY" to "Пружинистая", "SILKY" to "Плавная"), a.physicsStyle) { onChange(a.copy(physicsStyle = it)) }
            7 -> {
                Text("Наклони телефон: фон уходит дальше, плитки ближе", color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp)
                EditorSliderRow("Глубина параллакса", "${(a.parallaxDepth * 100).roundToInt()}%", a.parallaxDepth, 0f..1f) { onChange(a.copy(parallaxDepth = it)) }
            }
            8 -> {
                Text("Работает, пока играет музыка", color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp)
                EditorSliderRow("Пауза пульсирует", "${(a.rhythmPausePulse * 100).roundToInt()}%", a.rhythmPausePulse, 0f..1f) { onChange(a.copy(rhythmPausePulse = it)) }
                EditorSliderRow("Фон дышит", "${(a.rhythmBgBreathe * 100).roundToInt()}%", a.rhythmBgBreathe, 0f..1f) { onChange(a.copy(rhythmBgBreathe = it)) }
                EditorSliderRow("Навигация вздрагивает", "${(a.rhythmNavBounce * 100).roundToInt()}%", a.rhythmNavBounce, 0f..1f) { onChange(a.copy(rhythmNavBounce = it)) }
            }
            9 -> CompactChipRow(listOf("NORMAL" to "Обычный", "VOLUME" to "От громкости", "BREATHE" to "Дыхание"), a.livingFontMode) { onChange(a.copy(livingFontMode = it)) }
            10 -> {
                var target by remember { mutableIntStateOf(0) }
                CompactChipRow(listOf("0" to "Обложка", "1" to "Во время игры", "2" to "Аватар"), target.toString()) { target = it.toIntOrNull() ?: 0 }
                val cur = when (target) {
                    0 -> a.coverMaskShape
                    1 -> a.playingMaskShape
                    else -> a.avatarMaskShape
                }
                VisualOptionCardsRow(
                    listOf(
                        Triple("RECT", "Обычная", "▢"),
                        Triple("PILL", "Капсула", "💊"),
                        Triple("DROP", "Капля", "💧"),
                        Triple("FLOWER", "Цветок", "✿"),
                        Triple("STAR", "Звезда", "★"),
                        Triple("HEXAGON", "Шестиуг.", "⬡"),
                    ),
                    cur,
                ) { sh ->
                    onChange(
                        when (target) {
                            0 -> a.copy(coverMaskShape = sh)
                            1 -> a.copy(playingMaskShape = sh)
                            else -> a.copy(avatarMaskShape = sh)
                        },
                    )
                }
            }
            else -> {
                Text("Обложка при смене трека", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                CompactChipRow(listOf("SLIDE" to "Уезжает", "CARD" to "Карточка", "PAGE" to "Страница", "DOTS" to "В точки", "FADE" to "Растворение"), a.trackChangeCover) { onChange(a.copy(trackChangeCover = it)) }
                Text("Название при смене трека", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                CompactChipRow(listOf("INSTANT" to "Сразу", "LETTERS" to "По буквам", "SLIDE" to "Выезжает"), a.trackChangeTitle) { onChange(a.copy(trackChangeTitle = it)) }
            }
        }
    }
}

// 19. ВЁРСТКА (1128s–1212s)
@Composable
private fun LayoutPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Экран", "Узор", "Конструктор", "Стиль", "Шапки", "Строки", "Рамки", "Названия", "Свои слова", "Под руку"), tab, { tab = it })
        when (tab) {
            0 -> CompactChipRow(listOf("COMPACT" to "Узкие поля", "NORMAL" to "Обычные", "WIDE" to "Широкие поля"), a.screenMarginMode) { onChange(a.copy(screenMarginMode = it)) }
            1 -> {
                VisualOptionCardsRow(
                    listOf(
                        Triple("NONE", "Без узора", "∅"),
                        Triple("NOTES", "Ноты", "♫"),
                        Triple("DOTS", "Точки", "⁘"),
                        Triple("WAVES", "Волны", "〰"),
                        Triple("STROKES", "Штрихи", "╱"),
                        Triple("STATUS", "Мой статус", "▭"),
                        Triple("BADGE", "Значок", "◈"),
                    ),
                    a.patternKind,
                ) { onChange(a.copy(patternKind = it)) }
                if (a.patternKind != "NONE") {
                    EditorSliderRow("Плотность", "${(a.patternDensity * 100).roundToInt()}%", a.patternDensity, 0.1f..1f) { onChange(a.copy(patternDensity = it)) }
                    EditorSliderRow("Размер", "${(a.patternSize * 100).roundToInt()}%", a.patternSize, 0.1f..1f) { onChange(a.copy(patternSize = it)) }
                }
            }
            2 -> ReorderToggleChips(
                orderCsv = a.playerBlocksOrder,
                hiddenCsv = "",
                labels = mapOf("cover" to "Обложка", "title" to "Название", "controls" to "Кнопки"),
                hint = "Конструктор плеера: переставляй блоки обложки, названия и кнопок",
            ) { ord, _ -> onChange(a.copy(playerBlocksOrder = ord)) }
            3 -> CompactChipRow(listOf("CLASSIC" to "Классика", "EDITORIAL" to "Журнал", "COMPACT" to "Компакт", "POSTER" to "Постер"), a.layoutStylePreset) { onChange(a.copy(layoutStylePreset = it)) }
            4 -> CompactChipRow(listOf("STANDARD" to "Обычные", "LARGE" to "Крупные", "CENTERED" to "По центру"), a.headerStylePreset) { onChange(a.copy(headerStylePreset = it)) }
            5 -> {
                CompactChipRow(listOf("NONE" to "Без разделения", "LINE" to "Линии", "ZEBRA" to "Зебра"), a.rowSplitStyle) { onChange(a.copy(rowSplitStyle = it)) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        Triple("Длина", a.rowMetaDuration) { v: Boolean -> a.copy(rowMetaDuration = v) },
                        Triple("Прослушивания", a.rowMetaPlays) { v: Boolean -> a.copy(rowMetaPlays = v) },
                        Triple("Год", a.rowMetaYear) { v: Boolean -> a.copy(rowMetaYear = v) },
                    ).forEach { (l, on, fn) ->
                        Box(
                            Modifier.clip(RoundedCornerShape(12.dp)).background(if (on) Color.White else EditorChipBg)
                                .clickable { onChange(fn(!on)) }.padding(horizontal = 10.dp, vertical = 6.dp),
                        ) { Text(l, color = if (on) Color.Black else Color.White, fontSize = 11.5.sp) }
                    }
                }
            }
            6 -> VisualOptionCardsRow(
                listOf(Triple("NONE", "Нет", "∅"), Triple("FILM", "Плёнка", "🎞"), Triple("PASSEPARTOUT", "Паспарту", "🖼"), Triple("CD", "Коробка CD", "💿"), Triple("SLEEVE", "Конверт", "✉")),
                a.framePreset,
            ) { onChange(a.copy(framePreset = it)) }
            7 -> {
                Text("Формат чисел", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                CompactChipRow(listOf("FULL" to "12 345", "SHORT" to "12,3 тыс.", "COMPACT" to "12345"), a.numberFormat) { onChange(a.copy(numberFormat = it)) }
                Text("Длительность", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                CompactChipRow(listOf("CLOCK" to "3:41", "PRIME" to "3'41\"", "MIN" to "4 мин"), a.durationFormat) { onChange(a.copy(durationFormat = it)) }
            }
            8 -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Свои названия вкладок навигации", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniLabelInput("Главная", a.customLabelHome, Modifier.weight(1f)) { onChange(a.copy(customLabelHome = it)) }
                    MiniLabelInput("Поиск", a.customLabelSearch, Modifier.weight(1f)) { onChange(a.copy(customLabelSearch = it)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniLabelInput("Медиатека", a.customLabelLibrary, Modifier.weight(1f)) { onChange(a.copy(customLabelLibrary = it)) }
                    MiniLabelInput("Профиль", a.customLabelProfile, Modifier.weight(1f)) { onChange(a.copy(customLabelProfile = it)) }
                }
            }
            else -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                EditorToggleRow("Режим одной рукой", "Сдвигает ключевые действия ближе к нижнему краю", a.oneHanded) { onChange(a.copy(oneHanded = it)) }
                EditorToggleRow("Для левши", "Зеркалит расположение части кнопок", a.leftHanded) { onChange(a.copy(leftHanded = it)) }
            }
        }
    }
}

@Composable
private fun MiniLabelInput(placeholder: String, value: String, modifier: Modifier, onValueChange: (String) -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(EditorCardBg)
            .border(0.8.dp, EditorBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        if (value.isEmpty()) Text(placeholder, color = Color.White.copy(alpha = 0.38f), fontSize = 11.5.sp)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 11.5.sp),
            cursorBrush = SolidColor(Color.White),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// 20. ТЕКСТУРЫ (1224s–1284s — with LIVE procedural Canvas swatch previews!)
@Composable
private fun TexturesPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit, onPickImage: (String) -> Unit) {
    var groupTab by remember { mutableIntStateOf(0) }
    val accent = AppearanceStore.resolvedAccent(a, true)

    val groupItems = when (groupTab) {
        0 -> listOf("NONE" to "Нет", "GRASS_TOP" to "Трава верх", "GRASS_SIDE" to "Трава бок", "DIRT" to "Земля", "STONE" to "Камень", "COBBLE" to "Булыжник", "PLANKS" to "Доски", "LEAVES" to "Листва")
        1 -> listOf("NONE" to "Нет", "ASANOHA" to "Асаноха", "WAVES" to "Яп. волны", "INK" to "Тушь", "AMETHYST" to "Аметист")
        2 -> listOf("NONE" to "Нет", "NOISE" to "Шум", "GRID" to "Сетка")
        else -> listOf("NONE" to "Нет", "CUSTOM" to "Из галереи")
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CompactChipRow(
            listOf("PAGE" to "Страница", "TILES" to "Плитки", "BUTTONS" to "Кнопки", "NAV" to "Навигация", "MINI" to "Мини-плеер", "SHEETS" to "Шторки", "FIELDS" to "Поля", "PLAYER" to "Плеер"),
            a.textureScope,
        ) { onChange(a.copy(textureScope = it)) }

        SubTabRow(listOf("Блоки", "Материалы", "Узоры", "Свои"), groupTab, { groupTab = it })

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(groupItems, key = { it.first }) { (id, label) ->
                val sel = a.textureKind == id
                Column(
                    modifier = Modifier
                        .width(74.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(EditorCardBg)
                        .border(if (sel) 1.6.dp else 0.8.dp, if (sel) Color.White else EditorBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            onChange(a.copy(textureKind = id))
                            if (id == "CUSTOM") onPickImage("texture")
                        }
                        .padding(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF101016)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (id == "NONE") {
                            Text("∅", color = Color.White.copy(alpha = 0.5f), fontSize = 16.sp)
                        } else if (id == "CUSTOM") {
                            Icon(Icons.Rounded.Image, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        } else {
                            Canvas(Modifier.matchParentSize()) {
                                drawTexturePattern(id, accent, visibility = 0.95f, scale = 0.6f, tint = 0.4f)
                            }
                        }
                    }
                    Text(label, color = if (sel) Color.White else Color.White.copy(alpha = 0.72f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        if (a.textureKind != "NONE") {
            EditorSliderRow("Видимость", "${(a.textureVisibility * 100).roundToInt()}%", a.textureVisibility, 0f..1f) { onChange(a.copy(textureVisibility = it)) }
            EditorSliderRow("Масштаб", "${(a.textureScale * 100).roundToInt()}%", a.textureScale, 0.5f..2.2f) { onChange(a.copy(textureScale = it)) }
            EditorSliderRow("Окраска темой", "${(a.textureTint * 100).roundToInt()}%", a.textureTint, 0f..1f) { onChange(a.copy(textureTint = it)) }
        }
    }
}

// 21. ОБЪЁМ И ФОРМА (1296s–1308s)
@Composable
private fun VolumePanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(1) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Объём", "Края"), tab, { tab = it })
        if (tab == 0) {
            EditorSliderRow("Глубина объёма", "${(a.volumeDepth * 100).roundToInt()}%", a.volumeDepth, 0f..1f) { onChange(a.copy(volumeDepth = it)) }
        } else {
            Text("Края меняются у плиток, шторок, кнопок и обложек", color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp)
            VisualOptionCardsRow(
                listOf(
                    Triple("THEME", "Как в теме", "▢"),
                    Triple("ROUND", "Круглые", "◯"),
                    Triple("SMOOTH", "Плавные", "▣"),
                    Triple("CHAMFERED", "Срезанные", "⬡"),
                    Triple("STEPPED", "Ступеньки", "⊞"),
                ),
                a.edgeStyle,
            ) { onChange(a.copy(edgeStyle = it)) }
        }
    }
}

// 22. НАЖАТИЯ (1320s–1332s — with live interactive test button!)
@Composable
private fun PressPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) when (a.pressResponse) {
            "PUSH" -> 0.92f
            "SQUISH" -> 0.88f
            "SPRING" -> 0.85f
            else -> 0.96f
        } else 1f,
        animationSpec = spring(dampingRatio = if (a.pressResponse == "SPRING") 0.35f else 0.7f, stiffness = 500f),
        label = "press_test",
    )

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Отклик", "Всплеск"), tab, { tab = it })
        if (tab == 0) {
            CompactChipRow(listOf("DEFAULT" to "Как обычно", "PUSH" to "Вдавить", "SQUISH" to "Сплющить", "SPRING" to "Пружина", "FLASH" to "Вспышка"), a.pressResponse) {
                onChange(a.copy(pressResponse = it))
            }
        } else {
            CompactChipRow(listOf("RIPPLE" to "Рябь", "RING" to "Кольцо", "SPARK" to "Искры", "NONE" to "Нет"), a.pressSplash) {
                onChange(a.copy(pressSplash = it))
            }
        }
        EditorSliderRow("Сила отклика", "${(a.pressStrength * 100).roundToInt()}%", a.pressStrength, 0.1f..1f) { onChange(a.copy(pressStrength = it)) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale)
                .clip(RoundedCornerShape(14.dp))
                .background(if (pressed && a.pressResponse == "FLASH") Color.White else EditorChipBg)
                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                .clickable(interactionSource = interaction, indication = null) {}
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.TouchApp, null, tint = if (pressed && a.pressResponse == "FLASH") Color.Black else Color.White, modifier = Modifier.size(16.dp))
                Text("Нажми — проверить отклик", color = if (pressed && a.pressResponse == "FLASH") Color.Black else Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// 23. УКРАШЕНИЯ (1344s–1356s — MULTI-LAYER manager!)
@Composable
private fun DecorPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    val layers = remember(a.decorLayersRaw) { a.decorLayers() }
    var selectedIdx by remember(layers.size) { mutableIntStateOf(layers.lastIndex.coerceAtLeast(0)) }

    val kinds = listOf(
        Triple("ICICLES", "Сосульки", "🧊"),
        Triple("SNOW_CAPS", "Снег", "❄"),
        Triple("VINES", "Лианы", "🌿"),
        Triple("GARLAND", "Гирлянда", "✨"),
        Triple("GRASS", "Трава", "🌱"),
        Triple("KELP", "Водоросли", "🌊"),
        Triple("TORCHES", "Факелы", "🔥"),
        Triple("NEON", "Неон", "⚡"),
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Layer strip + Add button
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            layers.forEachIndexed { idx, layer ->
                val sel = idx == selectedIdx
                val lbl = kinds.firstOrNull { it.first == layer.kind }?.second ?: layer.kind
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (sel) Color.White else EditorChipBg)
                        .clickable { selectedIdx = idx }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("${idx + 1}. $lbl", color = if (sel) Color.Black else Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    Icon(
                        Icons.Rounded.Close,
                        null,
                        tint = if (sel) Color.Black.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(13.dp).clickable {
                            val next = layers.toMutableList().apply { removeAt(idx) }
                            onChange(a.withDecorLayers(next))
                        },
                    )
                }
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .clickable {
                        val nextKind = kinds[layers.size % kinds.size].first
                        val next = layers + DecorLayer(kind = nextKind)
                        onChange(a.withDecorLayers(next))
                        selectedIdx = next.lastIndex
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(14.dp))
                Text("Добавить слой", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        val active = layers.getOrNull(selectedIdx)
        if (active == null) {
            VisualOptionCardsRow(kinds, "") { k ->
                onChange(a.withDecorLayers(listOf(DecorLayer(kind = k))))
                selectedIdx = 0
            }
        } else {
            VisualOptionCardsRow(kinds, active.kind) { k ->
                val next = layers.toMutableList().apply { this[selectedIdx] = active.copy(kind = k) }
                onChange(a.withDecorLayers(next))
            }
            CompactChipRow(listOf("TOP" to "Сверху", "BOTTOM" to "Снизу", "SIDES" to "По бокам", "ALL" to "Везде"), active.place) { p ->
                val next = layers.toMutableList().apply { this[selectedIdx] = active.copy(place = p) }
                onChange(a.withDecorLayers(next))
            }
            EditorSliderRow("Густота", "${(active.density * 100).roundToInt()}%", active.density, 0.15f..1f) { d ->
                val next = layers.toMutableList().apply { this[selectedIdx] = active.copy(density = d) }
                onChange(a.withDecorLayers(next))
            }
        }
    }
}

// 24. ЧАСТИЦЫ (1368s)
@Composable
private fun ParticlesPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Что летит", "Порывы"), tab, { tab = it })
        if (tab == 0) {
            VisualOptionCardsRow(
                listOf(
                    Triple("NONE", "Нет", "∅"),
                    Triple("SNOW", "Снег", "❄"),
                    Triple("LEAVES", "Листья", "🍂"),
                    Triple("RAINDROPS", "Капли", "💧"),
                    Triple("SPARKS", "Искры", "🔥"),
                    Triple("PETALS", "Лепестки", "🌸"),
                    Triple("STARS", "Звёзды", "✦"),
                ),
                a.particlesKind,
            ) { onChange(a.copy(particlesKind = it)) }
        } else {
            EditorSliderRow("Сила ветра", "${(a.particlesGustStrength * 100).roundToInt()}%", a.particlesGustStrength, 0f..1f) { onChange(a.copy(particlesGustStrength = it)) }
            EditorSliderRow("Как часто", "${(a.particlesGustFreq * 100).roundToInt()}%", a.particlesGustFreq, 0f..1f) { onChange(a.copy(particlesGustFreq = it)) }
            CompactChipRow(listOf("LEFT" to "← Слева", "RANDOM" to "⇄ Случайно", "RIGHT" to "→ Справа"), a.particlesDirection) {
                onChange(a.copy(particlesDirection = it))
            }
        }
    }
}

// 25. СВЕТ И ВОЗДУХ (1380s)
@Composable
private fun AirPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Тон", "Туман", "Лучи", "Небо"), tab, { tab = it })
        when (tab) {
            0 -> {
                EditorSliderRow("Сила тона", "${(a.toneStrength * 100).roundToInt()}%", a.toneStrength, 0f..1f) { onChange(a.copy(toneStrength = it)) }
                EditorSliderRow("Тёмные края (виньетка)", "${(a.vignetteStrength * 100).roundToInt()}%", a.vignetteStrength, 0f..1f) { onChange(a.copy(vignetteStrength = it)) }
                EditorSliderRow("Дымка", "${(a.hazeStrength * 100).roundToInt()}%", a.hazeStrength, 0f..1f) { onChange(a.copy(hazeStrength = it)) }
            }
            1 -> EditorSliderRow("Плотность тумана", "${(a.fogStrength * 100).roundToInt()}%", a.fogStrength, 0f..1f) { onChange(a.copy(fogStrength = it)) }
            2 -> EditorSliderRow("Яркость лучей", "${(a.raysStrength * 100).roundToInt()}%", a.raysStrength, 0f..1f) { onChange(a.copy(raysStrength = it)) }
            else -> VisualOptionCardsRow(
                listOf(Triple("NONE", "Нет", "∅"), Triple("AURORA", "Сияние", "🌌"), Triple("STARS", "Звёзды", "✨"), Triple("STORM", "Гроза", "⛈"), Triple("WATER", "Вода", "🌊")),
                a.skyEffect,
            ) { onChange(a.copy(skyEffect = it)) }
        }
    }
}

// 26. ГОРИЗОНТ (1392s–1404s)
@Composable
private fun HorizonPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Силуэты стоят внизу страницы за контентом. В плеере их нет", color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp)
        VisualOptionCardsRow(
            listOf(
                Triple("NONE", "Без горизонта", "∅"),
                Triple("CITY", "Город", "🏙"),
                Triple("PINE_FOREST", "Ельник", "🌲"),
                Triple("MOUNTAINS", "Горы", "🏔"),
                Triple("REEF", "Риф", "🪸"),
            ),
            a.horizonKind,
        ) { onChange(a.copy(horizonKind = it)) }
        if (a.horizonKind != "NONE") {
            EditorSliderRow("Марево", "${(a.horizonShimmer * 100).roundToInt()}%", a.horizonShimmer, 0f..1f) { onChange(a.copy(horizonShimmer = it)) }
            CompactChipRow(listOf("SOFT" to "Мягкая кромка", "SHARP" to "Чёткая", "GLOW" to "Свечение"), a.horizonEdge) { onChange(a.copy(horizonEdge = it)) }
            SwatchStrip(AppearanceStore.BgSwatches.take(9), a.horizonColorArgb) { onChange(a.copy(horizonColorArgb = it)) }
        }
    }
}

// 27. ПЕРЕХОДЫ (1416s–1428s)
@Composable
private fun TransitionsPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        VisualOptionCardsRow(
            listOf(
                Triple("DEFAULT", "Как обычно", "→"),
                Triple("FADE", "Растворение", "◐"),
                Triple("SLIDE", "Сдвиг", "⇄"),
                Triple("ZOOM", "Приближение", "⊕"),
                Triple("PIXELS", "Пиксели", "⊞"),
                Triple("CURTAIN", "Шторка", "⬓"),
            ),
            a.screenTransition,
        ) { onChange(a.copy(screenTransition = it)) }
        EditorSliderRow("Скорость перехода", "${"%.1f".format(a.screenTransitionSpeed)}×", a.screenTransitionSpeed, 0.5f..1.8f) {
            onChange(a.copy(screenTransitionSpeed = it))
        }
    }
}

// 28. ШАПКИ ПЛЕЙЛИСТОВ (1440s)
@Composable
private fun HeadersPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit, onPickImage: (String) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Рамка", "Фон", "Украшения"), tab, { tab = it })
        when (tab) {
            0 -> {
                CompactChipRow(listOf("NONE" to "Нет", "CELL" to "Ячейка", "DOUBLE" to "Двойная", "NEON" to "Неон"), a.playlistHeaderFrame) {
                    onChange(a.copy(playlistHeaderFrame = it))
                }
                if (a.playlistHeaderFrame != "NONE") {
                    EditorSliderRow("Толщина", "${a.playlistHeaderFrameWidth} dp", a.playlistHeaderFrameWidth.toFloat(), 1f..6f) {
                        onChange(a.copy(playlistHeaderFrameWidth = it.roundToInt()))
                    }
                }
            }
            1 -> CompactChipRow(listOf("DEFAULT" to "Обычный", "PATTERN" to "С узором", "CUSTOM" to "Своё фото"), a.playlistHeaderBg) {
                onChange(a.copy(playlistHeaderBg = it))
                if (it == "CUSTOM") onPickImage("header_bg")
            }
            else -> VisualOptionCardsRow(
                listOf(
                    Triple("NONE", "Нет", "∅"),
                    Triple("GRASS_TOP", "Трава верх", "🌱"),
                    Triple("GRASS_SIDE", "Трава бок", "🌿"),
                    Triple("SNOW_CAPS", "Снег", "❄"),
                    Triple("VINES", "Лианы", "🍃"),
                    Triple("GARLAND", "Гирлянда", "✨"),
                ),
                a.playlistHeaderDecor,
            ) { onChange(a.copy(playlistHeaderDecor = it)) }
        }
    }
}

// 29. ГДЕ РАБОТАЕТ (1452s)
@Composable
private fun ScopePanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Частицы и украшения только тут. Свет, текстуры и формы работают везде", color = Color.White.copy(alpha = 0.58f), fontSize = 11.sp)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                Triple("Главная", a.scopeHome) { v: Boolean -> a.copy(scopeHome = v) },
                Triple("Медиатека", a.scopeLibrary) { v: Boolean -> a.copy(scopeLibrary = v) },
                Triple("Поиск", a.scopeSearch) { v: Boolean -> a.copy(scopeSearch = v) },
                Triple("Профиль", a.scopeProfile) { v: Boolean -> a.copy(scopeProfile = v) },
                Triple("Плейлист", a.scopePlaylist) { v: Boolean -> a.copy(scopePlaylist = v) },
                Triple("Плеер", a.scopePlayer) { v: Boolean -> a.copy(scopePlayer = v) },
            ).forEach { (label, on, fn) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (on) Color.White else EditorChipBg)
                        .clickable { onChange(fn(!on)) }
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                ) {
                    Text(label, color = if (on) Color.Black else Color.White, fontSize = 12.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

// 30. ТЕМЫ (1464s–1476s — Мои темы + Готовые атмосферы)
@Composable
private fun ThemesPanel(
    userThemes: List<SavedAppearanceTheme>,
    onApplyTheme: (SavedAppearanceTheme) -> Unit,
    onRequestSaveTheme: () -> Unit,
    onDeleteUserTheme: (String) -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Готовые атмосферы", "Мои темы (${userThemes.size})"), tab, { tab = it })
        if (tab == 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item(key = "save_new") {
                    Column(
                        modifier = Modifier
                            .width(116.dp)
                            .height(82.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .clickable { onRequestSaveTheme() }
                            .padding(10.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.Bookmark, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.height(4.dp))
                        Text("Сохранить", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                items(userThemes, key = { it.id }) { t ->
                    ThemeCard(t, onClick = { onApplyTheme(t) }, onDelete = { onDeleteUserTheme(t.id) })
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AppearanceStore.BuiltInThemes, key = { it.id }) { t ->
                    ThemeCard(t, onClick = { onApplyTheme(t) }, onDelete = null)
                }
            }
        }
    }
}

@Composable
private fun ThemeCard(
    theme: SavedAppearanceTheme,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val bg = AppearanceStore.resolvedBg(theme.appearance, theme.appearance.themeMode != "LIGHT")
    val acc = AppearanceStore.resolvedAccent(theme.appearance, theme.appearance.themeMode != "LIGHT")
    Column(
        modifier = Modifier
            .width(138.dp)
            .height(82.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(bg, acc.copy(alpha = 0.32f))))
            .border(1.dp, acc.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(bg).border(0.6.dp, Color.White.copy(alpha = 0.4f), CircleShape))
                Box(Modifier.size(10.dp).clip(CircleShape).background(acc))
            }
            if (onDelete != null) {
                Icon(
                    Icons.Rounded.Delete,
                    null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(14.dp).clickable { onDelete() },
                )
            }
        }
        Column {
            Text(theme.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (theme.subtitle.isNotBlank()) {
                Text(theme.subtitle, color = Color.White.copy(alpha = 0.68f), fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
