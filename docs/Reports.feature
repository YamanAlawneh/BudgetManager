Feature: Reports

  Scenario: R16 Filter by date
    Given entries on April 10 and 11
    When an inclusive date interval is provided
    Then only matching transactions appear in date order

  Scenario: R17 Filter by amount
    Given expenses of 80 and income of 20
    When a nonnegative inclusive amount range is provided
    Then only transactions in that range appear

  Scenario: R18 Add savings goal
    Given a nonblank goal name
    When a target from 1 to 100000 and a future deadline are provided
    Then the new goal starts at zero

  Scenario: R19 Contribute to goal
    Given 40 saved towards 100
    When a positive contribution up to 60 is recorded
    Then progress is calculated without exceeding the target

  Scenario: R20 Generate monthly report
    Given monthly income and expense records
    When a valid year and month are selected
    Then income, expenses, net savings and category shares are shown
