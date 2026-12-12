# Wing Geometry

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

## Java
```
cd java
ant install        # builds dist/Wing Geometry.app
```
The `.app` bundles a JRE copied from `../../Java/MyJavaLib/universal_jre-main`.

## Swift
Open the Xcode project and run. The code is in the `swift/ParamTools` Swift package;
`swift test` in that folder runs its tests. See `swift/ParamTools/AppTemplate/SETUP.md`.
