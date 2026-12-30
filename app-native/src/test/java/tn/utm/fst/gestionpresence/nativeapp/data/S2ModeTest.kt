package tn.utm.fst.gestionpresence.nativeapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import tn.utm.fst.gestionpresence.nativeapp.core.model.AcademicClass
import tn.utm.fst.gestionpresence.nativeapp.core.model.Student
import tn.utm.fst.gestionpresence.nativeapp.data.repository.*

class S2ModeTest {
    private val def = RepositoryData.DEFAULT_SPACE
    private fun cls(id: String, name: String, space: String? = def, module: String = "TP Physique") = AcademicClass(id, "t", name, module, "MPI", 1, 1, "Lundi", "14:00", "17:00", null, 1, space)
    private fun st(id: String, c: String) = Student(id, "t", c, "NOM$id", "P", null, 1)
    private val ctx = S2Context(
        slots = listOf(S2ClassSlot(def, "MPI1-A", 1, "13:45", "16:45", 5)),
        members = listOf(S2GroupMember("s1", def, "MPI1-A", 2, false), S2GroupMember("s2", def, "MPI1-A", 1, true)))
    private val classes = listOf(cls("a1", "MPI1-A-G1"), cls("a2", "MPI1-A-G2"), cls("a6", "MPI1-A-G6"), cls("l", "LPC3-G1", module = "TP Ondes et Vibrations"), cls("x", "LPHE1", "autre"))

    @Test fun classesDuS2() {
        val (c, _) = S2Mode.apply(classes, emptyList(), ctx)
        assertEquals("ni LPC3 ni G6", listOf("a1", "a2", "x"), c.map { it.id })
        assertEquals("13:45", c.first().startTime); assertEquals("16:45", c.first().endTime)
        assertEquals("un autre espace sans créneau ne change pas", "14:00", c.last().startTime)
    }

    @Test fun etudiantsDansLeurGroupeS2() {
        val (_, s) = S2Mode.apply(classes, listOf(st("s1", "a6"), st("s2", "a1"), st("s3", "a1"), st("s4", "l")), ctx)
        assertEquals("s1 passe de G6 à G2 ; s2 est mis de côté ; s3 (nouveau) reste ; LPC3 caché", listOf("s1" to "a2", "s3" to "a1"), s.map { it.id to it.classId })
    }

    @Test fun uneManipulationUnIntervenantParJour() {
        val rows = listOf(S2DayTeacher(def, 1, "t1", listOf("M1")), S2DayTeacher(def, 1, "t2", listOf("M1")), S2DayTeacher(def, 4, "t3", listOf("M1")), S2DayTeacher(def, 1, "t4"))
        assertEquals(listOf("Lundi M1"), S2Mode.conflicts(rows))
        assertTrue("« À définir » n'est jamais un conflit", S2Mode.conflicts(rows.filter { it.codes.isEmpty() }).isEmpty())
    }
}
