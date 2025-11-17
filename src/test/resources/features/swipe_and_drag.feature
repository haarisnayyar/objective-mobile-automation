Feature: Swipe and Drag features of Native Demo App

  Scenario: Swipe left and right
    Given Go to the main screen.
    When Click on the Swipe option present at the bottom.
    And Perform swipe left
    And Perform swipe right
    Then Users should be able to swipe left and swipe right on the application.

  Scenario: Complete drag and drop puzzle
    Given Go to the main screen.
    When Click on the Drag option present at the bottom.
    And Complete the picture by dragging and dropping the parts.
    Then The picture should be completed successfully.
