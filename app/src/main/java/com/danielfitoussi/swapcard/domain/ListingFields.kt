package com.danielfitoussi.swapcard.domain

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

// What the seller fills in, as typed. condition is null until one is chosen, which only happens on Create listing.
data class ListingFields(
    val condition: CardCondition?,
    val price: String,
    val description: String,
    val contactDetails: String,
    val openToTrade: Boolean
)

// The same values once they passed the rules.
data class ListingChanges(
    val condition: CardCondition,
    val priceCents: Long,
    val description: String,
    val contactDetails: String,
    val openToTrade: Boolean
)

sealed interface ListingFieldsCheck {
    data class Valid(val changes: ListingChanges) : ListingFieldsCheck
    data object Incomplete : ListingFieldsCheck
    data object InvalidPrice : ListingFieldsCheck
}

// The fields a seller has to fill in, in the order of the form.
enum class ListingField { Condition, Price, Description, Contact }

// The first field left empty, or null when every one is filled. The only place that knows what empty means.
fun firstEmptyField(fields: ListingFields): ListingField? = when {
    fields.condition == null -> ListingField.Condition
    fields.price.isBlank() -> ListingField.Price
    fields.description.isBlank() -> ListingField.Description
    fields.contactDetails.isBlank() -> ListingField.Contact
    else -> null
}

// The field rules of publish and edit, written once. An empty field is reported before a bad price.
fun checkListingFields(fields: ListingFields): ListingFieldsCheck {
    // A missing condition is an empty field, so a filled form always has one.
    val condition = fields.condition.takeIf { firstEmptyField(fields) == null }
        ?: return ListingFieldsCheck.Incomplete
    val cents = parsePriceCents(fields.price)
    return if (cents == null) {
        ListingFieldsCheck.InvalidPrice
    } else {
        ListingFieldsCheck.Valid(
            ListingChanges(
                condition = condition,
                priceCents = cents,
                description = fields.description.trim(),
                contactDetails = fields.contactDetails.trim(),
                openToTrade = fields.openToTrade
            )
        )
    }
}

// Up to 7 whole digits and 2 decimals, after a dot or a comma: some keyboards offer only a comma. No grouping.
private val PricePattern = Regex("""\d{1,7}([.,]\d{1,2})?""")

private const val CENT_DIGITS = 2

// Null when the text is not a price above zero.
fun parsePriceCents(text: String): Long? {
    val trimmed = text.trim()
    if (!PricePattern.matches(trimmed)) return null
    return BigDecimal(trimmed.replace(',', '.')).movePointRight(CENT_DIGITS).longValueExact().takeIf { it > 0 }
}

// How a stored price fills the price field. The locale is fixed, so the parser can read it on any phone.
fun formatPriceInput(cents: Long): String {
    val format = NumberFormat.getNumberInstance(Locale.US)
    format.isGroupingUsed = false
    format.minimumFractionDigits = CENT_DIGITS
    format.maximumFractionDigits = CENT_DIGITS
    return format.format(BigDecimal.valueOf(cents, CENT_DIGITS))
}
