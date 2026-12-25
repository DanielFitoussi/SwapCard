package com.danielfitoussi.swapcard.ui

import java.text.NumberFormat
import java.util.Locale

fun formatUsd(cents: Long): String =
    NumberFormat.getCurrencyInstance(Locale.US).format(cents.toBigDecimal().movePointLeft(2))
