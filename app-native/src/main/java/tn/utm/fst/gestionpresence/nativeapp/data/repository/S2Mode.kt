package tn.utm.fst.gestionpresence.nativeapp.data.repository

import kotlinx.serialization.Serializable
import tn.utm.fst.gestionpresence.nativeapp.core.model.AcademicClass
import tn.utm.fst.gestionpresence.nativeapp.core.model.Student

/*
 * L'application est au S2 : mêmes règles que « web/v59-mode-s2.js » sur le site.
 * Affichage seulement ; les données du S1 restent en base et reviennent avec « Archives S1 ».
 */
@Serializable data class S2ClassSlot(val spaceId: String, val className: String, val weekday: Int, val start: String, val end: String, val groups: Int, val pairOrder: Int = 1)
@Serializable data class S2GroupMember(val studentId: String, val spaceId: String, val className: String, val groupNo: Int, val excluded: Boolean)
@Serializable data class S2DayTeacher(val spaceId: String, val weekday: Int, val teacherId: String, val codes: List<String> = emptyList())
@Serializable data class S2Context(
    val slots: List<S2ClassSlot> = emptyList(),
    val members: List<S2GroupMember> = emptyList(),
    val teachers: List<S2DayTeacher> = emptyList(),
    /** Manipulations actives, par espace. */
    val manips: Map<String, List<String>> = emptyMap()
)

val S2_DAYS = mapOf(1 to "Lundi", 2 to "Mardi", 3 to "Mercredi", 4 to "Jeudi", 5 to "Vendredi", 6 to "Samedi")
private val GROUP = Regex("^(.+)-G(\\d+)$")

object S2Mode {
    private fun space(c: AcademicClass) = c.spaceId ?: RepositoryData.DEFAULT_SPACE

    /** Classe au S2 ; null = cachée (LPC3, groupe qui n'existe plus au S2 comme G6). Sans créneau S2 : inchangée. */
    fun viewClass(c: AcademicClass, slots: Map<Pair<String, String>, S2ClassSlot>): AcademicClass? {
        if (RepositoryData.moduleOf(c) == "LPC") return null
        val m = GROUP.find(c.name)
        val slot = slots[space(c) to (m?.groupValues?.get(1) ?: c.name)] ?: return c
        if (m != null && m.groupValues[2].toInt() > slot.groups) return null
        return c.copy(day = S2_DAYS[slot.weekday] ?: c.day, startTime = slot.start, endTime = slot.end)
    }

    /** Étudiant dans son groupe S2 ; null = caché (LPC3 ou « mis de côté »). Sans groupe S2 : inchangé. */
    fun viewStudent(s: Student, classes: Map<String, AcademicClass>, members: Map<String, S2GroupMember>, byName: Map<Pair<String, String>, String>): Student? {
        if (classes[s.classId]?.let { RepositoryData.moduleOf(it) == "LPC" } == true) return null
        val m = members[s.id] ?: return s
        if (m.excluded) return null
        val target = byName[m.spaceId to "${m.className}-G${m.groupNo}"] ?: return s
        return if (target == s.classId) s else s.copy(classId = target)
    }

    fun apply(classes: List<AcademicClass>, students: List<Student>, ctx: S2Context): Pair<List<AcademicClass>, List<Student>> {
        val slots = ctx.slots.associateBy { it.spaceId to it.className }
        val byId = classes.associateBy { it.id }
        val byName = classes.associate { (space(it) to it.name) to it.id }
        val members = ctx.members.associateBy { it.studentId }
        return classes.mapNotNull { viewClass(it, slots) } to students.mapNotNull { viewStudent(it, byId, members, byName) }
    }

    /** Une manipulation n'a qu'un intervenant par jour : liste des conflits (« Lundi M1 »). */
    fun conflicts(rows: List<S2DayTeacher>): List<String> =
        rows.flatMap { r -> r.codes.map { r.weekday to it } }.groupBy { it }.filter { it.value.size > 1 }.keys.map { (d, c) -> "${S2_DAYS[d]} $c" }
}
