import java.util.UUID
data class Activity(
    val semester: String,
    val week: String,
    val day: String,
    val startTime: String,
    val endTime: String,
    val name: String,
    val category: String,
    val location: String,

    // Generate a unique ID for each activity
    val id: String = UUID.randomUUID().toString()
)