addSbtPlugin("org.foundweekends.giter8" %% "sbt-giter8"   % "0.18.0")
addSbtPlugin("org.scalameta"             % "sbt-scalafmt" % "2.6.2")

libraryDependencies ++=
  Seq(
    "org.scala-sbt" %% "scripted-plugin" % sbtVersion.value,
  )
