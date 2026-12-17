# 项目代码格式化风格）规范）

## 每个代码文件空一行（方案）
- 为什么要留这个空行？
- 主要是为了符合 POSIX 标准，避免在终端用 cat 拼接文件时内容粘连，也能让 Git 的 diff 记录更干净，不会总是提示：`No newline at end of file`。

VSCode 配置：
```json
"files.insertFinalNewline": true,
"files.trimFinalNewlines": true,
"files.trimTrailingWhitespace": true,
"editor.formatOnSave": true
```

---

## 代码缩进统一 4 字符（方案）
- VS Code 默认开启了自动检测缩进（editor.detectIndentation）。
- 当这个选项开启时，VS Code 会扫描文件现有的字符。
- 如果发现某个文件里大量使用了制表符（Tab）或者历史遗留的 8 空格缩进，则会强制覆盖全局设置，按 8 空格来渲染和格式化。

VSCode 配置：
```json
"editor.detectIndentation": false,
"editor.tabSize": 4,
"editor.insertSpaces": true,
"[java]": {
    "editor.tabSize": 4,
    "editor.insertSpaces": true
}
```

---

## 方法命名规范（方案）

### 普通方法：小驼峰（camelCase）
- 一律小驼峰，如 `applyChainLightning`。

### Mixin 方法
- `@Overwrite` / `@Shadow`：方法名**必须与目标方法一致**（如 `hurtEnemy`、`applyChainLightning`），无自定义空间。
- `@Inject` / `@Redirect` 等自定义方法名：`<本模组ID（全写）>_<目标模组ID（可简写）>_<方法名>`，双重前缀防撞名，如 `elementcombat_swiaf_cancelFlamed`。
