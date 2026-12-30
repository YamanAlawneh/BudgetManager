Feature: Transactions

  Scenario: R11 Record expense
    Given an existing category
    When a valid date, 0.01 to 100000 and a note up to 100 characters are submitted
    Then an expense is added to that category

  Scenario: R12 Record additional income
    Given a signed-in user
    When a valid amount, date and 3-30 character source are submitted
    Then income increases for that month

  Scenario: R13 Edit transaction
    Given an existing transaction
    When the amount, date or expense category changes
    Then balance and budget alerts reflect the updated values

  Scenario: R14 Delete transaction
    Given two transactions with IDs 1 and 2
    When the user confirms deletion of an existing transaction
    Then the transaction is removed and balance recalculated

  Scenario: R15 Net monthly balance
    Given base income 500 and additional income 20
    When the user requests a monthly balance
    Then the result equals both income sources less expenses
