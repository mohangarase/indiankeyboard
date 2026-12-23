import 'package:flutter/foundation.dart';
import '../services/platform_bridge.dart';

class AppLocaleController extends ChangeNotifier {
  AppLocaleController._();
  static final AppLocaleController instance = AppLocaleController._();

  String _langCode = 'en';
  bool _hasChosenLanguage = false;
  bool _loaded = false;

  String get langCode => _langCode;
  bool get isHindi => _langCode == 'hi';
  bool get hasChosenLanguage => _hasChosenLanguage;

  Future<void> loadSavedLocale() async {
    if (_loaded) return;
    final settings = await PlatformBridge.getSettings();
    final saved = settings.appLanguage == 'hi' ? 'hi' : 'en';
    _langCode = saved;
    _hasChosenLanguage = settings.appLanguageChosen;
    _loaded = true;
    notifyListeners();
  }

  Future<void> setLanguage(String code, {bool markChosen = true}) async {
    final normalized = code == 'hi' ? 'hi' : 'en';
    _langCode = normalized;
    if (markChosen) {
      _hasChosenLanguage = true;
    }
    _loaded = true;
    notifyListeners();
    await PlatformBridge.updateSettings({
      'appLanguage': normalized,
      if (markChosen) 'appLanguageChosen': true,
    });
  }

  void setLanguageForTest(String code, {bool hasChosenLanguage = false}) {
    _langCode = code == 'hi' ? 'hi' : 'en';
    _hasChosenLanguage = hasChosenLanguage;
    _loaded = true;
    notifyListeners();
  }
}

class AppL10n {
  static bool get _hi => AppLocaleController.instance.isHindi;

  static String t(String en, String hi) => _hi ? hi : en;

  // Brand & Intro
  static String get appTitle => 'Smart Keyboard';
  static String get splashSubtitle => t(
        'Fast Typing • Neon Wave • Handwriting • Themes',
        'तेज़ टाइपिंग • नियॉन वेव • हैंडराइटिंग • थीम',
      );
  static String get chooseLanguageTitle => t(
        'Choose Language / भाषा चुनें',
        'अपनी भाषा चुनें / Choose Language',
      );
  static String get chooseLanguageSubtitle => t(
        'Select your preferred app language (English is default)',
        'अपनी पसंदीदा ऐप भाषा चुनें (अंग्रेज़ी डिफ़ॉल्ट है)',
      );
  static String get englishTitle => 'English';
  static String get englishSubtitle => t('Default • Full app in English', 'डिफ़ॉल्ट • पूरा ऐप अंग्रेज़ी में');
  static String get hindiTitle => 'हिन्दी (Hindi)';
  static String get hindiSubtitle => t('Devanagari • Full app in Hindi', 'देवनागरी • पूरा ऐप हिन्दी में');
  static String get continueBtn => t('Continue to Smart Keyboard', 'आगे बढ़ें');

  // Home Screen
  static String get welcomeTitle => t('Welcome to Smart Keyboard', 'स्मार्ट कीबोर्ड में आपका स्वागत है');
  static String get heroSubtitle => t(
        'Handwriting • Trending GIFs & Memes • Emoji Combos • Custom Studio',
        'हैंडराइटिंग • ट्रेंडिंग GIF व मीम • इमोजी कॉम्बो • कस्टम स्टूडियो',
      );
  static String get tooltipThemes => t('Themes & Layout', 'थीम और लेआउट');
  static String get tooltipSounds => t('Sounds & Haptics', 'साउंड और हैप्टिक्स');
  static String get tooltipPrivacy => t('Privacy Controls', 'प्राइवेसी कंट्रोल');
  static String get tooltipAppLanguage => t('App Language', 'ऐप भाषा');
  static String get step1Title => t('Step 1: Enable Keyboard', 'चरण 1: कीबोर्ड सक्षम करें');
  static String get step1Desc => t(
        'Enable Smart Keyboard in your Android input method settings.',
        'एंड्रॉयड इनपुट सेटिंग्स में स्मार्ट कीबोर्ड को सक्षम करें।',
      );
  static String get step2Title => t('Step 2: Select Keyboard', 'चरण 2: कीबोर्ड चुनें');
  static String get step2Desc => t(
        'Switch your active keyboard to Smart Keyboard.',
        'अपना सक्रिय कीबोर्ड बदलकर स्मार्ट कीबोर्ड चुनें।',
      );
  static String get exploreTitle => t('Explore Features & Studios', 'फीचर्स और स्टूडियो देखें');
  static String get themesTileTitle => t('Themes & Layout', 'थीम और लेआउट');
  static String get themesTileSub => t(
        'Gradients, Neon Wave, Bg Image & Keys',
        'ग्रेडिएंट्स, नियॉन वेव, बैकग्राउंड फोटो और कीज़',
      );
  static String get soundsTileTitle => t('Sounds & Haptics', 'साउंड और हैप्टिक्स');
  static String get soundsTileSub => t('Mechanical, Water, Vibration', 'मैकेनिकल, वॉटर, वाइब्रेशन');

  // Themes & Layout Screen
  static String get themesStudioTitle => t('Themes & Layout Studio', 'थीम और लेआउट स्टूडियो');
  static String get tabPresets => t('Presets', 'प्रीसेट');
  static String get tabNeonWave => t('Neon Wave', 'नियॉन वेव');
  static String get tabCustomStudio => t('Custom Studio', 'कस्टम स्टूडियो');
  static String get tapKeys => t('Tap keys', 'की दबाएं');
  static String get apply => t('Apply', 'लागू करें');
  static String get activeCheck => t('Active ✓', 'सक्रिय ✓');
  static String get editNeonWaveTooltip => t('Edit Neon Wave', 'नियॉन वेव संपादित करें');
  static String themeApplied(String name) =>
      _hi ? '$name थीम लागू की गई!' : '$name theme applied!';
  static String get neonResetMsg => t(
        'Neon Wave style & colors reset to default!',
        'नियॉन वेव स्टाइल और रंग डिफ़ॉल्ट पर रीसेट हो गए!',
      );
  static String get customResetMsg => t(
        'Custom Studio reset to default (Neon Wave preserved)!',
        'कस्टम स्टूडियो डिफ़ॉल्ट पर रीसेट हुआ (नियॉन वेव सुरक्षित)!',
      );
  static String get croppedAppliedMsg => t(
        'Cropped keyboard background applied!',
        'क्रॉप किया गया कीबोर्ड बैकग्राउंड लागू हो गया!',
      );
  static String get enableNeonWave => t('Enable Neon Wave Effect', 'नियॉन वेव इफ़ेक्ट चालू करें');
  static String get enableNeonWaveSub => t(
        'Independent Neon Wave preset effect (does not change Custom Studio)',
        'स्वतंत्र नियॉन वेव प्रीसेट इफ़ेक्ट (कस्टम स्टूडियो नहीं बदलेगा)',
      );
  static String get resetDefault => t('Reset Default', 'डिफ़ॉल्ट रीसेट');
  static String get selectWaveType => t('Select Wave Type', 'वेव प्रकार चुनें');
  static String get prismRgbHint => t(
        'Prism RGB uses a full multi-color spectrum wave automatically.',
        'प्रिज़्म RGB स्वचालित रूप से मल्टी-कलर स्पेक्ट्रम वेव दिखाता है।',
      );
  static String get wavePeakColor => t('Wave Peak Color', 'वेव पीक रंग');
  static String get waveMidColor => t('Wave Mid Color', 'वेव मिड रंग');
  static String get waveTrailColor => t('Wave Trail Color', 'वेव ट्रेल रंग');
  static String waveSpeedLabel(int ms) =>
      _hi ? 'वेव स्पीड / अवधि ($ms ms)' : 'Wave Speed / Duration ($ms ms)';
  static String waveReachLabel(int dp) =>
      _hi ? 'वेव पहुँच ($dp dp)' : 'Wave Reach ($dp dp)';
  static String keyOpacityLabel(int pct) =>
      _hi ? 'वेव के ऊपर की पारदर्शिता ($pct%)' : 'Key Opacity over Wave ($pct%)';

  static String waveStyleLabel(String id) {
    switch (id) {
      case 'ring':
        return t('Neon Ring', 'नियॉन रिंग');
      case 'horizontal':
        return t('Laser Sweep', 'लेज़र स्वीप');
      case 'cross':
        return t('Cross Burst', 'क्रॉस बर्स्ट');
      case 'rainbow':
        return t('Prism RGB', 'प्रिज़्म RGB');
      default:
        return t('Radial Glow', 'रेडियल ग्लो');
    }
  }

  static String waveStyleSub(String id) {
    switch (id) {
      case 'ring':
        return t('Sharp shockwave pulse', 'तीखी रिंग शॉकवेव');
      case 'horizontal':
        return t('Row-wide light beam', 'पूरी पंक्ति में लाइट बीम');
      case 'cross':
        return t('4-way cyber beams', 'चारों दिशाओं में बीम');
      case 'rainbow':
        return t('Full spectrum wave', 'इंद्रधनुषी स्पेक्ट्रम वेव');
      default:
        return t('Soft expanding aura', 'सॉफ्ट फैलता नियॉन ग्लो');
    }
  }

  static String presetName(String id, String fallback) {
    switch (id) {
      case 'default_standard':
        return t('Default Standard', 'डिफ़ॉल्ट स्टैंडर्ड');
      case 'neon_wave':
        return t('Neon Light Wave', 'नियॉन लाइट वेव');
      case 'pastel_dream':
        return t('Pastel Dream', 'पेस्टल ड्रीम');
      case 'neon_cyan':
        return t('Neon Cyan', 'नियॉन सियान');
      case 'neon_green':
        return t('Neon Green', 'नियॉन ग्रीन');
      case 'cyberpunk':
        return t('Cyberpunk', 'साइबरपंक');
      case 'blood_red':
        return t('Blood Red', 'ब्लड रेड');
      case 'minimal_light':
        return t('Minimal Light', 'मिनिमल लाइट');
      case 'midnight_oled':
        return t('Midnight OLED', 'मिडनाइट OLED');
      case 'sunset_gradient':
        return t('Sunset Glow', 'सनसेट ग्लो');
      case 'ocean_wave':
        return t('Ocean Wave', 'ओशन वेव');
      case 'aurora':
        return t('Aurora', 'अरोरा');
      case 'rose_gold':
        return t('Rose Gold', 'रोज़ गोल्ड');
      default:
        return fallback;
    }
  }

  static String get useCustomTheme => t('Use Custom Theme', 'कस्टम थीम उपयोग करें');
  static String get useCustomThemeSub => t(
        'Override preset with custom colors, gradients, image & custom wave',
        'प्रीसेट को कस्टम रंग, ग्रेडिएंट, फोटो और कस्टम वेव से बदलें',
      );
  static String get resetCustomStudio => t('Reset Custom Studio to Default', 'कस्टम स्टूडियो डिफ़ॉल्ट करें');
  static String get customWaveTitle => t('Custom Theme Wave Effect', 'कस्टम थीम वेव इफ़ेक्ट');
  static String get customWaveSub => t(
        'Separate wave only for Custom Studio & photo backgrounds',
        'सिर्फ कस्टम स्टूडियो और फोटो बैकग्राउंड के लिए अलग वेव',
      );
  static String get gradientBg => t('Gradient Background', 'ग्रेडिएंट बैकग्राउंड');
  static String get bgColor => t('Background Color', 'बैकग्राउंड रंग');
  static String get gradientEndColor => t('Gradient End Color', 'ग्रेडिएंट अंतिम रंग');
  static String get keyFillColor => t('Key Fill Color', 'की फिल रंग');
  static String get keyTextColor => t('Key Text Color', 'की टेक्स्ट रंग');
  static String get keyBorderColor => t('Key Border Color', 'की बॉर्डर रंग');
  static String get glowAccentColor => t('Glow / Accent Color', 'ग्लो / एक्सेंट रंग');
  static String get customBgImage => t('Custom Background Image', 'कस्टम बैकग्राउंड फोटो');
  static String get customBgImageEmpty => t(
        'Select & crop photo to fit keyboard',
        'कीबोर्ड के अनुसार फोटो चुनें और क्रॉप करें',
      );
  static String get customBgImageActive => t('Cropped image active', 'क्रॉप फोटो सक्रिय है');
  static String get selectAndCrop => t('Select & Crop', 'चुनें और क्रॉप');
  static String get change => t('Change', 'बदलें');
  static String get recrop => t('Re-crop', 'फिर क्रॉप करें');
  static String get remove => t('Remove', 'हटाएं');
  static String get bgDimOverlay => t('Background Dim Overlay', 'बैकग्राउंड डिम ओवरले');
  static String kbHeightLabel(int dp) => _hi ? 'कीबोर्ड ऊँचाई ($dp dp)' : 'Keyboard Height ($dp dp)';
  static String cornerRadiusLabel(int dp) => _hi ? 'की कॉर्नर गोलाई ($dp dp)' : 'Key Corner Radius ($dp dp)';
  static String borderWidthLabel(String dp) => _hi ? 'की बॉर्डर मोटाई ($dp dp)' : 'Key Border Width ($dp dp)';
  static String keySpacingLabel(String dp) => _hi ? 'की के बीच दूरी ($dp dp)' : 'Key Spacing ($dp dp)';
  static String keyLabelSizeLabel(int sp) => _hi ? 'की अक्षर आकार ($sp sp)' : 'Key Label Size ($sp sp)';
  static String get fontStyle => t('Font Style', 'फ़ॉन्ट स्टाइल');
  static String get fontSans => t('Clean Sans', 'क्लीन सैन्स');
  static String get fontSerif => t('Classic Serif', 'क्लासिक सेरिफ़');
  static String get fontMono => t('Monospace', 'मोनोस्पेस');
  static String get fontBold => t('Bold Rounded', 'बोल्ड राउंडेड');

  // Sounds & Haptics Screen
  static String get soundsTitle => t('Keypress Sound & Haptics', 'कीप्रेस साउंड और हैप्टिक्स');
  static String get enableSound => t('Enable Keypress Sounds', 'कीप्रेस साउंड चालू करें');
  static String get enableSoundSub => t('Play audio feedback when typing', 'टाइपिंग के समय आवाज़ चलाएं');
  static String get volume => t('Volume', 'वॉल्यूम');
  static String get enableHaptic => t('Enable Haptic Feedback', 'हैप्टिक वाइब्रेशन चालू करें');
  static String get enableHapticSub => t('Vibrate on key presses', 'की दबाने पर वाइब्रेट करें');
  static String get light => t('Light', 'हल्का');
  static String get medium => t('Medium', 'मध्यम');
  static String get strong => t('Strong', 'तेज़');
  static String get soundUpdated => t('Keypress sound updated!', 'कीप्रेस साउंड अपडेट हो गया!');

  static String soundName(String id) {
    switch (id) {
      case 'default':
        return t('Default Click', 'डिफ़ॉल्ट क्लिक');
      case 'mechanical':
        return t('Mechanical', 'मैकेनिकल');
      case 'typewriter':
        return t('Typewriter', 'टाइपराइटर');
      case 'water_drop':
        return t('Water Drop', 'पानी की बूंद');
      case 'wood':
        return t('Wood Tap', 'वुड टैप');
      case 'none':
        return t('None (Mute)', 'म्यूट (बंद)');
      default:
        return id;
    }
  }

  // Privacy Screen
  static String get privacyTitle => t('Privacy & Security', 'प्राइवेसी और सुरक्षा');
  static String get privacyShieldTitle =>
      t('Password & Payment Shield Always Active', 'पासवर्ड और पेमेंट शील्ड हमेशा सक्रिय है');
  static String get privacyShieldSub => t(
        'Passwords, PINs, OTPs, credit card numbers, and fields marked no-personalized-learning are automatically blocked from AI services, clipboard history, and word learning.',
        'पासवर्ड, पिन, ओटीपी, कार्ड नंबर और संवेदनशील फ़ील्ड अपने-आप क्लिपबोर्ड हिस्ट्री और शब्द सीखने से ब्लॉक रहते हैं।',
      );
  static String get incognitoMode => t('Incognito Mode', 'इनकॉग्निटो मोड');
  static String get incognitoModeSub => t(
        'Pause learning, recent history, clipboard capture, and cloud AI',
        'शब्द सीखना, हाल की हिस्ट्री और क्लिपबोर्ड सेव करना रोकें',
      );
  static String get allowCloudAi => t('Allow Cloud AI Requests', 'क्लाउड AI अनुरोध की अनुमति दें');
  static String get allowCloudAiSub => t(
        'When disabled, AI features always stay 100% offline on-device',
        'बंद होने पर सभी सुविधाएँ 100% ऑफ़लाइन डिवाइस पर रहती हैं',
      );
  static String get clipboardCapture => t('Clipboard History Capture', 'क्लिपबोर्ड हिस्ट्री सेव करें');
  static String get clipboardCaptureSub => t(
        'Save non-sensitive copied text for quick paste',
        'तुरंत पेस्ट करने के लिए कॉपी किया टेक्स्ट सेव करें',
      );
  static String get personalizedLearning => t('Personalized Typing Learning', 'व्यक्तिगत टाइपिंग लर्निंग');
  static String get personalizedLearningSub => t(
        'Rank your frequently typed words higher locally',
        'आपके अक्सर लिखे शब्दों को डिवाइस पर प्राथमिकता दें',
      );
  static String get clearHistoryBtn => t(
        'Clear Clipboard, History & GIF Cache',
        'क्लिपबोर्ड, हिस्ट्री और GIF कैश साफ़ करें',
      );
  static String get clearDialogTitle => t('Clear All Keyboard History?', 'सारी कीबोर्ड हिस्ट्री साफ़ करें?');
  static String get clearDialogBody => t(
        'This removes clipboard history, recent emojis, recent GIFs, learned word frequencies, and cached GIF files.',
        'इससे क्लिपबोर्ड हिस्ट्री, हाल के इमोजी, GIFs, सीखे गए शब्द और कैश फ़ाइलें हट जाएँगी।',
      );
  static String get cancel => t('Cancel', 'रद्द करें');
  static String get clearAll => t('Clear All', 'सब साफ़ करें');
  static String get historyClearedMsg => t(
        'All local keyboard history & media cache cleared!',
        'सभी लोकल कीबोर्ड हिस्ट्री और मीडिया कैश साफ़ हो गए!',
      );

  // Image Crop Screen
  static String get cropTitle => t('Crop for Keyboard', 'कीबोर्ड के लिए क्रॉप करें');
  static String get reset => t('Reset', 'रीसेट');
  static String get done => t('Done', 'हो गया');
  static String get cropGuide => t(
        'Pinch to zoom and drag to fit your photo inside the keyboard area.',
        'कीबोर्ड के आकार में फिट करने के लिए फोटो को ज़ूम और ड्रैग करें।',
      );
  static String cropFailed(Object e) =>
      _hi ? 'फोटो क्रॉप करने में त्रुटि: $e' : 'Failed to crop image: $e';

  // Common Buttons
  static String get save => t('Save', 'सहेजें');
  static String get add => t('Add', 'जोड़ें');
  static String get copied => t('Copied!', 'कॉपी हो गया!');

  // Emoji Hub Screen
  static String get emojiStudioTitle => t('Emoji & Combos Studio', 'इमोजी और कॉम्बो स्टूडियो');
  static String get searchEmojiHint => t(
        'Search emojis by keyword (love, fire, birthday...)',
        'शब्द से इमोजी खोजें (प्यार, आग, जन्मदिन...)',
      );
  static String get searchResults => t('Search Results', 'खोज परिणाम');
  static String get createCustomCombo => t('Create Custom Emoji Combination', 'कस्टम इमोजी कॉम्बो बनाएं');
  static String get customComboHint => t('e.g. ☕💻🔥', 'जैसे ☕💻🔥');
  static String get customCombos => t('Custom Combinations', 'कस्टम कॉम्बो');
  static String get curatedCombos => t('Curated Combinations', 'लोकप्रिय कॉम्बो');
  static String get trendingEmojis =>
      t('Trending Emojis (long-press to favorite)', 'ट्रेंडिंग इमोजी (पसंदीदा बनाने के लिए दबाए रखें)');
  static String get favoriteEmojis => t('Favorite Emojis', 'पसंदीदा इमोजी');
  static String get recentlyUsed => t('Recently Used', 'हाल ही में उपयोग किए गए');
  static String get noCustomCombosYet => t('No custom combinations yet.', 'अभी कोई कस्टम कॉम्बो नहीं है।');
  static String copiedText(String txt) => _hi ? '"$txt" कॉपी हो गया!' : 'Copied "$txt"';

  // Fun Replies Screen
  static String get funRepliesTitle => t('Fun, Savage & Wishes', 'मज़ेदार, शायरी और शुभकामनाएँ');
  static String get searchRepliesHint => t(
        'Search savage, birthday, flirty, captions, slang...',
        'शायरी, जन्मदिन, कैप्शन, मज़ेदार संदेश खोजें...',
      );
  static String get noRepliesFound => t('No matching replies found.', 'कोई मिलता-जुलता उत्तर नहीं मिला।');
  static String get funReplyCopiedMsg => t(
        'Copied! Also available directly in the keyboard 💬 tab.',
        'कॉपी हो गया! यह सीधे कीबोर्ड के 💬 टैब में भी उपलब्ध है।',
      );

  // GIF Hub Screen
  static String get gifHubTitle => t('GIFs, Memes & Stickers', 'GIF, मीम और स्टिकर');
  static String get gifApiTooltip => t('Configure GIPHY/Tenor API Key', 'GIPHY/Tenor API कुंजी सेट करें');
  static String get gifApiDialogTitle => t('GIF Search API Keys', 'GIF खोज API कुंजी');
  static String get gifApiDialogBody => t(
        'Optional: add a GIPHY or Tenor API key to unlock live search across millions of GIFs in the keyboard & app.',
        'वैकल्पिक: कीबोर्ड और ऐप में लाखों लाइव GIF खोजने के लिए GIPHY या Tenor API कुंजी जोड़ें।',
      );
  static String get giphyApiKeyLabel => t('GIPHY API Key', 'GIPHY API कुंजी');
  static String get tenorApiKeyLabel => t('Tenor API Key', 'Tenor API कुंजी');
  static String get searchGifHint => t(
        'Search funny, savage, reaction, birthday GIFs...',
        'मज़ेदार, रिएक्शन, जन्मदिन GIF खोजें...',
      );
  static String get emptyFavGifs =>
      t('Tap the heart on any GIF to save it to Favorites.', 'पसंदीदा में जोड़ने के लिए किसी भी GIF के दिल पर टैप करें।');
  static String get noGifsFound =>
      t('No GIFs found. Try another keyword or category.', 'कोई GIF नहीं मिला। दूसरा शब्द या श्रेणी आज़माएं।');
  static String get gifCopiedMsg => t(
        'GIF link copied! Or send directly from keyboard GIF tab.',
        'GIF लिंक कॉपी हो गया! या सीधे कीबोर्ड के GIF टैब से भेजें।',
      );
  static String gifCategoryName(String cat) {
    switch (cat) {
      case 'Trending':
        return t('Trending', 'ट्रेंडिंग');
      case 'Most Used':
        return t('Most Used', 'सर्वाधिक प्रयुक्त');
      case 'Recent':
        return t('Recent', 'हाल ही के');
      case 'Favorites':
        return t('Favorites', 'पसंदीदा');
      case 'For You':
        return t('For You', 'आपके लिए');
      case 'Stickers':
        return t('Stickers', 'स्टिकर');
      case 'Reactions':
        return t('Reactions', 'रिएक्शन');
      case 'Funny':
        return t('Funny', 'मज़ेदार');
      case 'Savage':
        return t('Savage', 'सैवेज');
      case 'Love':
        return t('Love', 'प्यार');
      case 'Birthday':
        return t('Birthday', 'जन्मदिन');
      default:
        return cat;
    }
  }

  // Productivity Screen
  static String get productivityTitle => t('Smart Typing & Productivity', 'स्मार्ट टाइपिंग और उत्पादकता');
  static String get tabTypingLangs => t('Typing & Languages', 'टाइपिंग और भाषाएँ');
  static String get tabClipboard => t('Clipboard', 'क्लिपबोर्ड');
  static String get tabTemplates => t('Templates', 'टेम्पलेट');
  static String get tabShortcutsDict => t('Shortcuts & Dict', 'शॉर्टकट और शब्दकोश');
  static String get smartTypingHeader => t('Smart Typing', 'स्मार्ट टाइपिंग');
  static String get nextWordPred => t('Next-Word Prediction', 'अगले शब्द का अनुमान');
  static String get nextWordPredSub => t('Suggest likely next words while typing', 'टाइप करते समय संभावित अगले शब्द सुझाएं');
  static String get autoCorrection => t('Auto-Correction', 'ऑटो-करेक्शन');
  static String get autoCorrectionSub => t('Automatically fix common typos on space', 'स्पेस दबाने पर आम वर्तनी की गलतियाँ ठीक करें');
  static String get autoCap => t('Auto-Capitalization', 'ऑटो-कैपिटलाइज़ेशन');
  static String get autoCapSub => t('Capitalize first word of sentences', 'वाक्य के पहले अक्षर को बड़ा करें');
  static String get swipeTyping => t('Swipe / Glide Typing', 'स्वाइप / ग्लाइड टाइपिंग');
  static String get swipeTypingSub => t('Slide across keys to type words', 'शब्द टाइप करने के लिए कीज़ पर उंगली स्लाइड करें');
  static String get emojiPred => t('Emoji Prediction', 'इमोजी सुझाव');
  static String get emojiPredSub => t('Show matching emojis in suggestion bar', 'सुझाव बार में मिलते-जुलते इमोजी दिखाएं');
  static String get alwaysShowNumberRow => t('Always Show Number Row', 'हमेशा नंबर पंक्ति दिखाएं');
  static String get activeEnabledLangs => t('Active & Enabled Languages', 'सक्रिय और सक्षम भाषाएँ');
  static String get autoDetectLang => t('Automatic Language Detection', 'स्वचालित भाषा पहचान');
  static String get autoDetectLangSub => t(
        'Detect English, Hindi & Hinglish while typing',
        'टाइप करते समय अंग्रेज़ी, हिन्दी और हिंग्लिश पहचानें',
      );
  static String get primaryKbLang => t('Primary Keyboard Language', 'मुख्य कीबोर्ड भाषा');
  static String kbLangLabel(String key) {
    switch (key) {
      case 'en_IN':
        return t('English', 'अंग्रेज़ी (English)');
      case 'hinglish':
        return t('Hinglish (Roman → हिन्दी)', 'हिंग्लिश (रोमन → हिन्दी)');
      case 'hi_IN':
        return t('Hindi (हिन्दी Keyboard)', 'हिन्दी (हिन्दी कीबोर्ड)');
      default:
        return key;
    }
  }
  static String get emptyClipboardMsg => t(
        'No clipboard history yet.\nCopy text anywhere and it will appear here (passwords & payment details are never stored).',
        'अभी कोई क्लिपबोर्ड हिस्ट्री नहीं है।\nकहीं भी टेक्स्ट कॉपी करें और वह यहाँ दिखेगा (पासवर्ड व पेमेंट विवरण कभी सेव नहीं होते)।',
      );
  static String savedItemsCount(int count) =>
      _hi ? '$count सहेजे गए आइटम' : '$count saved items';
  static String get clearUnpinned => t('Clear Unpinned', 'अनपिन साफ़ करें');
  static String get addTemplate => t('Add Template', 'टेम्पलेट जोड़ें');
  static String get templateCopied => t('Template copied!', 'टेम्पलेट कॉपी हो गया!');
  static String get newTextTemplate => t('New Text Template', 'नया टेक्स्ट टेम्पलेट');
  static String get templateTitleLabel => t('Title', 'शीर्षक');
  static String get templateCatLabel => t('Category (Work, Email, Personal)', 'श्रेणी (कार्य, ईमेल, व्यक्तिगत)');
  static String get templateContentLabel => t('Message Content', 'संदेश सामग्री');
  static String get textShortcutsTitle => t('Text Shortcuts (type + space)', 'टेक्स्ट शॉर्टकट (टाइप + स्पेस)');
  static String get dynamicTriggersHint => t(
        'Built-in dynamic triggers: /date, /time, /dt',
        'अंतर्निहित डायनामिक ट्रिगर: /date, /time, /dt',
      );
  static String get newQuickShortcut => t('New Quick Shortcut', 'नया त्वरित शॉर्टकट');
  static String get triggerHint => t('Trigger (e.g. /addr)', 'ट्रिगर (जैसे /addr)');
  static String get expandedTextLabel => t('Expanded Text', 'विस्तारित टेक्स्ट');
  static String get customDictionary => t('Custom Dictionary', 'कस्टम शब्दकोश');
  static String get addWord => t('Add Word', 'शब्द जोड़ें');
  static String get addToCustomDict => t('Add to Custom Dictionary', 'कस्टम शब्दकोश में जोड़ें');
  static String get wordOrName => t('Word or Name', 'शब्द या नाम');
  static String get noCustomWordsYet => t('No custom words added yet.', 'अभी तक कोई कस्टम शब्द नहीं जोड़ा गया है।');
}
