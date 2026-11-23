# Context Map

A simulated shared wallet: household members move money in, around and out of shared accounts, from many devices at the same time. No real money or payment providers are involved.

## Contexts

- [Identity](./identity-service/CONTEXT.md): who someone is, their Devices, and signing in
- [Wallet](./wallet-service/CONTEXT.md): Households, Accounts and every Money movement

## Relationships

- **Identity → Wallet**: Identity vouches that a request comes from a given User on a given Device; Wallet trusts that and never sees credentials.
- **Wallet refers to Identity by ID only**: a Member points at a User and a Money movement records a Device; Wallet never stores or changes either.
- **Revocation crosses the boundary**: a Device revoked in Identity must stop working in Wallet immediately.
