import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.pebble.*
import io.ktor.server.http.content.*
import io.ktor.server.request.*

fun Application.configureRouting() {
    routing {

        staticResources("/static", "static")

        get("/") {

            val reminderActivities = reminders.mapNotNull { reminder ->
                activities.find { activity ->
                    activity.id == reminder.activityId
                }
            }

            call.respond(
                PebbleContent(
                    "home.peb",
                    mapOf(
                        "reminders" to reminderActivities
                    )
                )
            )
        }

        get("/timetable") {
            val day = call.request.queryParameters["day"] ?: "Monday"

            val selectedActivities = activities
                .filter { it.day == day }
                .sortedBy { it.startTime }

            call.respond(
                PebbleContent(
                    "timetable.peb",
                    mapOf(
                        "day" to day,
                        "activities" to selectedActivities
                    )
                )
            )
        }

        //Add a new activity
        post("/timetable/add") {
            val parameters = call.receiveParameters()

            val day = parameters["day"] ?: ""
            val startTime = parameters["startTime"] ?: ""
            val endTime = parameters["endTime"] ?: ""
            val name = parameters["name"] ?: ""
            val category = parameters["category"] ?: ""
            val location = parameters["location"] ?: ""

            // Validate that the end time is later than the start time
            if (startTime >= endTime) {
                // Get existing activities for the selected day
                val selectedActivities = activities
                    .filter { it.day == day }
                    .sortedBy { it.startTime }

            // Render the timetable with an error message
             call.respond(
                PebbleContent(
                    "timetable.peb",
                    mapOf(
                         "day" to day,
                         "activities" to selectedActivities,
                          "error" to "End time must be later than start time."
                    )
                ))
            // Prevent invalid data from being saved
             return@post
            }    

            

            val newActivity = Activity(
                day,
                startTime,
                endTime,
                name,
                category,
                location
            )

            activities.add(newActivity)

            call.respondRedirect("/timetable?day=$day")
        }

        
// Delete an activity using its unique ID
post("/timetable/delete") {
    val parameters = call.receiveParameters()
    val id = parameters["id"]

    // Find the activity with the matching ID
    val activity = activities.find { it.id == id }

    if (activity != null) {
        // Remove the selected activity
        activities.remove(activity)

        // Return to the selected day's timetable
        call.respondRedirect("/timetable?day=${activity.day}")
    } else {
        call.respondRedirect("/timetable")
    }
}

post("/reminder/add") {

    val parameters = call.receiveParameters()
    val id = parameters["id"]

    if (id != null) {

        // Avoid duplicates
        if (reminders.none { it.activityId == id }) {
            reminders.add(Reminder(id))
        }

        val activity = activities.find { it.id == id }

        if (activity != null) {
            call.respondRedirect("/timetable?day=${activity.day}")
            return@post
        }
    }

    call.respondRedirect("/timetable")
}

post("/reminder/remove") {

    val parameters = call.receiveParameters()

    val id = parameters["id"]

    reminders.removeIf { it.activityId == id }

    call.respondRedirect("/")
}

        get("/settings") {
            call.respond(
                PebbleContent(
                    "settings.peb", emptyMap()
                )
            )
        }
    }
}
