import SwiftUI

enum MascotMood: String, CaseIterable, Identifiable {
    case happy
    case wink
    case love
    case sleepy
    case curious
    case shocked
    case smug
    case eating

    var id: String { rawValue }
}

/// Sugar (糖霜) — a silver shaded British Shorthair drawn entirely with SwiftUI
/// shapes. Silver tips fade into a warm white coat, with copper eyes and dark
/// eyeliner. No bitmap assets, so it stays sharp at every size.
struct CatMascotView: View {
    var mood: MascotMood = .happy
    var size: CGFloat = 96
    var animated: Bool = false

    @State private var appeared = false

    private static let fur = Color(hex: 0xF7F4EF)
    private static let shade = Color(hex: 0xA7A6B0)
    private static let ink = Color(hex: 0x3A2A33)
    private static let copper = Color(hex: 0xE3A33C)
    private static let pupil = Color(hex: 0x3C3540)
    private static let pink = Color(hex: 0xF4A9B8)
    private static let rose = Color(hex: 0xFF6F91)
    private static let zzz = Color(hex: 0x8A7680)

    var body: some View {
        Canvas { context, canvasSize in
            let side = min(canvasSize.width, canvasSize.height)
            guard side > 0 else { return }
            let scale = side / 100
            context.translateBy(
                x: (canvasSize.width - side) / 2,
                y: (canvasSize.height - side) / 2
            )
            context.scaleBy(x: scale, y: scale)
            drawMascot(in: &context)
        }
        .frame(width: size, height: size)
        .scaleEffect(animated && !appeared ? 0.9 : 1)
        .opacity(animated && !appeared ? 0 : 1)
        .onAppear {
            guard animated else {
                appeared = true
                return
            }
            withAnimation(.spring(response: 0.38, dampingFraction: 0.68)) {
                appeared = true
            }
        }
        .accessibilityHidden(true)
    }

    // MARK: - Whole cat (coordinates are 0...100)

    private func drawMascot(in context: inout GraphicsContext) {
        let fur = Self.fur
        let shade = Self.shade
        let ink = Self.ink
        let pink = Self.pink

        // Tail peeking out behind the body.
        var tail = Path()
        tail.move(to: CGPoint(x: 73, y: 88))
        tail.addCurve(
            to: CGPoint(x: 92, y: 68),
            control1: CGPoint(x: 87, y: 92),
            control2: CGPoint(x: 95, y: 82)
        )
        context.stroke(tail, with: .color(ink), style: StrokeStyle(lineWidth: 11.5, lineCap: .round))
        context.stroke(tail, with: .color(fur), style: StrokeStyle(lineWidth: 8.2, lineCap: .round))
        var tailTip = Path()
        tailTip.move(to: CGPoint(x: 87, y: 76))
        tailTip.addCurve(
            to: CGPoint(x: 92, y: 68),
            control1: CGPoint(x: 90, y: 73),
            control2: CGPoint(x: 93, y: 70)
        )
        context.stroke(tailTip, with: .color(shade), style: StrokeStyle(lineWidth: 8.2, lineCap: .round))

        // Body bust with a silver saddle fading into white chest fluff.
        let bodyPath = Path(ellipseIn: CGRect(x: 19, y: 72, width: 62, height: 30))
        context.fill(bodyPath, with: .color(fur))
        context.drawLayer { layer in
            layer.clip(to: bodyPath)
            layer.fill(
                Path(CGRect(x: 16, y: 62, width: 68, height: 28)),
                with: .linearGradient(
                    Gradient(colors: [shade.opacity(0.82), shade.opacity(0.0)]),
                    startPoint: CGPoint(x: 50, y: 66),
                    endPoint: CGPoint(x: 50, y: 88)
                )
            )
        }
        context.fill(
            Path(ellipseIn: CGRect(x: 36, y: 80, width: 28, height: 20)),
            with: .color(Color.white.opacity(0.92))
        )
        context.stroke(bodyPath, with: .color(ink), lineWidth: 1.8)

        // Front paws.
        for x in [CGFloat(33), CGFloat(67)] {
            let paw = Path(ellipseIn: CGRect(x: x - 7, y: 88, width: 14, height: 10))
            context.fill(paw, with: .color(fur))
            context.stroke(paw, with: .color(ink), lineWidth: 1.6)
            var toes = Path()
            toes.move(to: CGPoint(x: x - 2.2, y: 93))
            toes.addLine(to: CGPoint(x: x - 2.2, y: 97))
            toes.move(to: CGPoint(x: x + 2.2, y: 93))
            toes.addLine(to: CGPoint(x: x + 2.2, y: 97))
            context.stroke(
                toes,
                with: .color(ink.opacity(0.5)),
                style: StrokeStyle(lineWidth: 1, lineCap: .round)
            )
        }

        // Ears.
        var leftEar = Path()
        leftEar.move(to: CGPoint(x: 22, y: 44))
        leftEar.addLine(to: CGPoint(x: 18.5, y: 19))
        leftEar.addQuadCurve(to: CGPoint(x: 25, y: 15.5), control: CGPoint(x: 18, y: 13.5))
        leftEar.addLine(to: CGPoint(x: 44, y: 27))
        leftEar.closeSubpath()
        context.fill(leftEar, with: .color(fur))
        context.drawLayer { layer in
            layer.clip(to: leftEar)
            layer.fill(
                Path(ellipseIn: CGRect(x: 12, y: 8, width: 34, height: 22)),
                with: .color(shade.opacity(0.65))
            )
        }
        var leftInner = Path()
        leftInner.move(to: CGPoint(x: 24, y: 36))
        leftInner.addLine(to: CGPoint(x: 22, y: 22))
        leftInner.addLine(to: CGPoint(x: 35, y: 29))
        leftInner.closeSubpath()
        context.fill(leftInner, with: .color(pink.opacity(0.9)))
        context.stroke(leftEar, with: .color(ink), lineWidth: 1.8)

        var rightEar = Path()
        rightEar.move(to: CGPoint(x: 78, y: 44))
        rightEar.addLine(to: CGPoint(x: 81.5, y: 19))
        rightEar.addQuadCurve(to: CGPoint(x: 75, y: 15.5), control: CGPoint(x: 82, y: 13.5))
        rightEar.addLine(to: CGPoint(x: 56, y: 27))
        rightEar.closeSubpath()
        context.fill(rightEar, with: .color(fur))
        context.drawLayer { layer in
            layer.clip(to: rightEar)
            layer.fill(
                Path(ellipseIn: CGRect(x: 54, y: 8, width: 34, height: 22)),
                with: .color(shade.opacity(0.65))
            )
        }
        var rightInner = Path()
        rightInner.move(to: CGPoint(x: 76, y: 36))
        rightInner.addLine(to: CGPoint(x: 78, y: 22))
        rightInner.addLine(to: CGPoint(x: 65, y: 29))
        rightInner.closeSubpath()
        context.fill(rightInner, with: .color(pink.opacity(0.9)))
        context.stroke(rightEar, with: .color(ink), lineWidth: 1.8)

        // Head: round and plush with silver shading on the crown.
        let headPath = Path(ellipseIn: CGRect(x: 18, y: 22, width: 64, height: 56))
        context.fill(headPath, with: .color(fur))
        context.drawLayer { layer in
            layer.clip(to: headPath)
            layer.fill(
                Path(CGRect(x: 14, y: 16, width: 72, height: 40)),
                with: .linearGradient(
                    Gradient(colors: [shade.opacity(0.85), shade.opacity(0.0)]),
                    startPoint: CGPoint(x: 50, y: 23),
                    endPoint: CGPoint(x: 50, y: 54)
                )
            )
            var stripes = Path()
            stripes.move(to: CGPoint(x: 45.5, y: 31))
            stripes.addLine(to: CGPoint(x: 47, y: 37))
            stripes.move(to: CGPoint(x: 50, y: 29.5))
            stripes.addLine(to: CGPoint(x: 50, y: 36.5))
            stripes.move(to: CGPoint(x: 54.5, y: 31))
            stripes.addLine(to: CGPoint(x: 53, y: 37))
            layer.stroke(
                stripes,
                with: .color(shade.opacity(0.75)),
                style: StrokeStyle(lineWidth: 1.6, lineCap: .round)
            )
        }
        context.stroke(headPath, with: .color(ink), lineWidth: 1.8)

        // Blush and whiskers.
        for x in [CGFloat(31), CGFloat(69)] {
            context.fill(
                Path(ellipseIn: CGRect(x: x - 5, y: 60, width: 10, height: 6)),
                with: .color(pink.opacity(0.32))
            )
        }
        var whiskers = Path()
        whiskers.move(to: CGPoint(x: 29, y: 61))
        whiskers.addLine(to: CGPoint(x: 13, y: 58))
        whiskers.move(to: CGPoint(x: 29, y: 65))
        whiskers.addLine(to: CGPoint(x: 12, y: 65))
        whiskers.move(to: CGPoint(x: 29, y: 69))
        whiskers.addLine(to: CGPoint(x: 14, y: 72))
        whiskers.move(to: CGPoint(x: 71, y: 61))
        whiskers.addLine(to: CGPoint(x: 87, y: 58))
        whiskers.move(to: CGPoint(x: 71, y: 65))
        whiskers.addLine(to: CGPoint(x: 88, y: 65))
        whiskers.move(to: CGPoint(x: 71, y: 69))
        whiskers.addLine(to: CGPoint(x: 86, y: 72))
        context.stroke(
            whiskers,
            with: .color(ink.opacity(0.55)),
            style: StrokeStyle(lineWidth: 0.9, lineCap: .round)
        )

        drawEyes(in: &context)
        drawNose(in: &context)
        drawMouth(in: &context)
        drawMoodAccessories(in: &context)
    }

    // MARK: - Eyes

    private func drawEyes(in context: inout GraphicsContext) {
        let left = CGPoint(x: 38, y: 51)
        let right = CGPoint(x: 62, y: 51)

        switch mood {
        case .happy:
            drawHappyEye(&context, at: left)
            drawHappyEye(&context, at: right)
        case .wink:
            drawHappyEye(&context, at: left)
            drawOpenEye(&context, at: right, eyeWidth: 11.4, eyeHeight: 12.2, pupilWidth: 4.4)
        case .love:
            drawHeart(&context, in: CGRect(x: left.x - 6.5, y: left.y - 6.5, width: 13, height: 13))
            drawHeart(&context, in: CGRect(x: right.x - 6.5, y: right.y - 6.5, width: 13, height: 13))
        case .sleepy:
            drawOpenEye(&context, at: left, eyeWidth: 11.4, eyeHeight: 11.2, pupilWidth: 4.2, lidFraction: 0.5)
            drawOpenEye(&context, at: right, eyeWidth: 11.4, eyeHeight: 11.2, pupilWidth: 4.2, lidFraction: 0.5)
        case .curious:
            drawOpenEye(&context, at: left, eyeWidth: 12.2, eyeHeight: 13, pupilWidth: 4.2, pupilDX: 0.8)
            drawOpenEye(&context, at: right, eyeWidth: 12.8, eyeHeight: 13.6, pupilWidth: 4.4, pupilDX: 0.8)
            var brow = Path()
            brow.move(to: CGPoint(x: 56.5, y: 40.5))
            brow.addQuadCurve(to: CGPoint(x: 69.5, y: 41.5), control: CGPoint(x: 63, y: 37.5))
            context.stroke(
                brow,
                with: .color(Self.ink),
                style: StrokeStyle(lineWidth: 1.8, lineCap: .round)
            )
        case .shocked:
            drawOpenEye(&context, at: left, eyeWidth: 13, eyeHeight: 13.4, pupilWidth: 2.8)
            drawOpenEye(&context, at: right, eyeWidth: 13, eyeHeight: 13.4, pupilWidth: 2.8)
        case .smug:
            drawOpenEye(&context, at: left, eyeWidth: 11.4, eyeHeight: 11.2, pupilWidth: 4.2, lidFraction: 0.45)
            drawOpenEye(&context, at: right, eyeWidth: 11.4, eyeHeight: 11.2, pupilWidth: 4.2, lidFraction: 0.45)
        case .eating:
            drawHappyEye(&context, at: left)
            drawHappyEye(&context, at: right)
        }
    }

    private func drawOpenEye(
        in context: inout GraphicsContext,
        at c: CGPoint,
        eyeWidth: CGFloat,
        eyeHeight: CGFloat,
        pupilWidth: CGFloat,
        pupilDX: CGFloat = 0,
        lidFraction: CGFloat? = nil
    ) {
        let rx = eyeWidth / 2
        let ry = eyeHeight / 2
        let rect = CGRect(x: c.x - rx, y: c.y - ry, width: eyeWidth, height: eyeHeight)
        let eyePath = Path(ellipseIn: rect)

        context.fill(eyePath, with: .color(Self.copper))
        context.drawLayer { layer in
            layer.clip(to: eyePath)
            layer.fill(
                Path(ellipseIn: CGRect(
                    x: c.x - pupilWidth / 2 + pupilDX,
                    y: c.y - ry + 0.7,
                    width: pupilWidth,
                    height: eyeHeight - 1.4
                )),
                with: .color(Self.pupil)
            )
            let glintSide = eyeWidth * 0.22
            layer.fill(
                Path(ellipseIn: CGRect(
                    x: c.x - rx * 0.55 + pupilDX,
                    y: c.y - ry * 0.55,
                    width: glintSide,
                    height: glintSide
                )),
                with: .color(Color.white.opacity(0.9))
            )
            if let lidFraction {
                let lidHeight = eyeHeight * lidFraction
                layer.fill(
                    Path(CGRect(x: c.x - rx - 1, y: c.y - ry - 1, width: eyeWidth + 2, height: lidHeight + 1)),
                    with: .color(Self.fur)
                )
            }
        }
        if let lidFraction {
            let lidY = c.y - ry + eyeHeight * lidFraction
            var lid = Path()
            lid.move(to: CGPoint(x: c.x - rx - 0.5, y: lidY))
            lid.addLine(to: CGPoint(x: c.x + rx + 0.5, y: lidY))
            context.stroke(
                lid,
                with: .color(Self.ink),
                style: StrokeStyle(lineWidth: 1.8, lineCap: .round)
            )
        }
        context.stroke(eyePath, with: .color(Self.ink), lineWidth: 1.8)
    }

    private func drawHappyEye(in context: inout GraphicsContext, at c: CGPoint) {
        var path = Path()
        path.move(to: CGPoint(x: c.x - 5.6, y: c.y + 1.8))
        path.addQuadCurve(
            to: CGPoint(x: c.x + 5.6, y: c.y + 1.8),
            control: CGPoint(x: c.x, y: c.y - 4.2)
        )
        context.stroke(
            path,
            with: .color(Self.ink),
            style: StrokeStyle(lineWidth: 2.2, lineCap: .round)
        )
    }

    private func drawHeart(in context: inout GraphicsContext, in rect: CGRect) {
        let w = rect.width
        let h = rect.height
        var path = Path()
        path.move(to: CGPoint(x: rect.midX, y: rect.maxY))
        path.addCurve(
            to: CGPoint(x: rect.minX, y: rect.minY + h * 0.3),
            control1: CGPoint(x: rect.minX + w * 0.25, y: rect.maxY - h * 0.2),
            control2: CGPoint(x: rect.minX, y: rect.minY + h * 0.55)
        )
        path.addCurve(
            to: CGPoint(x: rect.midX, y: rect.minY + h * 0.26),
            control1: CGPoint(x: rect.minX, y: rect.minY),
            control2: CGPoint(x: rect.midX - w * 0.24, y: rect.minY)
        )
        path.addCurve(
            to: CGPoint(x: rect.maxX, y: rect.minY + h * 0.3),
            control1: CGPoint(x: rect.midX + w * 0.24, y: rect.minY),
            control2: CGPoint(x: rect.maxX, y: rect.minY)
        )
        path.addCurve(
            to: CGPoint(x: rect.midX, y: rect.maxY),
            control1: CGPoint(x: rect.maxX, y: rect.minY + h * 0.55),
            control2: CGPoint(x: rect.minX + w * 0.75, y: rect.maxY - h * 0.2)
        )
        path.closeSubpath()
        context.fill(path, with: .color(Self.rose))
    }

    // MARK: - Nose and mouth

    private func drawNose(in context: inout GraphicsContext) {
        var nose = Path()
        nose.move(to: CGPoint(x: 46.6, y: 58))
        nose.addQuadCurve(to: CGPoint(x: 53.4, y: 58), control: CGPoint(x: 50, y: 56.6))
        nose.addQuadCurve(to: CGPoint(x: 50, y: 62.4), control: CGPoint(x: 51.6, y: 61.4))
        nose.addQuadCurve(to: CGPoint(x: 46.6, y: 58), control: CGPoint(x: 48.4, y: 61.4))
        nose.closeSubpath()
        context.fill(nose, with: .color(Self.pink))
        context.stroke(
            nose,
            with: .color(Self.ink),
            style: StrokeStyle(lineWidth: 1.1, lineJoin: .round)
        )
    }

    private func drawMouth(in context: inout GraphicsContext) {
        switch mood {
        case .shocked:
            let mouth = Path(ellipseIn: CGRect(x: 46.6, y: 65, width: 6.8, height: 8))
            context.fill(mouth, with: .color(Self.ink))
            context.fill(
                Path(ellipseIn: CGRect(x: 48.2, y: 67.4, width: 3.6, height: 4)),
                with: .color(Self.pink)
            )
        case .smug:
            drawSmile(&context, smirk: true)
        case .sleepy:
            drawSmile(&context)
            let breath = Path(ellipseIn: CGRect(x: 48.2, y: 67, width: 3.6, height: 4.2))
            context.stroke(breath, with: .color(Self.ink.opacity(0.7)), lineWidth: 1.2)
        case .eating:
            drawSmile(&context)
            let tongue = Path(ellipseIn: CGRect(x: 49.2, y: 66.2, width: 7, height: 9))
            context.fill(tongue, with: .color(Color(hex: 0xFF8FA9)))
            context.stroke(tongue, with: .color(Self.ink), lineWidth: 1.1)
            var lick = Path()
            lick.move(to: CGPoint(x: 52.7, y: 67.5))
            lick.addLine(to: CGPoint(x: 52.7, y: 72.5))
            context.stroke(lick, with: .color(Self.ink.opacity(0.6)), lineWidth: 0.9)
        default:
            drawSmile(&context)
        }
    }

    private func drawSmile(in context: inout GraphicsContext, smirk: Bool = false) {
        var path = Path()
        path.move(to: CGPoint(x: 50, y: 62.5))
        path.addLine(to: CGPoint(x: 50, y: 65.5))
        if smirk {
            path.move(to: CGPoint(x: 50, y: 65.5))
            path.addQuadCurve(to: CGPoint(x: 56.5, y: 66.5), control: CGPoint(x: 53.6, y: 70))
            path.move(to: CGPoint(x: 50, y: 65.5))
            path.addQuadCurve(to: CGPoint(x: 45.6, y: 67), control: CGPoint(x: 47.8, y: 68))
        } else {
            path.move(to: CGPoint(x: 50, y: 65.5))
            path.addQuadCurve(to: CGPoint(x: 44.2, y: 67.3), control: CGPoint(x: 48, y: 68.6))
            path.move(to: CGPoint(x: 50, y: 65.5))
            path.addQuadCurve(to: CGPoint(x: 55.8, y: 67.3), control: CGPoint(x: 52, y: 68.6))
        }
        context.stroke(
            path,
            with: .color(Self.ink),
            style: StrokeStyle(lineWidth: 1.6, lineCap: .round)
        )
    }

    // MARK: - Mood accents

    private func drawMoodAccessories(in context: inout GraphicsContext) {
        switch mood {
        case .love:
            drawHeart(&context, in: CGRect(x: 79, y: 13, width: 9, height: 9))
            drawHeart(&context, in: CGRect(x: 88, y: 26, width: 6, height: 6))
        case .shocked:
            var marks = Path()
            marks.move(to: CGPoint(x: 82, y: 19))
            marks.addLine(to: CGPoint(x: 87, y: 12))
            marks.move(to: CGPoint(x: 89, y: 25))
            marks.addLine(to: CGPoint(x: 95, y: 22))
            marks.move(to: CGPoint(x: 76, y: 13))
            marks.addLine(to: CGPoint(x: 77, y: 6))
            context.stroke(
                marks,
                with: .color(Self.ink),
                style: StrokeStyle(lineWidth: 1.8, lineCap: .round)
            )
        case .sleepy:
            var zzz = Path()
            zzz.move(to: CGPoint(x: 80, y: 17))
            zzz.addLine(to: CGPoint(x: 87, y: 17))
            zzz.addLine(to: CGPoint(x: 80, y: 23))
            zzz.addLine(to: CGPoint(x: 87, y: 23))
            zzz.move(to: CGPoint(x: 88, y: 8))
            zzz.addLine(to: CGPoint(x: 92.5, y: 8))
            zzz.addLine(to: CGPoint(x: 88, y: 12))
            zzz.addLine(to: CGPoint(x: 92.5, y: 12))
            context.stroke(
                zzz,
                with: .color(Self.zzz.opacity(0.85)),
                style: StrokeStyle(lineWidth: 1.5, lineCap: .round, lineJoin: .round)
            )
        default:
            break
        }
    }
}

#Preview("Sugar moods") {
    ScrollView {
        LazyVGrid(columns: [GridItem(.adaptive(minimum: 110))], spacing: 18) {
            ForEach(MascotMood.allCases) { mood in
                VStack(spacing: 6) {
                    CatMascotView(mood: mood, size: 110)
                    Text(mood.rawValue)
                        .font(.caption)
                }
            }
        }
        .padding()
    }
    .background(MeowTheme.pageGradient)
}
