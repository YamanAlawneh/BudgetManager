Feature: Categories

  Scenario: R05 Add category
    Given a signed-in user
    When a unique name of 3 to 20 characters is supplied
    Then a category is created for this user

  Scenario: R06 Rename category
    Given a category with transactions
    When a valid unique replacement name is entered
    Then the name changes while transaction references remain intact

  Scenario: R07 Delete category
    Given a category with recorded expenses
    When the category is deleted
    Then its expenses move to Other before deletion

  Scenario: R08 Set category budget
    Given an existing category
    When a monthly limit of 1 to 50000 is entered
    Then the selected month stores the limit

  Scenario: R09 Low budget warning
    Given a monthly budget of 100
    When spending reaches 80 but remains below 100
    Then the category displays a warning

  Scenario: R10 Budget overrun
    Given a monthly budget of 100
    When spending reaches or exceeds 100
    Then the alert shows the amount above the limit
