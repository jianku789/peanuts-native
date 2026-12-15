# i18n/zh.tsv

Simplified-Chinese UI text (branch `ui-zh`). Each line is `English<TAB>Chinese`; the English side is the exact text
the launcher shows. A string with no row is shown in English.

Adding a translation is a TSV row. The Java side does not change: `dev.peanuts.i18n.Zh` loads this file once, and
text views created through `Ui.text` / `PUi.text` / `Ui.button` / `PUi.button` translate themselves on every
`setText`; other text views in an activity or dialog are translated by the pre-draw pass `Zh.install` / `Zh.watch`
sets up.

Known limits of this first pass: format strings built with `String.format` and runtime `+` concatenation,
Canvas-drawn text, toasts and notifications are still English unless the final shown string has a row.
