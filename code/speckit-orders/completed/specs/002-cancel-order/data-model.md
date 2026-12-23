# Receipt invariants

PurchaseOrder retains its UUID, ordered lines and numeric version. PLACED and SHIPPED require null reason and cancelled_at. CANCELLED requires both. V2 adds varchar(500) and timestamp(6) with time zone. Java validates text length in UTF-16 units, which is stricter for supplementary characters than the database character limit. The check enforces presence together, not legal transition history. Every successful mutation must compare and advance the old version.
