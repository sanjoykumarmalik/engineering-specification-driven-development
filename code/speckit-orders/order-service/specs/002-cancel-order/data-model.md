# 002 · Additive migration

V2 adds bigint version with default zero, nullable cancelled_at and cancel_reason varchar(500). A check ties both receipt values to CANCELLED. Existing PLACED rows retain null receipt fields. The application uses a nullable Long version to distinguish a new object with an assigned UUID from a loaded one.

PLACED can become SHIPPED or CANCELLED. A second valid cancellation of CANCELLED is a read. A shipped order has no cancellation receipt. Keep the new columns on rollback and review old writers before allowing writes again.
