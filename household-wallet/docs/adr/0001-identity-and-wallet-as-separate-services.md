# Identity and Wallet are separate services; money stays in one

Sign-in (Users, Devices, tokens) runs as its own service, and the Wallet trusts the tokens it issues. Everything that moves money (Households, Accounts, Money movements) stays in one service with one database, so a Payment never spans services and needs no saga. The boundary is clean because Wallet only needs a User ID and a Device ID. It also mirrors the standard OAuth split between an authorization server and a resource server.

## Consequences

- Instant Device revocation becomes a cross-service problem: Wallet must stop accepting a revoked Device without waiting for its token to expire.
- Until Phase 5 the Wallet runs alone with a fixed test caller; the Identity service is built in Phase 5.
