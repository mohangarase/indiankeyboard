import 'package:flutter/material.dart';
import '../l10n/app_localizations.dart';
import '../models/keyboard_settings.dart';
import '../services/platform_bridge.dart';

class ProductivityScreen extends StatefulWidget {
  final int initialTab;
  const ProductivityScreen({super.key, this.initialTab = 0});

  @override
  State<ProductivityScreen> createState() => _ProductivityScreenState();
}

class _ProductivityScreenState extends State<ProductivityScreen> with SingleTickerProviderStateMixin {
  late TabController _tabController;
  KeyboardSettings _settings = const KeyboardSettings();
  List<ClipboardEntry> _clips = [];
  List<TemplateEntry> _templates = [];
  Map<String, String> _shortcuts = {};
  List<String> _dictionary = [];
  bool _loading = true;

  static const _languageLabels = <String, String>{
    'en_IN': 'English',
    'hinglish': 'Hinglish (Roman → हिन्दी)',
    'hi_IN': 'Hindi (हिन्दी Keyboard)',
  };

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 4, vsync: this, initialIndex: widget.initialTab);
    _loadAll();
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }

  Future<void> _loadAll() async {
    final s = await PlatformBridge.getSettings();
    final clips = await PlatformBridge.getClipboardHistory();
    final tpls = await PlatformBridge.getTemplates();
    final shortcuts = await PlatformBridge.getShortcuts();
    final dict = await PlatformBridge.getCustomDictionary();
    if (!mounted) return;
    setState(() {
      _settings = s;
      _clips = clips;
      _templates = tpls;
      _shortcuts = shortcuts;
      _dictionary = dict;
      _loading = false;
    });
  }

  Future<void> _updateSetting(KeyboardSettings updated) async {
    setState(() => _settings = updated);
    await PlatformBridge.updateSettings(updated.toMap());
  }

  void _showAddTemplateDialog() {
    final titleCtrl = TextEditingController();
    final catCtrl = TextEditingController(text: 'Personal');
    final contentCtrl = TextEditingController();
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(AppL10n.newTextTemplate),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: titleCtrl, decoration: InputDecoration(labelText: AppL10n.templateTitleLabel)),
            TextField(controller: catCtrl, decoration: InputDecoration(labelText: AppL10n.templateCatLabel)),
            TextField(controller: contentCtrl, maxLines: 3, decoration: InputDecoration(labelText: AppL10n.templateContentLabel)),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: Text(AppL10n.cancel)),
          FilledButton(
            onPressed: () async {
              if (titleCtrl.text.trim().isEmpty || contentCtrl.text.trim().isEmpty) return;
              final updated = [
                TemplateEntry(
                  id: DateTime.now().millisecondsSinceEpoch.toString(),
                  title: titleCtrl.text.trim(),
                  content: contentCtrl.text.trim(),
                  category: catCtrl.text.trim().isEmpty ? 'General' : catCtrl.text.trim(),
                ),
                ..._templates,
              ];
              await PlatformBridge.saveTemplates(updated);
              if (!mounted) return;
              setState(() => _templates = updated);
              if (ctx.mounted) Navigator.pop(ctx);
            },
            child: Text(AppL10n.save),
          ),
        ],
      ),
    );
  }

  void _showAddShortcutDialog() {
    final triggerCtrl = TextEditingController(text: '/');
    final expansionCtrl = TextEditingController();
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(AppL10n.newQuickShortcut),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: triggerCtrl, decoration: InputDecoration(labelText: AppL10n.triggerHint)),
            TextField(controller: expansionCtrl, maxLines: 2, decoration: InputDecoration(labelText: AppL10n.expandedTextLabel)),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: Text(AppL10n.cancel)),
          FilledButton(
            onPressed: () async {
              final k = triggerCtrl.text.trim();
              final v = expansionCtrl.text.trim();
              if (k.isEmpty || v.isEmpty) return;
              final updated = Map<String, String>.from(_shortcuts)..[k] = v;
              await PlatformBridge.saveShortcuts(updated);
              if (!mounted) return;
              setState(() => _shortcuts = updated);
              if (ctx.mounted) Navigator.pop(ctx);
            },
            child: Text(AppL10n.save),
          ),
        ],
      ),
    );
  }

  void _showAddWordDialog() {
    final wordCtrl = TextEditingController();
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(AppL10n.addToCustomDict),
        content: TextField(controller: wordCtrl, decoration: InputDecoration(labelText: AppL10n.wordOrName)),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: Text(AppL10n.cancel)),
          FilledButton(
            onPressed: () async {
              final w = wordCtrl.text.trim();
              if (w.isEmpty) return;
              await PlatformBridge.addCustomWord(w);
              final dict = await PlatformBridge.getCustomDictionary();
              if (!mounted) return;
              setState(() => _dictionary = dict);
              if (ctx.mounted) Navigator.pop(ctx);
            },
            child: Text(AppL10n.add),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(AppL10n.productivityTitle),
        bottom: TabBar(
          controller: _tabController,
          isScrollable: true,
          tabs: [
            Tab(text: AppL10n.tabTypingLangs),
            Tab(text: AppL10n.tabClipboard),
            Tab(text: AppL10n.tabTemplates),
            Tab(text: AppL10n.tabShortcutsDict),
          ],
        ),
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : TabBarView(
              controller: _tabController,
              children: [
                _buildTypingAndLanguagesTab(),
                _buildClipboardTab(),
                _buildTemplatesTab(),
                _buildShortcutsAndDictTab(),
              ],
            ),
    );
  }

  Widget _buildTypingAndLanguagesTab() {
    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
        Text(AppL10n.smartTypingHeader, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
        SwitchListTile(
          title: Text(AppL10n.nextWordPred),
          subtitle: Text(AppL10n.nextWordPredSub),
          value: _settings.nextWordPredictionEnabled,
          onChanged: (v) => _updateSetting(_settings.copyWith(nextWordPredictionEnabled: v)),
        ),
        SwitchListTile(
          title: Text(AppL10n.autoCorrection),
          subtitle: Text(AppL10n.autoCorrectionSub),
          value: _settings.autoCorrectEnabled,
          onChanged: (v) => _updateSetting(_settings.copyWith(autoCorrectEnabled: v)),
        ),
        SwitchListTile(
          title: Text(AppL10n.autoCap),
          subtitle: Text(AppL10n.autoCapSub),
          value: _settings.autoCapsEnabled,
          onChanged: (v) => _updateSetting(_settings.copyWith(autoCapsEnabled: v)),
        ),
        SwitchListTile(
          title: Text(AppL10n.swipeTyping),
          subtitle: Text(AppL10n.swipeTypingSub),
          value: _settings.swipeTypingEnabled,
          onChanged: (v) => _updateSetting(_settings.copyWith(swipeTypingEnabled: v)),
        ),
        SwitchListTile(
          title: Text(AppL10n.emojiPred),
          subtitle: Text(AppL10n.emojiPredSub),
          value: _settings.emojiPredictionEnabled,
          onChanged: (v) => _updateSetting(_settings.copyWith(emojiPredictionEnabled: v)),
        ),
        SwitchListTile(
          title: Text(AppL10n.alwaysShowNumberRow),
          value: _settings.showNumberRow,
          onChanged: (v) => _updateSetting(_settings.copyWith(showNumberRow: v)),
        ),
        const Divider(height: 24),
        Text(AppL10n.activeEnabledLangs, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
        SwitchListTile(
          title: Text(AppL10n.autoDetectLang),
          subtitle: Text(AppL10n.autoDetectLangSub),
          value: _settings.autoDetectLanguage,
          onChanged: (v) => _updateSetting(_settings.copyWith(autoDetectLanguage: v)),
        ),
        const SizedBox(height: 8),
        DropdownButtonFormField<String>(
          initialValue: _languageLabels.containsKey(_settings.activeLanguage) ? _settings.activeLanguage : 'en_IN',
          decoration: InputDecoration(labelText: AppL10n.primaryKbLang, border: const OutlineInputBorder()),
          items: _languageLabels.keys
              .map((key) => DropdownMenuItem(value: key, child: Text(AppL10n.kbLangLabel(key))))
              .toList(),
          onChanged: (v) {
            if (v != null) _updateSetting(_settings.copyWith(activeLanguage: v));
          },
        ),
        const SizedBox(height: 12),
        ..._languageLabels.keys.map((key) {
          final enabled = _settings.enabledLanguages.contains(key);
          return CheckboxListTile(
            title: Text(AppL10n.kbLangLabel(key)),
            value: enabled,
            onChanged: (checked) {
              final next = List<String>.from(_settings.enabledLanguages);
              if (checked == true) {
                if (!next.contains(key)) next.add(key);
              } else if (next.length > 1) {
                next.remove(key);
              }
              _updateSetting(_settings.copyWith(enabledLanguages: next));
            },
          );
        }),
      ],
    );
  }

  Widget _buildClipboardTab() {
    if (_clips.isEmpty) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Text(
            AppL10n.emptyClipboardMsg,
            textAlign: TextAlign.center,
          ),
        ),
      );
    }
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 12, 16, 4),
          child: Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(AppL10n.savedItemsCount(_clips.length), style: Theme.of(context).textTheme.bodySmall),
              TextButton.icon(
                onPressed: () async {
                  await PlatformBridge.clearClipboardHistory(keepPinned: true);
                  await _loadAll();
                },
                icon: const Icon(Icons.cleaning_services_outlined, size: 18),
                label: Text(AppL10n.clearUnpinned),
              ),
            ],
          ),
        ),
        Expanded(
          child: ListView.builder(
            padding: const EdgeInsets.all(12),
            itemCount: _clips.length,
            itemBuilder: (_, idx) {
              final clip = _clips[idx];
              return Card(
                child: ListTile(
                  title: Text(clip.text, maxLines: 3, overflow: TextOverflow.ellipsis),
                  trailing: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      IconButton(
                        icon: Icon(clip.pinned ? Icons.push_pin : Icons.push_pin_outlined),
                        onPressed: () async {
                          await PlatformBridge.togglePinClipboard(clip.id);
                          await _loadAll();
                        },
                      ),
                      IconButton(
                        icon: const Icon(Icons.copy),
                        onPressed: () async {
                          await PlatformBridge.copyToClipboard(clip.text);
                          if (!mounted) return;
                          ScaffoldMessenger.of(context).showSnackBar(
                            SnackBar(content: Text(AppL10n.copied), duration: const Duration(seconds: 1)),
                          );
                        },
                      ),
                      IconButton(
                        icon: const Icon(Icons.delete_outline),
                        onPressed: () async {
                          await PlatformBridge.deleteClipboardItem(clip.id);
                          await _loadAll();
                        },
                      ),
                    ],
                  ),
                ),
              );
            },
          ),
        ),
      ],
    );
  }

  Widget _buildTemplatesTab() {
    return Scaffold(
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _showAddTemplateDialog,
        icon: const Icon(Icons.add),
        label: Text(AppL10n.addTemplate),
      ),
      body: ListView.builder(
        padding: const EdgeInsets.fromLTRB(16, 16, 16, 80),
        itemCount: _templates.length,
        itemBuilder: (_, idx) {
          final t = _templates[idx];
          return Card(
            child: ListTile(
              title: Text('${t.title} (${t.category})', style: const TextStyle(fontWeight: FontWeight.bold)),
              subtitle: Text(t.content),
              trailing: Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  IconButton(
                    icon: const Icon(Icons.copy),
                    onPressed: () async {
                      await PlatformBridge.copyToClipboard(t.content);
                      if (!mounted) return;
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(content: Text(AppL10n.templateCopied), duration: const Duration(seconds: 1)),
                      );
                    },
                  ),
                  IconButton(
                    icon: const Icon(Icons.delete_outline),
                    onPressed: () async {
                      final updated = List<TemplateEntry>.from(_templates)..removeAt(idx);
                      await PlatformBridge.saveTemplates(updated);
                      setState(() => _templates = updated);
                    },
                  ),
                ],
              ),
            ),
          );
        },
      ),
    );
  }

  Widget _buildShortcutsAndDictTab() {
    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Text(AppL10n.textShortcutsTitle, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
            FilledButton.tonalIcon(
              onPressed: _showAddShortcutDialog,
              icon: const Icon(Icons.add),
              label: Text(AppL10n.add),
            ),
          ],
        ),
        const SizedBox(height: 4),
        Text(AppL10n.dynamicTriggersHint, style: const TextStyle(fontSize: 12, color: Colors.grey)),
        const SizedBox(height: 8),
        ..._shortcuts.entries.map((e) {
          return Card(
            child: ListTile(
              title: Text(e.key, style: const TextStyle(fontWeight: FontWeight.bold)),
              subtitle: Text(e.value),
              trailing: IconButton(
                icon: const Icon(Icons.delete_outline),
                onPressed: () async {
                  final updated = Map<String, String>.from(_shortcuts)..remove(e.key);
                  await PlatformBridge.saveShortcuts(updated);
                  setState(() => _shortcuts = updated);
                },
              ),
            ),
          );
        }),
        const Divider(height: 28),
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Text(AppL10n.customDictionary, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
            FilledButton.tonalIcon(
              onPressed: _showAddWordDialog,
              icon: const Icon(Icons.add),
              label: Text(AppL10n.addWord),
            ),
          ],
        ),
        const SizedBox(height: 8),
        if (_dictionary.isEmpty)
          Text(AppL10n.noCustomWordsYet)
        else
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: _dictionary.map((w) {
              return InputChip(
                label: Text(w),
                onDeleted: () async {
                  await PlatformBridge.removeCustomWord(w);
                  final dict = await PlatformBridge.getCustomDictionary();
                  if (mounted) setState(() => _dictionary = dict);
                },
              );
            }).toList(),
          ),
      ],
    );
  }
}
