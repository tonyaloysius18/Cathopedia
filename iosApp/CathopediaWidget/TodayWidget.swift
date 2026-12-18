import SwiftUI
import WidgetKit

/// One day of the feed the app writes into the shared App Group (Kotlin: WidgetFeed.kt).
struct FeedDay: Decodable {
    let date: String
    let label: String
    let title: String
    let saints: String
    let gospel: String
    /// Absent in feeds written by older app versions.
    let verse: String?
    let color: String
}

struct Feed: Decodable {
    let refresh: String
    let days: [FeedDay]

    static func load() -> Feed? {
        guard let folder = FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: "group.com.ynotlabs.cathopedia"),
              let data = try? Data(contentsOf: folder.appendingPathComponent("widget_feed.json"))
        else { return nil }
        return try? JSONDecoder().decode(Feed.self, from: data)
    }
}

struct TodayEntry: TimelineEntry {
    let date: Date
    let day: FeedDay?
    let refresh: String
}

struct TodayProvider: TimelineProvider {
    private static let sample = FeedDay(
        date: "", label: "4 October", title: "Saint Francis of Assisi", saints: "", gospel: "Matthew 11:25–30", color: "WHITE")

    func placeholder(in context: Context) -> TodayEntry {
        TodayEntry(date: .now, day: Self.sample, refresh: "")
    }

    func getSnapshot(in context: Context, completion: @escaping (TodayEntry) -> Void) {
        let today = entry(for: .now, in: Feed.load())
        completion(context.isPreview && today.day == nil ? placeholder(in: context) : today)
    }

    /// A fortnight of entries, one per midnight, so the widget changes day without the app running.
    func getTimeline(in context: Context, completion: @escaping (Timeline<TodayEntry>) -> Void) {
        let feed = Feed.load()
        let calendar = Calendar(identifier: .gregorian)
        let start = calendar.startOfDay(for: .now)
        var entries = [entry(for: .now, in: feed)]
        for offset in 1...14 {
            if let midnight = calendar.date(byAdding: .day, value: offset, to: start) {
                entries.append(entry(for: midnight, in: feed))
            }
        }
        completion(Timeline(entries: entries, policy: .atEnd))
    }

    private func entry(for date: Date, in feed: Feed?) -> TodayEntry {
        // The feed's dates are Gregorian whatever calendar the phone shows.
        let parts = Calendar(identifier: .gregorian).dateComponents([.year, .month, .day], from: date)
        let key = String(format: "%04d-%02d-%02d", parts.year ?? 0, parts.month ?? 0, parts.day ?? 0)
        return TodayEntry(
            date: date,
            day: feed?.days.first { $0.date == key },
            refresh: feed.map(\.refresh).flatMap { $0.isEmpty ? nil : $0 } ?? NSLocalizedString("open_app", comment: ""))
    }
}

/// The liturgical colours as widget backgrounds; white days use dark ink on parchment.
struct Palette {
    let top: Color
    let bottom: Color
    let text: Color
    let accent: Color

    init(_ name: String?) {
        let cream = Color(hex: 0xEFE7D6), gold = Color(hex: 0xE6C766)
        switch name {
        case "VIOLET": self.init(0x5F1066, 0x33043A, cream, gold)
        case "RED": self.init(0x9C0A10, 0x5C0508, cream, gold)
        case "ROSE": self.init(0xA83F52, 0x7A2438, cream, gold)
        case "WHITE": self.init(0xFBF6EA, 0xE9DFCB, Color(hex: 0x1E1A14), Color(hex: 0x766019))
        case "GOLD": self.init(0x7D5410, 0x4A3008, cream, gold)
        default: self.init(0x0F5A1C, 0x06300C, cream, gold)
        }
    }

    private init(_ top: UInt32, _ bottom: UInt32, _ text: Color, _ accent: Color) {
        self.top = Color(hex: top)
        self.bottom = Color(hex: bottom)
        self.text = text
        self.accent = accent
    }
}

extension Color {
    init(hex: UInt32) {
        self.init(red: Double(hex >> 16 & 0xFF) / 255, green: Double(hex >> 8 & 0xFF) / 255, blue: Double(hex & 0xFF) / 255)
    }
}

struct TodayView: View {
    @Environment(\.widgetFamily) private var family
    let entry: TodayEntry

    private var title: String { entry.day?.title ?? entry.refresh }
    private var label: String { entry.day?.label ?? "Cathopedia" }
    private var palette: Palette { Palette(entry.day?.color) }

    var body: some View {
        Group {
            switch family {
            case .accessoryInline:
                Text(title)
            case .accessoryRectangular:
                VStack(alignment: .leading, spacing: 1) {
                    Text(label).font(.caption2).widgetAccentable()
                    Text(title).font(.headline).fontDesign(.serif).lineLimit(2).minimumScaleFactor(0.8)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            default:
                card
            }
        }
        .containerBackground(for: .widget) {
            LinearGradient(colors: [palette.top, palette.bottom], startPoint: .topLeading, endPoint: .bottomTrailing)
        }
        .widgetURL(URL(string: "cathopedia://mass"))
    }

    private var card: some View {
        VStack(alignment: .leading, spacing: 5) {
            HStack(spacing: 5) {
                Image(systemName: "cross.fill").font(.caption2).accessibilityHidden(true)
                Text(label.uppercased()).font(.caption2).fontWeight(.bold).tracking(0.6)
                    .lineLimit(1).minimumScaleFactor(0.8)
            }
            .foregroundStyle(palette.accent)
            .widgetAccentable()

            Text(title)
                .font(family == .systemSmall ? .subheadline : .title3)
                .fontWeight(.semibold)
                .fontDesign(.serif)
                .foregroundStyle(palette.text)
                .lineLimit(family == .systemSmall ? 4 : 2)
                .minimumScaleFactor(0.75)

            if family != .systemSmall, let saints = entry.day?.saints, !saints.isEmpty {
                Text(saints).font(.caption).foregroundStyle(palette.text.opacity(0.9)).lineLimit(1)
            }
            Spacer(minLength: 0)
            if family != .systemSmall, let verse = entry.day?.verse, !verse.isEmpty {
                Rectangle().fill(palette.accent.opacity(0.7)).frame(width: 30, height: 1.5)
                Text(verse)
                    .font(.footnote).italic().fontDesign(.serif)
                    .foregroundStyle(palette.text)
                    .lineLimit(2)
            }
            if let gospel = entry.day?.gospel, !gospel.isEmpty {
                Label(gospel, systemImage: "book.closed.fill")
                    .font(.caption)
                    .foregroundStyle(palette.accent)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        .background(alignment: .trailing) {
            // A faint haloed cross behind the text, as on Android.
            ZStack {
                Circle().stroke(palette.accent, lineWidth: 2.5).frame(width: 104, height: 104)
                Circle().stroke(palette.accent, lineWidth: 1).frame(width: 86, height: 86)
                Image(systemName: "cross.fill").font(.system(size: 54))
            }
            .foregroundStyle(palette.accent)
            .opacity(0.12)
            .offset(x: 26)
            .accessibilityHidden(true)
        }
    }
}

struct TodayWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "TodayWidget", provider: TodayProvider()) { TodayView(entry: $0) }
            .configurationDisplayName("widget_name")
            .description("widget_description")
            .supportedFamilies([.systemSmall, .systemMedium, .accessoryRectangular, .accessoryInline])
    }
}

@main
struct CathopediaWidgets: WidgetBundle {
    var body: some Widget { TodayWidget() }
}
