package com.teEcclesia.identity.data.repository

import com.teEcclesia.identity.data.model.attendance.AddAttendeeDto
import com.teEcclesia.identity.data.model.attendance.AttendeeUserPreviewDto
import com.teEcclesia.identity.data.model.attendance.toDto
import com.teEcclesia.identity.data.model.attendance.ChurchServiceDto
import com.teEcclesia.identity.data.model.attendance.CreateEventDto
import com.teEcclesia.identity.data.model.attendance.CreateRepeatedEventDto
import com.teEcclesia.identity.data.model.attendance.CreateServiceDto
import com.teEcclesia.identity.data.model.attendance.EventAttendeeDto
import com.teEcclesia.identity.data.model.attendance.ServiceEventDto
import com.teEcclesia.identity.data.model.attendance.ServiceEventSearchItemDto
import com.teEcclesia.identity.data.model.attendance.ServiceRepeatedEventDto
import com.teEcclesia.identity.data.model.attendance.UserAttendanceHistoryDto
import com.teEcclesia.identity.data.model.attendance.toCreateRepeatedEventDto
import com.teEcclesia.identity.data.model.attendance.toDomain
import com.teEcclesia.identity.domain.model.attendance.AttendanceExportParam
import com.teEcclesia.identity.domain.model.attendance.AttendeeUserPreview
import com.teEcclesia.identity.domain.model.attendance.ChurchService
import com.teEcclesia.identity.domain.model.attendance.EventAttendee
import com.teEcclesia.identity.domain.model.attendance.ServiceEvent
import com.teEcclesia.identity.domain.model.attendance.ServiceEventSearchItem
import com.teEcclesia.identity.domain.model.attendance.ServiceRepeatedEvent
import com.teEcclesia.identity.domain.model.attendance.ServiceRepeatedEventRequest
import com.teEcclesia.identity.domain.model.attendance.UserAttendanceHistory
import com.teEcclesia.identity.domain.repository.AttendanceRepository
import com.teEcclesia.shared.data.dataSource.remote.dto.BasePagedData
import com.teEcclesia.shared.data.dataSource.remote.dto.toPagedData
import com.teEcclesia.shared.data.shared.BaseRepository
import com.teEcclesia.shared.domain.utils.PageQuery
import com.teEcclesia.shared.domain.utils.PagedData
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class AttendanceRepositoryImpl(
    client: HttpClient
) : BaseRepository(client), AttendanceRepository {

    override suspend fun getServices(page: Int, size: Int): PagedData<ChurchService> {
        val response = tryToExecute<BasePagedData<ChurchServiceDto>> {
            get("/api/v1/attendance/services") {
                parameter("page", page)
                parameter("size", size)
            }
        }
        return response.toPagedData { it.toDomain() }
    }

    override suspend fun createService(
        name: String,
        educationalStageIds: List<Long>,
        responsibleServantIds: List<String>,
        repeatedEvent : ServiceRepeatedEventRequest?
    ): ChurchService {
        val dto = tryToExecute<ChurchServiceDto> {
            post("/api/v1/attendance/services") {
                contentType(ContentType.Application.Json)
                setBody(
                    CreateServiceDto(
                        name = name,
                        educationalStageIds = educationalStageIds,
                        responsibleServantIds = responsibleServantIds,
                        repeatedEventDto = repeatedEvent?.toCreateRepeatedEventDto()
                    )
                )
            }
        }
        return dto.toDomain()
    }

    override suspend fun updateService(
        id: Long,
        name: String,
        educationalStageIds: List<Long>,
        responsibleServantIds: List<String>,
        repeatedEvent : ServiceRepeatedEventRequest?
    ): ChurchService {
        val dto = tryToExecute<ChurchServiceDto> {
            put("/api/v1/attendance/services/$id") {
                contentType(ContentType.Application.Json)
                setBody(
                    CreateServiceDto(
                        name = name,
                        educationalStageIds = educationalStageIds,
                        responsibleServantIds = responsibleServantIds,
                        repeatedEventDto = repeatedEvent?.toCreateRepeatedEventDto()
                    )
                )
            }
        }
        return dto.toDomain()
    }

    override suspend fun deleteService(id: Long) {
        tryToExecute<Unit> {
            delete("/api/v1/attendance/services/$id")
        }
    }

    override suspend fun getEvents(serviceId: Long, page: Int, size: Int): PagedData<ServiceEvent> {
        val response = tryToExecute<BasePagedData<ServiceEventDto>> {
            get("/api/v1/attendance/services/$serviceId/events") {
                parameter("page", page)
                parameter("size", size)
            }
        }
        return response.toPagedData { it.toDomain() }
    }

    override suspend fun searchEvents(
        query: String?,
        serviceId: Long?,
        fromDate: LocalDate?,
        toDate: LocalDate?,
        managedOnly: Boolean,
        pageQuery: PageQuery
    ): PagedData<ServiceEventSearchItem> {
        val response = tryToExecute<BasePagedData<ServiceEventSearchItemDto>> {
            get("/api/v1/attendance/events/search") {
                parameter("page", pageQuery.page)
                parameter("size", pageQuery.size)
                parameter("managedOnly", managedOnly)
                query?.trim()?.takeIf { it.isNotEmpty() }?.let { parameter("query", it) }
                if (serviceId != null) {
                    parameter("serviceId", serviceId)
                }
                if (fromDate != null) {
                    parameter("fromDate", fromDate.toString())
                }
                if (toDate != null) {
                    parameter("toDate", toDate.toString())
                }
            }
        }
        return response.toPagedData { it.toDomain() }
    }

    override suspend fun exportAttendanceExcel(param: AttendanceExportParam): ByteArray {
        return tryToExecute {
            post("/api/v1/attendance/export-excel") {
                timeout {
                    requestTimeoutMillis = EXPORT_TIMEOUT_MS
                    socketTimeoutMillis = EXPORT_TIMEOUT_MS
                }
                contentType(ContentType.Application.Json)
                setBody(param.toDto())
            }
        }
    }

    override suspend fun createEvent(
        serviceId: Long,
        name: String?,
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime
    ): ServiceEvent {
        val dto = tryToExecute<ServiceEventDto> {
            post("/api/v1/attendance/services/$serviceId/events") {
                contentType(ContentType.Application.Json)
                setBody(
                    CreateEventDto(
                        name = name,
                        eventDate = date.toString(),
                        startTime = startTime.toString(),
                        endTime = endTime.toString()
                    )
                )
            }
        }
        return dto.toDomain()
    }

    override suspend fun createRepeatedEvent(
        serviceId: Long,
        name: String?,
        startDate: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime,
        repeatEvery : Int
    ): ServiceRepeatedEvent {
        val dto = tryToExecute<ServiceRepeatedEventDto> {
            post("/api/v1/attendance/services/$serviceId/repeated-events") {
                contentType(ContentType.Application.Json)
                setBody(
                    CreateRepeatedEventDto(
                        name = name,
                        startDate = startDate.toString(),
                        startTime = startTime.toString(),
                        endTime = endTime.toString(),
                        repeatEvery = repeatEvery
                    )
                )
            }
        }
        return dto.toDomain()
    }

    override suspend fun updateEvent(
        eventId: Long,
        name: String?,
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime
    ): ServiceEvent {
        val dto = tryToExecute<ServiceEventDto> {
            put("/api/v1/attendance/events/$eventId") {
                contentType(ContentType.Application.Json)
                setBody(
                    CreateEventDto(
                        name = name,
                        eventDate = date.toString(),
                        startTime = startTime.toString(),
                        endTime = endTime.toString()
                    )
                )
            }
        }
        return dto.toDomain()
    }

    override suspend fun deleteEvent(eventId: Long) {
        tryToExecute<Unit> {
            delete("/api/v1/attendance/events/$eventId")
        }
    }

    override suspend fun getAttendees(eventId: Long, page: Int, size: Int): PagedData<EventAttendee> {
        val response = tryToExecute<BasePagedData<EventAttendeeDto>> {
            get("/api/v1/attendance/events/$eventId/attendees") {
                parameter("page", page)
                parameter("size", size)
            }
        }
        return response.toPagedData { it.toDomain() }
    }

    override suspend fun getUserByCode(code: String): AttendeeUserPreview {
        val dto = tryToExecute<AttendeeUserPreviewDto> {
            get("/api/v1/attendance/users/by-code/$code")
        }
        return dto.toDomain()
    }

    override suspend fun searchUsers(query: String): List<AttendeeUserPreview> {
        val dtos = tryToExecute<List<AttendeeUserPreviewDto>> {
            get("/api/v1/attendance/users/search") {
                parameter("query", query)
            }
        }
        return dtos.map { it.toDomain() }
    }

    override suspend fun searchServants(query: String): List<AttendeeUserPreview> {
        val dtos = tryToExecute<List<AttendeeUserPreviewDto>> {
            get("/api/v1/attendance/servants/search") {
                parameter("query", query)
            }
        }
        return dtos.map { it.toDomain() }
    }

    override suspend fun addAttendee(eventId: Long, code: String): EventAttendee {
        val dto = tryToExecute<EventAttendeeDto> {
            post("/api/v1/attendance/events/$eventId/attendees") {
                contentType(ContentType.Application.Json)
                setBody(AddAttendeeDto(code = code))
            }
        }
        return dto.toDomain()
    }

    override suspend fun removeAttendee(eventId: Long, userId: String) {
        tryToExecute<Unit> {
            delete("/api/v1/attendance/events/$eventId/attendees/$userId")
        }
    }

    override suspend fun getUserAttendanceHistory(
        userId: String,
        serviceId: Long?,
        page: Int,
        size: Int
    ): PagedData<UserAttendanceHistory> {
        val response = tryToExecute<BasePagedData<UserAttendanceHistoryDto>> {
            get("/api/v1/attendance/users/$userId/history") {
                parameter("page", page)
                parameter("size", size)
                if (serviceId != null) {
                    parameter("serviceId", serviceId)
                }
            }
        }
        return response.toPagedData { it.toDomain() }
    }

    override suspend fun getMyAttendanceHistory(
        serviceId: Long?,
        page: Int,
        size: Int
    ): PagedData<UserAttendanceHistory> {
        val response = tryToExecute<BasePagedData<UserAttendanceHistoryDto>> {
            get("/api/v1/attendance/my-history") {
                parameter("page", page)
                parameter("size", size)
                if (serviceId != null) {
                    parameter("serviceId", serviceId)
                }
            }
        }
        return response.toPagedData { it.toDomain() }
    }

    private companion object {
        const val EXPORT_TIMEOUT_MS = 120_000L
    }
}

