# TODO

## GhostItem: альфа в 26.4

- **Проблема**: призрачный предмет над столом деконструкции (`GhostItem`) не может применить альфу. В 26.4 `ItemStackRenderState.submit` не принимает alpha/ARGB-тинт, поэтому полупрозрачность из 1.20.1 недоступна.
- **Текущее поведение**: предмет виден, но полностью непрозрачный.
- **Что нужно**: переписать рендер quads `GhostItem` на кастомный translucent render type (или расширить `CustomRendererItemModel`/`GhostItem`), чтобы вернуть альфу 1.20.1.
- **Затрагивает**: общий `GhostItem`, `CustomRendererItemModel`, item-пайплайн 26.4.
