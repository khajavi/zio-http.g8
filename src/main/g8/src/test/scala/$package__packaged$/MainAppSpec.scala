package $package$

import zio.http._
import zio.test._

object MainAppSpec extends ZIOSpecDefault {
  def get(path: String): Request = Request.get(URL(Path.decode(path)))

  def spec = suite("MainApp")(
    test("serves the home page") {
      for {
        response <- MainApp.routes.runZIO(get("/"))
      } yield assertTrue(response.status == Status.Ok)
    },
    test("answers the API endpoint") {
      for {
        response <- MainApp.routes.runZIO(get("/api/users/1").addQueryParam("show-details", "true"))
        body     <- response.body.asString
      } yield assertTrue(body.contains("user 1 with details? true"))
    },
    test("serves a customized Not Found page") {
      for {
        response <- MainApp.routes.runZIO(get("/does-not-exist"))
      } yield assertTrue(response.status == Status.NotFound)
    },
    test("serves a customized Internal Server Error page") {
      for {
        response <- MainApp.routes.runZIO(get("/show-internal-server-error"))
      } yield assertTrue(response.status == Status.InternalServerError)
    },
    test("serves the assets") {
      for {
        response <- MainApp.routes.runZIO(get("/assets/styles.css"))
      } yield assertTrue(response.status == Status.Ok)
    },
  )
}
