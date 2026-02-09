# CSS to RFS - JetBrains Plugin

A JetBrains IDE plugin that converts between standard CSS property declarations and [Bootstrap RFS](https://github.com/twbs/rfs) `@include rfs()` mixin syntax.

<!-- Plugin description -->
**CSS to RFS** converts between standard CSS property declarations and
[Bootstrap RFS](https://github.com/twbs/rfs) `@include rfs()` mixin syntax directly in your editor.

**Features:**
- Convert CSS properties to RFS `@include` syntax and back with a single shortcut
- Auto-detects conversion direction based on selected text
- Smart defaults — only transforms padding, margin (all variants), and gap properties out of the box
- Fully configurable — add extra CSS properties or exclude default ones via **Settings | Tools | CSS to RFS**
- Right-click any `.css` or `.scss` file in the project tree or editor tab to convert the entire file to RFS

**Usage:**
- Select CSS or RFS text in the editor, right-click and choose **Toggle CSS/RFS**, or press `Ctrl+Alt+R` (Windows/Linux) / `Cmd+Alt+R` (macOS)
- Right-click a CSS/SCSS file and choose **Convert File to RFS** to reformat all matching properties at once
<!-- Plugin description end -->

## Features

- **CSS to RFS**: Convert `padding: 1.25rem;` to `@include rfs(1.25rem, padding);`
- **RFS to CSS**: Convert `@include rfs(1.25rem, padding);` back to `padding: 1.25rem;`
- Auto-detects conversion direction based on selected text
- Supports multi-line selections
- Smart defaults: only padding, margin (all variants), and gap properties are converted
- Configurable additional and excluded properties via **Settings | Tools | CSS to RFS**
- Right-click CSS/SCSS files to convert the entire file at once
- Available in the editor right-click context menu and editor tab context menu

## Usage

1. **Toggle selection**: Select CSS or RFS text in the editor, then:
   - **Right-click** and choose **Toggle CSS/RFS**, or
   - Press `Ctrl+Alt+R` (Windows/Linux) / `Cmd+Alt+R` (macOS)
2. **Convert file**: Right-click a `.css` or `.scss` file in the project tree or editor tab and choose **Convert File to RFS**
3. **Configure**: Go to **Settings | Tools | CSS to RFS** to add extra properties or exclude default ones

## Installation

- Download from the [JetBrains Marketplace](https://plugins.jetbrains.com)
- Or install directly from your IDE: **Settings/Preferences > Plugins > Marketplace** and search for "CSS to RFS"

## Building from Source

```bash
./gradlew buildPlugin
```

The built plugin archive will be located in `build/distributions/`.

## Running in Development

```bash
./gradlew runIde
```

This launches a sandboxed IDE instance with the plugin installed.

## License

Apache 2.0 - See [LICENSE](LICENSE) for details.
