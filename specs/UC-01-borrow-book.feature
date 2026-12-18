Feature: UC-01 Borrow book

  Background:
    Given member "s1234" holds a valid university card
    And the Campus Library System is available

  Scenario: Main success scenario
    Given the University IdP authenticates card "s1234"
    And copy "C-778" of "Clean Code" is available
    And member "s1234" has no outstanding fine above 10.00
    When member "s1234" borrows copy "C-778"
    Then a loan for member "s1234" and copy "C-778" exists
    And the loan has a due date according to the library loan policy
    And copy "C-778" is marked ON_LOAN
    And member "s1234" receives loan confirmation
    And no university password is stored by the Campus Library System

  Scenario: 2a University IdP rejects the university card
    Given the University IdP rejects card "s1234"
    When member "s1234" attempts to borrow copy "C-778"
    Then authentication is refused
    And no loan for copy "C-778" is created
    And the copy status remains unchanged
    And no university password is stored by the Campus Library System

  Scenario: 4a Outstanding fine exceeds 10.00
    Given the University IdP authenticates card "s1234"
    And member "s1234" owes an outstanding fine of 12.50
    And copy "C-778" is available
    When member "s1234" attempts to borrow copy "C-778"
    Then borrowing is refused with reason FINE_LIMIT
    And no loan for copy "C-778" is created
    And copy "C-778" remains AVAILABLE
    And no university password is stored by the Campus Library System

  Scenario: 6a Copy is reserved for another Member
    Given the University IdP authenticates card "s1234"
    And copy "C-778" is reserved for member "s9999"
    When member "s1234" attempts to borrow copy "C-778"
    Then borrowing is refused with reason RESERVED
    And no loan for copy "C-778" is created
    And the reservation remains assigned to member "s9999"
    And no university password is stored by the Campus Library System

  Scenario: 6b Copy is not available
    Given the University IdP authenticates card "s1234"
    And copy "C-778" is already on loan
    When member "s1234" attempts to borrow copy "C-778"
    Then borrowing is refused with reason UNAVAILABLE
    And no new loan for copy "C-778" is created
    And the existing copy status remains unchanged
    And no university password is stored by the Campus Library System