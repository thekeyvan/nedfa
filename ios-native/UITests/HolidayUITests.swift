import XCTest

final class HolidayUITests: XCTestCase {
    @MainActor
    func testEventDeepLinkOpensWithoutAccountAndCompletesStory() throws {
        if #available(iOS 18.4, *) {
            continueAfterFailure = false
            let app = XCUIApplication()
            app.open(URL(string: "nl.nedfa://feestdagen")!)
            XCTAssertTrue(app.navigationBars["Feestdagen"].waitForExistence(timeout: 12))
            XCTAssertTrue(app.staticTexts["Jouw eerste oud & nieuw"].exists)
            capture(app, "01-story")
            app.segmentedControls.buttons["Kerst"].tap()
            XCTAssertTrue(app.staticTexts["Kerst in Nederland"].waitForExistence(timeout: 5))
            capture(app, "02-christmas")
            app.segmentedControls.buttons["Oud & nieuw"].tap()
            XCTAssertTrue(app.staticTexts["Oud & nieuw"].exists)
            capture(app, "03-new-year")
            app.segmentedControls.buttons["Verhaal"].tap()

            for step in 0..<6 {
                let choice = app.buttons["holiday-choice-\(step % 2)"]
                scrollTo(choice, in: app)
                choice.tap()
                let next = app.buttons["holiday-next"]
                scrollTo(next, in: app)
                next.tap()
            }
            let title = app.buttons["Speel opnieuw"]
            scrollTo(title, in: app)
            XCTAssertTrue(title.exists)
            capture(app, "04-completion")
        } else {
            throw XCTSkip("Deep link UI test requires a recent iOS simulator.")
        }
    }

    @MainActor
    private func scrollTo(_ element: XCUIElement, in app: XCUIApplication) {
        for _ in 0..<6 {
            if element.isHittable { return }
            app.swipeUp()
        }
        for _ in 0..<6 {
            if element.isHittable { return }
            app.swipeDown()
        }
        XCTAssertTrue(element.isHittable)
    }

    @MainActor
    private func capture(_ app: XCUIApplication, _ name: String) {
        let attachment = XCTAttachment(screenshot: app.screenshot())
        attachment.name = name
        attachment.lifetime = .keepAlways
        add(attachment)
    }
}
