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
            call.respond(
                PebbleContent(
                    "home.peb", emptyMap()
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


        get("/settings") {
            call.respond(
                PebbleContent(
                    "settings.peb", emptyMap()
                )
            )
        }
    }
}
