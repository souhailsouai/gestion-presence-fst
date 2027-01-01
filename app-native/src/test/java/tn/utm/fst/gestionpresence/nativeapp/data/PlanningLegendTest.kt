package tn.utm.fst.gestionpresence.nativeapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import tn.utm.fst.gestionpresence.nativeapp.feature.s2.PlanningPdf

class PlanningLegendTest {
    private val len = { t: String -> t.length.toFloat() }

    @Test fun legendeSurPlusieursLignes() {
        val items = listOf("M1 : champ électrique", "M2 : champ magnétique", "M3 : pendule", "M4 : chute libre")
        val lines = PlanningPdf.packLines(items, 55f, measure = len)
        assertTrue(lines.size > 1 && lines.all { it.length <= 55 })
        items.forEach { i -> assertEquals("un intitulé n'est jamais coupé", 1, lines.count { i in it }) }
    }

    @Test fun rienSansIntitule() {
        assertEquals(emptyList<String>(), PlanningPdf.packLines(listOf(""), 50f, "Intervenants du lundi : ", len))
        assertEquals(listOf("Intervenants du lundi : M1 : X"), PlanningPdf.packLines(listOf("M1 : X"), 50f, "Intervenants du lundi : ", len))
    }
}
