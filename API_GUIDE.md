CURRENCY EXCHANGE API GUIDE
===========================

Version: 1.0
Base URL: http://localhost:8080/fxrate

----------------------------------------------------

1. GET AVAILABLE CURRENCIES
   Description: Returns a list of all supported currency codes (e.g., USD, EUR).
   Method: GET
   URL: /fxrate/currencies

   Example Response:
   [ "USD", "EUR", "GBP", "JPY" ]

----------------------------------------------------

2. GET HISTORICAL RATES (PAGINATED)
   Description: Fetches historical exchange rate data.
   Method: GET
   URL: /fxrate/Historicalrates

   Parameters:
    - page (Optional): Page number (default is 0).
    - size (Optional): Number of records per page (default is 100).
    - sortBy (Optional): Field to sort by (default is "id").

   Example Request:
   GET /fxrate/Historicalrates?page=0&size=50

----------------------------------------------------

3. GET SPECIFIC RATE BY DATE
   Description: Finds the exchange rate for a specific currency on a specific date.
   Method: GET
   URL: /fxrate/exchange-rate-specficdate

   Parameters:
    - currency (Required): The 3-letter currency code (e.g., USD).
    - date (Required): The date in YYYY-MM-DD format.

   Example Request:
   GET /fxrate/exchange-rate-specficdate?currency=EUR&date=2023-11-01

   Example Response:
   {
   "id": 501,
   "currency": "EUR",
   "rate": 0.94,
   "date": "2023-11-01"
   }

----------------------------------------------------

4. CONVERT AMOUNT
   Description: Calculates the converted value of an amount based on a past rate.
   Method: GET
   URL: /fxrate/conversion

   Parameters:
    - currency (Required): The source currency code.
    - date (Required): The date of the rate to use.
    - Amount (Required): The numerical amount to convert.

   Example Request:
   GET /fxrate/conversion?currency=GBP&date=2023-10-10&Amount=100.00

   Example Response:
   {
   "id": 1,
   "sourceCurrency": "usd",
   "rateToEuro": 1.1739,
   "date": "2025-09-25",
   "amount_EUR": 453.1902206320811,
   "amount_SourceCurrency": 532.0
   }

----------------------------------------------------

5. GET LATEST RATES
   Description: Returns the most recent exchange rate for every currency.
   Method: GET
   URL: /fxrate/rates

   Example Request:
   GET /fxrate/rates