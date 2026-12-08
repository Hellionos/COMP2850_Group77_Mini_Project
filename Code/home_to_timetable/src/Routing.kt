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
            val semester=call.request.queryParameters["semester"] ?:"s1"
            val week=call.request.queryParameters["week"] ?:"week1"

            val selectedActivities = activities
                .filter { it.semester==semester && it.week==week && it.day == day }
                .sortedBy { it.startTime }

            call.respond(
                PebbleContent(
                    "timetable.peb",
                    mapOf(
                        "semester" to semester,
                        "week" to week,
                        "day" to day,
                        "activities" to selectedActivities
                    )
                )
            )
        }

        get("/week-selector") {
            val semester=call.request.queryParameters["semester"] ?:"s1"
            val week=call.request.queryParameters["week"] ?:"week1"
            val selectedActivities = activities.filter { it.semester==semester && it.week==week }.sortedBy { it.startTime }
            val table=mapOf(
                "semester" to semester,
                "week" to week,
                "activities" to selectedActivities
            )

            call.respond(
                PebbleContent("week-selector.peb", table)
            )
        }

        //Add a new activity
        post("/timetable/add") {
            val parameters = call.receiveParameters()

            val semester = parameters["semester"] ?: "s1"
            val week = parameters["week"] ?: "week1"
            val view = parameters["view"] ?: "week"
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
                    .filter {it.semester==semester && it.week==week && (view=="week" || it.day == day) }
                    .sortedBy { it.startTime }

            //Check if we are in week view or day view
            val viewmode = if(view=="week") {
                "week-selector.peb"
            }
            else {
                "timetable.peb"
            }

            // Render the timetable with an error message
             call.respond(
                PebbleContent(
                    viewmode,
                    mapOf(
                        "semester" to semester,
                        "week" to week,
                        "day" to day,
                         "activities" to selectedActivities,
                          "error" to "End time must be later than start time."
                    )
                ))
            // Prevent invalid data from being saved
             return@post
            }    

            

            val newActivity = Activity(
                semester,
                week,
                day,
                startTime,
                endTime,
                name,
                category,
                location
            )

            activities.add(newActivity)

            //Check if we are in week view or day view
            if(view=="week") {
                call.respondRedirect("/week-selector?semester=$semester&week=$week")
            }
            else {
            call.respondRedirect("/timetable?semester=$semester&week=$week&day=$day")
            }
        }

        
// Delete an activity using its unique ID
post("/timetable/delete") {
    val parameters = call.receiveParameters()
    val id = parameters["id"]
    val view = parameters["view"] ?: "week"

    // Find the activity with the matching ID
    val activity = activities.find { it.id == id }

    if (activity != null) {
        // Remove the selected activity
        activities.remove(activity)

        // Return to the selected day's timetable ~edit: checks first if in week or day view
        if(view=="week") {
            call.respondRedirect("/week-selector?semester=${activity.semester}&week=${activity.week}")
        }
        else {
            call.respondRedirect("/timetable?semester=${activity.semester}&week=${activity.week}&day=${activity.day}")
        }
    }
    else {
        call.respondRedirect("/week-selector")
    }
}

post("/reminder/add") {

    val parameters = call.receiveParameters()
    val id = parameters["id"]
    val view = parameters["view"] ?: "week"

    if (id != null) {

        // Avoid duplicates
        if (reminders.none { it.activityId == id }) {
            reminders.add(Reminder(id))
        }

        val activity = activities.find { it.id == id }

        if (activity != null) {
            if(view=="week") {
                call.respondRedirect("/week-selector?semester=${activity.semester}&week=${activity.week}")
            }
            else {
                call.respondRedirect("/timetable?semester=${activity.semester}&week=${activity.week}&day=${activity.day}")
            }
            return@post
        }
    }

    call.respondRedirect("/week-selector")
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
