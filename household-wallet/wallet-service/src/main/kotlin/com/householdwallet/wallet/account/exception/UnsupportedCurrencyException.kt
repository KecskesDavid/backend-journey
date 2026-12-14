package com.householdwallet.wallet.account.exception

import com.householdwallet.wallet.common.exception.RuleViolationException
import java.util.Currency

/** A valid ISO 4217 code that isn't money, such as gold (XAU) or "no currency" (XXX). */
class UnsupportedCurrencyException(currency: Currency) :
    RuleViolationException("$currency is not a currency an Account can hold")
