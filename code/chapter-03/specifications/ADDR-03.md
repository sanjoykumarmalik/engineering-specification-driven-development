# ADDR-03 · Address correction before packing

Teaching case · Revision 1.0 · Owner in the case study is North Order Operations.

## Intent and operating assumptions

Let customers correct a delivery address before packing while preserving evidence of their original purchase. An unresolved destination can prevent dispatch. The warehouse resolves label work against the latest order before printing. No instruction has yet been published or claimed during a scenario. No label has left the system. The teaching model never recalls a printed label.

Each example starts with the same prepaid, single-shipment order, North 407, in PLACED at version 7. Its address is A. The only outstanding obligation is RECEIPT, a purchase receipt recording the original sale. It survives a subsequent cancellation. A, B and C denote distinct authorized, validated addresses with the same delivery charge and tax treatment. The caller has permission to perform the requested action. Tenant lookup, identity, pricing and address validation are outside the rules under test.

## Rules

| Rule | Agreed behavior | Examples |
| :--- | :--- | :--- |
| D1 | Check CANCELLED first and return ALREADY_CANCELLED. For PACKING return TOO_LATE. For a placed order reject a version mismatch as STALE before checking address equality. | A03–A06, A10, A13, A14, A16 |
| D2 | A current request for the existing address returns UNCHANGED. Every reply other than APPLIED preserves the entire state. | A02, A06, A09, A10 |
| D3 | A real move keeps PLACED, records the destination, removes obsolete pending labels and appends one label for the new destination. Returning to the initial address still requests a fresh label. | A01, A08, A15 |
| D4 | A successful cancellation retains the recorded address, removes pending labels, preserves the receipt, and appends CONFIRM and REFUND. | A05, A07, A12, A14 |
| D5 | Successful packing preserves existing obligations and appends START_PACKING. No pending label means the initial address can use the normal packing process. | A04, A11 |
| D6 | Each applied action advances the version once. Pending entries are compared in recorded order, including duplicates. | A01, A07, A08, A12 |

REFUND requests a refund. CONFIRM requests a cancellation confirmation. Neither proves delivery. The list records obligations in a fixed order for review. It does not model execution order across services.

## Executable companion

[The approved examples](examples.md) are part of this agreement. Each row starts afresh. Each token in Requests is an operation followed by @ and a version. Read requests and replies left to right. The last four cells describe the final snapshot. A row cannot assert intermediate snapshots. Use a separate shorter row to observe a prefix.

Reopen the agreement when work can already be in flight, a destination changes the price, or the warehouse can accept a new address after packing.
