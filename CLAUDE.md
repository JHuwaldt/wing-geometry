# CLAUDE.md

Guidance for Claude Code (claude.ai/code) in this repository.

## Purpose

Wing Geometry calculates the planform geometry of a trapezoidal wing: the user types whichever values they know, and everything that follows is calculated. Both versions have three tabs (Full Wing, Exposed Wing, Wing Panel).

- `java/`: the original Swing app (Java 11, Ant or NetBeans).
- `swift/`: a SwiftUI port for macOS and iOS (`swift/ParamTools` package plus `swift/Wing Geometry Project`).
- `shared/`: help pages, art sources and `Example_Wing.wgeom`, used by both.

## Build and test

Use a clean environment if the shell sets `LD`, `CC` or `CXX` (conda does); they break the builds.

Java (from `java/`):

```bash
env -u LD -u CC -u CXX ant install   # dist/Wing Geometry.app (copies a JRE from ../../Java/MyJavaLib/universal_jre-main)
env -u LD -u CC -u CXX ant compile   # classes only, into bin/
env -u LD -u CC -u CXX ant run       # install, then open the app
```

There is no Java test suite. To check behaviour, write a throwaway class outside the repository, in the default package (so it can see `WingParams`):

```bash
javac -cp "bin:lib/*" -d /path/to/out Check.java
java -cp "/path/to/out:bin:lib/*:src:resources" Check
```

`WingParams.build(db, bundle, null, null, null)` creates the whole parameter network without a window. `buildDistributions.sh` builds the source archive from `git archive HEAD`, so commit first.

Swift:

```bash
cd swift/ParamTools
env -i HOME=$HOME PATH=/usr/bin:/bin:/usr/sbin:/sbin swift test [--filter WingNetworkTests]
cd ..   # the app; list schemes with xcodebuild -list
env -i HOME=$HOME PATH=/usr/bin:/bin:/usr/sbin:/sbin xcodebuild -project "Wing Geometry Project/Wing Geometry.xcodeproj" -scheme "Wing Geometry" -destination 'platform=macOS' build
```

`swift/ParamTools/AppTemplate/SETUP.md` explains how the Xcode project was put together.

## The parameter network (both versions)

Each quantity is a parameter with an ordered list of methods, each a formula taking other parameters' labels as inputs.

- A parameter uses the first method whose inputs are all defined and pass its `validInputs`, and keeps using it while it can. Method order matters.
- A typed (manual) value is never recalculated, so over-specified inputs can disagree.
- Changes propagate through observers, in both directions around loops, and stop when a recalculated value is unchanged.
- Verifiers run only on typed values. To keep a *calculated* value in range, reject the inputs in the method's `validInputs`.
- Labels (`bw`, `Sweep1/4c`, ...) are the keys in `.wgeom` files. Don't rename one without also reading the old name (both versions read `Ctw` as `Ct`, and `SweepLEw`, `Sweep1/4cw`, `SweepTEw` without the `w`).

## Java architecture

- `src/WingGeom.java` is the application and its document window; `src/TopViewPanel.java` draws the planform.
- `src/WingParams.java` declares every parameter, its methods and its help page. Add or relink parameters here; tooltips go in `resources/appStrings.properties`.
- `src/jahuwaldt/js/ParamTools/` is the generic solver and its input widgets (`AutoParam` is the core). `src/jahuwaldt/js/pmethods/winggeom/` has one class per formula. The rest of `src/jahuwaldt/` is a general utility library.

The three tabs share one `ParamDatabase`. Labels end in `w` (full wing), `e` (exposed, outside a fuselage of width `Wf`) or `p` (one panel, half the wing). `Wf`, `xLEb` and `xTEb` are exposed-wing parameters without a suffix. The tip chord `Ct` and the sweep angles `SweepLE`, `Sweep1/4c` and `SweepTE` are the same on all three tabs, so each is one unsuffixed parameter.

- Panel values are plain scaled copies of full-wing values, so the full wing does the solving.
- `AutoParam.makeEquivalent` declares values that are the same quantity (e.g. `bw` and `bp`): typing one releases any other that was typed. A new direct link needs an entry in `WingParams.tieEquivalents`.
- `AutoParam.updateValue` compares values across units with a small tolerance; exact comparison lets two-way links loop.
- The exposed tab shows a semi-span (`be/2`). `ScaledMethod` adapts formulas written for a full span.

## Swift architecture

Four targets: `ParamTools` (the solver and number format, no wing knowledge), `ParamToolsUI` (generic SwiftUI: parameter rows, help, About, document undo), `WingGeom` (formulas, database, `.wgeom` format, drawing geometry) and `WingGeomUI` (the wing window and document; it gives `ParamToolsUI` its symbol table and `AppInfo`).

**`Sources/ParamTools`, `Sources/ParamToolsUI` and their tests are shared with the Atmos76 repository** (`~/Programming/Atmos76/swift/ParamTools`) as identical copies. Keep them free of wing-specific names, and sync them with the `synch-swift-paramtools` skill when you change one.

It is a line-by-line port: `WingDatabase.make()` mirrors `WingParams` (method order and equivalent pairs included) and `WingMethods.swift` holds all the formulas. A change to a parameter, formula or method order must be made in both versions.

`JavaReferenceTests` checks every parameter against values printed by the Java solver, so a change that alters results needs those values regenerated from Java.

Foundation's base unit for angles is degrees: use `.radians` in trigonometry, not the SI value.

## Save files

Both versions read and write the same `.wgeom` XML: typed values under `Inputs`, calculated ones under `Outputs`. Opening a file uses only the inputs.

## Help pages

`shared/resources/help/` has one HTML page per parameter, with equations and diagrams in `images/`. Ant packs the folder into the jar and the Xcode project references it directly, so edit it there only. Page names don't always match labels: `MACw` is `Cbarw.html`, `EtaMACw` is `etaMACw.html`, `Sweep1/4c` is `sweep4.html`.

### Equation images

The equation PNGs are generated with LaTeX, one equation between this preamble and postamble:

```latex
\documentclass{article}
\usepackage{amssymb,amsmath}
\usepackage{mathptmx}% Times Roman font
\pagestyle{empty}
\begin{document}
\begin{displaymath}
```

```latex
\end{displaymath}
\newpage
\end{document}
```

Each PNG stores its source in text chunks: `LaTeXEquation`, `LaTeXPreamble`, `LaTeXPostamble`, `LaTexDviPngOptions` (`-T tight -z 9 -bg Transparent`) and `LaTeXPointSize` (18). To change one, read them (PIL's `Image.open(f).text`), edit the equation, run `latex`, then `dvipng` with those options plus `-D 130` (it reproduces the existing sizes; the resolution isn't stored), and save the text chunks back into the new PNG.
