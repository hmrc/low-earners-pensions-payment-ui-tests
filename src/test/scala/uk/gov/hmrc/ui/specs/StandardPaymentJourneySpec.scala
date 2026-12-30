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

package uk.gov.hmrc.ui.specs

import uk.gov.hmrc.ui.pages.{Auth, BankDetailsPage, BreakdownPage, CheckYourAnswersPage, ConfirmationPage, DashboardPage, StartPage}

class StandardPaymentJourneySpec extends BaseSpec {

  private val auth                 = Auth
  private val startPage            = StartPage
  private val dashboardPage        = DashboardPage
  private val breakdownPage        = BreakdownPage
  private val bankDetailsPage      = BankDetailsPage
  private val checkYourAnswersPage = CheckYourAnswersPage
  private val confirmationPage     = ConfirmationPage

  Feature(
    "As a PAYE individual I need to claim the low income pension payment and view the status of payment for Standard Payment Journey"
  ) {

    Scenario(
      "Standard Payment Journey - Bank account details with Building society roll number"
    ) {
      val availablePayments: Seq[(String, String, String)] = Seq(
        ("6 April 2025 to 5 April 2026", "£200", "5 April 2030")
      )

      Given("The user enters the auth details")
      auth.goToAuthorityWizard()
      auth.loginForStandardSinglePayment()

      When("The user click the Continue button on Start Page")
      startPage.checkJourneyUrl()
      startPage.continue()

      When("The user click the Continue button on Dashboard page")
      dashboardPage.checkJourneyUrl()

      Then("The Page Heading Text should be correct")
      dashboardPage.pageHeadingText shouldBe "Your low earner's pension payments"

      And("The Available Payments table caption should be correct")
      dashboardPage.availablePaymentsTableCaptionText shouldBe "Available payments"

      And("The correct number of rows should be displayed for Available payments")
      dashboardPage.availablePaymentsTableRowCount shouldBe 1

      And("The correct number of columns should be displayed for Available payments")
      dashboardPage.availablePaymentsTableColumnCount shouldBe 4

      And("The Available Payments able headers should be displayed")
      dashboardPage.availablePaymentsTaxYearHeaderText        shouldBe "Tax year"
      dashboardPage.availablePaymentsAmountHeaderText         shouldBe "Amount"
      dashboardPage.availablePaymentsAvailableUntilHeaderText shouldBe "Available until"
      dashboardPage.availablePaymentsStatusHeaderText         shouldBe "Status"

      And("The Available Payments row should display correct values")
      availablePayments.zipWithIndex.foreach { case ((taxYear, amount, availableUntil), index) =>
        dashboardPage.availablePaymentsTaxYear(index)        shouldBe taxYear
        dashboardPage.availablePaymentsAmount(index)         shouldBe amount
        dashboardPage.availablePaymentsAvailableUntil(index) shouldBe availableUntil
        dashboardPage.availablePaymentsStatus(index)         shouldBe "Available"
        dashboardPage.availablePaymentsIsAvailable(index)    shouldBe true
      }

      And("The Available Payments total payments text should be correct")
      dashboardPage.availablePaymentsTotalPaymentsText shouldBe "You have a payment of £200 available to accept."

      And("The Available Payments amount should be £200")
      dashboardPage.availablePaymentsTotalPaymentsAmountText shouldBe "£200"

      And("The bank details message should be correct")
      dashboardPage.availablePaymentsBankDetailsMessage shouldBe "To accept this payment, you need to provide us with your bank details."

      Then("The Payment History table Inset should be correct")
      dashboardPage.cancelledInsetText shouldBe "Following a review of your entitlement, we have cancelled 1 of your payments. As a result, this payment will not be made."

      And("The Payment History Cancelled Count Text should be correct")
      dashboardPage.cancelledCountText shouldBe "1"

      And("The Payment history table caption should be correct")
      dashboardPage.paymentHistoryTableCaptionText shouldBe "Payment history"

      And("The correct number of rows should be displayed for Payment history")
      dashboardPage.paymentHistoryTableRowCount shouldBe 3

      And("The correct number of columns should be displayed for Payment history")
      dashboardPage.paymentHistoryTableColumnCount shouldBe 4

      And("The Payment history table headers should be displayed")
      dashboardPage.paymentHistoryTaxYearHeaderText      shouldBe "Tax year"
      dashboardPage.paymentHistoryAmountHeaderText       shouldBe "Amount"
      dashboardPage.paymentHistoryDateAcceptedHeaderText shouldBe "Date accepted"
      dashboardPage.paymentHistoryStatusHeaderText       shouldBe "Status"
//      dashboardPage.paymentHistoryActionHeaderText       shouldBe "Action"

      And("The Payment history first row should display correct values")
      dashboardPage.paymentHistoryTaxYear(0)      shouldBe "6 April 2024 to 5 April 2025"
      dashboardPage.paymentHistoryAmount(0)       shouldBe "£100"
      dashboardPage.paymentHistoryDateAccepted(0) shouldBe "N/A"
      dashboardPage.paymentHistoryStatus(0)       shouldBe "Cancelled"
//      dashboardPage.paymentHistoryAction(0)       shouldBe "Check calculation\n6 April 2024 to 5 April 2025"

      And("The Payment history second row should display correct values")
      dashboardPage.paymentHistoryTaxYear(1)                                              shouldBe "6 April 2023 to 5 April 2024"
      dashboardPage.paymentHistoryAmount(1)                                               shouldBe "£100"
      dashboardPage.isDateWithinTheTimeFrame(dashboardPage.paymentHistoryDateAccepted(1)) shouldBe true
      dashboardPage.paymentHistoryStatus(1)                                               shouldBe "Paid"
//      dashboardPage.paymentHistoryAction(1)                                               shouldBe "Check calculation\n6 April 2023 to 5 April 2024"

      And("The Payment history third row should display correct values")
      dashboardPage.paymentHistoryTaxYear(2)                                              shouldBe "6 April 2022 to 5 April 2023"
      dashboardPage.paymentHistoryAmount(2)                                               shouldBe "£100"
      dashboardPage.isDateWithinTheTimeFrame(dashboardPage.paymentHistoryDateAccepted(2)) shouldBe true
      dashboardPage.paymentHistoryStatus(2)                                               shouldBe "Paid"
//      dashboardPage.paymentHistoryAction(2)                                               shouldBe "Check calculation\n6 April 2022 to 5 April 2023"

      And("The action button should show Accept payments")
      dashboardPage.actionButtonText shouldBe "Accept payment"

      And("The user click Accept Payments button")
      dashboardPage.clickActionButton()

//      And("The user lands on the breakdown page")
//      breakdownpage.checkJourneyUrl()
//
//      Then("The page heading should show correct amount")
//      breakdownpage.pageHeadingText shouldBe "You're eligible for a £200 payment"
//
//      And("The body text should be correct")
//      breakdownpage.paragraphBodyText(
//        0
//      ) shouldBe "This payment is due to you because you did not get tax relief on some or all of your net pay pension contributions."
//
//      And("The inset text should contain correct contribution details")
//      breakdownpage.verifyStandardPaymentInsetBlock(
//        0,
//        "6 April 2025 to 5 April 2026",
//        "£1000",
//        "20%",
//        "£200"
//      )
//
//      And("The validation body text should be correct")
//      breakdownpage.paragraphBodyText(
//        1
//      ) shouldBe "If you think the amounts are wrong, you can call us on 0300 322 9665."
//
//      And("The user click the Continue link")
//      breakdownpage.continue()

      And("The user navigates to the Bank details page")
      bankDetailsPage.checkJourneyUrl()

      And("The user fill in the bank details and click continue")
      bankDetailsPage.submitBankDetails("Melvin Loper", "20-71-06", "44311677", Some("0123456789"))

      And("The user navigates to the Check Your Answers Page")
      checkYourAnswersPage.checkJourneyUrl()

      Then("The summary list keys & values should be correct")
      checkYourAnswersPage.verifySummaryList("Melvin Loper", "20-71-06", "44311677", Some("0123456789"))

      And("The user click the Submit button")
      checkYourAnswersPage.submit()

      And("The user navigate to confirmation page")
      confirmationPage.checkJourneyUrl()

      And("The Confirmation page should have the correct title")
      confirmationPage.assertTitle(
        "We've received your bank details - Accept your low earner's pension payment - GOV.UK"
      )

      And("The Print this Page link exists")
      confirmationPage.printThisPageText shouldBe "Print this page"
      confirmationPage.printThisPageHref   should endWith("#")

      Then("the print preview displays the multiple payments")
      confirmationPage.verifySinglePaymentPrintPreview(availablePayments)
    }

    Scenario(
      "Standard Payment Journey - Bank account details without Building society roll number"
    ) {
      Given("The user enters the auth details")
      auth.goToAuthorityWizard()
      auth.loginForStandardSinglePayment()

      When("The user navigates to the Start Page")
      startPage.checkJourneyUrl()

      When("The user click the Continue button on Start Page")
      startPage.continue()

      When("The user navigates to the Dashboard page")
      dashboardPage.checkJourneyUrl()

      And("The action button should show Accept payments")
      dashboardPage.actionButtonText shouldBe "Accept payment"

      And("The user click Accept Payments button")
      dashboardPage.clickActionButton()

//      And("The user lands on the breakdown page")
//      breakdownpage.checkJourneyUrl()
//
//      And("The user click the Continue link")
//      breakdownpage.continue()

      And("The user navigates to the Bank details page")
      bankDetailsPage.checkJourneyUrl()

      And("The user fill in the bank details and click continue")
      bankDetailsPage.submitBankDetails("Melvin Loper", "20-71-06", "44311677")

      And("The user navigates to the Check Your Answers Page")
      checkYourAnswersPage.checkJourneyUrl()

      And("The summary list keys & values should be correct")
      checkYourAnswersPage.verifySummaryList("Melvin Loper", "20-71-06", "44311677")

      And("The user click the Submit button")
      checkYourAnswersPage.submit()

      And("The user navigate to confirmation page")
      confirmationPage.checkJourneyUrl()
    }

    Scenario(
      "Standard Payment Journey - Verify the account when an user is suspended"
    ) {
      Given("The user enters the auth details")
      auth.goToAuthorityWizard()
      auth.loginForSuspendedJourney()

      When("The user navigates to the Start Page")
      startPage.checkJourneyUrl()

      When("The user click the Continue button on Start Page")
      startPage.continue()

      When("The user navigates to the Dashboard page")
      dashboardPage.checkJourneyUrl()

      And("The Available Payments table caption should be correct")
      dashboardPage.availablePaymentsTableCaptionText shouldBe "Available payments"

      And("The Available Payments total payments text should be correct")
      dashboardPage.availablePaymentsInsetMessage shouldBe "Your payments are suspended. For more information, you can call us on 0300 322 9665."

      Then("The accept payment button should not be displayed")
      dashboardPage.isAcceptButtonDisplayed shouldBe false

      And("The correct number of rows should be displayed for Available payments")
      dashboardPage.availablePaymentsTableRowCount shouldBe 4

      And("The correct number of columns should be displayed for Available payments")
      dashboardPage.availablePaymentsTableColumnCount shouldBe 4

      And("The Available Payments able headers should be displayed")
      dashboardPage.availablePaymentsTaxYearHeaderText        shouldBe "Tax year"
      dashboardPage.availablePaymentsAmountHeaderText         shouldBe "Amount"
      dashboardPage.availablePaymentsAvailableUntilHeaderText shouldBe "Available until"
      dashboardPage.availablePaymentsStatusHeaderText         shouldBe "Status"

      And("The Available Payments first row should display correct values")
      dashboardPage.availablePaymentsTaxYear(0)        shouldBe "6 April 2024 to 5 April 2025"
      dashboardPage.availablePaymentsAmount(0)         shouldBe "£200"
      dashboardPage.availablePaymentsAvailableUntil(0) shouldBe "5 April 2029"
      dashboardPage.availablePaymentsStatus(0)         shouldBe "Suspended"
      dashboardPage.availablePaymentsIsAvailable(0)    shouldBe false

      And("The Available Payments second row should display correct values")
      dashboardPage.availablePaymentsTaxYear(1)        shouldBe "6 April 2023 to 5 April 2024"
      dashboardPage.availablePaymentsAmount(1)         shouldBe "£200"
      dashboardPage.availablePaymentsAvailableUntil(1) shouldBe "5 April 2028"
      dashboardPage.availablePaymentsStatus(1)         shouldBe "Suspended"
      dashboardPage.availablePaymentsIsAvailable(1)    shouldBe false

      And("The Available Payments third row should display correct values")
      dashboardPage.availablePaymentsTaxYear(2)        shouldBe "6 April 2025 to 5 April 2026"
      dashboardPage.availablePaymentsAmount(2)         shouldBe "£200"
      dashboardPage.availablePaymentsAvailableUntil(2) shouldBe "5 April 2030"
      dashboardPage.availablePaymentsStatus(2)         shouldBe "Suspended"
      dashboardPage.availablePaymentsIsAvailable(2)    shouldBe false

      And("The Available Payments second row should display correct values")
      dashboardPage.availablePaymentsTaxYear(3)        shouldBe "6 April 2022 to 5 April 2023"
      dashboardPage.availablePaymentsAmount(3)         shouldBe "£200"
      dashboardPage.availablePaymentsAvailableUntil(3) shouldBe "5 April 2027"
      dashboardPage.availablePaymentsStatus(3)         shouldBe "Suspended"
      dashboardPage.availablePaymentsIsAvailable(3)    shouldBe false

      And("The Payment history table caption should be correct")
      dashboardPage.paymentHistoryTableCaptionText shouldBe "Payment history"

      And("The Payment History paragraph text should be correct")
      dashboardPage.paymentHistoryParagraphText shouldBe "You do not have any previous payments."
    }
  }
}
