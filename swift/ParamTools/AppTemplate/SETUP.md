# Making the Wing Geometry app (macOS + iOS) in Xcode 27

The package in this folder holds all the logic and the SwiftUI views. The app itself is a small
Xcode project that uses it. (Written for Xcode 27.x; menu names follow Apple's current
documentation. If something on your screen differs, the intent of each step is spelled out.)

## 1. Create the app project
1. **File → New → Project…** (or choose it from the Welcome window). Xcode 27 offers a
   quick "App" option that makes a scratch project in a temporary location; instead click
   **Choose Template**, so you can set the organization identifier.
2. Pick the **Multiplatform** tab → **App** → Next.
   (A "Document App" template may or may not be in your list. Don't use it; the plain App
   template is enough because the package already contains the document class.)
3. Product Name: `Wing Geometry`. Interface: SwiftUI. Language: Swift. Choose your Team and
   organization identifier. Next, pick a location (NOT inside the `ParamTools` folder), Create.
   (If you used the quick scratch option, use **File → Save Project** to give it a home first.)
4. Delete the SwiftUI files Xcode generated (the `...App.swift` and `ContentView.swift`):
   select them in the Project navigator → Delete → **Move to Trash**.
5. Copy `AppTemplate/WingGeometryApp.swift` into the project's source folder (drag it into the
   Project navigator, or copy it in Finder: the app's folder is a synchronized group, so new files
   appear automatically).

## 2. Add the package
1. **File → Add Package Dependencies…**
2. Click **Add Local…** (bottom left of the window), choose the `ParamTools` folder, then
   **Add Package**.
3. In the product list, set **WingGeomUI** to your app target. (WingGeom and ParamTools come
   along automatically.) Leave the `ParamTools` folder where it is; the project refers to it by path.

## 3. Declare the .wgeom file type
Select the project at the top of the Project navigator → the app target → **Info** tab.
- **Document Types**: add one
  - Name: `Wing Geometry`
  - Types: `com.huwaldt.wingGeometry.wgeom`
  - Role: Editor
- **Exported Type Identifiers**: add one
  - Description: `Wing Geometry File`
  - Identifier: `com.huwaldt.wingGeometry.wgeom`
  - Conforms To: `public.xml`
  - Extensions: `wgeom`

(If you prefer a different identifier, change `UTType.wingGeometry` in `WingDocument.swift` to match.)

## 4. Allow the Mac app to open and save files
Target → **Signing & Capabilities** → **App Sandbox** → File Access →
**User Selected File: Read/Write**. Without this, the Mac app can't save your files.

## About window
Nothing to set up. On the Mac, "About Wing Geometry" in the app menu opens a window with the
splash picture, version, author and license text (from your `AboutBoxText.html`). On iPhone/iPad
it is the (i) button in the toolbar. It needs the `Window` scene and the `.commands` block in the
template `WingGeometryApp.swift`.

## App icon
`AppTemplate/Assets/AppIcon.appiconset` holds your icon in every size the Mac needs, plus a
1024 px opaque version for iOS (the art on a light background, since iOS icons can't be
transparent).
1. In Xcode, open the project's `Assets.xcassets`.
2. Delete the existing **AppIcon** entry.
3. Drag the `AppIcon.appiconset` folder into the asset catalog's list.
4. Target → General → App Icons: make sure the name is `AppIcon`.
(Your `.icns` only goes up to 512 px, so the 1024 px versions are enlarged. A bigger original
would look sharper on Retina screens.)

## Optional: iOS launch picture
To show the splash picture while the iPhone/iPad app starts, add `Splash.png` to the asset
catalog (name it `Splash`) and set target → Info → **Launch Screen** → Image Name to `Splash`.

## Export (PNG, SVG, PDF)
Nothing extra to set up. Use File → Export to PNG… / SVG… / PDF… on the Mac, or the Export
button in the window's toolbar (the only way on iPhone). The sandbox setting from step 4 covers
saving the exported files. Make sure your copy of `WingGeometryApp.swift` has the `.commands`
block from the template, or the File-menu items won't appear.

## 5. Run
Choose **My Mac** (or an iOS simulator) and press ⌘R. File → Open should show your
`Example_Wing.wgeom` (in the repository's `shared` folder).

## If something doesn't build
- **Swift 6 language-mode errors in the small app target** (about Sendable or main-actor isolation)
  → target → Build Settings → search "Swift Language Mode" → **Swift 5**. The package itself already
  builds in Swift 5 mode.
- **Deprecation warnings about the document classes**: SwiftUI 27 adds a newer `Document` protocol.
  The `ReferenceFileDocument` that `WingDocument` uses should still work; the warnings are harmless
  for now and can be dealt with later.

## Help pages (steps confirmed working in Xcode 27)
The help pages are shared with the Java version in `shared/resources/help` at the top of the
repository. The project already refers to them (the "Shared Resources" folder in the Project
navigator), so these steps are only needed when making a project from scratch:
1. Drag the `shared/resources/help` folder into the project and choose **Create folder references**
   (the folder appears blue).
2. Select that folder in the Project navigator. In the right-hand inspector, set the folder's
   **build rule to "Apply Once to Folder"**.
3. In the same inspector, under **Target Membership**, tick the **Wing Geometry** target.
4. Mac only: target → Signing & Capabilities → App Sandbox → Network → tick
   **Outgoing Connections (Client)**. Sandboxed web views need it, even for local pages.

Without steps 2 and 3 the folder isn't copied into the app at all.

The app looks for each page in a folder named `help` first, then at the top of the app's
resources, then anywhere inside them. If a page still isn't found, the Help window lists where
it looked and what is there. To inspect the built app yourself: **Product → Show Build Folder
in Finder**, open `Products/Debug/Wing Geometry.app`, right-click → Show Package Contents →
Contents → Resources.
