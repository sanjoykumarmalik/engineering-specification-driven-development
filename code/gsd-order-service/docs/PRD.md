# Shop Order Service · Interview brief

An operator accepts a quote for two units at EUR 9.99. Return the order identifier, a relative Location and EUR 19.98. Make it possible to look up that identifier, cancel before shipping and see a customer's newest orders first. Report invalid input in a way a client can attach to a field.

For the second milestone recover a missing receipt without a duplicate order, record a creation event in the same transaction, publish through Kafka and make the contract discoverable. Decide how to handle a retry that arrives after cancellation. Keep billing, price authority, dispatch and identity outside the local exercise.
