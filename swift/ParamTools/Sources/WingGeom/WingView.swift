/// The three tabs of the window (Java: `TopViewPanel.View`).
public enum WingView: CaseIterable, Hashable {
    case full, exposed, panel

    public var tabTitle: String {
        switch self {
        case .full:    return "Full Wing"
        case .exposed: return "Exposed Wing"
        case .panel:   return "Wing Panel"
        }
    }

    /// Drawn under the planform.
    public var planformName: String {
        switch self {
        case .full:    return "Wing Planform"
        case .exposed: return "Exposed Wing Planform"
        case .panel:   return "Wing Panel Planform"
        }
    }

    /// The parameters shown on this tab, row by row.
    public var labels: [String] {
        switch self {
        case .full:    return WingDatabase.fullLabels
        case .exposed: return WingDatabase.exposedLabels
        case .panel:   return WingDatabase.panelLabels
        }
    }
}
