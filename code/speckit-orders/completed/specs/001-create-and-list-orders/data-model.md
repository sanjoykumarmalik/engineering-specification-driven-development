# Data model · 001

## PurchaseOrder

| Field | Canonical definition |
| :--- | :--- |
| PurchaseOrder.id | Unique required UUID assigned on creation. Compare canonical lowercase text for list ordering. |
| PurchaseOrder.customerId | Required string matching `^[A-Z0-9]{1,32}$`. Exact lookup. |
| PurchaseOrder.status | Required. Initially PLACED. No transitions in this feature. |
| PurchaseOrder.version | Required persistence revision managed by the ORM for optimistic locking. Internal only. |
| PurchaseOrder.lines | Ordered collection of 1 through 50 non-null Line entries. Repeated codes allowed. |

## Line

| Field | Canonical definition |
| :--- | :--- |
| Line.sku | Required string matching `^[A-Z0-9]{1,32}$`. |
| Line.quantity | Required integer from 1 through 999 inclusive. |

Use orders for the parent and order_lines for the owned collection. Preserve position inside each parent. A product code does not identify a line. Enforce aggregate size on the write path. One row constraint cannot count the collection. A line has no independent lifecycle.
