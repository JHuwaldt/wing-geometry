// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "ParamTools",
    platforms: [.macOS(.v13), .iOS(.v16)],
    products: [
        .library(name: "ParamTools", targets: ["ParamTools"]),
        .library(name: "WingGeom", targets: ["WingGeom"]),
        .library(name: "WingGeomUI", targets: ["WingGeomUI"]),
    ],
    targets: [
        // Generic parameter engine (no wing knowledge, no UI).
        .target(name: "ParamTools"),
        // The wing-geometry calculation methods, database, file format and drawing geometry.
        .target(name: "WingGeom", dependencies: ["ParamTools"]),
        // SwiftUI views and the document type (macOS and iOS).
        .target(name: "WingGeomUI", dependencies: ["WingGeom", "ParamTools"],
                resources: [.process("Resources")]),
        .testTarget(name: "ParamToolsTests", dependencies: ["ParamTools"]),
        .testTarget(name: "WingGeomTests", dependencies: ["WingGeom", "ParamTools"]),
        .testTarget(name: "WingGeomUITests", dependencies: ["WingGeomUI", "WingGeom", "ParamTools"]),
    ]
)
