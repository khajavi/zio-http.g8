package $package$

import zio._
import zio.http._
import zio.http.codec.HttpCodec
import zio.http.endpoint.Endpoint
import zio.http.template2.{main => mainTag, _}

object MainApp extends ZIOAppDefault {

  //
  // Application HTML layout
  //
  def layout(contentTitle: Dom)(content: Dom): Dom =
    html(
      head(
        title("ZIO HTTP"),
        link(rel     := "stylesheet", href := "/assets/styles.css"),
        meta(charset := "utf-8"),
      ),
      body(
        header(
          a(href := "/", img(src := "/assets/zio.png")),
          nav(
            ul(
              li(a(href := "/", "Homepage")),
              li(a(href := "https://ziohttp.com/", "Documentation")),
              li(a(href := "https://github.com/zio/zio-http/", "GitHub")),
              li(
                a(
                  href :=
                    "https://github.com/zio/zio-http/tree/main/zio-http-example/src/main/scala/example",
                  "GitHub Examples",
                ),
              ),
            ),
          ),
        ),
        mainTag(
          div(
            contentTitle,
            content,
          ),
        ),
      ),
    )

  def page(contentTitle: String, status: Status = Status.Ok)(content: Dom): Response =
    Response.html(layout(h2(contentTitle))(content), status)

  //
  // Web application
  //

  val webApp: Routes[Any, Throwable] =
    Routes(
      Method.GET / Root                         -> handler(
        page("You're running on ZIO HTTP!") {
          div(
            p(
              """This starter project may help you get started with your own web application, $name;format="norm"$:$version$""",
            ),
            p("You can easily inspect and modify the code, it's only a single file"),
            h3("Project examples"),
            ul(
              li(a(href := "/sbt-revolver", "Hot-reload changes with sbt-revolver")),
              li(a(href := "/docker", "Dockerize this application")),
              li(a(href := "/webapi-with-endpoints", "Web API with endpoints")),
              li(
                a(href := "/show-internal-server-error", """Customized "Internal Server Error""""),
              ),
              li(a(href := "/show-not-found", """Customized "Not Found"""")),
            ),
            a(className := "next", href := "/sbt-revolver", "Start"),
          )
        },
      ),
      Method.GET / "sbt-revolver"               -> handler(
        page("Hot-reload changes with sbt-revolver") {
          div(
            ul(
              li(h4("Start your app with sbt-revolver")),
              li(pre("""sbt:$name;format="norm"$> ~reStart""")),
            ),
            p("Your app is restarted whenever your source code changes"),
            a(className := "next", href := "/docker", "Next"),
          )
        },
      ),
      Method.GET / "docker"                     -> handler(
        page("Dockerize this application") {
          div(
            ul(
              li(h4("Build a local Docker image directly from sbt")),
              li(pre("""sbt:$name;format="norm"$> Docker / publishLocal""")),
              li(h4("Then run a container")),
              li(pre("""\$ docker run -p 8080:8080 $name;format="norm"$:$version$""")),
              li(h4("Then point a browser at http://localhost:8080")),
              li(h4("Customize your Dockerfile")),
              li(
                p(
                  "Look up ",
                  a(
                    href :=
                      "https://sbt-native-packager.readthedocs.io/en/stable/formats/docker.html#settings",
                    "the docs",
                  ),
                  " for the sbt-native-packager plugin and learn how to customize your Dockerfile",
                ),
              ),
            ),
            a(className := "next", href := "/webapi-with-endpoints", "Next"),
          )
        },
      ),
      Method.GET / "webapi-with-endpoints"      -> handler(
        page("Web API with endpoints") {
          div(
            ul(
              li(h4("Describe your API's endpoints")),
              li(
                pre(
                  """Endpoint(Method.GET / "api" / "users" / int("userId"))
  .query(HttpCodec.query[Boolean]("show-details"))
  .out[String]""",
                ),
              ),
              li(
                p("Endpoints serve as a single source of truth for your whole HTTP API"),
                p(
                  "Try it: ",
                  a(href := "/api/users/1?show-details=true", "/api/users/1?show-details=true"),
                ),
                p(
                  "Learn more about ",
                  a(href := "https://ziohttp.com/reference/endpoint", "ZIO HTTP endpoints"),
                ),
              ),
            ),
            a(className := "next", href := "/show-internal-server-error", "Next"),
          )
        },
      ),
      Method.GET / "show-internal-server-error" ->
        handler(ZIO.fail(new Exception("internal server error"))),
    )

  //
  // Web API, described with the Endpoint API
  //

  val userEndpoint =
    Endpoint(Method.GET / "api" / "users" / int("userId"))
      .query(HttpCodec.query[Boolean]("show-details"))
      .out[String]

  val webApi: Routes[Any, Nothing] =
    userEndpoint.implement {
      case (userId, showDetails) =>
        ZIO.succeed(s"user \$userId with details? \$showDetails")
    }.toRoutes

  //
  // Customized "Not Found" page for every path that no other route matches
  //

  val notFound: Routes[Any, Nothing] =
    Routes(
      Method.ANY / trailing -> handler { (_: Path, req: Request) =>
        page("Customized Not Found", Status.NotFound) {
          div(
            p(s"""Sorry, your requested page "\${req.path.encode}" does not exist."""),
            p("This is a customized page for any non-existing endpoints in your application"),
            a(href := "/and-another-not-found", "Try one more"),
          )
        }
      },
    )

  //
  // Compose the routes, turn every failure into a customized "Internal Server Error" page,
  // and serve the files in src/main/resources/assets under /assets
  //

  val routes: Routes[Any, Response] = (webApp ++ webApi ++ notFound).handleErrorCause { _ =>
    page("Customized Internal Server Error", Status.InternalServerError) {
      div(
        p("Sorry, we did not expect this failure."),
        p("This is a customized page for any errors that may happen unexpectedly"),
        a(className := "next", href := "/show-not-found", "Next"),
      )
    }
  } @@ Middleware.serveResources(Path.empty / "assets", "assets")

  //
  // Start your server
  //

  override val run =
    Console.printLine("please visit http://localhost:8080") *>
      Server.serve(routes).provide(Server.default)
}
