# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Purpose

Wing Geometry calculates the planform geometry of a trapezoidal wing: the user types whichever values they know, and everything that follows from them is calculated. There are two versions:

- `java/`: the original Swing app (Java 11, Ant or NetBeans).
- `swift/`: a SwiftUI port for macOS and iOS (`swift/ParamTools` package plus `swift/Wing Geometry Project`).
- `shared/`: help pages, art sources and `Example_Wing.wgeom`, used by both.

Both versions have three tabs (Full Wing, Exposed Wing, Wing Panel).

## Build and test

Run these with a clean environment if the shell sets `LD`, `CC` or `CXX` (conda does), which breaks the builds.

### Java (from `java/`)

```bash
env -u LD -u CC -u CXX ant install   # dist/Wing Geometry.app
env -u LD -u CC -u CXX ant compile   # classes only, into bin/
env -u LD -u CC -u CXX ant run       # install, then open the app
```

`install` copies a JRE from `../../Java/MyJavaLib/universal_jre-main` (outside this repository).

There is no Java test suite. To check behaviour, write a throwaway class with a `main` method outside the repository, in the default package (so it can see `WingParams`):

```bash
javac -cp "bin:lib/*" -d /path/to/out Check.java
java -cp "/path/to/out:bin:lib/*:src:resources" Check
```

`src` and `resources` are on the classpath for the `.properties` files. `WingParams.build(db, bundle, null, null, null)` creates the whole parameter network without a window.

`buildDistributions.sh` builds the source archive from `git archive HEAD`, so commit first.

### Swift

```bash
cd swift/ParamTools
env -i HOME=$HOME PATH=/usr/bin:/bin:/usr/sbin:/sbin swift test
env -i HOME=$HOME PATH=/usr/bin:/bin:/usr/sbin:/sbin swift test --filter WingNetworkTests
```

The app (schemes are listed by `xcodebuild -list`):

```bash
cd swift
env -i HOME=$HOME PATH=/usr/bin:/bin:/usr/sbin:/sbin xcodebuild -project "Wing Geometry Project/Wing Geometry.xcodeproj" -scheme "Wing Geometry" -destination 'platform=macOS' build
```

`swift/ParamTools/AppTemplate/SETUP.md` explains how the Xcode project was put together.

## The parameter network (both versions)

Each quantity is a parameter with an ordered list of methods, each a formula taking other parameters' labels as inputs.

- A parameter uses the first method whose inputs are all defined and pass its `validInputs`, and keeps using it while it can. Method order matters.
- A typed (manual) value is never recalculated. Over-specified inputs can therefore disagree.
- Changes propagate through observers, in both directions around loops; propagation stops when a recalculated value is unchanged.
- Verifiers run only on typed values. To keep a *calculated* value in range, reject the inputs in the method's `validInputs`.
- Labels (`bw`, `Sweep1/4c`, ...) are the keys in `.wgeom` files, so don't rename them without reading the old name too (both versions read `Ctw` as `Ct`, and `SweepLEw`, `Sweep1/4cw` and `SweepTEw` without the `w`).

## Java architecture

- `src/WingGeom.java` is the application and its document window. `src/TopViewPanel.java` draws the planform for the selected tab.
- `src/WingParams.java` declares every parameter, its methods and its help page. This is the place to add or relink a parameter; tooltips go in `resources/appStrings.properties`.
- `src/jahuwaldt/js/ParamTools/` is the generic solver and its input widgets (`AutoParam` is the core). `src/jahuwaldt/js/pmethods/winggeom/` has one class per formula. The rest of `src/jahuwaldt/` is a general utility library.

The three tabs share one `ParamDatabase`; labels end in `w` (full wing), `e` (exposed, outside a fuselage of width `Wf`) or `p` (one panel, half the wing). `Wf`, `xLEb` and `xTEb` are exposed-wing parameters without the suffix. The tip chord `Ct` and the sweep angles `SweepLE`, `Sweep1/4c` and `SweepTE` have no suffix because they are the same for all three: one parameter each, shown on every tab.

- Panel values are plain scaled copies of full-wing values, so the full wing does the solving.
- `AutoParam.makeEquivalent` declares values that are the same quantity (e.g. `bw` and `bp`): typing one releases any other that was typed. A new direct link needs an entry in `WingParams.tieEquivalents`.
- `AutoParam.updateValue` compares values across units with a small tolerance. Exact comparison lets two-way links loop.
- The exposed tab shows a semi-span (`be/2`). `ScaledMethod` adapts formulas written for a full span.

## Swift architecture

Three targets: `ParamTools` (the solver, no wing knowledge), `WingGeom` (formulas, database, `.wgeom` format, drawing geometry) and `WingGeomUI` (SwiftUI views and the document).

It is a line-by-line port: `WingDatabase.make()` mirrors `WingParams`, including method order and the equivalent pairs, and `WingMethods.swift` holds all the formulas. A change to a parameter, formula or method order needs making in both versions.

`JavaReferenceTests` checks every parameter against values printed by the Java solver for a set of inputs, so a change that alters results needs those values regenerated from the Java version.

Foundation's base unit for angles is degrees, so don't use the SI value of an angle in trigonometry; use `.radians`.

## Save files

Both versions read and write the same `.wgeom` XML, with typed values under `Inputs` and calculated ones under `Outputs`. Opening a file uses only the inputs.

## Help pages

`shared/resources/help/` has one HTML page per parameter, with equations and diagrams as images in `images/`. Ant packs the folder into the jar and the Xcode project references it directly, so edit it there only. Page names don't always match labels: `MACw` is `Cbarw.html`, `EtaMACw` is `etaMACw.html` and `Sweep1/4c` is `sweep4.html`.

### Equation images

The equation PNGs in `images/` are generated with LaTeX. Each is one equation between this preamble and postamble:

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

Each PNG stores its own source in text chunks: `LaTeXEquation`, `LaTeXPreamble`, `LaTeXPostamble`, `LaTexDviPngOptions` (`-T tight -z 9 -bg Transparent`) and `LaTeXPointSize` (18). To change one, read them (PIL's `Image.open(f).text`), edit the equation, run `latex`, then `dvipng` with those options plus `-D 130`, and save the text chunks back into the new PNG. The resolution is not stored; 130 reproduces the existing sizes.
