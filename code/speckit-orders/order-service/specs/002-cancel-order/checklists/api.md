# Error review

- [x] Can a client distinguish shipped and stale orders? Each 409 carries a distinct problem type.
- [x] Do success and retry return the same representation? Each returns the first receipt.
- [x] Does the request require a nonblank reason even on retry? See the cancellation schema and spec.
