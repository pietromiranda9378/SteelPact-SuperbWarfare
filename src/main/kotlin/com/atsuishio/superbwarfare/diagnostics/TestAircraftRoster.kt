package com.atsuishio.superbwarfare.diagnostics

object TestAircraftRoster {
    private const val PACK: String = "berts_vehicle_pack"

    private val LISTS: Map<Pair<Era, Role>, List<String>> = mapOf(
        (Era.MODERN to Role.FIGHTER) to listOf(
            "mig_29",
            "su_27",
            "f_16c",
            "f_15ex",
            "f_15c",
            "su_30",
            "su_35",
            "su_57",
            "mig_35",
            "f_22a",
            "fa_18e",
            "f_14d",
            "eurofighter_typhoon",
            "rafale",
            "saab_jas_39_gripen",
            "j_10a",
            "j_11a",
            "j_15d",
            "fc_31"
        ),
        (Era.COLDWAR to Role.FIGHTER) to listOf(
            "mig_9",
            "mig_15bis",
            "mig_21bis",
            "f_100c",
            "yak_15p",
            "mig_19s",
            "mig_23mld",
            "su_9",
            "su_15tm",
            "mig_25pd",
            "f9f_2",
            "f2h_2",
            "f3h",
            "f_86k",
            "f_102a",
            "f_104g",
            "f_4e",
            "f_8h",
            "f_5a",
            "f_14a",
            "meteor_f_8",
            "sabre_mk_6",
            "md_450_ouragan",
            "super_mystere",
            "mirage_3e",
            "mirage_f1",
            "saab_29_tunnan",
            "saab_35_draken",
            "j_2",
            "j_5"
        ),
        (Era.OLD to Role.FIGHTER) to listOf(
            "yak_3",
            "yak_9u",
            "p_51d",
            "supermarine_spitfire_griffon",
            "f8f_1",
            "j_26",
            "saab_j_21a_1",
            "ho_229"
        ),
        (Era.OLD to Role.ATTACKER) to listOf(
            "il_10",
            "ju_87_b2",
            "saab_j_21a_1"
        ),
        (Era.COLDWAR to Role.ATTACKER) to listOf(
            "a_7d",
            "a_10a",
            "f_84f",
            "f_4c",
            "fiat_g_91",
            "su_17",
            "su_25",
            "yak_38m",
            "q_5",
            "saab_32_lansen",
            "saab_37_viggen",
            "mirage_5"
        ),
        (Era.MODERN to Role.ATTACKER) to listOf(
            "a_10",
            "su_39",
            "f_15e",
            "fa_18c",
            "f_16a",
            "panavia_tornado_ids_marineflieger",
            "yak_141"
        ),
        (Era.OLD to Role.BOMBER) to listOf(
            "ju_87_b2",
            "il_10"
        ),
        (Era.COLDWAR to Role.BOMBER) to listOf(
            "b_47e",
            "vulcan_b2",
            "m_50a",
            "mirage_4a",
            "vautour_iin",
            "tu_22m",
            "f_111f",
            "su_24"
        ),
        (Era.MODERN to Role.BOMBER) to listOf(
            "b_1b",
            "tu_95ms",
            "h_6k",
            "f_15e",
            "su_39",
            "a_10"
        )
    )

    fun ids(era: Era, role: Role): List<String> {
        return LISTS.getValue(era to role).map { id ->
            if (':' in id) id else "$PACK:$id"
        }
    }

    fun all(): Map<Pair<Era, Role>, List<String>> {
        return Era.entries.flatMap { era ->
            Role.entries.map { role -> (era to role) to ids(era, role) }
        }.toMap()
    }

    fun era(id: String): Era? = Era.entries.firstOrNull { it.id == id }

    fun role(id: String): Role? = Role.entries.firstOrNull { it.id == id }

    enum class Era(val id: String) {
        OLD("old"),
        COLDWAR("coldwar"),
        MODERN("modern")
    }

    enum class Role(val id: String) {
        FIGHTER("fighter"),
        ATTACKER("attacker"),
        BOMBER("bomber")
    }
}
