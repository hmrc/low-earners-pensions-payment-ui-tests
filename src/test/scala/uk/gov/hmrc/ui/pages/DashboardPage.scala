/*
 * Copyright 2026 HM Revenue & Customs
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

import org.openqa.selenium.By
import org.scalatest.matchers.should.Matchers.shouldBe
import org.slf4j.LoggerFactory
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import scala.jdk.CollectionConverters._

object DashboardPage extends BasePage {

  private val path                   = "payments"
  private val pageHeadingLocator: By = By.cssSelector("h1.govuk-heading-l")

  // Available Payments Table
  private val availablePaymentsInset: By                  = By.cssSelector("div.govuk-inset-text")
  private val availablePaymentsTableCaption: By           = By.cssSelector("h2.govuk-heading-m:nth-of-type(1)")
  private val availablePaymentsColumns: By                = By.cssSelector("#dashboard_table_available_payments thead tr th")
  private val availablePaymentsRows: By                   = By.cssSelector("#dashboard_table_available_payments tbody tr")
  private val availablePaymentsTaxYearHeader: By          = By.id("dashboard_table_available_payments_header_taxYear")
  private val availablePaymentsAmountHeader: By           = By.id("dashboard_table_available_payments_header_amount")
  private val availablePaymentsAvailableUntilHeader: By   =
    By.id("dashboard_table_available_payments_header_availableUntil")
  private val availablePaymentsStatusHeader: By           = By.id("dashboard_table_available_payments_header_status")
  private val availablePaymentsAvailableTag: By           = By.cssSelector("strong.govuk-tag--blue")
  private val availablePaymentsSuspendedTag: By           = By.cssSelector("strong.govuk-tag--yellow")
  private val availablePaymentsInsetTextLocator: By       = By.cssSelector("div.govuk-inset-text")
  private val availablePaymentsTotalPaymentsParagraph: By = By.cssSelector("p.govuk-body:nth-of-type(1)")
  private val availablePaymentsTotalPaymentsAmount: By    = By.cssSelector("strong.govuk-\\!-font-weight-bold")
  private val availablePaymentsBankDetailsText: By        = By.cssSelector("p.govuk-body.govuk-\\!-margin-bottom-6")

  // Payment History Table
  private val cancelledCountInsetLink: By            = By.cssSelector("div.govuk-inset-text strong.govuk-\\!-font-weight-bold")
  private val paymentHistoryTableCaption: By         = By.cssSelector("h2.govuk-heading-m:nth-of-type(2)")
  private val paymentHistoryColumns: By              = By.cssSelector("#dashboard_table_payment_history thead tr th")
  private val paymentHistoryRows: By                 = By.cssSelector("#dashboard_table_payment_history tbody tr")
  private val paymentHistoryTaxYearHeader: By        = By.id("dashboard_table_payment_history_header_taxYear")
  private val paymentHistoryAmountHeader: By         = By.id("dashboard_table_payment_history_header_amount")
  private val paymentHistoryDateAcceptedHeader: By   = By.id("dashboard_table_payment_history_header_dateAccepted")
  private val paymentHistoryStatusHeader: By         = By.id("dashboard_table_payment_history_header_status")
  private val paymentHistoryActionHeader: By         = By.id("dashboard_table_payment_history_header_action")
  private val paymentHistoryParagraphTextLocator: By =
    By.xpath("//p[contains(@class, 'govuk-body')][contains(., 'previous payments')]")

  private final val MaxAllowedDaysDifference: Int = 10

  private val bannerTitleLocator: By  = By.id("govuk-notification-banner-title")
  private val logger                  = LoggerFactory.getLogger(getClass.getName)
  private val acceptButtonLocator: By = By.cssSelector("#continue-button")

  private def checkCalculationLinkLocator1(paymentId: String): By =
    By.cssSelector(s"a[href*='${BreakdownPage.fullUrl}?id=$paymentId']")

  private def checkCalculationLinkLocator(paymentId: String): By = {
    val target = s"${baseUrl.stripSuffix("/")}/${BreakdownPage.path.stripPrefix("/")}"
    By.cssSelector(s"a[href*='$target?id=$paymentId']")
  }

  def actionButtonText: String = getText(acceptButtonLocator)

  def clickActionButton(): Unit =
    click(acceptButtonLocator)

  def checkJourneyUrl(): Unit =
    super.checkJourneyUrl(path)

  def pageHeadingText: String = getText(pageHeadingLocator).trim

  def availablePaymentsTableCaptionText: String         =
    getText(availablePaymentsTableCaption).trim
  def availablePaymentsTaxYearHeaderText: String        =
    getText(availablePaymentsTaxYearHeader).trim
  def availablePaymentsAmountHeaderText: String         =
    getText(availablePaymentsAmountHeader).trim
  def availablePaymentsAvailableUntilHeaderText: String =
    getText(availablePaymentsAvailableUntilHeader).trim
  def availablePaymentsStatusHeaderText: String         =
    getText(availablePaymentsStatusHeader).trim

  def availablePaymentsTableRows: List[List[String]] = getTableRows(availablePaymentsRows)
  def availablePaymentsTableRowCount: Int            = getTableRowCount(availablePaymentsRows)
  def availablePaymentsTableColumnCount: Int         = getTableColumnCount(availablePaymentsColumns)

  // Specific column value by row index
  def availablePaymentsTaxYear(rowIndex: Int): String        = availablePaymentsTableRows(rowIndex)(0)
  def availablePaymentsAmount(rowIndex: Int): String         = availablePaymentsTableRows(rowIndex)(1)
  def availablePaymentsAvailableUntil(rowIndex: Int): String = availablePaymentsTableRows(rowIndex)(2)
  def availablePaymentsStatus(rowIndex: Int): String         = availablePaymentsTableRows(rowIndex)(3)

  def availablePaymentsIsAvailable(rowIndex: Int): Boolean =
    hasElementInRow(availablePaymentsRows, rowIndex, availablePaymentsAvailableTag)
  def availablePaymentsIsSuspended(rowIndex: Int): Boolean =
    hasElementInRow(availablePaymentsRows, rowIndex, availablePaymentsSuspendedTag)

  def availablePaymentsTotalPaymentsText: String       = getText(availablePaymentsTotalPaymentsParagraph)
  def availablePaymentsInsetMessage: String            = getText(availablePaymentsInsetTextLocator)
  def availablePaymentsTotalPaymentsAmountText: String = getText(availablePaymentsTotalPaymentsAmount)
  def availablePaymentsBankDetailsMessage: String      = getText(availablePaymentsBankDetailsText)

  def availablePaymentsInsetText: String = getText(availablePaymentsInset)

  def paymentHistoryTableCaptionText: String       = getText(paymentHistoryTableCaption).trim
  def paymentHistoryTaxYearHeaderText: String      = getText(paymentHistoryTaxYearHeader).trim
  def paymentHistoryAmountHeaderText: String       = getText(paymentHistoryAmountHeader).trim
  def paymentHistoryDateAcceptedHeaderText: String = getText(paymentHistoryDateAcceptedHeader).trim
  def paymentHistoryStatusHeaderText: String       = getText(paymentHistoryStatusHeader).trim
  def paymentHistoryActionHeaderText: String       = getText(paymentHistoryActionHeader).trim
  def paymentHistoryParagraphText: String          = getText(paymentHistoryParagraphTextLocator).trim

  def paymentHistoryTableRows: List[List[String]]    = getTableRows(paymentHistoryRows)
  def paymentHistoryTableRowCount: Int               = getTableRowCount(paymentHistoryRows)
  def paymentHistoryTableColumns: List[List[String]] = getTableRows(paymentHistoryColumns)
  def paymentHistoryTableColumnCount: Int            = getTableColumnCount(paymentHistoryColumns)

  // Specific column value by row index
  def paymentHistoryTaxYear(rowIndex: Int): String      = paymentHistoryTableRows(rowIndex)(0)
  def paymentHistoryAmount(rowIndex: Int): String       = paymentHistoryTableRows(rowIndex)(1)
  def paymentHistoryDateAccepted(rowIndex: Int): String = paymentHistoryTableRows(rowIndex)(2)
  def paymentHistoryStatus(rowIndex: Int): String       = paymentHistoryTableRows(rowIndex)(3)
  def paymentHistoryAction(rowIndex: Int): String       = paymentHistoryTableRows(rowIndex)(4)

  def isAcceptButtonDisplayed: Boolean =
    // findElements returns a List; if empty, the element doesn't exist on the page
    driver.findElements(acceptButtonLocator).asScala.nonEmpty

  def cancelledCountText: String = getText(cancelledCountInsetLink)

  private def insetTextContaining(snippet: String): By =
    By.xpath(s"//div[contains(@class,'govuk-inset-text') and contains(normalize-space(.), '$snippet')]")

  def cancelledInsetText: String =
    getText(insetTextContaining("we have cancelled"))

  def paidStatusInsetText: String =
    getText(insetTextContaining("Payments with the"))

  def suspendedStatusInsetText: String =
    getText(insetTextContaining("suspended")) // Adjust snippet to match your suspended text

  // Helper to safely check if a specific inset text block is visible
  def isSuspendedInsetTextDisplayed: Boolean =
    isElementPresent(insetTextContaining("suspended"))

  def clickCheckCalculationLink(id: String): Unit =
    click(checkCalculationLinkLocator(id))

  def verifyLockoutBanner(): Unit = {
    // 1. Verify the Banner Title is exactly "Important"
    val actualBannerTitle = driver.findElement(bannerTitleLocator).getText.trim
    logger.info(s"[BARS LOCKOUT] Banner Title found: '$actualBannerTitle'")
    actualBannerTitle shouldBe "Important"
  }

  // Inside DashboardPage or BasePage:
  def isDateWithinTheTimeFrame(dateString: String): Boolean = {
    val formatter  = DateTimeFormatter.ofPattern("d MMMM yyyy")
    val parsedDate = LocalDate.parse(dateString.trim, formatter)
    val today      = LocalDate.now()
    val diffInDays = ChronoUnit.DAYS.between(parsedDate, today)

    // Asserts date is not in the future and strictly less than MaxAllowedDaysDifference
    diffInDays >= 0 && diffInDays < MaxAllowedDaysDifference
  }
}
