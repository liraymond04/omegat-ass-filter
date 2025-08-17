# OmegaT ASS Filter Plugin

This is an OmegaT filter plugin for Advanced Substation Alpha (.ass) subtitle files. The filter extracts text content from `Dialogue:` lines for translation while preserving the subtitle formatting and timing information.

## Installation

Build the plugin by running `./gradlew jar`

Copy the generated `omegat-ass-filter-0.0.1.jar` from `build/libs/` to your OmegaT plugins directory

Restart OmegaT

## Features

- Supports `.ass` and `.ssa` file formats
- Extracts translatable text from `Dialogue:` lines
- Preserves ASS formatting tags (like `{\i1}`, `{\b1}`, etc.)
- Maintains subtitle timing and metadata
- Follows OmegaT filter plugin architecture

## Example

**Input ASS file:**
```
[Events]
Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
Dialogue: 0,0:00:43.16,0:00:44.75,Default,,0,0,0,,{\i1}非凡世界{\i0}
Dialogue: 0,0:00:45.19,0:00:47.23,Default,,0,0,0,,人类通过服食魔药
```

**Text extracted for translation:**
- 非凡世界
- 人类通过服食魔药

**Output ASS file after translation:**
```
[Events]
Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
Dialogue: 0,0:00:43.16,0:00:44.75,Default,,0,0,0,,{\i1}Extraordinary World{\i0}
Dialogue: 0,0:00:45.19,0:00:47.23,Default,,0,0,0,,Humans gain different extraordinary abilities
```

## Building

Requirements:
- Java 11+
- Gradle

```bash
./gradlew jar
```

The plugin JAR will be created in `build/libs/`