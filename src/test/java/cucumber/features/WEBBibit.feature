Feature: User WEB testing  BIBIT with Cucumber BDD
  Scenario: [Positive][WEB] Successfully logout from the Bibit platform
    Given User is already logged into the Bibit platform
    When User clicks on the profile menu avatar
    And User selects the logout option
    Then User should be redirected to the landing page or login screen

#  Scenario: [Positive][WEB] Successfully search for an investment product in Explore page
#    Given User is already logged into the Bibit platform
#    When User navigates to the Explore page
#    And User searches for the investment product "Reksa Dana Saham"
#    Then The search results should display matching investment products
