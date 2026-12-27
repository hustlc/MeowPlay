import SwiftUI
import UIKit

/// Strawberry Milk design tokens. Every screen pulls colors, gradients, type and
/// card shapes from here so the app keeps one soft, rounded look in light and dark mode.
enum MeowTheme {
    // MARK: Core palette
    static let strawberry = Color(light: 0xFF6F91, dark: 0xFF8FA9)
    static let peach = Color(light: 0xFFB088, dark: 0xFFC2A3)
    static let lavender = Color(light: 0xB49CFF, dark: 0xC4B0FF)
    static let butter = Color(light: 0xFFD66B, dark: 0xFFE08A)
    static let mint = Color(light: 0x8BE0C9, dark: 0x9EEBD6)

    // Ink variants with enough contrast for text and icons on light surfaces.
    static let roseInk = Color(light: 0xD94C74, dark: 0xFF8FA9)
    static let lavenderInk = Color(light: 0x7C63D8, dark: 0xC4B0FF)
    static let mintInk = Color(light: 0x2F9B84, dark: 0x9EEBD6)
    static let butterInk = Color(light: 0xA8730C, dark: 0xFFE08A)

    // MARK: Surfaces
    static let cream = Color(light: 0xFFF4EE, dark: 0x1E1622)
    static let blush = Color(light: 0xFFE9EF, dark: 0x2A1E2E)
    static let card = Color(light: 0xFFFFFF, dark: 0x2B2130)
    static let cardBorder = Color(light: 0xFFD3DD, dark: 0x4A3A50)
    static let textPrimary = Color(light: 0x3A2A33, dark: 0xFDF3F6)
    static let textSecondary = Color(light: 0x8A7680, dark: 0xBFAEB6)

    // MARK: Gradients
    static let pageGradient = LinearGradient(
        colors: [cream, blush],
        startPoint: .top,
        endPoint: .bottom
    )
    static let accentGradient = LinearGradient(
        colors: [strawberry, peach],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )

    // MARK: Typography (SF Rounded everywhere)
    static func font(_ size: CGFloat, _ weight: Font.Weight = .semibold) -> Font {
        .system(size: size, weight: weight, design: .rounded)
    }

    static let titleFont = font(28, .heavy)
    static let sectionTitleFont = font(20, .bold)
    static let headlineFont = font(17, .bold)
    static let bodyFont = font(15, .medium)
    static let captionFont = font(12, .semibold)

    // MARK: Shape tokens
    static let cardRadius: CGFloat = 22
    static let sheetRadius: CGFloat = 28

    // MARK: Category tints
    static func categoryColor(_ category: SoundCategory) -> Color {
        switch category {
        case .greeting: return Color(light: 0xF2996B, dark: 0xF7AE86)
        case .affection: return strawberry
        case .attention: return Color(light: 0xE0A93B, dark: 0xF0BF5C)
        case .comeHere: return Color(light: 0x8E7BF0, dark: 0xA797F5)
        case .foodTime: return Color(light: 0xD98C5F, dark: 0xE7A47E)
        case .playTime: return Color(light: 0x4FBFA4, dark: 0x6FD3BA)
        case .calmAndCozy: return Color(light: 0x6F8FE8, dark: 0x8EA9F2)
        case .curiousAndSocial: return Color(light: 0xA56BD6, dark: 0xBB8BE3)
        }
    }
}

extension Color {
    init(hex: UInt32, opacity: Double = 1) {
        let red = Double((hex >> 16) & 0xFF) / 255
        let green = Double((hex >> 8) & 0xFF) / 255
        let blue = Double(hex & 0xFF) / 255
        self.init(.sRGB, red: red, green: green, blue: blue, opacity: opacity)
    }

    /// Adaptive color resolved per light / dark appearance.
    init(light: UInt32, dark: UInt32, opacity: Double = 1) {
        self.init(uiColor: UIColor { traits in
            let hex = traits.userInterfaceStyle == .dark ? dark : light
            let red = CGFloat((hex >> 16) & 0xFF) / 255
            let green = CGFloat((hex >> 8) & 0xFF) / 255
            let blue = CGFloat(hex & 0xFF) / 255
            return UIColor(red: red, green: green, blue: blue, alpha: CGFloat(opacity))
        })
    }
}

/// Cream-to-blush page canvas with two soft radial glows.
struct MeowPageBackground: View {
    var body: some View {
        ZStack(alignment: .topLeading) {
            MeowTheme.pageGradient
            Circle()
                .fill(MeowTheme.strawberry.opacity(0.16))
                .frame(width: 320, height: 320)
                .blur(radius: 60)
                .offset(x: -90, y: -110)
            Circle()
                .fill(MeowTheme.peach.opacity(0.20))
                .frame(width: 260, height: 260)
                .blur(radius: 70)
                .offset(x: 210, y: 30)
        }
        .ignoresSafeArea()
        .accessibilityHidden(true)
    }
}

/// Soft white card with a pink hairline and a blush shadow.
struct MeowCardModifier: ViewModifier {
    var cornerRadius: CGFloat = MeowTheme.cardRadius

    func body(content: Content) -> some View {
        let shape = RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
        content
            .background(MeowTheme.card, in: shape)
            .overlay(shape.stroke(MeowTheme.cardBorder.opacity(0.7), lineWidth: 1))
            .shadow(color: MeowTheme.strawberry.opacity(0.10), radius: 12, x: 0, y: 5)
    }
}

extension View {
    func meowCard(cornerRadius: CGFloat = MeowTheme.cardRadius) -> some View {
        modifier(MeowCardModifier(cornerRadius: cornerRadius))
    }

    func meowScreenBackground() -> some View {
        background { MeowPageBackground() }
    }
}

/// Filled pink-to-peach capsule button used for primary actions.
struct MeowPrimaryButtonStyle: ButtonStyle {
    @Environment(\.isEnabled) private var isEnabled

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(MeowTheme.headlineFont)
            .foregroundStyle(.white)
            .padding(.vertical, 14)
            .padding(.horizontal, 22)
            .frame(maxWidth: .infinity)
            .background(MeowTheme.accentGradient, in: Capsule())
            .shadow(color: MeowTheme.strawberry.opacity(0.28), radius: 10, x: 0, y: 5)
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .opacity(isEnabled ? 1 : 0.45)
            .animation(.spring(response: 0.25, dampingFraction: 0.72), value: configuration.isPressed)
    }
}

/// Pale capsule button for secondary actions.
struct MeowSoftButtonStyle: ButtonStyle {
    @Environment(\.isEnabled) private var isEnabled

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(MeowTheme.bodyFont.weight(.semibold))
            .foregroundStyle(MeowTheme.roseInk)
            .padding(.vertical, 12)
            .padding(.horizontal, 18)
            .background(MeowTheme.strawberry.opacity(0.12), in: Capsule())
            .overlay(Capsule().stroke(MeowTheme.strawberry.opacity(0.25), lineWidth: 1))
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .opacity(isEnabled ? 1 : 0.45)
            .animation(.spring(response: 0.25, dampingFraction: 0.72), value: configuration.isPressed)
    }
}

/// Friendly empty / placeholder state with Sugar and rounded copy.
struct MeowEmptyState: View {
    var mood: MascotMood = .sleepy
    let title: String
    let message: String

    var body: some View {
        VStack(spacing: 14) {
            CatMascotView(mood: mood, size: 112)
            Text(title)
                .font(MeowTheme.sectionTitleFont)
                .foregroundStyle(MeowTheme.textPrimary)
                .multilineTextAlignment(.center)
            Text(message)
                .font(MeowTheme.bodyFont)
                .foregroundStyle(MeowTheme.textSecondary)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(.horizontal, 32)
        .padding(.vertical, 28)
        .frame(maxWidth: .infinity)
    }
}
