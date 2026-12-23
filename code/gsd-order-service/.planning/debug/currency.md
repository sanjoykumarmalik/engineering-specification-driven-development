# Diagnostic exercise · Lowercase currency

Reproduce with a single line in eur. Compare malformed input with syntactically valid ZZZ. The first should fail request validation, the second should reach Currency.getInstance and be mapped to 400. Use OrderApiTest.problems to check both. A 500 warrants inspection of the validation boundary and exception translation. Do not silently uppercase a customer request without a new decision.
