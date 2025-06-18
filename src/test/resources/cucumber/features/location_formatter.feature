Feature: Location Name Unification
  As a user
  I want to unify location names
  So that they are consistently formatted

  Scenario Outline: Unify various location name formats
    Given the input location name "<input>"
    When the location name is unified
    Then the result should be "<expected>"

    Examples:
      | input      | expected   |
      | test       | Test       |
      | test test  | Test Test  |
      | TEST       | Test       |
      | TEST TEST  | Test Test  |
      | test-test  | Test-Test  |
      | ''         | ''         |