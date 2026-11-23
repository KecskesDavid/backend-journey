# Wallet

Households, their Accounts, and every Money movement in, around and out of them. Users and Devices come from [Identity](../identity-service/CONTEXT.md).

## Language

### Ownership

**Household**:
A group that jointly owns Accounts. A user on their own is a household of one.
_Avoid_: Family, group, wallet

**Account**:
A store of money in one currency, fixed when it is opened, owned by exactly one Household and never directly by a person.
_Avoid_: Wallet, pot, balance

### Membership

**Member**:
A User's place in one Household, carrying that User's Role there.
_Avoid_: Participant, user

**Role**:
What a Member may do in one Household: Owner, Adult or Child.
_Avoid_: Permission, level, member type

**Owner**:
A Member who, beyond an Adult's rights, manages Members, Roles, limits and Accounts. Every Household always has at least one.
_Avoid_: Admin, parent, head

**Adult**:
A Member who can see every Account of the Household and move money from any of them.
_Avoid_: Parent, full member

**Child**:
A Member who can see Accounts and Top-up freely, but whose Payments and Transfers are capped by a Spending limit.
_Avoid_: Minor, kid, restricted member

**Spending limit**:
The most a Child may send out of the Household from one Account in a calendar month, in that Account's currency. It is zero until an Owner sets it, and Transfers between the Household's own Accounts don't count against it.
_Avoid_: Allowance, budget, cap

### Money movement

**Money movement**:
A Top-up, Transfer or Payment, always recording the Device that made it. It either completes instantly and in full, or is rejected; a rejected one is recorded with its reason but never changes a Balance.
_Avoid_: Transaction, operation

**Balance**:
The money an Account holds at a given moment. It never goes below zero.
_Avoid_: Funds, amount, total

**Top-up**:
Money entering the system from outside, simulating a deposit from a bank.
_Avoid_: Deposit, load, funding

**Transfer**:
Money moving between two accounts inside the system, within one household or across households.
_Avoid_: Payment, send, move

**Payment**:
Money leaving the system to a Merchant.
_Avoid_: Purchase, spend, transaction

**Merchant**:
A named outside party that receives Payments. It has no account and no user.
_Avoid_: Vendor, payee, shop

### Currencies

**Exchange rate**:
The price of one currency in another at a point in time, taken from the rate feed. Only a Transfer between Accounts of different currencies converts, and it keeps the rate it used forever.
_Avoid_: FX rate, conversion rate
