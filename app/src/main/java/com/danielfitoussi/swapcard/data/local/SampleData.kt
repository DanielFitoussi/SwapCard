package com.danielfitoussi.swapcard.data.local

import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

// Temporary, until listings come from Firestore. Room calls this once, when the database file is created,
// so a deleted sample stays deleted. "sample-me" is the sample account of InMemorySessionRepository.
object SampleData : RoomDatabase.Callback() {
    override suspend fun onCreate(connection: SQLiteConnection) {
        connection.execSQL(PROFILES)
        connection.execSQL(LISTINGS)
    }
}

private const val PROFILES = """
INSERT INTO profiles (id, name) VALUES
('sample-me', 'Alex Rivera'),
('sample-dana', 'Dana Levi'),
('sample-noa', 'Noa Cohen')
"""

// strftime gives seconds since 1970, UTC. The image addresses are the ones TCGdex sends for these cards.
private const val LISTINGS = """
INSERT INTO listings (
    id, sellerId, cardId, cardName, setName, cardImageUrl, version, condition,
    priceCents, description, contactDetails, openToTrade, sold, createdAt
) VALUES
('sample-pikachu', 'sample-dana', 'base1-58', 'Pikachu', 'Base Set',
    'https://assets.tcgdex.net/en/base/base1/58', 'Normal', 'LightlyPlayed',
    450, 'Some wear on the corners.', 'Discord dana', 0, 0, strftime('%s', '2026-12-20 10:00:00') * 1000),
('sample-charizard', 'sample-noa', 'base1-4', 'Charizard', 'Base Set',
    'https://assets.tcgdex.net/en/base/base1/4', 'Holo', 'NearMint',
    12000, 'Light edge wear, no creases.', 'Discord noa', 1, 0, strftime('%s', '2026-12-24 10:00:00') * 1000),
('sample-eevee', 'sample-dana', 'base2-51', 'Eevee', 'Jungle',
    'https://assets.tcgdex.net/en/base/base2/51', 'Normal', 'ModeratelyPlayed',
    275, 'A crease on the back.', 'Discord dana', 0, 0, strftime('%s', '2026-12-18 10:00:00') * 1000),
('sample-my-blastoise', 'sample-me', 'base1-2', 'Blastoise', 'Base Set',
    'https://assets.tcgdex.net/en/base/base1/2', 'Holo', 'NearMint',
    6500, 'Kept in a sleeve since it was pulled.', 'Discord alexr', 0, 0, strftime('%s', '2026-12-22 10:00:00') * 1000),
('sample-my-snorlax', 'sample-me', 'base2-27', 'Snorlax', 'Jungle',
    'https://assets.tcgdex.net/en/base/base2/27', 'Normal', 'LightlyPlayed',
    850, 'Small scratch on the front.', 'Discord alexr', 0, 1, strftime('%s', '2026-12-15 10:00:00') * 1000)
"""
