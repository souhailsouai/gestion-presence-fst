package tn.utm.fst.gestionpresence.nativeapp.data.repository

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.async
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import tn.utm.fst.gestionpresence.nativeapp.core.model.AcademicClass
import tn.utm.fst.gestionpresence.nativeapp.core.model.ApiException
import tn.utm.fst.gestionpresence.nativeapp.core.model.AppContract
import tn.utm.fst.gestionpresence.nativeapp.core.model.AttendanceDraft
import tn.utm.fst.gestionpresence.nativeapp.core.model.AttendanceRecord
import tn.utm.fst.gestionpresence.nativeapp.core.model.AttendanceSheet
import tn.utm.fst.gestionpresence.nativeapp.core.model.AuthSession
import tn.utm.fst.gestionpresence.nativeapp.core.model.DashboardStats
import tn.utm.fst.gestionpresence.nativeapp.core.model.MfaEnrollment
import tn.utm.fst.gestionpresence.nativeapp.core.model.PlanSession
import tn.utm.fst.gestionpresence.nativeapp.core.model.MfaFactor
import tn.utm.fst.gestionpresence.nativeapp.core.model.ReportSummary
import tn.utm.fst.gestionpresence.nativeapp.core.model.Student
import tn.utm.fst.gestionpresence.nativeapp.core.model.TeacherDirectoryEntry
import tn.utm.fst.gestionpresence.nativeapp.core.model.TeachingSession
import tn.utm.fst.gestionpresence.nativeapp.core.model.UserProfile
import tn.utm.fst.gestionpresence.nativeapp.core.security.SecureSessionStore
import tn.utm.fst.gestionpresence.nativeapp.data.remote.OnlineApiClient
import java.time.LocalDate
import java.io.File
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID

class PresenceRepository(context: Context) {
    private val appContext = context.applicationContext
    private val api = OnlineApiClient()
    private val sessionStore = SecureSessionStore(appContext)
    /** Dernières données affichées (chiffrées, propres à cet utilisateur) : l'accueil s'ouvre aussitôt, puis se met à jour. */
    private val cacheFile = File(appContext.filesDir, "donnees_accueil_v1.bin")
    private val cacheJson = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private var activeSession: AuthSession? = null
    private var activeProfile: UserProfile? = null

    fun isOnline(): Boolean {
        val connectivity = appContext.getSystemService(ConnectivityManager::class.java)
        val network = connectivity.activeNetwork ?: return false
        val capabilities = connectivity.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun session(): AuthSession? = activeSession
    fun profile(): UserProfile? = activeProfile
    fun assuranceLevel(): String = activeSession?.let(api::assuranceLevel) ?: "aal1"

    suspend fun login(identifier: String, credential: String, mode: String): LoginBundle {
        requireOnline()
        var session = api.login(identifier, credential)
        val profile = api.profile(session)
        if (profile.accountState != "active") throw ApiException("FORBIDDEN", "Ce compte est désactivé.")
        if (mode == "admin" && !profile.isAdmin) throw ApiException("FORBIDDEN", "Droits administrateur requis.")
        if (session.role != profile.role) session = session.copy(role = profile.role)
        activeSession = session
        activeProfile = profile
        sessionStore.save(session)
        return LoginBundle(session, profile, api.mfaFactors(session))
    }

    /** Ouverture instantanée : profil et données de la dernière ouverture, si la session enregistrée est la même
     *  (et déjà validée par la double authentification si elle est requise). Rien n'est lu sur le réseau. */
    suspend fun cachedStart(): Pair<UserProfile, RepositoryData>? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { cachedStartNow() }

    private fun cachedStartNow(): Pair<UserProfile, RepositoryData>? = runCatching {
        val session = sessionStore.load() ?: return null
        if (!cacheFile.exists()) return null
        val plain = sessionStore.decrypt(cacheFile.readBytes()) ?: return null
        val c = cacheJson.decodeFromString(CachedStart.serializer(), plain.decodeToString())
        if (c.userId != session.userId || c.profile.accountState != "active") return null
        if (c.profile.mfaRequired && api.assuranceLevel(session) != "aal2") return null
        // Les actions lancées pendant la mise à jour utilisent la session enregistrée (renouvelée si besoin).
        if (activeSession == null) { activeSession = session; activeProfile = c.profile }
        c.profile to hideS1(c.data)
    }.getOrNull()

    private suspend fun saveCache(data: RepositoryData) {
        val session = activeSession ?: return
        val profile = activeProfile ?: return
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { runCatching {
            val text = cacheJson.encodeToString(CachedStart.serializer(), CachedStart(session.userId, profile, data))
            val tmp = File(cacheFile.parentFile, cacheFile.name + ".tmp")
            tmp.writeBytes(sessionStore.encrypt(text.encodeToByteArray()))
            tmp.renameTo(cacheFile)
        } }
    }

    private fun clearCache() { runCatching { cacheFile.delete() } }

    suspend fun restore(): LoginBundle? {
        requireOnline()
        var session = sessionStore.load() ?: return null
        if (session.isExpired) session = api.refresh(session.refreshToken)
        return runCatching {
            val current = session
            val (profile, factors) = coroutineScope {
                val p = async { api.profile(current) }
                val f = async { runCatching { api.mfaFactors(current) }.getOrDefault(emptyList()) }
                // Les données de l'application se chargent en même temps que le profil.
                val d = async { runCatching { loadWith(current) }.getOrNull() }
                val result = p.await() to f.await()
                d.await()?.let { prefetched = System.currentTimeMillis() to it }
                result
            }
            if (profile.accountState != "active") throw ApiException("FORBIDDEN", "Ce compte est désactivé.")
            if (session.role != profile.role) session = session.copy(role = profile.role)
            activeSession = session
            activeProfile = profile
            sessionStore.save(session)
            LoginBundle(session, profile, factors)
        }.getOrElse {
            sessionStore.clear()
            clearCache()
            activeSession = null
            activeProfile = null
            null
        }
    }

    suspend fun logout() {
        activeSession?.let { runCatching { api.logout(it) } }
        activeSession = null
        activeProfile = null
        sessionStore.clearAll()
        clearCache()
    }

    /** Verrouille l'application sans fermer la session serveur (réouverture par empreinte). */
    fun lock() {
        activeSession = null
        activeProfile = null
    }

    /** Exécute un appel authentifié (session rafraîchie si besoin). */
    suspend fun <T> online(block: suspend (OnlineApiClient, AuthSession) -> T): T {
        requireOnline()
        return block(api, authorizedSession())
    }

    /** S1 : changer l'enseignant d'un groupe (séance pas encore commencée). */
    /** Ouvre (crée si besoin) la séance réelle d'un groupe du planning S1, comme le site (start_session_plan). */
    suspend fun startPlannedSession(planId: String): String {
        requireOnline()
        val r = api.callRpc(authorizedSession(), "start_session_plan", buildJsonObject { put("p_plan_id", planId) })
        return (r as? kotlinx.serialization.json.JsonPrimitive)?.content?.takeIf { it.isNotBlank() && it != "null" }
            ?: throw IllegalStateException("Séance non créée.")
    }

    /** « Faire l'appel » d'une case du planning S2 (tous les espaces) : crée ou retrouve la séance du groupe. */
    suspend fun startS2Slot(slotId: String): String {
        requireOnline()
        val r = api.callRpc(authorizedSession(), "v44_s2_start_slot", buildJsonObject { put("p_slot_id", slotId) })
        return (r as? kotlinx.serialization.json.JsonPrimitive)?.content?.takeIf { it.isNotBlank() && it != "null" }
            ?: throw IllegalStateException("Séance non créée.")
    }

    /** Change l'enseignant d'un groupe du planning S1 (ligne session_plans). */
    suspend fun assignS1Teacher(planId: String, groupNo: Int, code: String, teacherId: String, room: String) {
        requireOnline()
        require(planId.isNotBlank()) { "Séance du planning introuvable." }
        api.patchRows(authorizedSession(), "session_plans", mapOf("id" to "eq.$planId"), buildJsonObject {
            put("teacher_id", teacherId)
        })
    }

    /** Permutation de deux enseignants entre deux jours (cette semaine ou toutes les semaines futures). */
    suspend fun swapTeachers(a: String, dayA: Int, b: String, dayB: Int, effective: String, scope: String): Int {
        requireOnline()
        require(a != b) { "Les enseignants doivent être différents." }
        require(dayA != dayB) { "Les jours doivent être différents." }
        LocalDate.parse(effective)
        val session = authorizedSession()
        val r = api.callRpc(session, "v16_swap_teachers", buildJsonObject {
            put("p_teacher_a", a); put("p_day_a", dayA); put("p_teacher_b", b); put("p_day_b", dayB)
            put("p_effective_date", effective); put("p_scope", scope); put("p_context", "real")
        })
        checkOk(r, "Permutation refusée.")
        val monday = LocalDate.parse(effective).let { it.minusDays((it.dayOfWeek.value - 1).toLong()) }
        runCatching { api.callRpc(session, "v16_verify_teacher_week", buildJsonObject { put("p_week_start", monday.toString()); put("p_context", "real") }) }
        return ((r as? JsonObject)?.get("changed_assignments") as? kotlinx.serialization.json.JsonPrimitive)?.content?.toIntOrNull() ?: 0
    }

    private fun checkOk(r: kotlinx.serialization.json.JsonElement, fallback: String) {
        val o = r as? JsonObject ?: return
        val ok = (o["ok"] as? kotlinx.serialization.json.JsonPrimitive)?.content
        if (ok == "false") throw ApiException("VALIDATION_ERROR", (o["message"] as? kotlinx.serialization.json.JsonPrimitive)?.content ?: fallback)
    }

    fun hasSavedSession(): Boolean = sessionStore.hasSession()
    var biometricEnabled: Boolean
        get() = sessionStore.biometricEnabled
        set(value) { sessionStore.biometricEnabled = value; sessionStore.biometricOffered = true }
    var biometricOffered: Boolean
        get() = sessionStore.biometricOffered
        set(value) { sessionStore.biometricOffered = value }

    suspend fun enrollMfa(): MfaEnrollment {
        requireOnline()
        return api.enrollMfa(authorizedSession())
    }

    suspend fun verifyMfa(factorId: String, code: String): AuthSession {
        requireOnline()
        val updated = api.verifyMfa(authorizedSession(), factorId, code)
        activeSession = updated
        sessionStore.save(updated)
        return updated
    }

    suspend fun mfaFactors(): List<MfaFactor> {
        requireOnline()
        return api.mfaFactors(authorizedSession())
    }

    suspend fun removeMfa(factorId: String) {
        requireOnline()
        api.unenrollMfa(authorizedSession(), factorId)
    }

    /** S1 masqué à partir du 12/12/2026 ; un administrateur l'affiche avec « Archives S1 ». */
    var showS1Archive = false
    fun s1Hidden(): Boolean = java.time.LocalDate.now().toString() >= S1_HIDDEN_FROM && !showS1Archive

    /** Données préchargées pendant la connexion (utilisées une seule fois, si récentes). */
    private var prefetched: Pair<Long, RepositoryData>? = null

    suspend fun load(): RepositoryData {
        requireOnline()
        prefetched?.let { (at, data) ->
            prefetched = null
            if (System.currentTimeMillis() - at < 20_000) return data.also { saveCache(it) }
        }
        return loadWith(authorizedSession()).also { saveCache(it) }
    }

    private suspend fun loadWith(session: AuthSession): RepositoryData {
        // Toutes les lectures partent en parallèle : l'ouverture ne dépend plus que de la plus lente.
        val (lists, extras) = coroutineScope {
            val contractJob = async { runCatching { api.appContract(session) }.getOrElse { if (it is ApiException && it.code == "UNAUTHENTICATED") throw it else AppContract.DEFAULT } }
            val classes = async { api.classes(session) }
            val students = async { api.students(session) }
            val sessions = async { api.sessions(session) }
            val attendance = async { api.attendance(session) }
            val directory = async { api.teacherDirectory(session) }
            val plan = async { api.s2Plan(session) }
            val names = async { api.teacherNames(session) }
            val titles = async { api.manipulationTitles(session) }
            val s1 = async { api.s1Plan(session) }
            val manips = async { api.sessionManipulations(session) }
            val spaces = async { api.s2Spaces(session) }
            val s2 = async { runCatching { api.s2Context(session) }.getOrDefault(S2Context()) }
            Triple(classes.await(), students.await(), sessions.await()) to listOf(attendance.await(), directory.await(), plan.await(), names.await(), titles.await(), s1.await(), manips.await(), contractJob.await(), spaces.await(), s2.await())
        }
        val contract = extras[7] as AppContract
        if (contract.maintenanceEnabled) {
            throw ApiException("SERVER_UNAVAILABLE", contract.maintenanceMessage.ifBlank { "Application en maintenance." })
        }
        val (classes, students, sessions) = lists
        @Suppress("UNCHECKED_CAST") val attendance = extras[0] as List<AttendanceRecord>
        @Suppress("UNCHECKED_CAST") val directory = extras[1] as List<TeacherDirectoryEntry>
        @Suppress("UNCHECKED_CAST") val plan = extras[2] as List<PlanSession>
        @Suppress("UNCHECKED_CAST") val names = directory.associate { it.teacherId to it.teacherName } + (extras[3] as Map<String, String>)
        @Suppress("UNCHECKED_CAST") val titles = extras[4] as Map<String, String>
        @Suppress("UNCHECKED_CAST") val s1 = extras[5] as Pair<List<PlanSession>, Map<Int, List<String>>>
        @Suppress("UNCHECKED_CAST") val sessionManips = extras[6] as Map<String, String>
        @Suppress("UNCHECKED_CAST") val spaces = extras[8] as Pair<List<Pair<String, String>>, Set<String>>
        // Mes espaces : ceux dont je suis membre ; MPI1 · PC1 aussi pour un administrateur ou un compte sans espace.
        val mySpaces = spaces.second.toMutableSet().apply { if (session.role == "admin" || isEmpty()) add("00000000-0000-4000-8000-000000000001") }
        return hideS1(RepositoryData(
            contract = contract,
            classes = classes,
            students = students,
            sessions = sessions,
            attendance = attendance,
            directory = directory,
            stats = stats(classes, students, sessions, attendance),
            plan = plan,
            teacherNames = names,
            manipulationTitles = titles,
            s1Plan = s1.first,
            s1Pool = s1.second,
            sessionManipulations = sessionManips,
            spaces = spaces.first,
            mySpaces = mySpaces,
            s2 = extras[9] as S2Context
        ))
    }

    /** Après le S1 : séances, présences et planning du S1 disparaissent (sauf « Archives S1 »). */
    private fun hideS1(d: RepositoryData): RepositoryData {
        if (!s1Hidden()) return d
        val kept = d.sessions.filter { it.sessionDate >= S1_HIDDEN_FROM }
        val ids = kept.map { it.id }.toSet()
        val attendance = d.attendance.filter { it.sessionId in ids }
        // Classes et étudiants du S2 : sans LPC3 ni groupes disparus (G6), horaire du S2, chaque étudiant dans son groupe S2.
        val (classes, students) = S2Mode.apply(d.classes, d.students, d.s2)
        return d.copy(classes = classes, students = students, sessions = kept, attendance = attendance, s1Plan = emptyList(), s1Pool = emptyMap(),
            stats = stats(classes, students, kept, attendance), s1Hidden = true)
    }

    suspend fun addClass(
        name: String,
        module: String,
        track: String,
        classNumber: Int,
        groupNumber: Int,
        day: String?,
        startTime: String?,
        endTime: String?,
        room: String?
    ) {
        requireOnline()
        validateTimes(startTime, endTime)
        val session = authorizedSession()
        api.upsertClass(session, buildJsonObject {
            put("id", UUID.randomUUID().toString())
            put("teacher_id", session.userId)
            put("name", name.trim())
            put("module", module.trim())
            put("track", track)
            put("class_number", classNumber)
            put("group_number", groupNumber)
            if (day.isNullOrBlank()) put("day", JsonNull) else put("day", day)
            if (startTime.isNullOrBlank()) put("start_time", JsonNull) else put("start_time", startTime)
            if (endTime.isNullOrBlank()) put("end_time", JsonNull) else put("end_time", endTime)
            if (room.isNullOrBlank()) put("room", JsonNull) else put("room", room.trim())
        })
    }

    suspend fun addStudent(classId: String, lastName: String, firstName: String, email: String?) {
        requireOnline()
        require(lastName.isNotBlank() && firstName.isNotBlank()) { "Nom et prénom obligatoires." }
        // Même chemin que le site (contrôle des droits côté serveur, y compris LPC3).
        api.callRpc(authorizedSession(), "v31_add_student_authorized", buildJsonObject {
            put("p_student_id", UUID.randomUUID().toString())
            put("p_class_id", classId)
            put("p_last_name", lastName.trim())
            put("p_first_name", firstName.trim())
            if (email.isNullOrBlank()) put("p_email", JsonNull) else put("p_email", email.trim())
        })
    }

    /** Changement de groupe à partir d'une date d'effet (les présences passées restent attachées). */
    suspend fun assignStudent(studentId: String, classId: String, effectiveFrom: String) {
        requireOnline()
        LocalDate.parse(effectiveFrom)
        val res = api.callRpc(authorizedSession(), "v30_teacher_assign_student", buildJsonObject {
            put("p_student_id", studentId); put("p_class_id", classId); put("p_effective_from", effectiveFrom)
        })
        (res as? JsonObject)?.let { o ->
            val ok = (o["ok"] as? kotlinx.serialization.json.JsonPrimitive)?.content
            if (ok == "false") throw ApiException("VALIDATION_ERROR", (o["message"] as? kotlinx.serialization.json.JsonPrimitive)?.content ?: "Modification refusée.")
        }
        syncS2Group(studentId, classId)
    }

    /** Le groupe choisi pour l'étudiant est aussi son groupe S2 : PDF, planning et appel suivent (même règle que le site). */
    private suspend fun syncS2Group(studentId: String, classId: String) {
        if (!s1Hidden()) return
        val session = authorizedSession()
        val row = api.rows(session, "classes", "name,space_id", mapOf("id" to "eq.$classId"), "id").firstOrNull() ?: return
        fun text(k: String) = (row[k] as? kotlinx.serialization.json.JsonPrimitive)?.content.orEmpty()
        val m = Regex("^(.+)-G(\\d+)$").find(text("name")) ?: return
        api.patchRows(session, "v33_s2_group_members", mapOf("student_id" to "eq.$studentId", "space_id" to "eq.${text("space_id")}"), buildJsonObject {
            put("class_name", m.groupValues[1]); put("group_no", m.groupValues[2].toInt()); put("updated_at", java.time.Instant.now().toString())
        })
    }

    /** « Rendre inactif » (site) : l'étudiant quitte son groupe à partir d'une date ; ses présences passées sont conservées. */
    suspend fun endMembership(studentId: String, effectiveTo: String) {
        requireOnline()
        LocalDate.parse(effectiveTo)
        val res = api.callRpc(authorizedSession(), "v16_end_student_membership", buildJsonObject {
            put("p_student_id", studentId); put("p_effective_to", effectiveTo)
        })
        (res as? JsonObject)?.let { o ->
            val ok = (o["ok"] as? kotlinx.serialization.json.JsonPrimitive)?.content
            if (ok == "false") throw ApiException("VALIDATION_ERROR", (o["message"] as? kotlinx.serialization.json.JsonPrimitive)?.content ?: "Fin d’appartenance refusée.")
        }
        // Il quitte aussi les groupes S2 (réintégrable dans Gestion du S2 → Groupes).
        if (s1Hidden() && effectiveTo <= LocalDate.now().toString()) api.patchRows(authorizedSession(), "v33_s2_group_members", mapOf("student_id" to "eq.$studentId"), buildJsonObject {
            put("status", "exclu"); put("reason", "Rendu inactif le ${effectiveTo.split("-").reversed().joinToString("/")}"); put("updated_at", java.time.Instant.now().toString())
        })
    }

    suspend fun addSession(classId: String, date: String, startTime: String, endTime: String) {
        requireOnline()
        validateTimes(startTime, endTime)
        LocalDate.parse(date)
        val session = authorizedSession()
        api.upsertSession(session, buildJsonObject {
            put("id", UUID.randomUUID().toString())
            put("teacher_id", session.userId)
            put("class_id", classId)
            put("session_date", date)
            put("start_time", startTime)
            put("end_time", endTime)
        })
    }

    suspend fun completeSession(item: TeachingSession) {
        requireOnline()
        api.upsertSession(authorizedSession(), buildJsonObject {
            put("id", item.id)
            put("teacher_id", item.teacherId)
            put("class_id", item.classId)
            put("session_date", item.sessionDate)
            put("start_time", item.startTime)
            put("end_time", item.endTime)
            put("completed_at", java.time.Instant.now().toString())
        })
    }

    suspend fun deleteClass(id: String) = delete("classes", id)
    suspend fun deleteStudent(id: String) = delete("students", id)
    suspend fun deleteSession(id: String) = delete("sessions", id)

    suspend fun attendanceSheet(sessionId: String): AttendanceSheet {
        requireOnline()
        return api.getAttendanceSheet(authorizedSession(), sessionId)
    }

    suspend fun saveAttendance(
        sessionId: String,
        expectedRevision: Long,
        operationId: String,
        records: List<AttendanceDraft>,
        justification: String? = null
    ): AttendanceSheet {
        requireOnline()
        records.forEach { require(it.grade == null || it.grade in 0.0..20.0) { "La note doit être comprise entre 0 et 20." } }
        return api.saveAttendanceSheet(
            session = authorizedSession(),
            sessionId = sessionId,
            expectedRevision = expectedRevision,
            operationId = operationId,
            records = records,
            justification = justification
        )
    }

    suspend fun setMakeup(attendanceId: String, date: String?, note: String?) {
        requireOnline()
        date?.let { LocalDate.parse(it) }
        api.setMakeup(authorizedSession(), attendanceId, date, note)
    }

    suspend fun adminCreateTeacher(username: String, fullName: String, password: String): JsonObject {
        requireOnline()
        return api.adminAction(authorizedSession(), buildJsonObject {
            put("action", "create")
            put("username", username)
            put("full_name", fullName)
            put("password", password)
        })
    }

    suspend fun adminResetPassword(userId: String, password: String, justification: String): JsonObject {
        requireOnline()
        return api.adminAction(authorizedSession(), buildJsonObject {
            put("action", "reset_password")
            put("user_id", userId)
            put("password", password)
            put("justification", justification)
        })
    }

    suspend fun changeOwnPin(current: String, new: String) {
        requireOnline()
        try { api.changeOwnPin(authorizedSession(), current, new) }
        catch (e: ApiException) {
            throw IllegalStateException(when (e.code) {
                "INVALID_CURRENT_PIN" -> "PIN actuel incorrect."
                "SAME_PIN" -> "Le nouveau PIN doit être différent du PIN actuel."
                "PIN_NOT_CONFIGURED" -> "Aucun PIN n’est configuré pour ce compte. Contactez l’administrateur."
                "UNAUTHENTICATED" -> "Session expirée. Reconnectez-vous puis réessayez."
                else -> e.message ?: "Changement de PIN impossible."
            })
        }
    }

    suspend fun adminSetPin(pin: String): JsonObject {
        requireOnline()
        return api.adminAction(authorizedSession(), buildJsonObject {
            put("action", "set_admin_pin")
            put("pin", pin)
        })
    }

    fun reports(data: RepositoryData): List<ReportSummary> {
        val attendanceBySession = data.attendance.groupBy { it.sessionId }
        return data.classes.map { academicClass ->
            val sessionIds = data.sessions.filter { it.classId == academicClass.id }.map { it.id }.toSet()
            val records = attendanceBySession.filterKeys(sessionIds::contains).values.flatten()
            ReportSummary(
                title = "${academicClass.name} — ${academicClass.module}",
                totalRecords = records.size,
                present = records.count { it.status.wireValue == "present" },
                absent = records.count { it.status.wireValue == "absent" },
                late = records.count { it.status.wireValue == "retard" },
                justified = records.count { it.status.wireValue == "justifie" },
                averageGrade = records.mapNotNull { it.grade }.takeIf { it.isNotEmpty() }?.average()
            )
        }
    }

    private suspend fun delete(table: String, id: String) {
        requireOnline()
        api.deleteRow(authorizedSession(), table, id)
    }

    private suspend fun authorizedSession(): AuthSession {
        var session = activeSession ?: throw ApiException("UNAUTHENTICATED", "Session absente.")
        if (session.isExpired) {
            session = api.refresh(session.refreshToken)
            activeSession = session
            sessionStore.save(session)
        }
        return session
    }

    private fun requireOnline() {
        if (!isOnline()) throw ApiException("NETWORK_UNAVAILABLE", "Connexion Internet requise.")
    }

    private fun validateTimes(start: String?, end: String?) {
        if (!start.isNullOrBlank() && !end.isNullOrBlank()) {
            require(start < end) { "L’heure de début doit précéder l’heure de fin." }
        }
    }

    private fun stats(
        classes: List<AcademicClass>,
        students: List<Student>,
        sessions: List<TeachingSession>,
        attendance: List<AttendanceRecord>
    ): DashboardStats = DashboardStats(
        classCount = classes.size,
        studentCount = students.size,
        sessionCount = sessions.size,
        attendanceCount = attendance.size,
        presentCount = attendance.count { it.status.wireValue == "present" },
        absentCount = attendance.count { it.status.wireValue == "absent" },
        lateCount = attendance.count { it.status.wireValue == "retard" },
        justifiedCount = attendance.count { it.status.wireValue == "justifie" }
    )
}

data class LoginBundle(
    val session: AuthSession,
    val profile: UserProfile,
    val factors: List<MfaFactor>
)

const val S1_HIDDEN_FROM = "2026-12-12"

/** Contenu du fichier d'ouverture rapide. */
@Serializable
data class CachedStart(val userId: String, val profile: UserProfile, val data: RepositoryData)

@Serializable
data class RepositoryData(
    val contract: AppContract,
    val classes: List<AcademicClass>,
    val students: List<Student>,
    val sessions: List<TeachingSession>,
    val attendance: List<AttendanceRecord>,
    val directory: List<TeacherDirectoryEntry>,
    val stats: DashboardStats,
    val plan: List<PlanSession> = emptyList(),
    val teacherNames: Map<String, String> = emptyMap(),
    val manipulationTitles: Map<String, String> = emptyMap(),
    val s1Plan: List<PlanSession> = emptyList(),
    val s1Pool: Map<Int, List<String>> = emptyMap(),
    val sessionManipulations: Map<String, String> = emptyMap(),
    val spaces: List<Pair<String, String>> = emptyList(),
    val s1Hidden: Boolean = false,
    val mySpaces: Set<String> = setOf("00000000-0000-4000-8000-000000000001"),
    /** Créneaux, groupes et intervenants du S2. */
    val s2: S2Context = S2Context()
) {
    /** Titre d'une manipulation dans son espace. */
    fun manipTitle(spaceId: String, code: String): String? = manipulationTitles["$spaceId|$code"] ?: manipulationTitles[code].takeIf { spaceId == "00000000-0000-4000-8000-000000000001" }

    // Index calculés une seule fois : l'interface ne parcourt plus les 1000+ présences à chaque affichage.
    val classById: Map<String, AcademicClass> by lazy { classes.associateBy { it.id } }
    val sessionById: Map<String, TeachingSession> by lazy { sessions.associateBy { it.id } }
    val attendanceBySession: Map<String, List<AttendanceRecord>> by lazy { attendance.groupBy { it.sessionId } }
    val attendanceByStudent: Map<String, List<AttendanceRecord>> by lazy { attendance.groupBy { it.studentId } }
    val studentsByClass: Map<String, List<Student>> by lazy { students.groupBy { it.classId } }

    /**
     * Sections : "PHY" = MPI1 · PC1 (espace historique), "LPC" = LPC3 (Ondes et Vibrations),
     * "SP:<id>" = chaque autre espace (LPHE1, LPC1…), séparé comme LPC3.
     */
    fun forModule(module: String): RepositoryData {
        val keep = classes.filter { moduleOf(it) == module }
        val ids = keep.map { it.id }.toSet()
        val keptSessions = sessions.filter { it.classId in ids }
        val sessionIds = keptSessions.map { it.id }.toSet()
        val space = spaceOfModule(module)
        // Planning S2 : celui de la section, plus (lecture seule, au choix) celui des espaces dont on n'est pas membre.
        val readOnly = spaces.map { it.first }.filter { it !in mySpaces }.toSet()
        return copy(
            classes = keep,
            students = students.filter { it.classId in ids },
            sessions = keptSessions,
            attendance = attendance.filter { it.sessionId in sessionIds },
            plan = if (space == null) emptyList() else plan.filter { it.spaceId == space || it.spaceId in readOnly },
            s1Plan = if (module == "PHY") s1Plan else emptyList(),
            spaces = if (space == null) spaces else spaces.filter { it.first == space || it.first in readOnly },
            mySpaces = if (space == null) mySpaces else setOf(space),
            s2 = if (space == null) S2Context() else s2.copy(slots = s2.slots.filter { it.spaceId == space }, members = s2.members.filter { it.spaceId == space },
                teachers = s2.teachers.filter { it.spaceId == space }, manips = s2.manips.filterKeys { it == space })
        )
    }

    fun hasModule(module: String): Boolean {
        // LPC3 n'a pas de S2 : sa section disparaît avec le S1 (elle revient avec « Archives S1 »).
        if (module == "LPC" && s1Hidden) return false
        val space = spaceOfModule(module)
        return classes.any { moduleOf(it) == module } || (space != null && space != DEFAULT_SPACE && space in mySpaces)
    }

    /** Manipulations proposées dans les filtres : celles du S2, ou M1–M6 pour les archives du S1. */
    val manipCodes: List<String> get() = s2.manips.values.flatten().distinct().sortedBy { it.drop(1).toIntOrNull() ?: 99 }.takeIf { s1Hidden && it.isNotEmpty() } ?: (1..6).map { "M$it" }

    /** Sections visibles, dans l'ordre : MPI1 · PC1, LPC3, puis les autres espaces (nom de l'espace). */
    fun modules(): List<Pair<String, String>> = buildList {
        if (hasModule("PHY")) add("PHY" to "MPI1 · PC1")
        if (hasModule("LPC")) add("LPC" to "LPC3")
        spaces.filter { it.first != DEFAULT_SPACE && hasModule("SP:${it.first}") }.sortedBy { it.second }.forEach { add("SP:${it.first}" to it.second) }
    }

    companion object {
        const val DEFAULT_SPACE = "00000000-0000-4000-8000-000000000001"
        fun moduleOf(c: AcademicClass): String = when {
            c.module.equals("TP Ondes et Vibrations", true) || c.name.startsWith("LPC3", true) -> "LPC"
            c.spaceId != null && c.spaceId != DEFAULT_SPACE -> "SP:${c.spaceId}"
            else -> "PHY"
        }
        /** Espace d'une section : "PHY" → espace historique, "SP:<id>" → <id>, "LPC" → aucun (pas de S2). */
        fun spaceOfModule(module: String): String? = when {
            module == "PHY" -> DEFAULT_SPACE
            module.startsWith("SP:") -> module.removePrefix("SP:")
            else -> null
        }
    }
}
