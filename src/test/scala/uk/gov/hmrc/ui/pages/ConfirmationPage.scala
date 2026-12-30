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

import org.openqa.selenium.{By, JavascriptExecutor}
import org.scalatest.Assertion

import scala.jdk.CollectionConverters.*
import java.time.{LocalDate, LocalTime, ZoneId}
import java.time.format.{DateTimeFormatter, DateTimeParseException}
import java.util.Locale
import scala.util.matching.Regex
import org.scalatest.Assertions.{fail, succeed}
import org.scalatest.matchers.should.Matchers.*
import org.openqa.selenium.devtools.DevTools
import org.openqa.selenium.remote.Augmenter
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.text.PDFTextStripper
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.chromium.HasCdp

import java.util.Base64

object ConfirmationPage extends BasePage {

  val path = "bank-details-received"

  private val pageTitle      = "We've received your bank details - Accept your low earner's pension payment - GOV.UK"
  private val govUk          = "GOV.UK"
  private val serviceName    = "Accept your low earner's pension payment"
  private val heading        = "We've received your bank details"
  private val tableHeaders   = Seq("Tax year", "Amount")
  private val submittedLabel = "Submitted on <SUBMITTED_DATE>"
  private val oglNotice      =
    "All content is available under the Open Government Licence v3.0, except where otherwise stated"
  private val crownCopyright = "© Crown copyright"

  private val commonPrintParts: Seq[String] =
    Seq(pageTitle, govUk, serviceName, heading) ++ tableHeaders

  private val footerPrintParts: Seq[String] =
    Seq(submittedLabel, oglNotice, crownCopyright)

  // Headers
  private val pageHeadingLocator: By       = By.cssSelector("main h1")
  private val failedHeadingLocator: By     = By.xpath("//h2[normalize-space(.)='Failed payments']")
  private val successfulHeadingLocator: By = By.xpath("//h2[normalize-space(.)='Successful payments']")
  private val nextStepsHeadingLocator: By  = By.xpath("//h2[normalize-space(.)='What you can do next']")
  private val submittedPattern: Regex      =
    """^Submitted on (\d{1,2} [A-Z][a-z]+ \d{4}) at (\d{2}:\d{2})$""".r

  // Paragraphs (p.govuk-body collection)
  private val bodyParagraphsLocator: By = By.cssSelector("p.govuk-body")

  // Table locators
  private val failedTableRowsLocator: By     = By.cssSelector("#confirmation_table_available_payments tbody tr")
  private val successfulTableRowsLocator: By = By.cssSelector("#confirmation_table_accepted_payments tbody tr")

  private val submittedTextLocator: By        =
    By.xpath("//p[contains(@class,'govuk-body') and contains(normalize-space(.), 'Submitted on ')]")
  private val printThisPageLinkLocator: By    =
    By.cssSelector("a[data-module='hmrc-print-link']")
  private val viewYourPaymentsLinkLocator: By =
    By.cssSelector("a.govuk-link[href*='/accept-your-low-earners-pension-payment/payments']")
  private val feedbackLinkLocator: By         =
    By.xpath(
      "//a[contains(@class,'govuk-link') and contains(normalize-space(.), 'Tell us what you think of this service')]"
    )

  // Getter methods
  def pageHeadingText: String               = getText(pageHeadingLocator).trim
  def failedPaymentsHeadingText: String     = getText(failedHeadingLocator)
  def successfulPaymentsHeadingText: String = getText(successfulHeadingLocator)
  def whatYouCanDoNextHeadingText: String   = getText(nextStepsHeadingLocator)

  def getBodyParagraphText(index: Int): String =
    driver.findElements(bodyParagraphsLocator).asScala(index).getText.trim

  def failedPaymentsTableRows: List[List[String]] = getTableRows(failedTableRowsLocator)

  def failedPaymentsTaxYear(rowIndex: Int): String        = failedPaymentsTableRows(rowIndex)(0)
  def failedPaymentsAvailableUntil(rowIndex: Int): String = failedPaymentsTableRows(rowIndex)(1)
  def failedPaymentsAmount(rowIndex: Int): String         = failedPaymentsTableRows(rowIndex)(2)

  def failedPaymentsRowCount: Int =
    getTableRowCount(failedTableRowsLocator)

  def successfulPaymentsTableRows: List[List[String]] = getTableRows(successfulTableRowsLocator)

  def successfulPaymentsTaxYear(rowIndex: Int): String = successfulPaymentsTableRows(rowIndex)(0)
  def successfulPaymentsAmount(rowIndex: Int): String  = successfulPaymentsTableRows(rowIndex)(1)

  def successfulPaymentsRowCount: Int =
    getTableRowCount(successfulTableRowsLocator)

  def submittedText: String = getText(submittedTextLocator).trim

  def printThisPageText: String = getText(printThisPageLinkLocator).trim

  def printThisPageHref: String = getLinkHref(printThisPageLinkLocator)

  def viewYourPaymentsText: String = getText(viewYourPaymentsLinkLocator).trim

  def viewYourPaymentsHref: String = getLinkHref(viewYourPaymentsLinkLocator)

  def feedbackLinkText: String = getText(feedbackLinkLocator).trim

  def feedbackLinkHref: String = getLinkHref(feedbackLinkLocator)

  def verifySubmittedDateTimeFormat(actualSubmitted: String): Assertion =
    actualSubmitted match {
      case submittedPattern(datePart, timePart) =>
        val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.UK)
        val parsedDate    = LocalDate.parse(datePart, dateFormatter)
        val expectedDate  = LocalDate.now(ZoneId.of("Europe/London"))

        if (parsedDate != expectedDate) {
          fail(s"Expected today's date ($expectedDate), got $parsedDate")
        }

        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.UK)
        try
          LocalTime.parse(timePart, timeFormatter)
        catch {
          case _: DateTimeParseException =>
            fail(s"Expected valid HH:mm (24-hour) time, got '$timePart'")
        }

        succeed
      case other                                =>
        fail(s"Unexpected submitted text format: '$other'")
    }

  def printPageText(): String = {
    val augmented = new Augmenter().augment(driver)
    val params    = Map[String, AnyRef](
      "printBackground" -> java.lang.Boolean.TRUE
    ).asJava

    val result = augmented match {
      case cdp: org.openqa.selenium.chromium.HasCdp =>
        cdp.executeCdpCommand("Page.printToPDF", params)
      case _                                        =>
        throw new IllegalStateException("Driver does not support CDP Page.printToPDF")
    }

    val base64Pdf = result.get("data").toString
    val pdfBytes  = Base64.getDecoder.decode(base64Pdf)

    val doc = PDDocument.load(pdfBytes)
    try
      new PDFTextStripper().getText(doc)
    finally
      doc.close()
  }

  def normalisePrintText(rawText: String): String =
    rawText
      // Top-left print preview header timestamp (e.g. "23/12/2026, 19:18")
      .replaceAll("""\d{2}/\d{2}/\d{4},\s+\d{2}:\d{2}""", "<PRINT_DATE>")
      // Submitted date/time line (e.g. "Submitted on 23 December 2026 at 19:10")
      .replaceAll(
        """Submitted on \d{1,2}\s+\w+\s+\d{4}\s+at\s+\d{2}:\d{2}""",
        "Submitted on <SUBMITTED_DATE>"
      )
      // Collapse extra whitespace / line breaks from PDF extraction
      .replaceAll("""\s+""", " ")
      .trim

  def extractPdfText(pdfBytes: Array[Byte]): String = {
    val doc = PDDocument.load(pdfBytes)
    try
      new PDFTextStripper().getText(doc)
    finally
      doc.close()
  }

  def openPrintPreviewAndCapturePdf(): Array[Byte] = {
    driver
      .asInstanceOf[JavascriptExecutor]
      .executeScript("window.__printCalled = false; window.print = () => { window.__printCalled = true; };")

    click(printThisPageLinkLocator)

    fluentWait.until { _ =>
      driver
        .asInstanceOf[JavascriptExecutor]
        .executeScript("return window.__printCalled === true;") == true
    }

    capturePrintPdfBytes() // CDP Page.printToPDF
  }

  def capturePrintPdfBytes(): Array[Byte] = {
    val augmented = new Augmenter().augment(driver)
    val params    = Map[String, AnyRef](
      "printBackground"     -> java.lang.Boolean.TRUE,
      "displayHeaderFooter" -> java.lang.Boolean.TRUE
    ).asJava

    val result = augmented match {
      case cdp: HasCdp =>
        cdp.executeCdpCommand("Page.printToPDF", params)
      case _           =>
        throw new IllegalStateException("Driver does not support CDP Page.printToPDF")
    }

    val base64Pdf = Option(result.get("data"))
      .map(_.toString)
      .getOrElse(throw new IllegalStateException("Page.printToPDF returned no PDF data"))

    Base64.getDecoder.decode(base64Pdf)
  }

  def verifySinglePaymentPrintPreview(
    payments: Seq[(String, String, String)]
  ): Unit = {
    val paymentParts: Seq[String] = payments.flatMap { case (taxYear, amount, _) =>
      Seq(taxYear, amount)
    }
    val url                       = s"${baseUrl.stripSuffix("/")}/${path.stripPrefix("/")}"

    val expectedParts =
      commonPrintParts ++
        Seq(
          s"We'll send this payment to the bank account you provided within 7 working days."
        ) ++
        paymentParts ++
        Seq(url, "1/1") ++
        footerPrintParts
    assertPrintPreview(expectedParts)
  }

  def verifyMultiplePaymentPrintPreview(
    payments: Seq[(String, String, String)]
  ): Unit = {
    val paymentParts: Seq[String] = payments.flatMap { case (taxYear, amount, _) =>
      Seq(taxYear, amount)
    }
    val url                       = s"${baseUrl.stripSuffix("/")}/${path.stripPrefix("/")}"

    val expectedParts: Seq[String] =
      commonPrintParts ++
        Seq(
          "The following payments were processed successfully. We'll send them separately to the bank account you provided within 7 working days."
        ) ++
        paymentParts ++
        Seq(url, "1/2") ++
        footerPrintParts

    assertPrintPreview(expectedParts)
  }

  private def assertPrintPreview(expectedParts: Seq[String]): Unit = {
    val pdfBytes   = openPrintPreviewAndCapturePdf()
    val actualText = normalisePrintText(extractPdfText(pdfBytes))

    val missing = expectedParts.filterNot(actualText.contains)

    if (missing.nonEmpty) {
      val details = missing.map(part => s"  - $part").mkString("\n")
      fail(
        s"Print preview assertion failed (${missing.size} missing):\n$details\nActual extracted text:\n$actualText"
      )
    }
  }

  override def checkJourneyUrl(url: String = "bank-details-received"): Unit =
    super.checkJourneyUrl(url)
}
