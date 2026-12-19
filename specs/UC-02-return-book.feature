Feature: UC-02 Return book

  Background:
    Given member "s1234" holds a valid university card
    And the Campus Library System is available

  Scenario: Main success scenario
    Given the University IdP authenticates card "s1234"
    And member "s1234" has an active loan for copy "C-778"
    And copy "C-778" is in good condition
    When member "s1234" returns copy "C-778"
    Then the active loan for copy "C-778" is closed
    And the return date and time are recorded
    And copy "C-778" is marked AVAILABLE
    And member "s1234" receives return confirmation
    And no university password is stored by the Campus Library System

  Scenario: 2a University IdP rejects the university card
    Given the University IdP rejects card "s1234"
    And member "s1234" has an active loan for copy "C-778"
    When member "s1234" attempts to return copy "C-778"
    Then authentication is refused
    And the loan for copy "C-778" remains open
    And no return is recorded
    And no university password is stored by the Campus Library System

  Scenario: 4a No active loan is found
    Given the University IdP authenticates card "s1234"
    And no active loan exists for member "s1234" and copy "C-778"
    When member "s1234" attempts to return copy "C-778"
    Then the return is refused with reason NO_ACTIVE_LOAN
    And no loan record is changed
    And no university password is stored by the Campus Library System

  Scenario: 5a Member reports that the copy is damaged
    Given the University IdP authenticates card "s1234"
    And member "s1234" has an active loan for copy "C-778"
    When member "s1234" returns copy "C-778" and reports damage
    Then the active loan for copy "C-778" is closed
    And the return date and time are recorded
    And a damage report is recorded
    And copy "C-778" is marked DAMAGED or QUARANTINED
    And copy "C-778" is not available for borrowing
    And no university password is stored by the Campus Library System

    Scenario: 6a Book is returned late
    Given the University IdP authenticates card "s1234"
    And member "s1234" has an active loan for copy "C-778"
    And the copy is returned after its due date
    When member "s1234" returns copy "C-778"
    Then the active loan for copy "C-778" is closed
    And the return date and time are recorded
    And an overdue fine of 0.50 per day is calculated
    And the fine is recorded against member "s1234"
    And a fine-issued email is queued for member "s1234" through the Mail relay
    And member "s1234" is offered UC-04 Pay fine
    And the return is confirmed even if the fine remains unpaid
    And no university password is stored by the Campus Library System