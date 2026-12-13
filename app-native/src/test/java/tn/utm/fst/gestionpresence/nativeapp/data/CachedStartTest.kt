package tn.utm.fst.gestionpresence.nativeapp.data

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import tn.utm.fst.gestionpresence.nativeapp.core.model.AcademicClass
import tn.utm.fst.gestionpresence.nativeapp.core.model.AppContract
import tn.utm.fst.gestionpresence.nativeapp.core.model.AttendanceRecord
import tn.utm.fst.gestionpresence.nativeapp.core.model.AttendanceStatus
import tn.utm.fst.gestionpresence.nativeapp.core.model.DashboardStats
import tn.utm.fst.gestionpresence.nativeapp.core.model.PlanSession
import tn.utm.fst.gestionpresence.nativeapp.core.model.PlanSlot
import tn.utm.fst.gestionpresence.nativeapp.core.model.Student
import tn.utm.fst.gestionpresence.nativeapp.core.model.TeachingSession
import tn.utm.fst.gestionpresence.nativeapp.core.model.UserProfile
import tn.utm.fst.gestionpresence.nativeapp.data.repository.CachedStart
import tn.utm.fst.gestionpresence.nativeapp.data.repository.RepositoryData

/** Ouverture instantanée : les données enregistrées se relisent à l'identique. */
class CachedStartTest {
    @Test
    fun roundTrip() {
        val data = RepositoryData(
            contract = AppContract.DEFAULT,
            classes = listOf(AcademicClass("c", "t", "MPI1-A-G1", "TP", null, 1, 1, null, "13:45", "16:45", null, 3, null)),
            students = listOf(Student("s", "t", "c", "Nom", "Prénom", null, 1)),
            sessions = listOf(TeachingSession("x", "t", "c", "2027-01-11", "13:45", "16:45", null, 2)),
            attendance = listOf(AttendanceRecord("a", "x", "s", AttendanceStatus.ABSENT, "", 0.0, 4, null, "2027-01-20", "ok")),
            directory = emptyList(),
            stats = DashboardStats(1, 1, 1, 1, 0, 1, 0, 0),
            plan = listOf(PlanSession("p", "MPI1-A", "2027-01-11", "13:45", "16:45", 1, false, listOf(PlanSlot(groupNo = 1, manipulation = "M1", teacherId = null, room = "A")))),
            teacherNames = mapOf("t" to "Dr. Test"),
            spaces = listOf("00000000-0000-4000-8000-000000000001" to "MPI1 · PC1"),
            mySpaces = setOf("00000000-0000-4000-8000-000000000001")
        )
        val c = CachedStart("u", UserProfile("u", null, "x", "Dr. Test", "admin", "active", false), data)
        val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
        val back = json.decodeFromString(CachedStart.serializer(), json.encodeToString(CachedStart.serializer(), c))
        assertEquals(c, back)
        assertEquals(1, back.data.attendanceBySession["x"]?.size)
    }
}
