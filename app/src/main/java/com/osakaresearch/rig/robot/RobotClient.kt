package com.osakaresearch.rig.robot

data class PlannerEvent(
    val timestampMs: Long,
    val kind: String,
    val detail: String,
)

data class PlanningSession(
    val id: String,
    val robot: String,
    val startedAt: String,
    val durationMs: Long,
    val success: Boolean,
    val events: List<PlannerEvent>,
)

interface RobotClient {
    suspend fun connect(host: String, port: Int, token: String): Boolean
    suspend fun sendGoal(text: String): String
    suspend fun listSessions(): List<PlanningSession>
}

object MockRobotClient : RobotClient {
    override suspend fun connect(host: String, port: Int, token: String): Boolean = true

    override suspend fun sendGoal(text: String): String =
        "ack: queued goal \"$text\" on arm_0"

    override suspend fun listSessions(): List<PlanningSession> = listOf(
        PlanningSession(
            id = "sess-00a4",
            robot = "panda_arm",
            startedAt = "2026-11-14 09:12:03",
            durationMs = 842,
            success = true,
            events = listOf(
                PlannerEvent(0, "seed", "RRTConnect seeded from current state"),
                PlannerEvent(112, "sample", "214 samples, 3 in collision"),
                PlannerEvent(640, "solve", "path found, 18 waypoints"),
                PlannerEvent(842, "simplify", "smoothed to 11 waypoints"),
            ),
        ),
        PlanningSession(
            id = "sess-00a5",
            robot = "panda_arm",
            startedAt = "2026-11-14 09:14:51",
            durationMs = 3104,
            success = false,
            events = listOf(
                PlannerEvent(0, "seed", "RRTConnect seeded from current state"),
                PlannerEvent(880, "sample", "1021 samples, 412 in collision"),
                PlannerEvent(3104, "fail", "no path found within time budget"),
            ),
        ),
        PlanningSession(
            id = "sess-00a6",
            robot = "mobile_base",
            startedAt = "2026-11-14 09:18:22",
            durationMs = 196,
            success = true,
            events = listOf(
                PlannerEvent(0, "seed", "A* on costmap, goal at (3.4, 1.2)"),
                PlannerEvent(196, "solve", "path found, 42 cells"),
            ),
        ),
    )
}
