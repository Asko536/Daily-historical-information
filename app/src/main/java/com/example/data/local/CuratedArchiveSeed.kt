package com.example.data.local

import com.example.domain.MonthDay

/**
 * Curated, factually verified historical surprises used immediately on first launch
 * and as a graceful offline archive whenever Wikimedia is unreachable.
 */
object CuratedArchiveSeed {

    private data class SeedEntry(
        val key: String,
        val year: Int?,
        val headline: String,
        val summary: String,
        val relatedTitles: List<String>,
        val articleUrl: String?,
    )

    private val december25Entries = listOf(
        SeedEntry(
            key = "dec25_newton",
            year = 1642,
            headline = "Isaac Newton was born on Christmas Day — under the old calendar",
            summary = "In England, still using the Julian calendar in 1642, Isaac Newton arrived on December 25. On the modern Gregorian calendar used across continental Europe, the same morning was already January 4, 1643. Premature and reportedly small enough to fit inside a quart mug, he went on to describe universal gravitation and calculus.",
            relatedTitles = listOf("Isaac Newton", "Julian calendar", "Gregorian calendar"),
            articleUrl = "https://en.wikipedia.org/wiki/Isaac_Newton",
        ),
        SeedEntry(
            key = "dec25_truce",
            year = 1914,
            headline = "Enemies laid down arms for carols and football in No Man's Land",
            summary = "Along stretches of the Western Front during World War I, German and Allied soldiers climbed out of opposing trenches on Christmas morning, traded tobacco and buttons, sang Silent Night across the frost, and kicked improvised balls through shell craters. Commanders swiftly ordered it never to happen again.",
            relatedTitles = listOf("Christmas truce", "Western Front (World War I)"),
            articleUrl = "https://en.wikipedia.org/wiki/Christmas_truce",
        ),
        SeedEntry(
            key = "dec25_delaware",
            year = 1776,
            headline = "Washington crossed an icy river in the dead of a winter storm",
            summary = "Late on December 25, 1776, George Washington led roughly 2,400 Continental soldiers across the ice-choked Delaware River through sleet and biting wind. The audacious surprise march on Trenton at dawn reshaped morale during a bleak turning point of the American Revolutionary War.",
            relatedTitles = listOf("George Washington's crossing of the Delaware River", "Battle of Trenton"),
            articleUrl = "https://en.wikipedia.org/wiki/George_Washington%27s_crossing_of_the_Delaware_River",
        ),
        SeedEntry(
            key = "dec25_charlemagne",
            year = 800,
            headline = "Charlemagne claimed his coronation was a total surprise",
            summary = "As Charlemagne knelt in prayer inside Old St. Peter's Basilica in Rome, Pope Leo III placed a crown upon his head and proclaimed him Emperor of the Romans. His biographer Einhard later insisted Charlemagne would never have entered the church that day had he known the Pope's plan.",
            relatedTitles = listOf("Charlemagne", "Pope Leo III"),
            articleUrl = "https://en.wikipedia.org/wiki/Charlemagne",
        ),
        SeedEntry(
            key = "dec25_apollo8",
            year = 1968,
            headline = "Astronauts burned their engine on the far side of the Moon",
            summary = "In radio silence behind the Moon on Christmas Day 1968, Apollo 8's crew fired their main engine to break lunar orbit and head home. Mission Control waited anxiously until Jim Lovell radioed calmly: 'Please be informed there is a Santa Claus.'",
            relatedTitles = listOf("Apollo 8", "Earthrise"),
            articleUrl = "https://en.wikipedia.org/wiki/Apollo_8",
        ),
        SeedEntry(
            key = "dec25_jwst",
            year = 2021,
            headline = "A golden origami telescope launched toward the dawn of time",
            summary = "On December 25, 2021, the James Webb Space Telescope lifted off from French Guiana folded like intricate origami inside an Ariane 5 fairing. Over the following weeks it completed 344 single-point-of-failure deployments in deep space to peer back more than 13.5 billion years.",
            relatedTitles = listOf("James Webb Space Telescope", "Lagrange point"),
            articleUrl = "https://en.wikipedia.org/wiki/James_Webb_Space_Telescope",
        ),
    )

    private val evergreenEntries = listOf(
        SeedEntry(
            key = "evergreen_emu",
            year = 1932,
            headline = "Australia once deployed machine guns against wandering emus",
            summary = "In late 1932, Western Australian farmers struggling with 20,000 crop-raiding emus enlisted the Royal Australian Artillery. Armed with two Lewis guns and 10,000 rounds, the soldiers discovered the birds split into agile guerrilla flocks and outran trucks. The campaign ended in quiet defeat.",
            relatedTitles = listOf("Emu War", "Western Australia"),
            articleUrl = "https://en.wikipedia.org/wiki/Emu_War",
        ),
        SeedEntry(
            key = "evergreen_antikythera",
            year = -150,
            headline = "Ancient Greeks built a bronze gear-driven sky computer",
            summary = "Recovered from a Roman-era shipwreck in 1901, the Antikythera mechanism contains more than 30 interlocking bronze gears. Modern X-ray tomography revealed it predicted solar eclipses, lunar phases, and even the four-year cycle of the ancient Olympic Games over 1,500 years before European astronomical clocks.",
            relatedTitles = listOf("Antikythera mechanism", "Ancient Greek astronomy"),
            articleUrl = "https://en.wikipedia.org/wiki/Antikythera_mechanism",
        ),
        SeedEntry(
            key = "evergreen_lovelace",
            year = 1843,
            headline = "The first published computer program appeared in a footnote",
            summary = "While translating an Italian article on Charles Babbage's unbuilt Analytical Engine, Ada Lovelace added notes three times longer than the original essay. Note G contained an algorithm to calculate Bernoulli numbers—and her startling insight that machines could weave music and symbols, not merely arithmetic.",
            relatedTitles = listOf("Ada Lovelace", "Analytical Engine"),
            articleUrl = "https://en.wikipedia.org/wiki/Ada_Lovelace",
        ),
        SeedEntry(
            key = "evergreen_dancing",
            year = 1518,
            headline = "Hundreds of people danced nonstop through Strasbourg's streets",
            summary = "In July 1518, a woman began dancing fervently in a Strasbourg alleyway and could not stop. Within weeks, dozens—and eventually hundreds—joined her in a bizarre wave of exhaustion now studied as one of history's clearest cases of mass psychogenic illness during a summer of famine and fever.",
            relatedTitles = listOf("Dancing plague of 1518", "Strasbourg"),
            articleUrl = "https://en.wikipedia.org/wiki/Dancing_plague_of_1518",
        ),
        SeedEntry(
            key = "evergreen_marathon",
            year = 1904,
            headline = "The 1904 Olympic marathon was a surreal obstacle course",
            summary = "Run on dusty Missouri roads in 90-degree heat with only one water station, St. Louis's marathon saw the winner revived with strychnine and brandy, another runner chased a mile off course by wild dogs, and one exhausted contestant stop to nap in an orchard after eating rotten apples.",
            relatedTitles = listOf("Athletics at the 1904 Summer Olympics – Men's marathon"),
            articleUrl = "https://en.wikipedia.org/wiki/Athletics_at_the_1904_Summer_Olympics_%E2%80%93_Men%27s_marathon",
        ),
        SeedEntry(
            key = "evergreen_cleopatra",
            year = -30,
            headline = "Cleopatra lived closer to the Moon landing than the Great Pyramid",
            summary = "The Great Pyramid of Giza was completed around 2560 BCE—roughly 2,500 years before Cleopatra VII walked Alexandria's marble streets. Yet only about 2,000 years separate Cleopatra's era from Apollo 11 stepping onto lunar dust in 1969.",
            relatedTitles = listOf("Cleopatra", "Great Pyramid of Giza"),
            articleUrl = "https://en.wikipedia.org/wiki/Cleopatra",
        ),
        SeedEntry(
            key = "evergreen_voynich",
            year = 1420,
            headline = "A 240-page illustrated book remains utterly undeciphered",
            summary = "Radiocarbon-dated to early 15th-century parchment, the Voynich manuscript brims with botanical drawings of unknown plants, zodiac rings, and flowing loops of an unknown script. Master cryptographers, linguists, and computer scientists have tested it for over a century without a consensus reading.",
            relatedTitles = listOf("Voynich manuscript"),
            articleUrl = "https://en.wikipedia.org/wiki/Voynich_manuscript",
        ),
        SeedEntry(
            key = "evergreen_oxford",
            year = 1096,
            headline = "Oxford University is older than the Aztec Empire",
            summary = "Evidence of teaching at Oxford dates back to 1096, making it a thriving hub of scholars centuries before Tenochtitlan was founded in 1325. In fact, Oxford already had its earliest residential colleges standing when the Aztec Triple Alliance formed in 1428.",
            relatedTitles = listOf("University of Oxford", "Tenochtitlan"),
            articleUrl = "https://en.wikipedia.org/wiki/University_of_Oxford",
        ),
    )

    fun forDate(monthDay: MonthDay): List<HistorySurpriseEntity> {
        val pool = if (monthDay.month == 12 && monthDay.day == 25) {
            december25Entries
        } else {
            val rotated = ArrayList<SeedEntry>(4)
            val offset = (monthDay.month * 31 + monthDay.day) % evergreenEntries.size
            for (i in 0 until 4) {
                rotated.add(evergreenEntries[(offset + i) % evergreenEntries.size])
            }
            rotated
        }

        return pool.mapIndexed { index, entry ->
            HistorySurpriseEntity(
                id = "curated_${monthDay.dateKey}_${entry.key}",
                month = monthDay.month,
                day = monthDay.day,
                dateKey = monthDay.dateKey,
                year = entry.year,
                category = "curated",
                headline = entry.headline,
                summary = entry.summary,
                imageUrl = null,
                articleUrl = entry.articleUrl,
                relatedTitlesEncoded = entry.relatedTitles.joinToString("||"),
                isCurated = true,
                isFeaturedForDay = index == 0,
                sortOrder = 1000 + index,
            )
        }
    }
}
