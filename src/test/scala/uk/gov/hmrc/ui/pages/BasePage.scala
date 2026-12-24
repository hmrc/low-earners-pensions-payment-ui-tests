/*
 * Copyright 2023 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.ui.pages

import uk.gov.hmrc.selenium.component.PageObject
import uk.gov.hmrc.selenium.webdriver.Driver

import java.time.Duration
import org.openqa.selenium.support.ui.{ExpectedConditions, FluentWait, Wait, WebDriverWait}
import uk.gov.hmrc.configuration.TestEnvironment
import org.openqa.selenium.By
import org.openqa.selenium.WebDriver
import org.scalatest.matchers.must.Matchers.include
import org.scalatest.matchers.should.Matchers.should

import java.net.URI
import scala.jdk.CollectionConverters.*
import org.openqa.selenium.support.ui.{ExpectedConditions, WebDriverWait}
import java.time.Duration
import scala.util.Try

trait BasePage extends PageObject {

  protected def driver: WebDriver = Driver.instance
  protected val baseUrl: String   =
    TestEnvironment.url("low-earners-pensions-payment-frontend")

  protected val servicePath: String = new URI(baseUrl).getPath

  def currentUrl: String   = driver.getCurrentUrl
  def currentTitle: String = driver.getTitle

  private val backButtonLocator: By                 = By.cssSelector(".govuk-back-link")
  private val signOutLocator: By                    = By.linkText("Sign out")
  private val reportTechnicalProblemLinkLocator: By =
    By.cssSelector("a.hmrc-report-technical-issue[href*='contact/report-technical-problem']")
  private val acceptCookiesButton: By               = By.cssSelector("button[value='accept']")
  private val rejectCookiesButton: By               = By.cssSelector("button[value='reject']")
  private val hideCookieMessageButton: By           = By.xpath("//button[normalize-space()='Hide cookies message']")

  def reportTechnicalProblemText: String = getText(reportTechnicalProblemLinkLocator).trim
  def reportTechnicalProblemHref: String = getLinkHref(reportTechnicalProblemLinkLocator)

  def fluentWait: Wait[WebDriver] = new FluentWait[WebDriver](Driver.instance)
    .withTimeout(Duration.ofSeconds(3))
    .pollingEvery(Duration.ofMillis(200))

  def waitForElement(by: By): Unit =
    new FluentWait(Driver.instance).until(ExpectedConditions.presenceOfElementLocated(by))

  def assertTitle(expectedPageTitle: String): Unit =
    fluentWait.until(ExpectedConditions.titleIs(expectedPageTitle))

  def assertTitle(firstExpectedTitle: String, secondExpectedTitle: String, thirdExpectedTitle: String): Unit =
    fluentWait.until(
      ExpectedConditions.or(
        ExpectedConditions.titleIs(firstExpectedTitle),
        ExpectedConditions.titleIs(secondExpectedTitle),
        ExpectedConditions.titleIs(thirdExpectedTitle)
      )
    )

  def isAcceptCookiesButtonDisplayed: Boolean =
    driver.findElements(acceptCookiesButton).asScala.exists(_.isDisplayed)

  def isRejectCookiesButtonDisplayed: Boolean =
    driver.findElements(rejectCookiesButton).asScala.exists(_.isDisplayed)

  def isHideCookiesButtonDisplayed: Boolean =
    driver.findElements(hideCookieMessageButton).asScala.exists(_.isDisplayed)

  def dismissCookieBannerIfPresent(): Unit = {
    driver.findElements(rejectCookiesButton).asScala.find(_.isDisplayed).foreach { rejectBtn =>
      rejectBtn.click()
      Try {
        new WebDriverWait(driver, Duration.ofSeconds(5))
          .until(ExpectedConditions.elementToBeClickable(hideCookieMessageButton))
      }
    }
    driver.findElements(hideCookieMessageButton).asScala.find(_.isDisplayed).foreach { hideBtn =>
      hideBtn.click()
    }
  }

  def checkJourneyUrl(page: String): Unit =
    dismissCookieBannerIfPresent()
    val url = s"$baseUrl/$page"
    fluentWait.until(ExpectedConditions.urlContains(url))
    getCurrentUrl.startsWith(url)

  protected def getText(locator: By, index: Int): String =
    driver
      .findElements(locator)
      .asScala
      .map(_.getText.trim)
      .toList
      .lift(index)
      .getOrElse(throw new NoSuchElementException(s"No paragraph found at index $index"))

  def goToPage(path: String): Unit =
    val url = s"$baseUrl/$path"
    get(url)

  def reportPageNotWorkingProperly(): Unit =
    click(reportTechnicalProblemLinkLocator)

  // All rows from tbody
  def getTableRows(tableLocator: By): List[List[String]] =
    driver
      .findElements(tableLocator)
      .asScala
      .map { row =>
        row
          .findElements(By.cssSelector("td, th"))
          .asScala
          .map(_.getText.trim)
          .toList
      }
      .toList

  def getTableRowCount(tableLocator: By): Int =
    getTableRows(tableLocator).size

  def getTableHeaders(tableLocator: By): List[String] =
    driver
      .findElements(tableLocator) // locator should point at the th elements directly
      .asScala
      .map(_.getText.trim)
      .toList

  def getTableColumnCount(tableLocator: By): Int =
    getTableRows(tableLocator).size

  def hasElementInRow(tableLocator: By, rowIndex: Int, elementLocator: By): Boolean =
    driver
      .findElements(tableLocator)
      .asScala
      .apply(rowIndex)
      .findElements(elementLocator)
      .asScala
      .nonEmpty

  def getWindowCount: Int = driver.getWindowHandles.size

  /** Switches to a newly opened tab, executes a block (e.g. get URL, check title, assert content), and safely switches
    * focus back to the original window (optionally closing the new tab).
    */
  def switchToNewTabAndExecute[A](closeTab: Boolean = false)(block: => A): A = {
    val originalWindow = driver.getWindowHandle
    val newTab         = driver.getWindowHandles.asScala
      .find(_ != originalWindow)
      .getOrElse(throw new NoSuchElementException("No new tab found!"))

    driver.switchTo().window(newTab)
    try block // Executes driver.getCurrentUrl, driver.getTitle, or any assertion
    finally {
      if (closeTab) driver.close()
      driver.switchTo().window(originalWindow)
    }
  }

  /** Switches driver context to the newly opened tab and stays there.
    */
  def switchToNewTab(): Unit = {
    val originalWindow = driver.getWindowHandle
    val newTab         = driver.getWindowHandles.asScala
      .find(_ != originalWindow)
      .getOrElse(throw new NoSuchElementException("No new tab handle found!"))

    driver.switchTo().window(newTab)
  }

  /** Optional helper to switch back to the primary (first) window
    */
  def switchToMainWindow(): Unit = {
    val firstWindow = driver.getWindowHandles.asScala.headOption
      .getOrElse(throw new NoSuchElementException("No main window handle found!"))

    driver.switchTo().window(firstWindow)
  }

  def isLocalEnvironment: Boolean =
    Option(System.getProperty("environment")).contains("local")

  def getLinkHref(locator: By): String = {
    val wait = new WebDriverWait(driver, Duration.ofSeconds(5))
    wait.until(ExpectedConditions.presenceOfElementLocated(locator)).getAttribute("href")
  }

  def goToPTAPageandValidate(): Unit = {
    val targetHref         = getLinkHref(backButtonLocator)
    val expectedUrlSnippet = "paperless"
    targetHref should include("personal-account")

//    if (isLocalEnvironment) {
//      // Local Mode: Validate the link destination without performing the click that crashes Firefox
//      targetHref should include("personal-account")
//    } else {
//      // CI/Staging Mode: Perform the full click and wait for navigation
//      val wait = new WebDriverWait(driver, Duration.ofSeconds(5))
//      wait.until((d: org.openqa.selenium.WebDriver) => d.getCurrentUrl.contains(expectedUrlSnippet))
//      currentUrl should include(expectedUrlSnippet)
//    }
  }

  def goBackToPreviousPage(): Unit =
    click(backButtonLocator)

  def clearField(locator: By): Unit =
    driver.findElement(locator).clear()

  def isElementPresent(locator: By): Boolean =
    try
      driver.findElement(locator)
      true
    catch case _: NoSuchElementException => false

  def setText(locator: By, textValue: String): Unit = {
    clearField(locator)
    sendKeys(locator, textValue)
  }

  def signOut(): Unit =
    click(signOutLocator)
}
