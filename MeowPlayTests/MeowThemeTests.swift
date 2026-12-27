import SwiftUI
import UIKit
import XCTest
@testable import MeowPlay

final class MeowThemeTests: XCTestCase {
    func testMascotMoodHasEightDistinctCases() {
        let moods = MascotMood.allCases
        XCTAssertEqual(moods.count, 8)
        XCTAssertEqual(
            Set(moods.map(\.rawValue)),
            ["happy", "wink", "love", "sleepy", "curious", "shocked", "smug", "eating"]
        )
        XCTAssertEqual(Set(moods.map(\.id)).count, 8)
    }

    func testEveryMascotMoodCanBeRenderedBySugar() {
        for mood in MascotMood.allCases {
            let mascot = CatMascotView(mood: mood, size: 96)
            XCTAssertEqual(mascot.mood, mood)
            XCTAssertEqual(mascot.size, 96)
        }
    }

    func testEverySoundCategoryHasATintedColour() {
        let categories = SoundCategory.allCases
        XCTAssertEqual(categories.count, 8)
        let resolved = Set(categories.map { category in
            let components = Self.rgb(MeowTheme.categoryColor(category))
            return "\(components.0)-\(components.1)-\(components.2)"
        })
        XCTAssertEqual(resolved.count, categories.count)
    }

    private static func rgb(_ color: Color) -> (Int, Int, Int) {
        let traits = UITraitCollection(userInterfaceStyle: .light)
        let uiColor = UIColor(color).resolvedColor(with: traits)
        var red: CGFloat = 0
        var green: CGFloat = 0
        var blue: CGFloat = 0
        var alpha: CGFloat = 0
        uiColor.getRed(&red, green: &green, blue: &blue, alpha: &alpha)
        return (Int((red * 255).rounded()), Int((green * 255).rounded()), Int((blue * 255).rounded()))
    }

    func testThemeShapeAndTypeTokensAreStable() {
        XCTAssertEqual(MeowTheme.cardRadius, 22)
        XCTAssertEqual(MeowTheme.sheetRadius, 28)
        XCTAssertEqual(MeowTheme.titleFont, MeowTheme.font(28, .heavy))
        XCTAssertEqual(MeowTheme.bodyFont, MeowTheme.font(15, .medium))
    }
}
