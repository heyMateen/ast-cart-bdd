@regression
Feature: Shopping cart
  As a shopper
  I want quantities, discount codes and shipping applied correctly
  So that I am always charged the right amount

  Background:
    Given an empty cart

  @smoke
  Scenario: Add one item to the cart
    When I add 1 "Pen" to the cart
    Then the quantity of "Pen" is 1

  @smoke
  Scenario: Adding the same item twice increases its quantity
    When I add 1 "Notebook" to the cart
    And I add 2 "Notebook" to the cart
    Then the quantity of "Notebook" is 3

  Scenario: Remove an item from the cart
    Given I add 1 "Backpack" to the cart
    When I remove "Backpack" from the cart
    Then the cart does not contain "Backpack"

  Scenario: An empty cart totals zero
    Then the total is $0.00

  Scenario: Subtotal of mixed items
    When I add 2 "Pen" to the cart
    And I add 1 "Notebook" to the cart
    Then the subtotal is $9.00

  @smoke
  Scenario: Shipping is charged on a small order but free once it reaches $50
    When I add 5 "Pen" to the cart
    Then the shipping cost is 5.0
    When I add 1 "Backpack" to the cart
    Then the subtotal is $50.00
    But the shipping cost is 0.0

  @negative
  Scenario: A quantity below one is refused
    When I try to add 0 "Pen" to the cart
    Then it fails with the message "Quantity must be at least 1"

  @negative
  Scenario: An eleventh unit of the same item is refused
    Given I add 10 "Pen" to the cart
    When I try to add 1 "Pen" to the cart
    Then it fails with the message "Cannot have more than 10 of any one item"

  @negative
  Scenario Outline: An unknown discount code is rejected
    Given I add 1 "Headphones" to the cart
    When I try to apply the code "<code>"
    Then it fails with the message "Invalid code"

    Examples:
      | code     |
      | SAVE99   |
      | save10   |
      | FREESHIP |

  @negative
  Scenario: A removed item no longer appears in the cart
    Given I add 1 "Headphones" to the cart
    When I remove "Headphones" from the cart
    Then the cart does not contain "Headphones"

  # Data-driven check of the money rules. The rows deliberately cover:
  #   - SAVE10 on various subtotals
  #   - SAVE20 just below the $100 threshold (ignored) and above it (applied)
  #   - the $50 shipping boundary, including the case where the discount
  #     itself drops the order back under $50 and shipping is charged again
  Scenario Outline: Discount codes and the shipping boundary
    When I add <qty> "<item>" to the cart
    And I apply the code "<code>"
    Then the total is <total>

    Examples:
      | item       | qty | code   | total   |
      | Pen        | 5   | SAVE10 | $14.00  |
      | Backpack   | 1   | SAVE10 | $41.00  |
      | Headphones | 1   | SAVE10 | $54.00  |
      | Headphones | 1   | SAVE20 | $60.00  |
      | Headphones | 2   | SAVE20 | $96.00  |
      | Notebook   | 10  | SAVE10 | $50.00  |

  Scenario: The customer adds several items at once
    When the customer adds these items:
      | item       | quantity |
      | Headphones | 1        |
      | Backpack   | 1        |
    And I apply the code "SAVE20"
    Then the subtotal is $100.00
    And the total is $80.00