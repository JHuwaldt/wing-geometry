# Wing Geometry

<p align="center"><img src="shared/art/Splash.png" alt="Wing Geometry" width="300"></p>

Calculates the planform geometry of a trapezoidal wing from any consistent set of inputs.
This repository holds two versions of the program:

| Folder    | What                                         | Build with                        |
|-----------|----------------------------------------------|-----------------------------------|
| `java/`   | The original Java/Swing application          | Ant (`build.xml`) or NetBeans     |
| `swift/`  | The SwiftUI port for macOS and iOS           | Xcode (`swift/Wing Geometry Project/Wing Geometry.xcodeproj`) |
| `shared/` | Files both use: help pages, art, an example `.wgeom` file | —                    |

Both builds copy `shared/resources/help` into the app, so edit the help pages there once.
Each version keeps its own `AboutBoxText.html`, because their library credits differ.

History before the move to Git comes from the Subversion trunk (r2–r149); each of those
commits ends with an `svn-revision:` line, and the `rel_*` tags mark the old releases.

## Screenshots

The Swift version on macOS. The Java version looks much the same.

<p align="center"><img src="shared/art/Screen_Shots/Full_Wing.png" alt="Full Wing tab" width="600"></p>
<p align="center"><img src="shared/art/Screen_Shots/Exposed_Wing.png" alt="Exposed Wing tab" width="600"></p>
<p align="center"><img src="shared/art/Screen_Shots/Wing_Panel.png" alt="Wing Panel tab" width="600"></p>

Each parameter has a help page with its equations and a diagram:

<p align="center"><img src="shared/art/Screen_Shots/Example_Parameter_Help_Information.png" alt="Example parameter help window" width="400"></p>

## Tabs

- **Full Wing** (subscript *w*): the whole trapezoidal wing.
- **Exposed Wing** (*e*): the wing outside a fuselage of constant width *Wf*. Span is shown
  as the semi-span *be/2*; *cb* is the chord at the side of the body, and *xLEb*/*xTEb* are
  its leading and trailing edges. Longitudinal locations are from the full wing apex.
- **Wing Panel** (*p*): one half of the wing.

The tip chord *ct* and the three sweep angles are the same for all three, so each is a single value shown on every tab.

The tabs are linked both ways, the same in the Java and Swift versions (see
`java/src/WingParams.java`).

## Java
```
cd java
ant install        # builds dist/Wing Geometry.app
```
The `.app` bundles a JRE copied from `../../Java/MyJavaLib/universal_jre-main`.

## Swift
Open the Xcode project and run. The code is in the `swift/ParamTools` Swift package;
`swift test` in that folder runs its tests. See `swift/ParamTools/AppTemplate/SETUP.md`.
