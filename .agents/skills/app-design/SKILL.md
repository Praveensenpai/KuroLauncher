---
name: app-design
description: Pinned custom Kuro AMOLED design system; mandatory for every UI change.
---

Source: the existing project theme/layout resources and owner-selected custom design.

# Kuro AMOLED

Custom design selected by the project owner. The existing Android resources are the authoritative design system; this is not a third-party redesign.

## Color and surfaces

- AMOLED background: `#000000` (`@color/black`); wallpaper and window remain transparent as defined by `AppTheme`.
- Dark foreground: `#E6E6E6` (`@color/white_soft`); text-tone overlays provide `#FFFFFF`, `#E6E6E6`, `#CCCCCC`, `#B3B3B3`, `#999999`, and `#808080`.
- Use `?attr/primaryColor`, `?attr/primaryInverseColor`, `?attr/primaryShadeColor`, and `?attr/primaryShadeDarkColor` for existing themed surfaces and icons. Respect existing translucency and shadows, not new hard-coded colors.
- Preserve both theme variants in `values/styles.xml` and `values-night/styles.xml`. Do not add accent hues, gradients, or new surface shapes.

## Typography and spacing

- `?attr/mainFontFamily`: `sans-serif-light`; existing `BoldFontOverlay`: `sans-serif`.
- `TextLarge`: `@dimen/text_large` (26–32sp by density); `TextMedium`: 20sp; `TextSmall`: `@dimen/text_small` (14–18sp).
- Drawer rows: 24dp horizontal padding, `@dimen/app_padding_vertical` (8–16dp), existing alignment preferences.
- Inline actions: `TextSmall`, 12sp label, existing equal-width cells, 2dp drawable padding, 22dp monochrome vector icons. Keep compact labels and preserve actual touch targets.
- Reuse `OlPopupMenu`, `OlAlertDialog`, and `dialog_base.xml` for app-owned menus/dialogs; system authentication uses Android's own prompt.

## Interaction

Keep the launcher text-first, with no decorative imagery, new navigation patterns, or unsolicited prompts. App lock is optional and belongs alongside the existing app drawer actions. The lock action follows the same themed vector/label language as Hide and Info. Honor existing font scale, text tone, and alignment settings.
