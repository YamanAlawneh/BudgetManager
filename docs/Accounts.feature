Feature: Accounts

  Scenario: R01 Register a user
    Given an unused email address
    When a 3-50 character name and a valid 8-20 character password are submitted
    Then the system creates a unique account with a salted password hash

  Scenario: R02 Verify credentials
    Given a registered user
    When the fifth consecutive incorrect password is entered
    Then a repeated failure message appears until a successful login resets the counter

  Scenario: R03 Change password
    Given an authenticated account
    When the current password and a different compliant password are submitted
    Then only the new password grants access

  Scenario: R04 Monthly base income
    Given an authenticated user and a selected month
    When the user enters 0.01 to 100000.00
    Then the month stores the supplied base income
