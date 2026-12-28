package id.qiblatku.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * v2.3.0: panduan ke masjid dalam aplikasi.
 *
 * Fixture OSRM/Overpass meniru bentuk respons sungguhan yang
 * dicek 2026-12-28 (JSON rapi berbaris baru, geometry GeoJSON
 * [lng,lat], maneuver type/modifier, geometry way Overpass),
 * pelajaran bug parser lama yang hanya lulus bentuk karangan.
 */
class V230GuideTest {

    private val osrmFixture = """
    {
      "code": "Ok",
      "routes": [
        {
          "legs": [
            {
              "steps": [
                {
                  "geometry": {"coordinates": [[106.719675, -6.229825],
                    [106.719975, -6.228681]], "type": "LineString"},
                  "maneuver": {"bearing_after": 28, "bearing_before": 0,
                    "location": [106.719675, -6.229825],
                    "modifier": "right", "type": "depart"},
                  "name": "Jalan Komp Peruri", "mode": "walking",
                  "duration": 107.1, "distance": 133.8
                },
                {
                  "geometry": {"coordinates": [[106.719975, -6.228681],
                    [106.723353, -6.230337]], "type": "LineString"},
                  "maneuver": {"bearing_after": 90, "bearing_before": 15,
                    "location": [106.719975, -6.228681],
                    "modifier": "right", "type": "turn"},
                  "name": "Jalan Haji Oemar Said Cokroaminoto",
                  "mode": "walking", "duration": 390.0,
                  "distance": 487.8
                },
                {
                  "geometry": {"coordinates": [[106.72499, -6.235031]],
                    "type": "LineString"},
                  "maneuver": {"bearing_after": 0, "bearing_before": 270,
                    "location": [106.72499, -6.235031],
                    "type": "arrive"},
                  "name": "", "mode": "walking",
                  "duration": 0.0, "distance": 0.0
                }
              ],
              "summary": "", "duration": 497.1, "distance": 621.6
            }
          ],
          "weight_name": "duration",
          "geometry": {"coordinates": [[106.719675, -6.229825],
            [106.719975, -6.228681], [106.723353, -6.230337],
            [106.72499, -6.235031]], "type": "LineString"},
          "duration": 497.1, "distance": 621.6
        }
      ],
      "waypoints": [
        {"location": [106.719675, -6.229825],
         "name": "Jalan Komp Peruri", "distance": 40.84},
        {"location": [106.72499, -6.235031], "name": "",
         "distance": 3.60}
      ]
    }
    """.trimIndent()

    private val roadsFixture = """
    {
      "version": 0.6,
      "elements": [
        {
          "type": "way", "id": 111,
          "bounds": {"minlat": -6.231, "minlon": 106.719,
                     "maxlat": -6.228, "maxlon": 106.724},
          "nodes": [1, 2, 3],
          "geometry": [
            {"lat": -6.229825, "lon": 106.719675},
            {"lat": -6.228681, "lon": 106.719975},
            {"lat": -6.230337, "lon": 106.723353}
          ],
          "tags": {"highway": "primary",
                   "name": "Jalan Ciledug Raya"}
        },
        {
          "type": "way", "id": 222,
          "geometry": [
            {"lat": -6.232, "lon": 106.720},
            {"lat": -6.232, "lon": 106.721},
            {"lat": -6.233, "lon": 106.721}
          ],
          "tags": {"leisure": "park", "name": "Taman Contoh"}
        },
        {
          "type": "way", "id": 333,
          "geometry": [
            {"lat": -6.234, "lon": 106.719},
            {"lat": -6.234, "lon": 106.723}
          ],
          "tags": {"natural": "water"}
        }
      ]
    }
    """.trimIndent()

    @Test
    fun parseOsrmBentukAsli() {
        val route = RouteLogic.parseOsrm(osrmFixture)
        assertNotNull(route)
        route!!
        assertEquals(621.6, route.distanceM, 0.01)
        assertEquals(4, route.points.size)
        // GeoJSON [lng, lat] tidak boleh tertukar.
        assertEquals(-6.229825, route.points.first().lat, 1e-9)
        assertEquals(106.719675, route.points.first().lng, 1e-9)
        assertEquals(3, route.steps.size)
        assertEquals("depart", route.steps[0].type)
        assertEquals("right", route.steps[0].modifier)
        assertEquals(0.0, route.steps[0].startAlongM, 0.01)
        assertEquals(133.8, route.steps[1].startAlongM, 0.01)
        assertEquals(
            "Jalan Haji Oemar Said Cokroaminoto", route.steps[1].name
        )
        assertEquals("arrive", route.steps[2].type)
        assertNull(RouteLogic.parseOsrm("""{"code":"NoRoute"}"""))
        assertNull(RouteLogic.parseOsrm("bukan json"))
    }

    @Test
    fun parseJalanOverpass() {
        val roads = RouteLogic.parseRoads(roadsFixture)
        assertEquals(3, roads.size)
        val primary = roads.first { it.highway == "primary" }
        assertEquals("Jalan Ciledug Raya", primary.name)
        assertEquals(RouteLogic.AreaKind.ROAD, primary.kind)
        assertTrue(primary.isMajor)
        assertEquals(3, primary.points.size)
        assertTrue(roads.any { it.kind == RouteLogic.AreaKind.PARK })
        assertTrue(roads.any { it.kind == RouteLogic.AreaKind.WATER })
        // Area digambar sebelum jalan.
        assertTrue(roads.first().kind != RouteLogic.AreaKind.ROAD)
    }

    @Test
    fun urlRuteProfilBenar() {
        val from = RouteLogic.GeoPoint(-6.23, 106.72)
        val to = RouteLogic.GeoPoint(-6.235, 106.725)
        val foot = RouteLogic.routeUrl(RouteLogic.TravelMode.FOOT, from, to)
        assertTrue(foot.startsWith(
            "https://routing.openstreetmap.de/routed-foot/route/v1/driving/" +
                "106.720000,-6.230000;106.725000,-6.235000"
        ))
        assertTrue(foot.contains("geometries=geojson"))
        assertTrue(foot.contains("steps=true"))
        val car = RouteLogic.routeUrl(
            RouteLogic.TravelMode.VEHICLE, from, to
        )
        assertTrue(car.contains("/routed-car/"))
    }

    @Test
    fun proyeksiKoordinat() {
        val origin = RouteLogic.GeoPoint(-6.23, 106.72)
        val north = RouteLogic.GeoPoint(-6.22, 106.72)
        val (eastM, northM) = RouteLogic.toLocalMeters(north, origin)
        assertEquals(0.0, eastM, 1.0)
        assertEquals(1105.4, northM, 1.0)
        val back = RouteLogic.fromLocalMeters(eastM, northM, origin)
        assertEquals(north.lat, back.lat, 1e-9)
        assertEquals(north.lng, back.lng, 1e-9)
        // Kotak peta memuat kedua titik.
        val box = RouteLogic.bboxFor(
            origin, RouteLogic.GeoPoint(-6.235, 106.725)
        )
        assertTrue(box.south < -6.235 && box.north > -6.23)
        assertTrue(box.west < 106.72 && box.east > 106.725)
        assertTrue(RouteLogic.roadsQuery(box).contains("\"highway\""))
    }

    private fun straightRoute(): RouteLogic.Route {
        // Rute lurus ke utara sekitar 1.105 m, belok kiri di tengah.
        val a = RouteLogic.GeoPoint(-6.24, 106.72)
        val b = RouteLogic.GeoPoint(-6.235, 106.72)
        val c = RouteLogic.GeoPoint(-6.23, 106.72)
        return RouteLogic.Route(
            distanceM = 1105.4,
            durationS = 800.0,
            points = listOf(a, b, c),
            steps = listOf(
                RouteLogic.Step(
                    "depart", "right", "Jalan Awal", 552.7, 400.0, a, 0.0
                ),
                RouteLogic.Step(
                    "turn", "left", "Jalan Tujuan", 552.7, 400.0, b, 552.7
                ),
                RouteLogic.Step(
                    "arrive", "", "", 0.0, 0.0, c, 1105.4
                )
            )
        )
    }

    @Test
    fun sisaJarakDanBelokanBerikutnya() {
        val route = straightRoute()
        val user = RouteLogic.GeoPoint(-6.2375, 106.72)
        val progress = RouteLogic.progressOnRoute(route, user)
        assertEquals(276.35, progress.alongM, 2.0)
        assertEquals(829.05, progress.remainingM, 2.0)
        assertTrue(progress.offRouteM < 2.0)
        val instruction = RouteLogic.nextInstruction(
            route, progress, english = false
        )
        assertEquals("left", instruction.step?.modifier)
        assertEquals(276.35, instruction.distanceToManeuverM, 2.0)
        assertTrue(instruction.text.startsWith("Belok kiri"))
        assertTrue(instruction.text.contains("Jalan Tujuan"))
        assertTrue(instruction.text.contains("275 m"))
        assertTrue(RouteLogic.etaMinutes(route, progress) in 9..11)
    }

    @Test
    fun keluarRuteDanSampai() {
        val route = straightRoute()
        // Sekitar 110 m di timur rute: keluar rute.
        val far = RouteLogic.GeoPoint(-6.235, 106.721)
        val farProgress = RouteLogic.progressOnRoute(route, far)
        assertTrue(farProgress.offRouteM > 90.0)
        assertTrue(RouteLogic.isOffRoute(farProgress))
        val onRoute = RouteLogic.progressOnRoute(
            route, RouteLogic.GeoPoint(-6.235, 106.72005)
        )
        assertFalse(RouteLogic.isOffRoute(onRoute))
        val dest = RouteLogic.GeoPoint(-6.23, 106.72)
        assertTrue(
            RouteLogic.isArrived(
                RouteLogic.GeoPoint(-6.2301, 106.72), dest
            )
        )
        assertFalse(
            RouteLogic.isArrived(
                RouteLogic.GeoPoint(-6.231, 106.72), dest
            )
        )
    }

    @Test
    fun teksPetunjukBahasaAwam() {
        val left = RouteLogic.Step(
            "turn", "left", "Jalan Barokah", 100.0, 60.0,
            RouteLogic.GeoPoint(0.0, 0.0), 0.0
        )
        assertEquals(
            "Belok kiri ke Jalan Barokah dalam 80 m",
            RouteLogic.instructionText(left, 80.0, english = false)
        )
        assertEquals(
            "Belok kiri ke Jalan Barokah sekarang",
            RouteLogic.instructionText(left, 10.0, english = false)
        )
        assertEquals(
            "Turn left onto Jalan Barokah in 80 m",
            RouteLogic.instructionText(left, 80.0, english = true)
        )
        val straight = left.copy(modifier = "straight", name = "")
        assertTrue(
            RouteLogic.instructionText(straight, 200.0, false)
                .startsWith("Lurus terus")
        )
    }

    @Test
    fun cacheRuteBolakBalik() {
        val route = RouteLogic.parseOsrm(osrmFixture)!!
        val roads = RouteLogic.parseRoads(roadsFixture)
        val cache = RouteLogic.GuideCache(
            destId = "way/123",
            mode = RouteLogic.TravelMode.FOOT,
            route = route,
            roads = roads
        )
        val parsed = RouteLogic.parseCache(
            RouteLogic.serializeCache(cache)
        )
        assertNotNull(parsed)
        parsed!!
        assertEquals("way/123", parsed.destId)
        assertEquals(RouteLogic.TravelMode.FOOT, parsed.mode)
        assertEquals(route.points.size, parsed.route.points.size)
        assertEquals(route.steps.size, parsed.route.steps.size)
        assertEquals(
            route.steps[1].name, parsed.route.steps[1].name
        )
        assertEquals(roads.size, parsed.roads.size)
        assertTrue(
            abs(parsed.route.distanceM - route.distanceM) < 0.01
        )
    }
}
